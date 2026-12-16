package com.example.makanyuk.viewmodel

import androidx.lifecycle.ViewModel
import com.example.makanyuk.modeldata.JadwalModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KelolaJadwalViewModel : ViewModel() {
    private val _daftarJadwal = MutableStateFlow<List<JadwalModel>>(emptyList())
    val daftarJadwal: StateFlow<List<JadwalModel>> = _daftarJadwal.asStateFlow()
}
