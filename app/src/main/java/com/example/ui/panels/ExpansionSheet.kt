package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BusinessIndustry
import com.example.data.model.GameSeason
import com.example.data.model.LuxuryVehicleType
import com.example.data.model.RealEstateType
import com.example.ui.GameViewModel
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta

@Composable
fun ExpansionSheet(
    viewModel: GameViewModel,
    season: GameSeason,
    ownedRealEstate: List<String>,
    ownedVehicles: List<String>,
    ownedBusinesses: List<String>,
    pendingIncome: Long,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    Surface(
        color = ParchmentLight,
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceWhite)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Kadıköy–Moda Yatırım & Yaşam", style = MaterialTheme.typography.headlineSmall, color = InkNavy)
                    Text("Mevsim: ${season.label} · Bekleyen Gelir: ₺$pendingIncome", style = MaterialTheme.typography.labelMedium, color = Terracotta)
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("close_expansion_sheet")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = InkNavy)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Quick Bulk Collection Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = InkNavy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Toplu Gelir Kasası", style = MaterialTheme.typography.titleLarge, color = BrassGold)
                                Text("Villa kiraları, tarım ve otel gelirlerini tek tuşla topla.", style = MaterialTheme.typography.bodyMedium, color = SurfaceWhite)
                            }
                            Button(
                                onClick = { viewModel.collectAllPendingIncome() },
                                colors = ButtonDefaults.buttonColors(containerColor = BrassGold),
                                modifier = Modifier.testTag("collect_all_button_sheet")
                            ) {
                                Text("Hepsini Topla", color = InkNavy)
                            }
                        }
                    }
                }

                // Season Selector
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Mevsim Yönetimi", style = MaterialTheme.typography.titleMedium, color = InkNavy)
                                Text("Mevsimsel çarpanlar ekonomi ve tarımı etkiler.", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                            }
                            Button(
                                onClick = { viewModel.cycleSeason() },
                                colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                                modifier = Modifier.testTag("cycle_season_button")
                            ) {
                                Text("Mevsim Değiştir", color = SurfaceWhite)
                            }
                        }
                    }
                }

                // Real Estate Section
                item {
                    Text("Lüks Emlaklar & Kira Sistemi", style = MaterialTheme.typography.titleMedium, color = InkNavy)
                }
                items(RealEstateType.entries) { estate ->
                    val isOwned = ownedRealEstate.contains(estate.name)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${estate.icon} ${estate.label}", style = MaterialTheme.typography.titleMedium, color = InkNavy)
                                Text(estate.description, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                Text("Günlük Kira: ₺${estate.dailyRentalIncome} | Fiyat: ₺${estate.purchaseCost}", style = MaterialTheme.typography.labelMedium, color = Terracotta)
                            }
                            if (isOwned) {
                                Text("Sahipsin ✓", style = MaterialTheme.typography.labelMedium, color = BrassGold)
                            } else {
                                Button(
                                    onClick = { viewModel.buyRealEstate(estate) },
                                    colors = ButtonDefaults.buttonColors(containerColor = InkNavy),
                                    modifier = Modifier.testTag("buy_estate_${estate.name}")
                                ) {
                                    Text("Satın Al", color = SurfaceWhite)
                                }
                            }
                        }
                    }
                }

                // Vehicles & Luxury Section
                item {
                    Text("Lüks Araçlar & Ulaşım", style = MaterialTheme.typography.titleMedium, color = InkNavy)
                }
                items(LuxuryVehicleType.entries) { vehicle ->
                    val isOwned = ownedVehicles.contains(vehicle.name)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(vehicle.label, style = MaterialTheme.typography.titleMedium, color = InkNavy)
                                Text("Kategori: ${vehicle.category} | Prestij: +${vehicle.prestigeBonus}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                Text("Fiyat: ₺${vehicle.price}", style = MaterialTheme.typography.labelMedium, color = Terracotta)
                            }
                            if (isOwned) {
                                Text("Garajda ✓", style = MaterialTheme.typography.labelMedium, color = BrassGold)
                            } else {
                                Button(
                                    onClick = { viewModel.buyVehicle(vehicle) },
                                    colors = ButtonDefaults.buttonColors(containerColor = InkNavy),
                                    modifier = Modifier.testTag("buy_vehicle_${vehicle.name}")
                                ) {
                                    Text("Satın Al", color = SurfaceWhite)
                                }
                            }
                        }
                    }
                }

                // Businesses & Industries Section
                item {
                    Text("Tarım, Otelcilik & Siyaset", style = MaterialTheme.typography.titleMedium, color = InkNavy)
                }
                items(BusinessIndustry.entries) { ind ->
                    val isOwned = ownedBusinesses.contains(ind.name)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ind.label, style = MaterialTheme.typography.titleMedium, color = InkNavy)
                                Text(ind.description, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                Text("Kurulum: ₺${ind.setupCost} | Kâr: ₺${ind.baseProfit}/gün", style = MaterialTheme.typography.labelMedium, color = Terracotta)
                            }
                            if (isOwned) {
                                Text("Aktif İşletme ✓", style = MaterialTheme.typography.labelMedium, color = BrassGold)
                            } else {
                                Button(
                                    onClick = { viewModel.buyBusiness(ind) },
                                    colors = ButtonDefaults.buttonColors(containerColor = InkNavy),
                                    modifier = Modifier.testTag("buy_business_${ind.name}")
                                ) {
                                    Text("Kur", color = SurfaceWhite)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
