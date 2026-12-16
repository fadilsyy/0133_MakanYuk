package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.makanyuk.modeldata.JadwalModel
import com.example.makanyuk.repositori.JadwalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KelolaJadwalViewModel(
    private val jadwalRepository: JadwalRepository,
    private val konteks: Context
) : ViewModel() {
    private val _daftarJadwal = MutableStateFlow<List<JadwalModel>>(emptyList())
    val daftarJadwal: StateFlow<List<JadwalModel>> = _daftarJadwal.asStateFlow()
}
