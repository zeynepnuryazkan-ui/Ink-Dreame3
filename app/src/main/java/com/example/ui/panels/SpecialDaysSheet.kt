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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SpecialDayTheme
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SurfaceWhite
import com.example.ui.world.parseHexColor
import kotlin.math.roundToInt

@Composable
fun SpecialDaysSheet(
    activeDay: SpecialDayTheme,
    selectedOverride: SpecialDayTheme?,
    giftClaimed: Boolean,
    treatDoneToday: Boolean,
    simDay: Int,
    onSelectOverride: (SpecialDayTheme?) -> Unit,
    onClaimGift: () -> Unit,
    onPerformTreat: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val accent = parseHexColor(activeDay.accentHex, BrassGold)
    val secondary = parseHexColor(activeDay.secondaryHex, ParchmentLight)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = InkNavyDeep,
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.85f)),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .heightIn(max = 680.dp)
                .testTag("special_days_sheet")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.25f))
                        ) {
                            Icon(
                                imageVector = specialDayIcon(activeDay),
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Özel Günler & Bayramlar",
                                fontFamily = EditorialSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = ParchmentLight
                            )
                            Text(
                                text = if (selectedOverride == null) "Otomatik Takvim · Gün $simDay" else "Önizleme Modu · ${activeDay.shortLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold
                            )
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("special_days_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                    }
                }

                // Active Event Hero Banner
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                    color = InkNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        accent.copy(alpha = 0.28f),
                                        InkNavy.copy(alpha = 0.92f)
                                    )
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = accent.copy(alpha = 0.88f)
                            ) {
                                Text(
                                    text = activeDay.dateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SurfaceWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (activeDay != SpecialDayTheme.NONE) {
                                Text(
                                    text = "3D Süslemeler Açık",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = secondary
                                )
                            }
                        }

                        Text(
                            text = activeDay.title,
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = ParchmentLight
                        )
                        Text(
                            text = activeDay.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentLight.copy(alpha = 0.88f),
                            lineHeight = 18.sp
                        )

                        if (activeDay != SpecialDayTheme.NONE) {
                            val writePct = ((activeDay.writingMultiplier - 1f) * 100f).roundToInt()
                            val salesPct = ((activeDay.salesMultiplier - 1f) * 100f).roundToInt()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BonusPill(label = "Yazım +%$writePct", color = BrassGold)
                                BonusPill(label = "Satış +%$salesPct", color = secondary)
                                BonusPill(label = "İtibar +${activeDay.reputationBonus}", color = accent)
                            }
                        }
                    }
                }

                // Active Event Actions
                if (activeDay != SpecialDayTheme.NONE) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onPerformTreat,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = SurfaceWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("special_day_treat_button")
                        ) {
                            Icon(
                                imageVector = if (activeDay.isReligiousEid) Icons.Rounded.LocalCafe else if (activeDay == SpecialDayTheme.CHILDREN_AND_BOOK_DAY) Icons.Rounded.MenuBook else if (activeDay == SpecialDayTheme.BIRTHDAY) Icons.Rounded.Cake else Icons.Rounded.Celebration,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (treatDoneToday) "${activeDay.treatActionLabel} (Tekrarla)" else activeDay.treatActionLabel,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = onClaimGift,
                            enabled = !giftClaimed,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, if (giftClaimed) ParchmentLight.copy(alpha = 0.25f) else BrassGold),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = BrassGold,
                                disabledContentColor = ParchmentLight.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("special_day_gift_button")
                        ) {
                            Icon(
                                imageVector = if (giftClaimed) Icons.Rounded.CheckCircle else Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (giftClaimed) "Hediye Alındı · ${activeDay.giftLabel}" else "${activeDay.giftLabel} (+${activeDay.giftMoney} ₺)",
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Text(
                            text = "İpucu: Bir NPC'ye veya eşine dokunarak \"${activeDay.greetActionLabel}\" ve \"Özel Hediye Ver\" etkileşimlerini kullanabilirsin.",
                            style = MaterialTheme.typography.labelSmall,
                            color = ParchmentLight.copy(alpha = 0.72f)
                        )
                    }
                }

                // Auto Calendar & Theme Preview Chips
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Takvim Modu & Tema Önizleme",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BrassGold
                    )
                    Text(
                        text = "Cihaz tarihine göre otomatik değişir; istediğin bayramı veya özel günü hemen deneyebilirsin.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ParchmentLight.copy(alpha = 0.75f)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedOverride == null,
                            onClick = { onSelectOverride(null) },
                            label = { Text("Otomatik") },
                            colors = chipColors(BrassGold),
                            modifier = Modifier.testTag("special_day_chip_auto")
                        )
                        SpecialDayTheme.entries.forEach { theme ->
                            val chipAccent = parseHexColor(theme.accentHex, BrassGold)
                            FilterChip(
                                selected = selectedOverride == theme,
                                onClick = { onSelectOverride(theme) },
                                label = { Text(theme.shortLabel) },
                                colors = chipColors(chipAccent),
                                modifier = Modifier.testTag("special_day_chip_${theme.name.lowercase()}")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }
}

@Composable
private fun BonusPill(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.65f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = ParchmentLight,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun chipColors(selectedColor: Color) = FilterChipDefaults.filterChipColors(
    selectedContainerColor = selectedColor,
    selectedLabelColor = InkNavyDeep,
    containerColor = InkNavy,
    labelColor = ParchmentLight
)

fun specialDayIcon(day: SpecialDayTheme): ImageVector = when {
    day.isNationalHoliday -> Icons.Rounded.Flag
    day.isReligiousEid -> Icons.Rounded.NightlightRound
    day.isRomanticDay -> Icons.Rounded.Favorite
    day == SpecialDayTheme.BIRTHDAY -> Icons.Rounded.Cake
    day == SpecialDayTheme.NONE -> Icons.Rounded.Public
    else -> Icons.Rounded.AutoAwesome
}
