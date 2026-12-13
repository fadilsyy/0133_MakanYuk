package com.example.makanyuk.viewmodel

import androidx.lifecycle.ViewModel
import com.example.makanyuk.modeldata.AdminModel
import com.example.makanyuk.modeldata.contohAdmin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class KelolaAdminViewModel : ViewModel() {
    private val _daftarAdmin = MutableStateFlow(listOf(contohAdmin))
    val daftarAdmin: StateFlow<List<AdminModel>> = _daftarAdmin.asStateFlow()
}
