package com.example.ucp2pam.apiservice

import com.example.ucp2pam.repositori.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ResponApi(val code: Int, val isSuccessful: Boolean, val body: String)

class ServiceApiTernak(
    private val baseUrl: String,
    private val sessionManager: SessionManager
) {
    suspend fun request(
        endpoint: String,
        method: String = "GET",
        jsonBody: JSONObject? = null,
        withAuth: Boolean = true,
        isRetry: Boolean = false
    ): ResponApi = withContext(Dispatchers.IO) {
        val cleanBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val conn = (URL(cleanBase + endpoint.trimStart('/')).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("Accept", "application/json")
            if (withAuth) {
                sessionManager.getAccessToken()?.takeIf { it.isNotBlank() }?.let {
                    setRequestProperty("Authorization", "Bearer $it")
                }
            }
            if (jsonBody != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                outputStream.use { it.write(jsonBody.toString().toByteArray(Charsets.UTF_8)) }
            }
        }

        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
        conn.disconnect()

        if ((code == 401 || code == 403) && withAuth && !isRetry && refreshToken()) {
            return@withContext request(endpoint, method, jsonBody, withAuth = true, isRetry = true)
        }
        ResponApi(code, code in 200..299, text)
    }

    private suspend fun refreshToken(): Boolean {
        val refresh = sessionManager.getRefreshToken() ?: return false
        if (refresh.isBlank()) return false
        val res = request("auth/refresh", "POST", JSONObject().put("refreshToken", refresh), withAuth = false, isRetry = true)
        return if (res.isSuccessful) {
            val obj = JSONObject(res.body)
            val newToken = obj.optString("token")
            if (newToken.isNotBlank()) {
                sessionManager.updateTokens(newToken, obj.optString("refreshToken", refresh))
                true
            } else false
        } else {
            sessionManager.clearSession()
            false
        }
    }
}