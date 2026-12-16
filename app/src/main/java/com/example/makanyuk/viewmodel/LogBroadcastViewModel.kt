package com.example.makanyuk.viewmodel

import androidx.lifecycle.ViewModel
import com.example.makanyuk.modeldata.LogBroadcastModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LogBroadcastViewModel : ViewModel() {
    private val _daftarLog = MutableStateFlow<List<LogBroadcastModel>>(emptyList())
    val daftarLog: StateFlow<List<LogBroadcastModel>> = _daftarLog.asStateFlow()
}
