package com.example.ucp2pam.repositori

import android.app.Application
import android.content.Context
import com.example.ucp2pam.R
import com.example.ucp2pam.apiservice.ServiceApiTernak
import java.io.File

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveSession(token: String, refreshToken: String, userId: String, username: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_REFRESH, refreshToken)
            .putString(KEY_ID, userId)
            .putString(KEY_USER, username)
            .apply()
    }

    fun updateTokens(token: String, refreshToken: String) {
        prefs.edit().putString(KEY_TOKEN, token).putString(KEY_REFRESH, refreshToken).apply()
    }

    fun getAccessToken(): String? = prefs.getString(KEY_TOKEN, null)
    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH, null)
    fun getUserId(): String = prefs.getString(KEY_ID, "") ?: ""
    fun getUsername(): String = prefs.getString(KEY_USER, "") ?: ""
    fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank()
    fun clearSession() = prefs.edit().clear().apply()

    companion object {
        private const val PREF_NAME = "ternak_session_prefs"
        private const val KEY_TOKEN = "access_token"
        private const val KEY_REFRESH = "refresh_token"
        private const val KEY_ID = "user_id"
        private const val KEY_USER = "username"
    }
}

class FileStorageManager(private val context: Context) {
    private val folder: File
