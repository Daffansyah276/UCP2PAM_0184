package com.example.ucp2pam.repositori

import com.example.ucp2pam.apiservice.ServiceApiTernak
import com.example.ucp2pam.modeldata.DataHewan
import org.json.JSONArray
import org.json.JSONObject

interface RepositoryDataTernak {
    suspend fun register(username: String, email: String, password: String): Pair<Boolean, String>
    suspend fun login(email: String, password: String): Pair<Boolean, String>

    suspend fun getDataHewan(search: String? = null): List<DataHewan>
    suspend fun getSatuHewan(id: Int): DataHewan
    suspend fun postDataHewan(h: DataHewan): Boolean
    suspend fun editSatuHewan(id: Int, h: DataHewan): Boolean
    suspend fun hapusSatuHewan(id: Int): Boolean
}

class JaringanRepositoryDataTernak(
    private val serviceApi: ServiceApiTernak,
    private val sessionManager: SessionManager
) : RepositoryDataTernak {

    private fun parseArray(raw: String): JSONArray =
        raw.trim().let { if (it.startsWith("[")) JSONArray(it) else JSONObject(it).optJSONArray("data") ?: JSONArray() }

    private fun parseObj(raw: String): JSONObject =
        JSONObject(raw).let { it.optJSONObject("data") ?: it }

    private fun parseErrorMessage(raw: String): String = runCatching {
        val obj = JSONObject(raw)
        obj.optString("message").ifBlank {
            obj.optJSONArray("errors")?.optJSONObject(0)?.optString("msg").orEmpty()
        }
    }.getOrDefault("")

    override suspend fun register(username: String, email: String, password: String): Pair<Boolean, String> {
        val body = JSONObject().put("username", username).put("email", email).put("password", password)
        val res = serviceApi.request("auth/register", "POST", body, withAuth = false)
        return res.isSuccessful to parseErrorMessage(res.body)
    }

    override suspend fun login(email: String, password: String): Pair<Boolean, String> {
        val body = JSONObject().put("email", email).put("password", password)
        val res = serviceApi.request("auth/login", "POST", body, withAuth = false)
        if (!res.isSuccessful) {
            return false to parseErrorMessage(res.body)
        }
        val obj = JSONObject(res.body)
        val user = obj.optJSONObject("user") ?: JSONObject()
        sessionManager.saveSession(
            token = obj.optString("token"),
            refreshToken = obj.optString("refreshToken"),
            userId = user.optString("id"),
            username = user.optString("username").ifBlank { email.substringBefore("@") }
        )

}
