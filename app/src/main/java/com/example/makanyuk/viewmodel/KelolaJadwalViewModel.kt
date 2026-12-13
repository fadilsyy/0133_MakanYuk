package com.example.makanyuk.viewmodel

import androidx.lifecycle.ViewModel
import com.example.makanyuk.modeldata.JadwalModel
import com.example.makanyuk.modeldata.contohJadwal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KelolaJadwalViewModel : ViewModel() {
    private val _daftarJadwal = MutableStateFlow(listOf(contohJadwal))
    val daftarJadwal: StateFlow<List<JadwalModel>> = _daftarJadwal.asStateFlow()
}
