package com.example.makanyuk.viewmodel

import androidx.lifecycle.ViewModel
import com.example.makanyuk.modeldata.InstrukturModel
import com.example.makanyuk.modeldata.contohInstruktur
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KelolaInstrukturViewModel : ViewModel() {
    private val _daftarInstruktur = MutableStateFlow(listOf(contohInstruktur))
    val daftarInstruktur: StateFlow<List<InstrukturModel>> = _daftarInstruktur.asStateFlow()
}
