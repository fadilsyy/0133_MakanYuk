package com.example.makanyuk

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.ui.theme.MakanYukTheme
import com.example.makanyuk.uicontroller.PetaNavigasi
import com.example.makanyuk.viewmodel.PenyediaViewModel
import com.example.makanyuk.viewmodel.SesiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            val sesiViewModel: SesiViewModel = viewModel(factory = PenyediaViewModel.Factory)
            val reducedMotion by sesiViewModel.reducedMotion.collectAsState()
            MakanYukTheme(reducedMotion = reducedMotion) {
                PetaNavigasi(sesiViewModel = sesiViewModel)
            }
        }
    }
}
