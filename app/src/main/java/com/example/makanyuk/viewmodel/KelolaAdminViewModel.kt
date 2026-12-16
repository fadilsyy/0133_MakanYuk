package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.makanyuk.modeldata.AdminModel
import com.example.makanyuk.repositori.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KelolaAdminViewModel(
    private val adminRepository: AdminRepository,
    private val konteks: Context
) : ViewModel() {
    private val _daftarAdmin = MutableStateFlow<List<AdminModel>>(emptyList())
    val daftarAdmin: StateFlow<List<AdminModel>> = _daftarAdmin.asStateFlow()
}
