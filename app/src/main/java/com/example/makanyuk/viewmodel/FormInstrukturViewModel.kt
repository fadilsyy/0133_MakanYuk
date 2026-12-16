package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.makanyuk.repositori.AnggotaRepository

class FormInstrukturViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val anggotaRepository: AnggotaRepository,
    private val konteks: Context
) : ViewModel()
