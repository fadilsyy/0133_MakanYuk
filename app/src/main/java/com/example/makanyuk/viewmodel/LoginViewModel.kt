package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.makanyuk.repositori.AuthRepository
import com.example.makanyuk.repositori.SesiRepository

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val sesiRepository: SesiRepository,
    private val konteks: Context
) : ViewModel()
