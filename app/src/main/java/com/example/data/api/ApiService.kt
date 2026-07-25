package com.example.data.api

import com.example.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("logout")
    suspend fun logout(): Response<BaseResponse>

    @GET("profile")
    suspend fun getProfile(): Response<ProfileResponse>

    @GET("laporan")
    suspend fun getLaporan(): Response<ReportResponse>

    @GET("laporan/{id}")
    suspend fun getLaporanDetail(
        @Path("id") id: Int
    ): Response<SingleReportResponse>

    @Multipart
    @POST("laporan")
    suspend fun createLaporan(
        @Part("title") title: RequestBody,
        @Part("category") category: RequestBody,
        @Part("description") description: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<SingleReportResponse>

    @PUT("laporan/{id}/status")
    suspend fun updateLaporanStatus(
        @Path("id") id: Int,
        @Body body: Map<String, String>
    ): Response<SingleReportResponse>

    @GET("kategori")
    suspend fun getKategori(): Response<KategoriResponse>

    @GET("informasi")
    suspend fun getInformasi(): Response<InformasiResponse>

    @GET("surat")
    suspend fun getSurat(): Response<SuratResponse>

    @POST("surat")
    suspend fun createSurat(
        @Body body: Map<String, String>
    ): Response<BaseResponse>

    @POST("tanggapan")
    suspend fun createTanggapan(
        @Body body: Map<String, String>
    ): Response<BaseResponse>

    @GET("pasar")
    suspend fun getPasar(): Response<PasarResponse>

    @GET("peta-desa")
    suspend fun getPetaDesa(): Response<PetaDesaResponse>

    @GET("polling")
    suspend fun getPolling(): Response<PollingResponse>

    @POST("polling/{id}/vote")
    suspend fun votePolling(
        @Path("id") id: Int,
        @Body body: Map<String, Int>
    ): Response<BaseResponse>

    @GET("usulan")
    suspend fun getUsulan(): Response<UsulanResponse>

    @POST("usulan")
    suspend fun createUsulan(
        @Body body: Map<String, String>
    ): Response<BaseResponse>

    @GET("darurat")
    suspend fun getDarurat(): Response<DaruratResponse>

    @POST("darurat")
    suspend fun createDarurat(
        @Body body: Map<String, String>
    ): Response<BaseResponse>
}
