package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.makanyuk.repositori.SayaRepository

class InformasiViewModel(
    private val sayaRepository: SayaRepository,
    private val konteks: Context
) : ViewModel()
