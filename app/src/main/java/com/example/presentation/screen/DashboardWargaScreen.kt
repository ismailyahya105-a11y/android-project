package com.example.presentation.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.User
import com.example.presentation.component.*
import com.example.presentation.viewmodel.ReportViewModel
import com.example.ui.theme.*

@Composable
fun DashboardWargaScreen(
    user: User,
    reportViewModel: ReportViewModel,
    onNavigate: (String) -> Unit,
    onReportClick: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val reports by reportViewModel.reports.collectAsState()

    val totalCount = reports.size
    val waitingCount = reports.count { it.status == "Menunggu" }
    val inProgressCount = reports.count { it.status == "Diproses" }
    val finishedCount = reports.count { it.status == "Selesai" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        LaporDesaHeader(
            userName = user.name,
            userRole = user.role,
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
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 4.dp, shape = RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = DarkGreen
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(196.dp)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        DarkGreenGradientStart,
                                        DarkGreenGradientEnd
                                    )
                                )
                            )
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_village_1784896872855),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(0.15f),
                            contentScale = ContentScale.Crop,
                        )
                    }

                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "SMART VILLAGE DIGITAL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = LightGreen,
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Halo, ${user.name}!",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )

                        Text(
                            text = "Pantau seluruh laporan dan perkembangannya di sini.",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { onNavigate("buat_laporan") },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Buat Laporan Baru",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Statistik Laporan Saya",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Total Laporan",
                    value = totalCount.toString(),
                    icon = Icons.Default.Description,
                    iconColor = PrimaryGreen,
                    iconBgColor = LightGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("riwayat_laporan") }
                )

                StatCard(
                    title = "Menunggu",
                    value = waitingCount.toString(),
                    icon = Icons.Default.HourglassEmpty,
                    iconColor = YellowStatusText,
                    iconBgColor = YellowStatusBg,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("riwayat_laporan") }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Diproses",
                    value = inProgressCount.toString(),
                    icon = Icons.Default.Autorenew,
                    iconColor = BlueStatusText,
                    iconBgColor = BlueStatusBg,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("riwayat_laporan") }
                )

                StatCard(
                    title = "Selesai",
                    value = finishedCount.toString(),
                    icon = Icons.Default.CheckCircle,
                    iconColor = GreenStatusText,
                    iconBgColor = GreenStatusBg,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("riwayat_laporan") }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            QuickMenuGrid(
                onMenuItemClick = { route -> onNavigate(route) }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Laporan Terbaru",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Text(
                        text = "Preview laporan yang telah Anda ajukan",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }

                Row(
                    modifier = Modifier.clickable { onNavigate("riwayat_laporan") },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lihat semua",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (reports.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Belum Ada Laporan",
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = "Buat laporan pertama Anda untuk menyampaikan permasalahan desa.",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }
            } else {
                reports.take(3).forEach { report ->
                    ReportCard(
                        report = report,
                        onClick = { onReportClick(report.id) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
