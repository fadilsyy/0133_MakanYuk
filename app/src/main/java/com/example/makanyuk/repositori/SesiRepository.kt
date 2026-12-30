package com.example.makanyuk.repositori

import android.content.Context
import android.provider.Settings
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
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
import org.json.JSONObject

internal fun ambilWaktuKedaluwarsaJwtMs(token: String): Long? {
    val bagian = token.split(".")
    if (bagian.size < 2) return null
    return try {
        val decoded = Base64.decode(
            bagian[1],
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        val json = JSONObject(String(decoded, Charsets.UTF_8))
        if (!json.has("exp")) return null
        val expDetik = json.optLong("exp", -1L)
        if (expDetik <= 0L) null else expDetik * 1000L
    } catch (_: Exception) {
        null
    }
}

internal fun apakahJwtKedaluwarsa(
    token: String,
    sekarangMs: Long = System.currentTimeMillis()
): Boolean {
    val expMs = ambilWaktuKedaluwarsaJwtMs(token) ?: return true
    return sekarangMs >= expMs
}

private val Context.dataStoreSesi: DataStore<Preferences> by preferencesDataStore(name = "sesi")

class SesiRepository(private val konteks: Context) {
    private object Kunci {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val UNAME = stringPreferencesKey("uname")
        val NAMA = stringPreferencesKey("nama")
        val PERAN = stringPreferencesKey("peran")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
    }

    private fun bacaReducedMotionSistem(): Boolean = runCatching {
        Settings.Global.getFloat(
            konteks.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }.getOrDefault(false)

    val reducedMotion: Flow<Boolean> = konteks.dataStoreSesi.data.map { pref ->
        pref[Kunci.REDUCED_MOTION] ?: bacaReducedMotionSistem()
    }

    suspend fun aturReducedMotion(aktif: Boolean) {
        konteks.dataStoreSesi.edit { pref ->
            pref[Kunci.REDUCED_MOTION] = aktif
        }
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

    suspend fun perbaruiTokenJikaSama(
        refreshLama: String,
        accessBaru: String,
        refreshBaru: String?
    ): Boolean {
        var tersimpan = false
        konteks.dataStoreSesi.edit { pref ->
            if (pref[Kunci.REFRESH_TOKEN] == refreshLama && !pref[Kunci.UNAME].isNullOrBlank()) {
                pref[Kunci.ACCESS_TOKEN] = accessBaru
                if (!refreshBaru.isNullOrBlank()) {
                    pref[Kunci.REFRESH_TOKEN] = refreshBaru
                }
                tersimpan = true
            }
        }
        return tersimpan
    }

    suspend fun pastikanSesiMasihBerlaku(): Boolean {
        val sesiAktif = ambilSesi() ?: return false
        if (apakahJwtKedaluwarsa(sesiAktif.refresh_token)) {
            hapusSesi(berakhir = true)
            return false
        }
        return true
    }

    suspend fun hapusSesi(berakhir: Boolean = false) {
        konteks.dataStoreSesi.edit { pref ->
            pref.remove(Kunci.ACCESS_TOKEN)
            pref.remove(Kunci.REFRESH_TOKEN)
            pref.remove(Kunci.UNAME)
            pref.remove(Kunci.NAMA)
            pref.remove(Kunci.PERAN)
        }
        if (berakhir) {
            _sesiBerakhir.value = true
        }
    }
}
