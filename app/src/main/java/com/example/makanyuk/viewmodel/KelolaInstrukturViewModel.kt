package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.makanyuk.modeldata.InstrukturModel
import com.example.makanyuk.repositori.AnggotaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KelolaInstrukturViewModel(
    private val anggotaRepository: AnggotaRepository,
    private val konteks: Context
) : ViewModel() {
    private val _daftarInstruktur = MutableStateFlow<List<InstrukturModel>>(emptyList())
    val daftarInstruktur: StateFlow<List<InstrukturModel>> = _daftarInstruktur.asStateFlow()
}
