package com.example.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Report
import com.example.data.model.User
import com.example.presentation.component.LaporDesaHeader
import com.example.presentation.component.ReportCard
import com.example.presentation.component.StatCard
import com.example.presentation.component.StatusBadge
import com.example.presentation.viewmodel.AdminViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    user: User,
    adminViewModel: AdminViewModel,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val stats by adminViewModel.adminStats.collectAsState()
    val reports by adminViewModel.allReports.collectAsState()

    var selectedReportForUpdate by remember { mutableStateOf<Report?>(null) }
    var responseInput by remember { mutableStateOf("") }
    var newStatusChoice by remember { mutableStateOf("Diproses") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        LaporDesaHeader(
            userName = user.name,
            userRole = "admin",
            onProfileClick = { onNavigate("profile") },
            onNotificationClick = { onNavigate("informasi_desa") },
            onLogoutClick = onLogout
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Admin Hero Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 3.dp, shape = RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = DarkGreen
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(LightGreen, shape = RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "PANEL ADMINISTRATOR DESA",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Manajemen Pengaduan Warga",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Text(
                        text = "Kelola, tanggapi, dan perbarui status pengaduan masyarakat Desa LaporDesa.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Ringkasan Kinerja Pelayanan",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Stat Cards Row 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Jumlah Warga",
                    value = stats.totalWarga.toString(),
                    icon = Icons.Default.People,
                    iconColor = PrimaryGreen,
                    iconBgColor = LightGreen,
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    title = "Total Laporan",
                    value = stats.totalLaporan.toString(),
                    icon = Icons.Default.Folder,
                    iconColor = Color(0xFF0284C7),
                    iconBgColor = Color(0xFFE0F2FE),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Stat Cards Row 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Menunggu",
                    value = stats.laporanMenunggu.toString(),
                    icon = Icons.Default.HourglassEmpty,
                    iconColor = YellowStatusText,
                    iconBgColor = YellowStatusBg,
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    title = "Laporan Selesai",
                    value = stats.laporanSelesai.toString(),
                    icon = Icons.Default.TaskAlt,
                    iconColor = GreenStatusText,
                    iconBgColor = GreenStatusBg,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Admin Actions
            Text(
                text = "Kelola Semua Pengaduan Warga",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Text(
                text = "Ketuk laporan untuk memperbarui status atau memberikan tanggapan resmi",
                fontSize = 12.sp,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(12.dp))

            reports.forEach { report ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp))
                        .clickable {
                            selectedReportForUpdate = report
                            responseInput = report.responseText ?: ""
                            newStatusChoice = report.status
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = report.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark,
                                modifier = Modifier.weight(1f)
                            )
                            StatusBadge(status = report.status)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Pelapor: ${report.userName ?: "Warga"} • ${report.date}",
                            fontSize = 12.sp,
                            color = TextMuted
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = report.description,
                            fontSize = 13.sp,
                            color = TextDark,
                            maxLines = 2
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.EditNote,
                                contentDescription = "Edit",
                                tint = PrimaryGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Kelola Status & Tanggapi →",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // Admin Management Dialog
        if (selectedReportForUpdate != null) {
            val report = selectedReportForUpdate!!
            AlertDialog(
                onDismissRequest = { selectedReportForUpdate = null },
                confirmButton = {
                    Button(
                        onClick = {
                            adminViewModel.updateReportStatus(
                                reportId = report.id,
                                newStatus = newStatusChoice,
                                responseText = responseInput
                            )
                            selectedReportForUpdate = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Text("Simpan Perubahan", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedReportForUpdate = null }) {
                        Text("Batal", color = TextMuted)
                    }
                },
                title = { Text("Tindak Lanjuti Laporan", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(text = report.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        Text(text = "Ubah Status Laporan:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Menunggu", "Diproses", "Selesai").forEach { st ->
                                FilterChip(
                                    selected = newStatusChoice == st,
                                    onClick = { newStatusChoice = st },
                                    label = { Text(st, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PrimaryGreen,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = responseInput,
                            onValueChange = { responseInput = it },
                            label = { Text("Tanggapan Resmi Admin Desa") },
                            placeholder = { Text("Petugas telah diterjunkan ke lokasi...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                        )
                    }
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = Color.White
            )
        }
    }
}
