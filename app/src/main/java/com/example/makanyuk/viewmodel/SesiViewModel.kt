package com.example.makanyuk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.modeldata.SesiModel
import com.example.makanyuk.repositori.SesiRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface StatusSesi {
    data object Memuat : StatusSesi
    data object BelumMasuk : StatusSesi
    data class SudahMasuk(val sesi: SesiModel) : StatusSesi
}

class SesiViewModel(
    private val sesiRepository: SesiRepository
) : ViewModel() {
    val statusSesi: StateFlow<StatusSesi> = sesiRepository.sesi
        .map { sesi ->
            if (sesi == null) StatusSesi.BelumMasuk else StatusSesi.SudahMasuk(sesi)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = StatusSesi.Memuat
        )

    val sesiBerakhir: StateFlow<Boolean> = sesiRepository.sesiBerakhir

    fun logout() {
        viewModelScope.launch {
            sesiRepository.hapusSesi(berakhir = false)
        }
    }

    fun konsumsiSesiBerakhir() {
        sesiRepository.konsumsiSesiBerakhir()
    }
}
