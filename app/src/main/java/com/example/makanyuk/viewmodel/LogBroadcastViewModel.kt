package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.makanyuk.modeldata.LogBroadcastModel
import com.example.makanyuk.repositori.LogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LogBroadcastViewModel(
    private val logRepository: LogRepository,
    private val konteks: Context
) : ViewModel() {
    private val _daftarLog = MutableStateFlow<List<LogBroadcastModel>>(emptyList())
    val daftarLog: StateFlow<List<LogBroadcastModel>> = _daftarLog.asStateFlow()
}
