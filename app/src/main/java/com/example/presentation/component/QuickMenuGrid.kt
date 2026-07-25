package com.example.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class MenuItemData(
    val title: String,
    val icon: ImageVector,
    val iconColor: Color,
    val iconBgColor: Color,
    val route: String
)

@Composable
fun QuickMenuGrid(
    onMenuItemClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        MenuItemData("Buat Laporan", Icons.Default.AddComment, PrimaryGreen, LightGreen, "buat_laporan"),
        MenuItemData("Riwayat", Icons.Default.History, Color(0xFF0284C7), Color(0xFFE0F2FE), "riwayat_laporan"),
        MenuItemData("Surat Online", Icons.Default.MarkAsUnread, Color(0xFFD97706), Color(0xFFFEF3C7), "surat_online"),
        MenuItemData("Info Desa", Icons.Default.Newspaper, Color(0xFF7C3AED), Color(0xFFEDE9FE), "informasi_desa"),
        MenuItemData("Panic Button", Icons.Default.Warning, Color.White, RedEmergency, "panic_button"),
        MenuItemData("Pasar Desa", Icons.Default.Storefront, Color(0xFF059669), Color(0xFFD1FAE5), "pasar_desa"),
        MenuItemData("Usulan Warga", Icons.Default.Lightbulb, Color(0xFFEA580C), Color(0xFFFFEDD5), "usulan_warga"),
        MenuItemData("Polling", Icons.Default.HowToVote, Color(0xFF2563EB), Color(0xFFDBEAFE), "polling"),
        MenuItemData("Peta Desa", Icons.Default.Map, Color(0xFF0D9488), Color(0xFFCCFBF1), "peta_desa")
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Layanan Utama Desa",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Grid layout 3 columns x 3 rows
        items.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { item ->
                    QuickMenuItemCard(
                        item = item,
                        onClick = { onMenuItemClick(item.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun QuickMenuItemCard(
    item: MenuItemData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(item.iconBgColor, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = item.iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
