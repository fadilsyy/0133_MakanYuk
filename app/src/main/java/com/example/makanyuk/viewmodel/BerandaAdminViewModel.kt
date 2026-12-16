package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.makanyuk.repositori.JadwalRepository
import com.example.makanyuk.repositori.SesiRepository

class BerandaAdminViewModel(
    private val jadwalRepository: JadwalRepository,
    private val sesiRepository: SesiRepository,
    private val konteks: Context
) : ViewModel()
