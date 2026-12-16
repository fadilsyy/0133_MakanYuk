package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.makanyuk.repositori.SayaRepository
import com.example.makanyuk.repositori.SesiRepository

class BerandaPenggunaViewModel(
    private val sayaRepository: SayaRepository,
    private val sesiRepository: SesiRepository,
    private val konteks: Context
) : ViewModel()
