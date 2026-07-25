package com.example.data.repository

import com.example.data.api.ApiConfig
import com.example.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

class LaporRepository {

    private val _reports = MutableStateFlow<List<Report>>(getInitialReports())
    val reports: StateFlow<List<Report>> = _reports.asStateFlow()

    private val _newsList = MutableStateFlow<List<VillageNews>>(getInitialNews())
    val newsList: StateFlow<List<VillageNews>> = _newsList.asStateFlow()

    private val _marketProducts = MutableStateFlow<List<MarketProduct>>(getInitialProducts())
    val marketProducts: StateFlow<List<MarketProduct>> = _marketProducts.asStateFlow()

    private val _proposals = MutableStateFlow<List<VillageProposal>>(getInitialProposals())
    val proposals: StateFlow<List<VillageProposal>> = _proposals.asStateFlow()

    private val _documents = MutableStateFlow<List<VillageDocument>>(getInitialDocuments())
    val documents: StateFlow<List<VillageDocument>> = _documents.asStateFlow()

    private val _poll = MutableStateFlow(getInitialPoll())
    val poll: StateFlow<VillagePoll> = _poll.asStateFlow()

    private val _kategoriList = MutableStateFlow<List<Kategori>>(emptyList())
    val kategoriList: StateFlow<List<Kategori>> = _kategoriList.asStateFlow()

    private val api get() = ApiConfig.getApiService()

    suspend fun fetchKategori(): List<Kategori> {
        return try {
            val response = api.getKategori()
            if (response.isSuccessful && response.body()?.data != null) {
                val list = response.body()!!.data!!
                _kategoriList.value = list
                list
            } else _kategoriList.value
        } catch (_: Exception) {
            _kategoriList.value
        }
    }

    suspend fun fetchReportsRemotely(): List<Report> {
        return try {
            val response = api.getLaporan()
            if (response.isSuccessful && response.body()?.data != null) {
                val apiReports = response.body()!!.data!!
                if (apiReports.isNotEmpty()) {
                    _reports.value = apiReports
                    return apiReports
                }
            }
            _reports.value
        } catch (_: Exception) {
            _reports.value
        }
    }

    suspend fun addReport(title: String, category: String, description: String, imageUrl: String? = null): Report {
        val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        val currentDate = dateFormat.format(Date())

        val newReport = Report(
            id = System.currentTimeMillis().toInt() and 0xfffffff,
            title = title,
            category = category,
            description = description,
            date = currentDate,
            status = "Menunggu",
            imageUrl = imageUrl,
            userName = ApiConfig.currentToken?.let { "Pengguna" } ?: "liam",
            location = "Desa LaporDesa"
        )

        try {
            val parts = imageUrl?.let { null }
            val response = api.createLaporan(
                title = okhttp3.RequestBody.create(null, title),
                category = okhttp3.RequestBody.create(null, category),
                description = okhttp3.RequestBody.create(null, description),
                image = null
            )
            if (response.isSuccessful && response.body()?.data != null) {
                _reports.value = listOf(response.body()!!.data!!) + _reports.value
                return response.body()!!.data!!
            }
        } catch (_: Exception) {}

        _reports.value = listOf(newReport) + _reports.value
        return newReport
    }

    fun updateReportStatusByAdmin(id: Int, newStatus: String, responseText: String? = null) {
        val current = _reports.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index != -1) {
            val old = current[index]
            current[index] = old.copy(
                status = newStatus,
                responseText = responseText ?: old.responseText,
                updatedAt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
            )
            _reports.value = current
        }

        try {
            val body = mutableMapOf("status" to newStatus)
            responseText?.let { body["response_text"] = it }
            api.updateLaporanStatus(id, body)
        } catch (_: Exception) {}
    }

    fun addProposal(title: String, description: String, author: String) {
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
        val newProp = VillageProposal(
            id = System.currentTimeMillis().toInt() and 0xfffffff,
            title = title,
            description = description,
            author = author,
            date = dateFormat.format(Date()),
            upvotes = 1,
            isUpvoted = true
        )
        _proposals.value = listOf(newProp) + _proposals.value

        try {
            api.createUsulan(mapOf("title" to title, "description" to description))
        } catch (_: Exception) {}
    }

    fun toggleUpvoteProposal(id: Int) {
        val current = _proposals.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index != -1) {
            val old = current[index]
            val newUpvoted = !old.isUpvoted
            val newCount = if (newUpvoted) old.upvotes + 1 else old.upvotes - 1
            current[index] = old.copy(isUpvoted = newUpvoted, upvotes = newCount)
            _proposals.value = current
        }
    }

    fun votePollOption(optionId: Int) {
        val currentPoll = _poll.value
        if (currentPoll.userVotedOptionId != null) return

        val updatedOptions = currentPoll.options.map { option ->
            if (option.id == optionId) option.copy(votes = option.votes + 1)
            else option
        }
        _poll.value = currentPoll.copy(
            totalVotes = currentPoll.totalVotes + 1,
            options = updatedOptions,
            userVotedOptionId = optionId
        )

        try {
            api.votePolling(currentPoll.id, mapOf("option_id" to optionId))
        } catch (_: Exception) {}
    }

    fun submitDocumentRequest(docId: Int) {
        val current = _documents.value.toMutableList()
        val index = current.indexOfFirst { it.id == docId }
        if (index != -1) {
            current[index] = current[index].copy(status = "Menunggu Verifikasi")
            _documents.value = current
        }

        try {
            api.createSurat(mapOf("document_id" to docId.toString()))
        } catch (_: Exception) {}
    }

    fun getAdminStats(): AdminStats {
        val list = _reports.value
        return AdminStats(
            totalWarga = 1250,
            totalLaporan = list.size,
            laporanMenunggu = list.count { it.status == "Menunggu" },
            laporanDiproses = list.count { it.status == "Diproses" },
            laporanSelesai = list.count { it.status == "Selesai" },
            suratMasuk = _documents.value.count { it.status == "Menunggu Verifikasi" },
            daruratAktif = 0
        )
    }

    companion object {
        private fun getInitialReports(): List<Report> {
            return listOf(
                Report(
                    id = 1,
                    title = "jalan rusak",
                    category = "Fasilitas Umum",
                    description = "jalan rusak berlubang di jalan utama RT 04 RW 01, membahayakan pengendara motor saat malam hari.",
                    date = "24 Jul 2026, 16:37",
                    status = "Menunggu",
                    imageUrl = "https://images.unsplash.com/photo-1515162816999-a0c47dc192f7?w=600&auto=format&fit=crop",
                    userName = "liam",
                    location = "RT 04 RW 01 Desa LaporDesa"
                ),
                Report(
                    id = 2,
                    title = "Lampu Penerangan Jalan Mati Total",
                    category = "Keamanan",
                    description = "Lampu jalan di pertigaan pos ronda mati sejak 3 hari lalu, area sangat gelap.",
                    date = "23 Jul 2026, 19:15",
                    status = "Diproses",
                    imageUrl = "https://images.unsplash.com/photo-1509114397022-ed747cca3f65?w=600&auto=format&fit=crop",
                    userName = "Ahmad Supardi",
                    location = "RT 02 RW 03",
                    responseText = "Petugas PLN Desa sedang dijadwalkan mengganti bola lampu hari ini."
                ),
                Report(
                    id = 3,
                    title = "Penumpukan Sampah Organik Pasar Desa",
                    category = "Kebersihan",
                    description = "Sampah menumpuk di tempat penampungan sementara dekat area kuliner pasar.",
                    date = "20 Jul 2026, 09:00",
                    status = "Selesai",
                    imageUrl = "https://images.unsplash.com/photo-1532996122724-e3c354a0b15b?w=600&auto=format&fit=crop",
                    userName = "Siti Aminah",
                    location = "Pasar Desa LaporDesa",
                    responseText = "Sampah telah diangkut oleh Dinas Lingkungan Hidup Desa pada pukul 11:00 WIB."
                )
            )
        }

        private fun getInitialNews(): List<VillageNews> {
            return listOf(
                VillageNews(
                    id = 1,
                    title = "Kerja Bakti Massal Pembersihan Saluran Drainage Desa",
                    date = "24 Juli 2026",
                    category = "Pengumuman",
                    content = "Seluruh warga Desa LaporDesa diimbau untuk berpartisipasi dalam kegiatan kerja bakti pembersihan saluran drainase pada Minggu pagi mulai pukul 07.00 WIB.",
                    imageUrl = "https://images.unsplash.com/photo-1582213782179-e0d53f98f2ca?w=600&auto=format&fit=crop"
                ),
                VillageNews(
                    id = 2,
                    title = "Penyaluran Bantuan Langsung Tunai (BLT) Tahap III",
                    date = "22 Juli 2026",
                    category = "Pelayanan Publik",
                    content = "Penyaluran BLT Dana Desa Tahap III akan dilaksanakan di Balai Desa. Penerima diminta membawa KTP dan KK asli.",
                    imageUrl = "https://images.unsplash.com/photo-1554224155-8d04cb21cd6c?w=600&auto=format&fit=crop"
                ),
                VillageNews(
                    id = 3,
                    title = "Pelatihan Pemasaran Digital bagi UMKM Pasar Desa",
                    date = "18 Juli 2026",
                    category = "Pemberdayaan",
                    content = "Tim Smart Village mengadakan pendampingan foto produk dan penjualan online untuk pedagang Pasar Desa.",
                    imageUrl = "https://images.unsplash.com/photo-1556761175-5973dc0f32e7?w=600&auto=format&fit=crop"
                )
            )
        }

        private fun getInitialProducts(): List<MarketProduct> {
            return listOf(
                MarketProduct(
                    id = 1,
                    name = "Beras Organik Pandan Wangi 5kg",
                    price = "Rp 75.000",
                    seller = "Pak Budi (Kelompok Tani Tani Makmur)",
                    phone = "081234567890",
                    imageUrl = "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=600&auto=format&fit=crop",
                    category = "Hasil Tani"
                ),
                MarketProduct(
                    id = 2,
                    name = "Kerajinan Anyaman Bambu Tradisional",
                    price = "Rp 45.000",
                    seller = "Bu Ratna (Kreatif Desa)",
                    phone = "081298765432",
                    imageUrl = "https://images.unsplash.com/photo-1513519245088-0e12902e5a38?w=600&auto=format&fit=crop",
                    category = "Kerajinan"
                ),
                MarketProduct(
                    id = 3,
                    name = "Madu Murni Hutan Desa 500ml",
                    price = "Rp 85.000",
                    seller = "Mas Joko (Peternak Lebah)",
                    phone = "085712341234",
                    imageUrl = "https://images.unsplash.com/photo-1587049352846-4a222e784d38?w=600&auto=format&fit=crop",
                    category = "Kuliner & Olahan"
                )
            )
        }

        private fun getInitialProposals(): List<VillageProposal> {
            return listOf(
                VillageProposal(
                    id = 1,
                    title = "Pengadaan Tempat Sampah Pilah Organik & Anorganik di Setiap RT",
                    description = "Agar warga dapat memilah sampah sejak dari rumah, mempermudah pengelolaan sampah desa berbasis ramah lingkungan.",
                    author = "Hendra Prasetya",
                    date = "22 Juli 2026",
                    upvotes = 34,
                    isUpvoted = false
                ),
                VillageProposal(
                    id = 2,
                    title = "Pemasangan Lampu Sorot LED di Lapangan Olahraga Desa",
                    description = "Mendukung kegiatan pemuda desa berolahraga futsal/voli pada malam hari secara aman.",
                    author = "Bayu Setiawan",
                    date = "19 Juli 2026",
                    upvotes = 28,
                    isUpvoted = true
                )
            )
        }

        private fun getInitialDocuments(): List<VillageDocument> {
            return listOf(
                VillageDocument(
                    id = 1,
                    title = "Surat Keterangan Usaha (SKU)",
                    description = "Untuk keperluan kelengkapan pengajuan kredit bank, bantuan UMKM, atau legalitas usaha warga.",
                    requirement = "Fotokopi KTP, KK, dan Foto Tempat Usaha",
                    status = "Siap Diajukan"
                ),
                VillageDocument(
                    id = 2,
                    title = "Surat Keterangan Domisili",
                    description = "Menerangkan tempat tinggal / domisili warga di wilayah Desa LaporDesa.",
                    requirement = "Fotokopi KTP, KK, Surat Pengantar RT/RW",
                    status = "Siap Diajukan"
                ),
                VillageDocument(
                    id = 3,
                    title = "Surat Pengantar SKCK",
                    description = "Pengantar pembuatan Surat Keterangan Catatan Kepolisian ke Polsek setempat.",
                    requirement = "Fotokopi KTP, KK, Pasfoto 4x6 (2 lembar)",
                    status = "Siap Diajukan"
                ),
                VillageDocument(
                    id = 4,
                    title = "Surat Keterangan Tidak Mampu (SKTM)",
                    description = "Dipergunakan untuk beasiswa sekolah, keringanan biaya berobat, atau bantuan pemerintah.",
                    requirement = "KTP, KK, Surat Pengantar RT/RW, Pernyataan Tidak Mampu",
                    status = "Siap Diajukan"
                )
            )
        }

        private fun getInitialPoll(): VillagePoll {
            return VillagePoll(
                id = 1,
                question = "Mana prioritas pembangunan infrastruktur Desa LaporDesa untuk TA 2027?",
                totalVotes = 184,
                options = listOf(
                    VillagePollOption(1, "Perbaikan Jalan & Drainase RT/RW", 98),
                    VillagePollOption(2, "Penerangan Jalan Umum (PJU) LED", 52),
                    VillagePollOption(3, "Revitalisasi Pasar Desa & Kios UMKM", 24),
                    VillagePollOption(4, "Pembangunan Taman bermain & Olahraga", 10)
                ),
                userVotedOptionId = null
            )
        }

        fun getMapFacilities(): List<MapFacility> {
            return listOf(
                MapFacility(
                    id = 1,
                    name = "Balai Desa LaporDesa",
                    category = "Pemerintahan",
                    address = "Jl. Raya Utama Desa No. 01",
                    latitude = -7.31234,
                    longitude = 112.71234,
                    description = "Pusat pelayanan administrasi publik dan kantor Kepala Desa."
                ),
                MapFacility(
                    id = 2,
                    name = "Puskesmas Pembantu Desa",
                    category = "Kesehatan",
                    address = "Jl. Kesehatan RT 02 RW 01",
                    latitude = -7.31350,
                    longitude = 112.71450,
                    description = "Fasilitas kesehatan dasar warga, dokter umum, dan posyandu."
                ),
                MapFacility(
                    id = 3,
                    name = "Pos Ronda Utama RT 02",
                    category = "Keamanan",
                    address = "Pertigaan RT 02 RW 03",
                    latitude = -7.31100,
                    longitude = 112.71000,
                    description = "Pos linmas dan keamanan desa 24 jam."
                ),
                MapFacility(
                    id = 4,
                    name = "Pasar Desa Smart Village",
                    category = "Fasilitas Umum",
                    address = "Jl. Pasar Sentral Desa",
                    latitude = -7.31500,
                    longitude = 112.71600,
                    description = "Pusat perdagangan sayur, hasil bumi, dan produk UMKM warga."
                ),
                MapFacility(
                    id = 5,
                    name = "SD Negeri 1 LaporDesa",
                    category = "Pendidikan",
                    address = "Jl. Pendidikan No. 12",
                    latitude = -7.31050,
                    longitude = 112.71800,
                    description = "Sekolah Dasar Negeri pusat pendidikan anak-anak desa."
                )
            )
        }
    }
}
