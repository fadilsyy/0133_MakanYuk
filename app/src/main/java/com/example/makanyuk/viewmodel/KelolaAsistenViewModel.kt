package com.example.makanyuk.viewmodel

import androidx.lifecycle.ViewModel
import com.example.makanyuk.modeldata.AsistenModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KelolaAsistenViewModel : ViewModel() {
    private val _daftarAsisten = MutableStateFlow<List<AsistenModel>>(emptyList())
    val daftarAsisten: StateFlow<List<AsistenModel>> = _daftarAsisten.asStateFlow()
}
