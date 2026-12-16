package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.makanyuk.modeldata.AsistenModel
import com.example.makanyuk.repositori.AnggotaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KelolaAsistenViewModel(
    private val anggotaRepository: AnggotaRepository,
    private val konteks: Context
) : ViewModel() {
    private val _daftarAsisten = MutableStateFlow<List<AsistenModel>>(emptyList())
    val daftarAsisten: StateFlow<List<AsistenModel>> = _daftarAsisten.asStateFlow()
}
