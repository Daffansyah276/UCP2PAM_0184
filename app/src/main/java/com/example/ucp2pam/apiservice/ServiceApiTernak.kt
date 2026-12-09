package com.example.ucp2pam.apiservice

import com.example.ucp2pam.repositori.SessionManager

data class ResponApi(val code: Int, val isSuccessful: Boolean, val body: String)

class ServiceApiTernak(
    private val baseUrl: String,
    private val sessionManager: SessionManager
)
