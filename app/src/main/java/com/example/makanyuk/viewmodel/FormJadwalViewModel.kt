package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.makanyuk.repositori.AnggotaRepository
import com.example.makanyuk.repositori.JadwalRepository

class FormJadwalViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val jadwalRepository: JadwalRepository,
    private val anggotaRepository: AnggotaRepository,
    private val konteks: Context
) : ViewModel()
