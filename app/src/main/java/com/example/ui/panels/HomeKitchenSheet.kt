package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Restaurant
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FurnitureKind
import com.example.data.model.HomeRecipe
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor

@Composable
fun HomeKitchenSheet(
    kind: FurnitureKind,
    recipes: List<HomeRecipe>,
    onClose: () -> Unit,
    onSelectRecipe: (HomeRecipe) -> Unit
) {
    BackHandler { onClose() }
    val isStove = kind == FurnitureKind.STOVE
    val title = if (isStove) "Ocak - Sıcak Geleneksel Yemek Pişirme" else "Buzdolabı - Pratik Atıştırmalıklar & Soğuklar"
    val subtitle = if (isStove) "Taze malzemelerle ocakta nefis ev yemekleri hazırla" else "Hızlıca atıştır ve enerjini tazele"
    val icon = if (isStove) Icons.Rounded.Restaurant else Icons.Rounded.Kitchen
    val accentCol = if (isStove) Terracotta else MarmaraTeal

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, BrassGold),
            shadowElevation = 22.dp,
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .testTag("home_kitchen_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(InkNavy)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(accentCol)
                    ) {
                        Icon(icon, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(24.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = ParchmentLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassGold,
                            maxLines = 1
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("kitchen_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                    }
                }

                // Recipe items
                recipes.forEach { recipe ->
                    val badgeCol = parseHexColor(recipe.accentHex, accentCol)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.2.dp, badgeCol.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(badgeCol.copy(alpha = 0.18f))
                                    ) {
                                        Text(recipe.iconEmoji, fontSize = 20.sp)
                                    }
                                    Column {
                                        Text(recipe.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkNavy)
                                        Text(recipe.subtitle, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = badgeCol.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "${recipe.durationSec}s",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeCol
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ParchmentWarm, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("+${recipe.hungerGain} Açlık", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Terracotta)
                                Text("+${recipe.energyGain} Enerji", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = ModaSage)
                                Text("+${recipe.inspirationGain} İlham", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MarmaraTeal)
                            }

                            Button(
                                onClick = { onSelectRecipe(recipe) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = badgeCol,
                                    contentColor = SurfaceWhite
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("cook_recipe_${recipe.id}")
                            ) {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isStove) "Ocakta Pişir & Masaya Servis Et" else "Buzdolabından Atıştır & Ye",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
