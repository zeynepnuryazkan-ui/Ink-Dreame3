package com.example.ui.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Commute
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CommuteMethod
import com.example.data.model.HomeLifeState
import com.example.data.model.HomeWorkLifeCalculator
import com.example.data.model.KITCHEN_COOK_RECIPES
import com.example.data.model.KitchenCookRecipe
import com.example.data.model.PantryIngredient
import com.example.data.model.PlayerProfile
import com.example.data.model.WorkLifeState
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkNavy
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.Terracotta

private val Sage = Color(0xFF4F6F61)
private val Teal = Color(0xFF2F6E7E)

@Composable
internal fun KitchenPantryTab(
    home: HomeLifeState,
    money: Long,
    onBuyIngredient: (PantryIngredient) -> Unit,
    onBuyBundle: () -> Unit,
    onCookRecipe: (KitchenCookRecipe) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Buzdolabı & Kiler Stoğu", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
                Button(
                    onClick = onBuyBundle,
                    enabled = money >= HomeWorkLifeCalculator.FULL_PANTRY_BUNDLE_COST,
                    colors = ButtonDefaults.buttonColors(containerColor = Sage),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hw_buy_pantry_bundle_button")
                ) {
                    Icon(Icons.Rounded.ShoppingBasket, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Paket (${HomeWorkLifeCalculator.FULL_PANTRY_BUNDLE_COST} ₺)", maxLines = 1)
                }
            }

            PantryIngredient.entries.chunked(2).forEach { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { ing ->
                        val qty = home.pantry[ing] ?: 0
                        Surface(
                            onClick = { onBuyIngredient(ing) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .testTag("hw_buy_${ing.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (qty > 0) ParchmentLight else Terracotta.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, if (qty > 0) ParchmentBorder else Terracotta)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${ing.emoji} ${ing.title}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = InkNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("+${ing.packSize} adet · ${ing.price} ₺", style = MaterialTheme.typography.labelSmall, color = InkNavy.copy(alpha = 0.68f))
                                }
                                Text(
                                    "x$qty",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (qty > 0) Sage else Terracotta
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Text("Ev Yemekleri & Tarifler", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        KITCHEN_COOK_RECIPES.forEach { recipe ->
            val canCook = HomeWorkLifeCalculator.canCook(home.pantry, recipe)
            KitchenRecipeCard(recipe = recipe, home = home, canCook = canCook, onCook = { onCookRecipe(recipe) })
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KitchenRecipeCard(
    recipe: KitchenCookRecipe,
    home: HomeLifeState,
    canCook: Boolean,
    onCook: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, if (canCook) Sage.copy(alpha = 0.5f) else ParchmentBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${recipe.emoji} ${recipe.title}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = InkNavy)
                    Text(recipe.subtitle, style = MaterialTheme.typography.bodySmall, color = InkNavy.copy(alpha = 0.72f))
                }
                Button(
                    onClick = onCook,
                    enabled = canCook,
                    colors = ButtonDefaults.buttonColors(containerColor = if (canCook) InkNavy else Color.Gray),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hw_cook_${recipe.id}")
                ) {
                    Text("Pişir", maxLines = 1)
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                recipe.ingredients.forEach { (ing, need) ->
                    val have = home.pantry[ing] ?: 0
                    val ok = have >= need
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (ok) Sage.copy(alpha = 0.14f) else Terracotta.copy(alpha = 0.14f)
                    ) {
                        Text(
                            "${ing.emoji} ${ing.title} $have/$need",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (ok) Sage else Terracotta,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Surface(shape = RoundedCornerShape(8.dp), color = BrassGold.copy(alpha = 0.18f)) {
                    Text(
                        "+${recipe.hungerGain} Tokluk · +${recipe.energyGain} Enerji",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkNavy
                    )
                }
            }
        }
    }
}

@Composable
internal fun CareerWorkTab(
    profile: PlayerProfile,
    work: WorkLifeState,
    home: HomeLifeState,
    simDay: Int,
    simMinuteOfDay: Int,
    hasOwnCar: Boolean,
    carFuelPercent: Int,
    onCommute: (CommuteMethod) -> Unit,
    onCompleteDailyTask: () -> Unit,
    onWorkRemote: () -> Unit,
    onOvertime: () -> Unit,
    onTakeLeave: () -> Unit,
    onRequestRaise: () -> Unit,
    onSocializeCoworker: () -> Unit
) {
    val career = profile.careerEnum()
    val rankTitle = HomeWorkLifeCalculator.careerRankTitle(career, profile.careerLevel)
    val dailyTask = HomeWorkLifeCalculator.dailyTaskForCareer(career, simDay)
    val estimatedPayday = HomeWorkLifeCalculator.computePaydayPayout(
        career = career,
        careerLevel = profile.careerLevel,
        salaryBonusPct = work.salaryBonusPct,
        performanceScore = work.performanceScore,
        pendingPaycheck = work.pendingPaycheck
    )
    val hourNow = simMinuteOfDay / 60
    val minNow = simMinuteOfDay % 60
    val clockStr = "%02d:%02d".format(hourNow, minNow)

    // Career badge card
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.9f),
        border = BorderStroke(1.2.dp, BrassGold.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Badge, contentDescription = null, tint = BrassGold)
                Column(modifier = Modifier.weight(1f)) {
                    Text("$rankTitle (Seviye ${profile.careerLevel})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
                    Text("${career.venueName} · Vardiya ${career.startHour}:00–${career.endHour}:00 · Saat $clockStr", style = MaterialTheme.typography.bodySmall, color = InkNavy.copy(alpha = 0.75f))
                }
            }
            MeterRow("İş Performansı", work.performanceScore, Sage)
            MeterRow("Ekip & İş Arkadaşı Bağı", work.coworkerBond, Teal)
            Text(
                "Durum: ${work.commuteStatus}" + if (work.salaryBonusPct > 0) " · Zam: +${work.salaryBonusPct}%" else "",
                style = MaterialTheme.typography.labelSmall,
                color = if (work.arrivedLateMinutes > 0) Terracotta else Sage,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    // Commute selector
    Text("İşe Ulaşım Seç (Geç kalma riskine dikkat!)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CommuteMethod.entries.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { method ->
                    val enabled = method != CommuteMethod.OWN_CAR || (hasOwnCar && carFuelPercent >= method.fuelCostPct)
                    val icon = when (method) {
                        CommuteMethod.WALK -> Icons.Rounded.Commute
                        CommuteMethod.MINIBUS -> Icons.Rounded.Commute
                        CommuteMethod.TAXI -> Icons.Rounded.LocalTaxi
                        CommuteMethod.OWN_CAR -> Icons.Rounded.DirectionsCar
                    }
                    val detail = when (method) {
                        CommuteMethod.OWN_CAR -> if (!hasOwnCar) "Araba yok" else "-%${method.fuelCostPct} yakıt · ${method.travelMinutes} dk"
                        else -> "${if (method.baseFare == 0L) "Ücretsiz" else "${method.baseFare} ₺"} · ${method.travelMinutes} dk"
                    }
                    Surface(
                        onClick = { onCommute(method) },
                        enabled = enabled,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 60.dp)
                            .testTag("hw_commute_${method.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (enabled) InkNavy else Color.LightGray.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, if (enabled) BrassGold else ParchmentBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(icon, contentDescription = null, tint = if (enabled) BrassGold else Color.DarkGray, modifier = Modifier.size(16.dp))
                                Text(method.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (enabled) ParchmentLight else Color.DarkGray, maxLines = 1)
                            }
                            Text(detail, style = MaterialTheme.typography.labelSmall, color = if (enabled) ParchmentLight.copy(alpha = 0.78f) else Color.DarkGray)
                        }
                    }
                }
            }
        }
    }

    // Daily career task
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, if (work.dailyTaskCompleted) Sage else Teal)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = if (work.dailyTaskCompleted) Sage else Teal)
                Text("Günlük Görev: ${dailyTask.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
            }
            Text(dailyTask.description, style = MaterialTheme.typography.bodySmall, color = InkNavy.copy(alpha = 0.8f))
            Button(
                onClick = onCompleteDailyTask,
                enabled = !work.dailyTaskCompleted,
                colors = ButtonDefaults.buttonColors(containerColor = Teal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("hw_daily_task_button")
            ) {
                Text(
                    if (work.dailyTaskCompleted) "Günün Görevi Tamamlandı" else "Görevi Tamamla (+${dailyTask.payBonus} ₺ · -${dailyTask.energyCost}E)",
                    maxLines = 1
                )
            }
        }
    }

    // Remote, overtime, leave, raise, coworker
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onWorkRemote,
            enabled = !work.remoteWorkToday,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("hw_remote_work_button")
        ) {
            Icon(Icons.Rounded.LaptopMac, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (work.remoteWorkToday) "Evden Yapıldı" else "Evden Çalış", maxLines = 1)
        }
        Button(
            onClick = onOvertime,
            enabled = !work.overtimeDoneToday,
            colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("hw_overtime_button")
        ) {
            Text(if (work.overtimeDoneToday) "Mesai Dolu" else "Fazla Mesai", maxLines = 1)
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onTakeLeave,
            enabled = !work.onLeaveToday && work.paidLeaveDaysLeft > 0,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("hw_take_leave_button")
        ) {
            Icon(Icons.Rounded.BeachAccess, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("İzin (${work.paidLeaveDaysLeft}g)", maxLines = 1)
        }
        Button(
            onClick = onRequestRaise,
            colors = ButtonDefaults.buttonColors(containerColor = Sage),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("hw_request_raise_button")
        ) {
            Icon(Icons.Rounded.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Zam İste", maxLines = 1)
        }
    }

    OutlinedButton(
        onClick = onSocializeCoworker,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("hw_coworker_coffee_button")
    ) {
        Icon(Icons.Rounded.Coffee, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("İş Arkadaşıyla Kahve Molası (+12 Bağ · -6 Stres)")
    }

    // Payday card
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Sage.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, Sage)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = Sage)
            Column(modifier = Modifier.weight(1f)) {
                Text("Maaş Günü: ${work.daysUntilPayday} gün kaldı", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
                Text(
                    "Tahmini bordro: $estimatedPayday ₺ (Biriken prim: ${work.pendingPaycheck} ₺)" +
                        if (home.stress > 65) " · Yüksek stres verimi düşürüyor!" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkNavy.copy(alpha = 0.8f)
                )
            }
        }
    }
}
