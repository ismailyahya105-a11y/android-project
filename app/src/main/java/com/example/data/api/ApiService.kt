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

    @GET("reports")
    suspend fun getReports(): Response<ReportResponse>

    @GET("reports/{id}")
    suspend fun getReportDetail(
        @Path("id") id: Int
    ): Response<SingleReportResponse>

    @Multipart
    @POST("reports")
    suspend fun createReport(
        @Part("title") title: RequestBody,
        @Part("category") category: RequestBody,
        @Part("description") description: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<SingleReportResponse>

    @PUT("admin/reports/{id}/status")
    suspend fun updateReportStatus(
        @Path("id") id: Int,
        @Body body: Map<String, String>
    ): Response<SingleReportResponse>

    @GET("news")
    suspend fun getNews(): Response<List<VillageNews>>

    @GET("documents")
    suspend fun getDocuments(): Response<List<VillageDocument>>

    @GET("admin/stats")
    suspend fun getAdminStats(): Response<AdminStats>
}
