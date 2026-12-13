package com.example.makanyuk.viewmodel

import androidx.lifecycle.ViewModel
import com.example.makanyuk.modeldata.AsistenModel
import com.example.makanyuk.modeldata.contohAsisten
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KelolaAsistenViewModel : ViewModel() {
    private val _daftarAsisten = MutableStateFlow(listOf(contohAsisten))
    val daftarAsisten: StateFlow<List<AsistenModel>> = _daftarAsisten.asStateFlow()
}
