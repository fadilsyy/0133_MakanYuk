package com.example.makanyuk.viewmodel

import androidx.lifecycle.ViewModel
import com.example.makanyuk.modeldata.AdminModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KelolaAdminViewModel : ViewModel() {
    private val _daftarAdmin = MutableStateFlow<List<AdminModel>>(emptyList())
    val daftarAdmin: StateFlow<List<AdminModel>> = _daftarAdmin.asStateFlow()
}
