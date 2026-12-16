package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.makanyuk.repositori.AnggotaRepository
import com.example.makanyuk.repositori.LogRepository

class FormLogViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val logRepository: LogRepository,
    private val anggotaRepository: AnggotaRepository,
    private val konteks: Context
) : ViewModel()
