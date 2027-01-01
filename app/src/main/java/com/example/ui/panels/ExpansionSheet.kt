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
import com.example.data.model.ALL_HOME_REGIONS
import com.example.data.model.BusinessIndustry
import com.example.data.model.GameSeason
import com.example.data.model.HomeBillItem
import com.example.data.model.LuxuryVehicleType
import com.example.data.model.NEIGHBORHOOD_GIGS
import com.example.data.model.RealEstateType
import com.example.data.model.TenantLeaseState
import com.example.data.model.createDefaultTenantLease
import com.example.ui.GameViewModel
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import androidx.compose.material3.OutlinedButton

@Composable
fun ExpansionSheet(
    viewModel: GameViewModel,
    season: GameSeason,
    ownedRealEstate: List<String>,
    ownedVehicles: List<String>,
    ownedBusinesses: List<String>,
    pendingIncome: Long,
    playerMoney: Long = 0L,
    playerEnergy: Int = 100,
    bills: List<HomeBillItem> = emptyList(),
    creditScore: Int = 70,
    tenantLeases: Map<String, TenantLeaseState> = emptyMap(),
    shopkeeperLoyalty: Map<String, Int> = emptyMap(),
    workStreak: Int = 0,
    currentHomeRegionId: String = "MODA",
    onOpenCourthouse: () -> Unit = {},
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

                // Home Rent, Bills & Landlord Süleyman Bey
                item {
                    HomeBillsAndLandlordSection(
                        bills = bills,
                        creditScore = creditScore,
                        playerMoney = playerMoney,
                        onPayBill = viewModel::payHomeBill,
                        onDeferBill = viewModel::deferHomeBill,
                        onPayAllBills = viewModel::payAllHomeBills
                    )
                }

                // Neighborhood Part-Time Gigs linked to esnaf loyalty
                item {
                    NeighborhoodGigsSection(
                        gigs = NEIGHBORHOOD_GIGS,
                        shopkeeperLoyalty = shopkeeperLoyalty,
                        workStreak = workStreak,
                        playerEnergy = playerEnergy,
                        onRunGig = viewModel::runNeighborhoodGig
                    )
                }

                // Online Home District / Country Selection
                item {
                    Text("Ana Ev Konumu · Semt & Ülke Seçimi", style = MaterialTheme.typography.titleMedium, color = InkNavy)
                }
                items(ALL_HOME_REGIONS, key = { it.id }) { region ->
                    val isCurrentHome = region.id == currentHomeRegionId
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(if (isCurrentHome) 2.dp else 1.dp, if (isCurrentHome) MarmaraTeal else ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${region.label} (${region.countryBadge})", style = MaterialTheme.typography.titleSmall, color = InkNavy)
                                    Text("${region.transportKind.label} · ${region.description}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                    Text(
                                        if (region.relocateCost == 0L) "Merkez Ev (Ücretsiz)" else "Taşınma Bedeli: ₺${region.relocateCost}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Terracotta
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (isCurrentHome) {
                                    OutlinedButton(
                                        onClick = { viewModel.travelToRegionInstant(region) },
                                        modifier = Modifier.weight(1f).testTag("visit_own_region_${region.id}")
                                    ) {
                                        Text("Evime Git ✓")
                                    }
                                } else {
                                    Button(
                                        onClick = { viewModel.relocateHomeRegion(region.id) },
                                        enabled = playerMoney >= region.relocateCost,
                                        colors = ButtonDefaults.buttonColors(containerColor = MarmaraTeal),
                                        modifier = Modifier.weight(1f).testTag("relocate_home_${region.id}")
                                    ) {
                                        Text("Evi Buraya Taşı", color = SurfaceWhite)
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.travelToRegionInstant(region) },
                                        modifier = Modifier.weight(1f).testTag("travel_region_${region.id}")
                                    ) {
                                        Text("Semte Git")
                                    }
                                }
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
                    Text("Lüks Emlaklar & Kiracı Sözleşmeleri", style = MaterialTheme.typography.titleMedium, color = InkNavy)
                }
                items(RealEstateType.entries) { estate ->
                    val isOwned = ownedRealEstate.contains(estate.name)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${estate.icon} ${estate.label}", style = MaterialTheme.typography.titleMedium, color = InkNavy)
                                    Text(estate.description, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                    Text("Baz Kira: ₺${estate.dailyRentalIncome} | Fiyat: ₺${estate.purchaseCost}", style = MaterialTheme.typography.labelMedium, color = Terracotta)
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
                            if (isOwned) {
                                val lease = tenantLeases[estate.name] ?: createDefaultTenantLease(estate)
                                TenantLeaseCard(
                                    estate = estate,
                                    lease = lease,
                                    season = season,
                                    playerMoney = playerMoney,
                                    onChangeProfile = { prof -> viewModel.changeTenantProfile(estate, prof) },
                                    onRepair = { viewModel.repairTenantProperty(estate) },
                                    onRaiseRent = { viewModel.raiseTenantRent(estate) },
                                    onOpenCourthouse = { onClose(); onOpenCourthouse() }
                                )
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
