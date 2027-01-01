package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameSeason
import com.example.data.model.HomeBillItem
import com.example.data.model.NeighborhoodGig
import com.example.data.model.RealEstateType
import com.example.data.model.TenantLeaseState
import com.example.data.model.TenantProfile
import com.example.data.model.WorkShiftEvent
import com.example.data.model.computeTenantDailyRent
import com.example.data.model.workStreakBonusPct
import com.example.data.model.workStreakLabel
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta

private val RentalEmerald = Color(0xFF2E8B57)
private val WarningAmber = Color(0xFFD4882A)

@Composable
fun WorkShiftDecisionDialog(
    event: WorkShiftEvent,
    workStreak: Int,
    onSelectChoice: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val bonusPct = workStreakBonusPct(workStreak)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, BrassGold),
            shadowElevation = 22.dp,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("work_shift_decision_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InkNavy)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Work, contentDescription = null, tint = BrassGold, modifier = Modifier.size(24.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = event.title,
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = ParchmentLight
                        )
                        Text(
                            text = "Mesai Kararı · ${workStreakLabel(workStreak)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (bonusPct > 0) BrassGold else ParchmentLight.copy(alpha = 0.78f)
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = event.prompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkNavy
                    )

                    Button(
                        onClick = { onSelectChoice(true) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RentalEmerald, contentColor = SurfaceWhite),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("work_shift_choice_a")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(event.choiceALabel, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(event.choiceADetail, fontSize = 11.sp, color = SurfaceWhite.copy(alpha = 0.88f))
                        }
                    }

                    OutlinedButton(
                        onClick = { onSelectChoice(false) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.3.dp, InkNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("work_shift_choice_b")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(event.choiceBLabel, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkNavy)
                            Text(event.choiceBDetail, fontSize = 11.sp, color = InkMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeBillsAndLandlordSection(
    bills: List<HomeBillItem>,
    creditScore: Int,
    playerMoney: Long,
    onPayBill: (HomeBillItem) -> Unit,
    onDeferBill: (HomeBillItem) -> Unit,
    onPayAllBills: () -> Unit
) {
    val unpaid = bills.filter { !it.isPaid }
    val totalUnpaid = unpaid.sumOf { it.amount }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, if (unpaid.isNotEmpty()) WarningAmber else ParchmentBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_bills_section")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = Terracotta, modifier = Modifier.size(20.dp))
                    Column {
                        Text("Kira & Faturalar", style = MaterialTheme.typography.titleMedium, color = InkNavy, fontWeight = FontWeight.Bold)
                        Text("Ev Sahibi: Süleyman Bey · Kredi Güveni: $creditScore", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                    }
                }
                if (unpaid.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = WarningAmber.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "₺$totalUnpaid",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkNavyDeep,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (unpaid.isEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = RentalEmerald, modifier = Modifier.size(18.dp))
                    Text("Tüm kira ve faturalar ödendi! Süleyman Bey çok memnun.", style = MaterialTheme.typography.bodySmall, color = RentalEmerald, fontWeight = FontWeight.SemiBold)
                }
            } else {
                for (bill in bills) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ParchmentWarm)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                            Text(bill.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = when {
                                    bill.isPaid -> "Ödendi ✓"
                                    bill.isDeferred -> "Ertelendi · ${bill.dueDaysLeft} gün kaldı"
                                    else -> "Son ödeme: ${bill.dueDaysLeft} gün"
                                },
                                fontSize = 11.sp,
                                color = if (bill.isPaid) RentalEmerald else InkMuted
                            )
                        }
                        if (!bill.isPaid) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (!bill.isDeferred) {
                                    OutlinedButton(
                                        onClick = { onDeferBill(bill) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, WarningAmber),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("defer_bill_${bill.id}")
                                    ) {
                                        Text("Ertele", fontSize = 11.sp, color = InkNavy, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Button(
                                    onClick = { onPayBill(bill) },
                                    enabled = playerMoney >= bill.amount,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = RentalEmerald, contentColor = SurfaceWhite),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("pay_bill_${bill.id}")
                                ) {
                                    Text("₺${bill.amount}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                if (unpaid.size > 1) {
                    Button(
                        onClick = onPayAllBills,
                        enabled = playerMoney >= totalUnpaid,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = InkNavy, contentColor = ParchmentLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pay_all_bills_button")
                    ) {
                        Text("Tümünü Öde (₺$totalUnpaid)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun NeighborhoodGigsSection(
    gigs: List<NeighborhoodGig>,
    shopkeeperLoyalty: Map<String, Int>,
    workStreak: Int,
    playerEnergy: Int,
    onRunGig: (NeighborhoodGig) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("neighborhood_gigs_section")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Semt Ek İşleri (Yarı Zamanlı)", style = MaterialTheme.typography.titleMedium, color = InkNavy, fontWeight = FontWeight.Bold)
                    Text("Esnafla samimiyet kurarak ek gelir ve ilham kazan", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ModaSage.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "Seri: $workStreak",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkNavy,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            for (gig in gigs) {
                val loyalty = gig.requiredShopkeeperId?.let { shopkeeperLoyalty[it] ?: 0 } ?: 0
                val unlocked = loyalty >= gig.minLoyalty
                val enoughEnergy = playerEnergy >= gig.energyCost
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ParchmentWarm)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(gig.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${gig.locationLabel} · ${gig.employerName} · +${gig.pay} ₺ · +${gig.inspirationGain} İlham", fontSize = 11.sp, color = RentalEmerald, fontWeight = FontWeight.SemiBold)
                        if (!unlocked) {
                            Text("${gig.employerName} ile ${gig.minLoyalty} müdavimlik puanı gerekir", fontSize = 10.sp, color = Terracotta)
                        }
                    }
                    Button(
                        onClick = { onRunGig(gig) },
                        enabled = unlocked && enoughEnergy,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Terracotta, contentColor = SurfaceWhite),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("run_gig_${gig.id}")
                    ) {
                        Text("Çalış", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun TenantLeaseCard(
    estate: RealEstateType,
    lease: TenantLeaseState,
    season: GameSeason,
    playerMoney: Long,
    onChangeProfile: (TenantProfile) -> Unit,
    onRepair: () -> Unit,
    onRaiseRent: () -> Unit,
    onOpenCourthouse: () -> Unit
) {
    val computedRent = computeTenantDailyRent(estate, lease, season)
    val riskHighlight = lease.satisfaction < 45 || lease.overdueRent > 0L

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ParchmentWarm)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.HomeWork, contentDescription = null, tint = InkNavy, modifier = Modifier.size(16.dp))
                Text(
                    text = "Kiracı: ${lease.tenantName}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "Güncel Kira: ₺$computedRent",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = RentalEmerald
            )
        }

        // Tenant satisfaction meter
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Memnuniyet: %${lease.satisfaction}", fontSize = 11.sp, color = if (riskHighlight) Terracotta else InkMuted, fontWeight = FontWeight.SemiBold)
                Text("Kontrat: ${lease.leaseDaysLeft} gün", fontSize = 11.sp, color = InkMuted)
            }
            LinearProgressIndicator(
                progress = { (lease.satisfaction / 100f).coerceIn(0f, 1f) },
                color = when {
                    lease.satisfaction >= 70 -> RentalEmerald
                    lease.satisfaction >= 45 -> WarningAmber
                    else -> Terracotta
                },
                trackColor = ParchmentBorder.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
        }

        // Profile selector chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TenantProfile.entries.forEach { prof ->
                FilterChip(
                    selected = lease.profile == prof,
                    onClick = { onChangeProfile(prof) },
                    label = { Text(prof.label, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = InkNavy,
                        selectedLabelColor = ParchmentLight,
                        containerColor = SurfaceWhite,
                        labelColor = InkNavy
                    ),
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (lease.maintenanceNeeded) {
                Button(
                    onClick = onRepair,
                    enabled = playerMoney >= lease.maintenanceCost,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WarningAmber, contentColor = SurfaceWhite),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("repair_lease_${estate.name}")
                ) {
                    Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Bakım (₺${lease.maintenanceCost})", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            OutlinedButton(
                onClick = onRaiseRent,
                enabled = lease.rentRaisedPct < 40,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, InkNavy),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("raise_rent_${estate.name}")
            ) {
                Text("Kira +%10", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = InkNavy)
            }
            if (riskHighlight) {
                Button(
                    onClick = onOpenCourthouse,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta, contentColor = SurfaceWhite),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("lease_courthouse_${estate.name}")
                ) {
                    Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Adliye", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
