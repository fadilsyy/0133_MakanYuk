package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.modeldata.SesiModel
import com.example.makanyuk.notifikasi.PengelolaNotifikasi
import com.example.makanyuk.repositori.AuthRepository
import com.example.makanyuk.repositori.BroadcastRepository
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.SesiRepository
import com.example.makanyuk.repositori.ambilWaktuKedaluwarsaJwtMs
import com.example.makanyuk.repositori.apakahJwtKedaluwarsa
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface StatusSesi {
    data object Memuat : StatusSesi
    data object BelumMasuk : StatusSesi
    data class SudahMasuk(val sesi: SesiModel) : StatusSesi
}

class SesiViewModel(
    private val sesiRepository: SesiRepository,
    private val authRepository: AuthRepository,
    private val broadcastRepository: BroadcastRepository,
    private val konteks: Context
) : ViewModel() {
    val statusSesi: StateFlow<StatusSesi> = sesiRepository.sesi
        .map { sesi ->
            if (sesi == null || apakahJwtKedaluwarsa(sesi.refresh_token)) {
                StatusSesi.BelumMasuk
            } else {
                StatusSesi.SudahMasuk(sesi)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = StatusSesi.Memuat
        )

    val sesiBerakhir: StateFlow<Boolean> = sesiRepository.sesiBerakhir

    val reducedMotion: StateFlow<Boolean> = sesiRepository.reducedMotion
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = false
        )

    fun ubahReducedMotion(aktif: Boolean) {
        viewModelScope.launch {
            sesiRepository.aturReducedMotion(aktif)
        }
    }

    init {
        viewModelScope.launch {
            sesiRepository.sesi.collectLatest { sesi ->
                if (sesi == null) return@collectLatest
                val expMs = ambilWaktuKedaluwarsaJwtMs(sesi.refresh_token) ?: return@collectLatest
                val sisaMs = expMs - System.currentTimeMillis()
                if (sisaMs <= 0L) {
                    sesiRepository.hapusSesi(berakhir = true)
                } else {
                    delay(sisaMs)
                    sesiRepository.pastikanSesiMasihBerlaku()
                }
            }
        }
        viewModelScope.launch {
            sesiRepository.sesi
                .distinctUntilChangedBy { it?.uname }
                .collect { sesi ->
                    if (
                        sesi != null &&
                        !apakahJwtKedaluwarsa(sesi.refresh_token) &&
                        (sesi.peran == "Asisten" || sesi.peran == "Instruktur")
                    ) {
                        val tokenFcm = PengelolaNotifikasi.ambilTokenFcm(konteks)
                        if (!tokenFcm.isNullOrBlank()) {
                            broadcastRepository.daftarkanPerangkat(tokenFcm)
                        }
                    }
                }
        }
    }

    fun periksaKedaluwarsaSesi() {
        viewModelScope.launch {
            sesiRepository.pastikanSesiMasihBerlaku()
        }
    }

    fun logout() {
        viewModelScope.launch {
            val sesi = sesiRepository.ambilSesi()
            sesiRepository.hapusSesi(berakhir = false)
            if (sesi == null) return@launch

            // Best-effort di latar belakang agar logout lokal tetap instan meski server mati
            viewModelScope.launch {
                withTimeoutOrNull(5_000L) {
                    var accessToken = sesi.access_token
                    var refreshToken: String? = sesi.refresh_token
                    if (
                        accessToken.isNotBlank() &&
                        apakahJwtKedaluwarsa(accessToken) &&
                        !refreshToken.isNullOrBlank() &&
                        !apakahJwtKedaluwarsa(refreshToken)
                    ) {
                        val hasilRefresh = authRepository.refreshToken(refreshToken)
                        if (hasilRefresh is HasilApi.Sukses) {
                            accessToken = hasilRefresh.data.access_token
                            refreshToken = hasilRefresh.data.refresh_token ?: refreshToken
                        }
                    }
                    if (
                        (sesi.peran == "Asisten" || sesi.peran == "Instruktur") &&
                        accessToken.isNotBlank() &&
                        !apakahJwtKedaluwarsa(accessToken)
                    ) {
                        val tokenFcm = PengelolaNotifikasi.ambilTokenFcm(konteks)
                        if (!tokenFcm.isNullOrBlank()) {
                            authRepository.hapusPerangkat(accessToken, tokenFcm)
                        }
                    }
                    if (accessToken.isNotBlank()) {
                        authRepository.logout(accessToken, refreshToken)
                    }
                }
            }
        }
    }

    fun konsumsiSesiBerakhir() {
        sesiRepository.konsumsiSesiBerakhir()
    }
}
