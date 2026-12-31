package com.example.makanyuk.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.makanyuk.repositori.AplikasiMakanYuk

object PenyediaViewModel {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            val container = aplikasiMakanYuk().container
            SesiViewModel(
                sesiRepository = container.sesiRepository,
                authRepository = container.authRepository,
                broadcastRepository = container.broadcastRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            LoginViewModel(
                authRepository = container.authRepository,
                sesiRepository = container.sesiRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            BerandaAdminViewModel(
                jadwalRepository = container.jadwalRepository,
                sayaRepository = container.sayaRepository,
                sesiRepository = container.sesiRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            BerandaPenggunaViewModel(
                sayaRepository = container.sayaRepository,
                sesiRepository = container.sesiRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            InformasiViewModel(
                sayaRepository = container.sayaRepository,
                sesiRepository = container.sesiRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            KelolaAdminViewModel(
                adminRepository = container.adminRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            KelolaAsistenViewModel(
                anggotaRepository = container.anggotaRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            KelolaInstrukturViewModel(
                anggotaRepository = container.anggotaRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            KelolaJadwalViewModel(
                jadwalRepository = container.jadwalRepository,
                masterRepository = container.masterRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            LogBroadcastViewModel(
                logRepository = container.logRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            FormAdminViewModel(
                savedStateHandle = createSavedStateHandle(),
                adminRepository = container.adminRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            FormAsistenViewModel(
                savedStateHandle = createSavedStateHandle(),
                anggotaRepository = container.anggotaRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            FormInstrukturViewModel(
                savedStateHandle = createSavedStateHandle(),
                anggotaRepository = container.anggotaRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            FormJadwalViewModel(
                savedStateHandle = createSavedStateHandle(),
                jadwalRepository = container.jadwalRepository,
                anggotaRepository = container.anggotaRepository,
                masterRepository = container.masterRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            QrHarianViewModel(
                qrRepository = container.qrRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            ScanQrViewModel(
                qrRepository = container.qrRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            KelolaMatakuliahViewModel(
                masterRepository = container.masterRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            FormMatakuliahViewModel(
                savedStateHandle = createSavedStateHandle(),
                masterRepository = container.masterRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            KelolaPeriodeViewModel(
                masterRepository = container.masterRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            FormPeriodeViewModel(
                savedStateHandle = createSavedStateHandle(),
                masterRepository = container.masterRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            DetailAdminViewModel(
                savedStateHandle = createSavedStateHandle(),
                adminRepository = container.adminRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            DetailJadwalViewModel(
                savedStateHandle = createSavedStateHandle(),
                jadwalRepository = container.jadwalRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            ImporCsvViewModel(
                anggotaRepository = container.anggotaRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            ImporCsvJadwalViewModel(
                savedStateHandle = createSavedStateHandle(),
                jadwalRepository = container.jadwalRepository,
                masterRepository = container.masterRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            BroadcastViewModel(
                broadcastRepository = container.broadcastRepository,
                konteks = container.konteks
            )
        }
        initializer {
            val container = aplikasiMakanYuk().container
            PengambilanHariIniViewModel(
                jadwalRepository = container.jadwalRepository,
                konteks = container.konteks
            )
        }
    }
}

fun CreationExtras.aplikasiMakanYuk(): AplikasiMakanYuk =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiMakanYuk)
