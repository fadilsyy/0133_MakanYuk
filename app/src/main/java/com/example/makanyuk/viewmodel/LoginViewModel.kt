package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.apiservice.KonfigurasiApi
import com.example.makanyuk.repositori.AuthRepository
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.SesiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val uname: String = "",
    val password: String = "",
    val kesalahanField: Map<String, String> = emptyMap(),
    val pesanErrorLogin: String? = null,
    val sedangMemuat: Boolean = false,
    val alamatServerValid: Boolean = true,
    val peranBerhasil: String? = null
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val sesiRepository: SesiRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        LoginUiState(alamatServerValid = KonfigurasiApi.alamatValid())
    )
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    fun hapusPesan() {
        _pesan.value = null
    }

    fun ubahUname(nilai: String) {
        _uiState.update { state ->
            state.copy(
                uname = nilai,
                kesalahanField = state.kesalahanField - "uname",
                pesanErrorLogin = null
            )
        }
    }

    fun ubahPassword(nilai: String) {
        _uiState.update { state ->
            state.copy(
                password = nilai,
                kesalahanField = state.kesalahanField - "password",
                pesanErrorLogin = null
            )
        }
    }

    fun resetNavigasi() {
        _uiState.update { it.copy(peranBerhasil = null) }
    }

    fun login() {
        val state = _uiState.value
        if (state.sedangMemuat) return

        if (!KonfigurasiApi.alamatValid()) {
            _uiState.update { it.copy(alamatServerValid = false) }
            _pesan.value = konteks.getString(R.string.pesan_alamat_server_belum_diisi)
            return
        }

        val errorUname = Validasi.uname(state.uname, konteks)
        val errorPassword = Validasi.passwordLogin(state.password, konteks)
        val errorLokal = buildMap {
            if (errorUname != null) put("uname", errorUname)
            if (errorPassword != null) put("password", errorPassword)
        }
        if (errorLokal.isNotEmpty()) {
            _uiState.update { it.copy(kesalahanField = errorLokal, pesanErrorLogin = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangMemuat = true,
                    kesalahanField = emptyMap(),
                    pesanErrorLogin = null
                )
            }
            when (val hasil = authRepository.login(state.uname.trim(), state.password)) {
                is HasilApi.Sukses -> {
                    sesiRepository.simpanSesi(hasil.data)
                    _uiState.update {
                        it.copy(
                            sedangMemuat = false,
                            peranBerhasil = hasil.data.peran
                        )
                    }
                }

                is HasilApi.Gagal -> {
                    tanganiGagal(hasil)
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update { it.copy(sedangMemuat = false) }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                }
            }
        }
    }

    private fun tanganiGagal(hasil: HasilApi.Gagal) {
        if (hasil.kode == 401) {
            _uiState.update {
                it.copy(
                    sedangMemuat = false,
                    pesanErrorLogin = hasil.pesan.ifBlank {
                        konteks.getString(R.string.pesan_kesalahan_umum)
                    }
                )
            }
            return
        }

        if ((hasil.kode == 400 || hasil.kode == 409) && hasil.kesalahan.isNotEmpty()) {
            val fieldSah = setOf("uname", "password")
            val errorKolom = hasil.kesalahan.filterKeys { it in fieldSah }
            val errorLain = hasil.kesalahan.filterKeys { it !in fieldSah }.values
            _uiState.update {
                it.copy(
                    sedangMemuat = false,
                    kesalahanField = errorKolom
                )
            }
            if (errorLain.isNotEmpty()) {
                _pesan.value = errorLain.joinToString("\n")
            } else if (errorKolom.isEmpty() && hasil.pesan.isNotBlank()) {
                _pesan.value = hasil.pesan
            }
            return
        }

        _uiState.update { it.copy(sedangMemuat = false) }
        _pesan.value = hasil.pesan.ifBlank { konteks.getString(R.string.pesan_kesalahan_umum) }
    }
}
