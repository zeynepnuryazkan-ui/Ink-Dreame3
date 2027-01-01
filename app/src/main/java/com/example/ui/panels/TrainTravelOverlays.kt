package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.sp
import com.example.data.model.FerryRoute
import com.example.data.model.ForeignStopKind
import com.example.data.model.ForeignStopPrompt
import com.example.data.model.InternationalTrainRoute
import com.example.data.model.Manuscript
import com.example.data.model.PlayerProfile
import com.example.data.model.PublishingStage
import com.example.data.model.TURKISH_PUBLISHERS
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ModaSageSoft
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor

@Composable
fun TrainTicketSheet(
    profile: PlayerProfile,
    onSelectRoute: (InternationalTrainRoute) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val visitedCodes = profile.visitedCountryList().toSet()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = ParchmentLight,
            border = BorderStroke(1.dp, ParchmentBorder),
            shadowElevation = 20.dp,
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .testTag("train_ticket_sheet")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = InkNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Train,
                                    contentDescription = null,
                                    tint = BrassGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Haydarpaşa & Sirkeci Ekspres",
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = ParchmentLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Uluslararası Yataklı Trenler · Bakiye: ${profile.money} ₺ · İtibar: ${profile.reputation}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("close_train_ticket_button")
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Gişeyi Kapat",
                                tint = ParchmentLight
                            )
                        }
                    }
                }

                // Passport Stamps Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentWarm)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Yazar Pasaportu (${visitedCodes.size}/${InternationalTrainRoute.entries.size} Ülke Damgası)",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InternationalTrainRoute.entries.forEach { route ->
                            val stamped = route.name in visitedCodes
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (stamped) ModaSageSoft else SurfaceWhite,
                                border = BorderStroke(
                                    1.dp,
                                    if (stamped) ModaSage else ParchmentBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (stamped) Icons.Rounded.Verified else Icons.Rounded.Public,
                                        contentDescription = null,
                                        tint = if (stamped) ModaSage else InkMuted,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (stamped) "${route.countryCodes} Damgalı ✓" else route.countryCodes,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (stamped) InkNavyDeep else InkMuted,
                                        fontWeight = if (stamped) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(InternationalTrainRoute.entries) { route ->
                        val accent = parseHexColor(route.accentHex, MarmaraTeal)
                        val unlocked = profile.reputation >= route.minReputation
                        val affordable = profile.money >= route.fare
                        val stamped = route.name in visitedCodes

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.2.dp, if (stamped) ModaSage else ParchmentBorder),
                            shadowElevation = 3.dp,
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
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = accent
                                            ) {
                                                Text(
                                                    text = route.countryCodes,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ParchmentLight,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                            }
                                            Text(
                                                text = route.cityTitle,
                                                fontFamily = EditorialSerif,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = InkNavy
                                            )
                                        }
                                        Text(
                                            text = "${route.countryLabel} · ${route.departureTerminal}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkMuted
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = ParchmentWarm,
                                        border = BorderStroke(1.dp, BrassGold)
                                    ) {
                                        Text(
                                            text = "${route.fare} ₺",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = InkNavyDeep,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "Keşif: ${route.landmarkName} · ${route.secondLandmarkName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkNavyDeep
                                )
                                Text(
                                    text = "Edebi Kafe: ${route.literaryCafeName} · Yayınevi: ${route.publisherHouseName} (${route.languageName})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (unlocked) {
                                            if (stamped) "Pasaport damgalı · Tekrar sefere açık" else "Sefer açık · İlk ziyarette +14 İtibar"
                                        } else {
                                            "En az ${route.minReputation} İtibar gerekli (Mevcut: ${profile.reputation})"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (unlocked) ModaSage else Terracotta,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { onSelectRoute(route) },
                                        enabled = unlocked && affordable,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = accent,
                                            contentColor = SurfaceWhite
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("board_train_${route.name.lowercase()}")
                                    ) {
                                        Icon(
                                            imageVector = if (unlocked) Icons.Rounded.ConfirmationNumber else Icons.Rounded.Lock,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = when {
                                                !unlocked -> "Kilitli"
                                                !affordable -> "Yetersiz ₺"
                                                else -> "Bilet Al & Bin"
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ForeignPublisherSheet(
    route: InternationalTrainRoute,
    profile: PlayerProfile,
    manuscripts: List<Manuscript>,
    onSignTranslation: (Manuscript, InternationalTrainRoute) -> Unit,
    onOpenDirectPitch: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val house = TURKISH_PUBLISHERS.firstOrNull {
        it.name.equals(route.publisherHouseName, ignoreCase = true)
    } ?: TURKISH_PUBLISHERS.first()
    val accent = parseHexColor(route.accentHex, MarmaraTeal)
    val publishedBooks = manuscripts.filter { it.stageEnum() == PublishingStage.PUBLISHED }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = ParchmentLight,
            border = BorderStroke(1.dp, ParchmentBorder),
            shadowElevation = 20.dp,
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .testTag("foreign_publisher_sheet")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = accent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Translate,
                                    contentDescription = null,
                                    tint = BrassGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = house.name,
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = ParchmentLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${route.cityTitle} · Editör: ${house.editorName} · Dil: ${route.languageName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("close_foreign_publisher_button")
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Kapat",
                                tint = ParchmentLight
                            )
                        }
                    }
                }

                // Direct draft pitch banner + publisher terms
                Surface(
                    color = ParchmentWarm,
                    border = BorderStroke(1.dp, ParchmentBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${house.specialty} · Min. Kalite: ${house.minQuality} · Telif: %${house.royaltyRate} · Avans Tabanı: ${house.advanceBase} ₺",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkNavyDeep,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedButton(
                            onClick = onOpenDirectPitch,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("foreign_direct_pitch_button")
                        ) {
                            Icon(Icons.Rounded.Handshake, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${house.editorName} ile Taslak Sunumu Yap",
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    text = "Yayımlanan Kitapların için ${route.languageName} Çeviri Hakları",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkNavy,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (publishedBooks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = InkMuted,
                                modifier = Modifier.size(42.dp)
                            )
                            Text(
                                text = "Henüz yayımlanmış bir kitabın yok.",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Önce bir kitabını yayımladıktan sonra yabancı yayınevleriyle çeviri sözleşmesi imzalayabilir, ya da yukarıdan taslak sunumu yapabilirsin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(publishedBooks, key = { it.id }) { ms ->
                            val translated = ms.translatedLanguageList()
                            val alreadySigned = translated.any { it.equals(route.languageName, ignoreCase = true) }
                            val meetsQuality = ms.quality >= house.minQuality
                            val estAdvance = ((house.advanceBase * (ms.quality / 70f)) + profile.reputation * 60L)
                                .toLong()
                                .coerceAtLeast(18_000L)

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, if (alreadySigned) ModaSage else ParchmentBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = ms.title,
                                            fontFamily = EditorialSerif,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp,
                                            color = InkNavy,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "Kalite ${ms.quality} · ${ms.genre}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (translated.isNotEmpty()) {
                                        Text(
                                            text = "Çeviriler: ${translated.joinToString(", ")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ModaSage
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = when {
                                                alreadySigned -> "${route.languageName} baskısı yayında ✓"
                                                !meetsQuality -> "En az ${house.minQuality} kalite gerekir"
                                                else -> "Tahmini Avans: +$estAdvance ₺ · +24 İtibar"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (alreadySigned) ModaSage else if (meetsQuality) InkNavyDeep else Terracotta,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Button(
                                            onClick = { onSignTranslation(ms, route) },
                                            enabled = !alreadySigned && meetsQuality,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (alreadySigned) ModaSage else accent,
                                                contentColor = SurfaceWhite
                                            ),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("sign_translation_${ms.id}")
                                        ) {
                                            Icon(
                                                imageVector = if (alreadySigned) Icons.Rounded.CheckCircle else Icons.Rounded.AutoStories,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (alreadySigned) "Çevrildi" else "Çeviri İmzala",
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DockedForeignPlazaHud(
    route: InternationalTrainRoute,
    onExplore: () -> Unit,
    onWriteCafe: () -> Unit,
    onOpenPublisher: () -> Unit,
    onBoardReturnTrain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = parseHexColor(route.accentHex, MarmaraTeal)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = InkNavyDeep.copy(alpha = 0.94f),
        border = BorderStroke(1.3.dp, BrassGold),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("docked_foreign_plaza_hud")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${route.cityTitle} · ${route.countryLabel}",
                        style = MaterialTheme.typography.titleSmall,
                        color = ParchmentLight,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${route.landmarkName} · ${route.secondLandmarkName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlazaActionChip(
                    icon = Icons.Rounded.Explore,
                    label = "3 Duraklı Şehir Gezisi",
                    containerColor = BrassGold,
                    contentColor = InkNavyDeep,
                    testTag = "plaza_explore_button",
                    onClick = onExplore
                )
                PlazaActionChip(
                    icon = Icons.Rounded.Translate,
                    label = route.publisherHouseName,
                    containerColor = ModaSage,
                    contentColor = InkNavyDeep,
                    testTag = "plaza_publisher_button",
                    onClick = onOpenPublisher
                )
                PlazaActionChip(
                    icon = Icons.Rounded.LocalCafe,
                    label = route.literaryCafeName,
                    containerColor = accent,
                    contentColor = ParchmentLight,
                    testTag = "plaza_cafe_button",
                    onClick = onWriteCafe
                )
                PlazaActionChip(
                    icon = Icons.Rounded.Train,
                    label = "Trene Dön (İstanbul)",
                    containerColor = Terracotta,
                    contentColor = ParchmentLight,
                    testTag = "plaza_return_train_button",
                    onClick = onBoardReturnTrain
                )
            }
        }
    }
}

@Composable
fun DockedFerryDistrictHud(
    route: FerryRoute,
    onExplore: () -> Unit,
    onWriteCafe: () -> Unit,
    onOpenPublisher: () -> Unit,
    onBoardReturnFerry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = InkNavyDeep.copy(alpha = 0.94f),
        border = BorderStroke(1.3.dp, BrassGold),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("docked_ferry_district_hud")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${route.destinationPier} · ${route.districtTitle}",
                        style = MaterialTheme.typography.titleSmall,
                        color = ParchmentLight,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${route.landmarkName} · Yürüyerek 3D kıyıyı keşfet",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlazaActionChip(
                    icon = Icons.Rounded.Explore,
                    label = "Turistik Gezi",
                    containerColor = BrassGold,
                    contentColor = InkNavyDeep,
                    testTag = "ferry_shore_explore_button",
                    onClick = onExplore
                )
                PlazaActionChip(
                    icon = Icons.Rounded.AutoStories,
                    label = route.publisherHouseName,
                    containerColor = ModaSage,
                    contentColor = InkNavyDeep,
                    testTag = "ferry_shore_publisher_button",
                    onClick = onOpenPublisher
                )
                PlazaActionChip(
                    icon = Icons.Rounded.Edit,
                    label = "Sahil Kafesi",
                    containerColor = MarmaraTeal,
                    contentColor = ParchmentLight,
                    testTag = "ferry_shore_cafe_button",
                    onClick = onWriteCafe
                )
                PlazaActionChip(
                    icon = Icons.Rounded.DirectionsBoat,
                    label = "Vapura Dön (Moda)",
                    containerColor = Terracotta,
                    contentColor = ParchmentLight,
                    testTag = "ferry_shore_return_button",
                    onClick = onBoardReturnFerry
                )
            }
        }
    }
}

@Composable
private fun PlazaActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)),
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(17.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ForeignStopPromptDialog(
    prompt: ForeignStopPrompt,
    profile: PlayerProfile,
    activeDraftTitle: String?,
    onSelectTheme: (Int) -> Unit,
    onCafeAction: (orderTreat: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val route = prompt.route
    val accent = parseHexColor(route.accentHex, MarmaraTeal)
    val isLandmark = prompt.kind == ForeignStopKind.LANDMARK_OBSERVATION

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, BrassGold),
            shadowElevation = 18.dp,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .testTag("foreign_stop_prompt_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(color = accent, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isLandmark) Icons.Rounded.Explore else Icons.Rounded.LocalCafe,
                                    contentDescription = null,
                                    tint = BrassGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isLandmark) "${route.cityTitle} · Gezi Gözlemi" else route.literaryCafeName,
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = ParchmentLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = if (isLandmark) {
                                    "${route.landmarkName} · ${route.secondLandmarkName}"
                                } else {
                                    "${route.cityTitle} (${route.countryLabel}) · Bakiye: ${profile.money} ₺"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_foreign_stop_prompt")
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Kapat",
                                tint = ParchmentLight
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isLandmark) {
                        Text(
                            text = if (prompt.firstTimeVisit) {
                                "Şehrin tarihi duraklarını yürüyerek tamamladın! Pasaport damgan için defterine hangi izlenimi kaydetmek istersin?"
                            } else {
                                "Sokakların dokusunu bir kez daha keşfettin. Bu duraktan eserine hangi temayı taşıyalım?"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkNavyDeep
                        )
                        if (activeDraftTitle != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ModaSageSoft,
                                border = BorderStroke(1.dp, ModaSage)
                            ) {
                                Text(
                                    text = "Aktif Taslak: “$activeDraftTitle” (+5 Kalite & ${if (prompt.firstTimeVisit) "+35" else "+24"} İlham)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkNavyDeep,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        route.localThemeOptions.forEachIndexed { idx, themeOption ->
                            Surface(
                                onClick = { onSelectTheme(idx) },
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.2.dp, accent.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("foreign_theme_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = themeOption,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkNavy,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "${route.literaryCafeName} masasında yerini aldın. Yöresel ikram eşliğinde çalışmak ilhamını ve taslağını çok daha hızlı besler.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkNavyDeep
                        )
                        if (activeDraftTitle != null) {
                            Text(
                                text = "Çalışılacak Taslak: “$activeDraftTitle”",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val canAffordTreat = profile.money >= route.cafeTreatPrice
                        Button(
                            onClick = { onCafeAction(true) },
                            enabled = canAffordTreat,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = SurfaceWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("foreign_cafe_order_button")
                        ) {
                            Icon(Icons.Rounded.LocalCafe, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (canAffordTreat) {
                                    "${route.cafeTreatName} (${route.cafeTreatPrice} ₺) · +28 Açlık +34 İlham"
                                } else {
                                    "${route.cafeTreatName} (${route.cafeTreatPrice} ₺ · Yetersiz Bakiye)"
                                },
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = { onCafeAction(false) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, InkNavy.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("foreign_cafe_free_write_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = InkNavy, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Sadece Not Defterime Yaz (Ücretsiz · +22 İlham)",
                                color = InkNavy,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

