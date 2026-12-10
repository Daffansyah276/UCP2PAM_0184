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
        return true to obj.optString("message")
    }

    private fun toHewan(o: JSONObject) = DataHewan(
        id = o.optInt("id"),
        nama = o.optString("nama"),
        jenis = o.optString("jenis"),
        tanggalLahir = o.optString("tanggal_lahir"),
        harga = o.optInt("harga"),
        status = o.optString("status", "tersedia")
    )

    override suspend fun getDataHewan(search: String?): List<DataHewan> {
        val res = serviceApi.request("hewan")
        if (!res.isSuccessful) throw IllegalStateException()
        val arr = parseArray(res.body)
        val list = (0 until arr.length()).map { toHewan(arr.getJSONObject(it)) }
        return if (search.isNullOrBlank()) list else list.filter { it.nama.contains(search, true) || it.jenis.contains(search, true) }
    }

    override suspend fun getSatuHewan(id: Int): DataHewan {
        val res = serviceApi.request("hewan/$id")
        if (!res.isSuccessful) throw IllegalStateException()
        return toHewan(parseObj(res.body))
    }

    override suspend fun postDataHewan(h: DataHewan): Boolean = serviceApi.request(
        "hewan", "POST",
        JSONObject().put("nama", h.nama).put("jenis", h.jenis)
            .put("tanggal_lahir", h.tanggalLahir.ifBlank { JSONObject.NULL }).put("harga", h.harga).put("status", h.status)
    ).isSuccessful

    override suspend fun editSatuHewan(id: Int, h: DataHewan): Boolean = serviceApi.request(
        "hewan/$id", "PUT",
        JSONObject().put("nama", h.nama).put("jenis", h.jenis)
            .put("tanggal_lahir", h.tanggalLahir.ifBlank { JSONObject.NULL }).put("harga", h.harga).put("status", h.status)
    ).isSuccessful

    override suspend fun hapusSatuHewan(id: Int): Boolean = serviceApi.request("hewan/$id", "DELETE").isSuccessful
}
