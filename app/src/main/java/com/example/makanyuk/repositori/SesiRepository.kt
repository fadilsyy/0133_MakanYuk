package com.example.makanyuk.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.makanyuk.modeldata.SesiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStoreSesi: DataStore<Preferences> by preferencesDataStore(name = "sesi")

class SesiRepository(private val konteks: Context) {
    private object Kunci {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val UNAME = stringPreferencesKey("uname")
        val NAMA = stringPreferencesKey("nama")
        val PERAN = stringPreferencesKey("peran")
    }

    private val _sesiBerakhir = MutableStateFlow(false)
    val sesiBerakhir: StateFlow<Boolean> = _sesiBerakhir.asStateFlow()

    val sesi: Flow<SesiModel?> = konteks.dataStoreSesi.data.map { pref ->
        val accessToken = pref[Kunci.ACCESS_TOKEN]
        val refreshToken = pref[Kunci.REFRESH_TOKEN]
        val uname = pref[Kunci.UNAME]
        val nama = pref[Kunci.NAMA]
        val peran = pref[Kunci.PERAN]
        if (
            !accessToken.isNullOrBlank() &&
            !refreshToken.isNullOrBlank() &&
            !uname.isNullOrBlank() &&
            !nama.isNullOrBlank() &&
            !peran.isNullOrBlank()
        ) {
            SesiModel(
                access_token = accessToken,
                refresh_token = refreshToken,
                uname = uname,
                nama = nama,
                peran = peran
            )
        } else {
            null
        }
    }

    fun konsumsiSesiBerakhir() {
        _sesiBerakhir.value = false
    }

    suspend fun ambilSesi(): SesiModel? = sesi.first()

    suspend fun ambilAccessToken(): String? = konteks.dataStoreSesi.data.first()[Kunci.ACCESS_TOKEN]

    suspend fun ambilRefreshToken(): String? = konteks.dataStoreSesi.data.first()[Kunci.REFRESH_TOKEN]

    suspend fun simpanSesi(sesi: SesiModel) {
        konteks.dataStoreSesi.edit { pref ->
            pref[Kunci.ACCESS_TOKEN] = sesi.access_token
            pref[Kunci.REFRESH_TOKEN] = sesi.refresh_token
            pref[Kunci.UNAME] = sesi.uname
            pref[Kunci.NAMA] = sesi.nama
            pref[Kunci.PERAN] = sesi.peran
        }
        _sesiBerakhir.value = false
    }

    suspend fun perbaruiAccessToken(accessToken: String) {
        konteks.dataStoreSesi.edit { pref ->
            pref[Kunci.ACCESS_TOKEN] = accessToken
        }
    }

    suspend fun perbaruiToken(accessToken: String, refreshToken: String) {
        konteks.dataStoreSesi.edit { pref ->
            pref[Kunci.ACCESS_TOKEN] = accessToken
            pref[Kunci.REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun hapusSesi(berakhir: Boolean = false) {
        konteks.dataStoreSesi.edit { it.clear() }
        if (berakhir) {
            _sesiBerakhir.value = true
        }
    }
}
