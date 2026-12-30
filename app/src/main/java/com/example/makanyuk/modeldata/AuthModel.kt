package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val uname: String,
    val password: String
)

@Serializable
data class SesiModel(
    val access_token: String,
    val refresh_token: String,
    val uname: String,
    val nama: String,
    val peran: String
)

@Serializable
data class RefreshRequest(
    val refresh_token: String
)

@Serializable
data class RefreshResponse(
    val access_token: String,
    val refresh_token: String? = null
)

@Serializable
data class LogoutRequest(
    val refresh_token: String? = null
)
