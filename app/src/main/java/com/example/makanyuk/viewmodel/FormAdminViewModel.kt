package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.makanyuk.repositori.AdminRepository

class FormAdminViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val adminRepository: AdminRepository,
    private val konteks: Context
) : ViewModel()
