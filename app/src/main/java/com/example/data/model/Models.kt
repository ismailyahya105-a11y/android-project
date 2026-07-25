package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class User(
    val id: Int = 1,
    val name: String = "liam",
    val email: String = "liam@lapordesa.id",
    val role: String = "warga",
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class LoginResponse(
    val success: Boolean = true,
    val message: String? = "Login berhasil",
    val token: String? = null,
    val user: User? = null
)

@JsonClass(generateAdapter = true)
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    @Json(name = "password_confirmation") val passwordConfirmation: String
)

@JsonClass(generateAdapter = true)
data class RegisterResponse(
    val success: Boolean = true,
    val message: String? = "Registrasi berhasil",
    val token: String? = null,
    val user: User? = null
)

@JsonClass(generateAdapter = true)
data class ProfileResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: User? = null
)

@JsonClass(generateAdapter = true)
data class BaseResponse(
    val success: Boolean = true,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class Kategori(
    val id: Int,
    val nama: String
)

@JsonClass(generateAdapter = true)
data class KategoriResponse(
    val success: Boolean = true,
    val data: List<Kategori>? = null
)

@JsonClass(generateAdapter = true)
data class Report(
    val id: Int,
    val title: String,
    val category: String,
    val description: String,
    val date: String,
    val status: String,
    @Json(name = "image_url") val imageUrl: String? = null,
    val location: String? = "Desa LaporDesa",
    @Json(name = "user_name") val userName: String? = "Warga Desa",
    @Json(name = "response_text") val responseText: String? = null,
    @Json(name = "updated_at") val updatedAt: String? = null
)

@JsonClass(generateAdapter = true)
data class ReportResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: List<Report>? = null
)

@JsonClass(generateAdapter = true)
data class SingleReportResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: Report? = null
)

@JsonClass(generateAdapter = true)
data class VillageNews(
    val id: Int,
    val title: String,
    val date: String,
    val category: String,
    val content: String,
    val imageUrl: String
)

@JsonClass(generateAdapter = true)
data class InformasiResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: List<VillageNews>? = null
)

@JsonClass(generateAdapter = true)
data class VillageDocument(
    val id: Int,
    val title: String,
    val description: String,
    val requirement: String,
    val status: String? = "Siap Diajukan"
)

@JsonClass(generateAdapter = true)
data class SuratResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: List<VillageDocument>? = null
)

@JsonClass(generateAdapter = true)
data class MarketProduct(
    val id: Int,
    val name: String,
    val price: String,
    val seller: String,
    val phone: String,
    val imageUrl: String,
    val category: String
)

@JsonClass(generateAdapter = true)
data class PasarResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: List<MarketProduct>? = null
)

@JsonClass(generateAdapter = true)
data class VillageProposal(
    val id: Int,
    val title: String,
    val description: String,
    val author: String,
    val date: String,
    val upvotes: Int,
    val isUpvoted: Boolean = false
)

@JsonClass(generateAdapter = true)
data class UsulanResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: List<VillageProposal>? = null
)

@JsonClass(generateAdapter = true)
data class VillagePollOption(
    val id: Int,
    @Json(name = "option_text") val optionText: String,
    val votes: Int
)

@JsonClass(generateAdapter = true)
data class VillagePoll(
    val id: Int,
    val question: String,
    @Json(name = "total_votes") val totalVotes: Int,
    val options: List<VillagePollOption>,
    @Json(name = "user_voted_option_id") val userVotedOptionId: Int? = null
)

@JsonClass(generateAdapter = true)
data class PollingResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: VillagePoll? = null
)

@JsonClass(generateAdapter = true)
data class MapFacility(
    val id: Int,
    val name: String,
    val category: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val description: String
)

@JsonClass(generateAdapter = true)
data class PetaDesaResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: List<MapFacility>? = null
)

@JsonClass(generateAdapter = true)
data class Darurat(
    val id: Int,
    val title: String,
    val description: String,
    val status: String? = "Aktif",
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = true)
data class DaruratResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: List<Darurat>? = null
)

@JsonClass(generateAdapter = true)
data class AdminStats(
    val totalWarga: Int = 1250,
    val totalLaporan: Int = 48,
    val laporanMenunggu: Int = 12,
    val laporanDiproses: Int = 18,
    val laporanSelesai: Int = 18,
    val suratMasuk: Int = 8,
    val daruratAktif: Int = 0
)
