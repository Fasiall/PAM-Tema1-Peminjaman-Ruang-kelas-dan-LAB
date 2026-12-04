package com.example.tugas_minggu2.data.network

import com.example.tugas_minggu2.data.model.PeminjamanBaruDto
import com.example.tugas_minggu2.data.model.PeminjamanDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class PeminjamanApi(
    private val client: HttpClient = buatClient()
) {
    suspend fun semua(): List<PeminjamanDto> =
        client.get("${ApiConfig.BASE_URL}/posts").body()

    suspend fun ambil(id: Int): PeminjamanDto =
        client.get("${ApiConfig.BASE_URL}/posts/$id").body()

    suspend fun kirim(baru: PeminjamanBaruDto): PeminjamanDto =
        client.post("${ApiConfig.BASE_URL}/posts") {
            contentType(ContentType.Application.Json)
            setBody(baru)
        }.body()
}
