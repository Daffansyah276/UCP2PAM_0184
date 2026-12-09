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
