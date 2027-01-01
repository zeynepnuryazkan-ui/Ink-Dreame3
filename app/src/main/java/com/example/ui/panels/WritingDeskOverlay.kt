package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Manuscript
import com.example.data.model.VenueId
import com.example.data.model.analyzeManuscriptText
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ModaSageSoft
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta

private val LITERARY_PROMPTS = listOf(
    "Moda İskelesi'nde eski bir vapur düdüğü çalarken, cebinden çıkardığı sararmış zarfın üzerinde kendi adı yazıyordu...",
    "Bahariye Caddesi'ndeki sahafta bulduğu 1928 baskısı şiir kitabının kenarına kurşun kalemle düşülmüş bir not: “Beni rıhtımda bekle.”",
    "Cağaloğlu'nun dar yokuşlarından inerken matbaa mürekkebinin kokusu havaya karışıyordu; ilk romanının baskısı az önce bitmişti.",
    "Gece yarısı Moda sahilinde denize vuran ay ışığı, zihnindeki düğümü çözmüştü: Katil aslında hiç gitmemişti.",
    "Kütüphanenin yüksek pencerelerinden süzülen ikindi güneşi, masadaki daktilo tuşlarında altın rengi parıldıyordu.",
    "Çay bardağındaki son yudum soğurken, daktilonun şaryosu hızla sola kaydı; son cümlenin noktası kâğıdı delmişti.",
    "Karaköy rıhtımında martılar çığlık çığlığa uçuşurken, sislerin arasından beliren eski bir posta vapuru bütün geçmişi geri getirdi."
)

private val LITERARY_GENRES = listOf(
    "Edebi Roman", "Polisiye", "Tarihi Roman", "Şiir", "Deneme & Felsefe", "Aşk & Dram", "Korku & Gerilim", "Bilim Kurgu"
)

private val WORD_TARGETS = listOf(100, 250, 500, 1000)

@Composable
fun WritingDeskOverlay(
    venue: VenueId,
    manuscript: Manuscript,
    backgroundBonus: Int,
    onTypingPulse: () -> Unit,
    onSaveText: (title: String, chapterText: String, wordCount: Int, quality: Int) -> Unit,
    onStandUp: () -> Unit,
    onOpenPublishing: () -> Unit = {},
    moodBonusPct: Int = 0,
    moodBonusLabel: String = ""
) {
    BackHandler { onStandUp() }

    var title by remember(manuscript.id) { mutableStateOf(manuscript.title.ifBlank { "Kadıköy Rüzgârı" }) }
    var text by remember(manuscript.id) { mutableStateOf(manuscript.chapterText) }
    var selectedGenre by remember(manuscript.id) { mutableStateOf(manuscript.genre.ifBlank { "Edebi Roman" }) }
    var wordGoal by remember { mutableIntStateOf(250) }
    var isFullScreenFocus by remember { mutableStateOf(false) }
    var showPromptBar by remember { mutableStateOf(false) }
    var currentPromptIndex by remember { mutableIntStateOf(0) }
    var isFlowState by remember { mutableStateOf(false) }

    val report = remember(text, venue.qualityBonus, backgroundBonus, moodBonusPct) {
        analyzeManuscriptText(text, venue.qualityBonus + moodBonusPct, backgroundBonus)
    }

    val readingTimeMin = (report.wordCount / 160).coerceAtLeast(if (report.wordCount > 0) 1 else 0)
    val goalProgress = (report.wordCount.toFloat() / wordGoal.toFloat()).coerceIn(0f, 1f)
    val isGoalReached = report.wordCount >= wordGoal

    // Typing pulse indicator for flow state
    LaunchedEffect(text.length) {
        if (text.isNotEmpty()) {
            isFlowState = true
            onTypingPulse()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding()
    ) {
        // Top Floating Bar (Venue, Focus Mode Toggle, Publishing & Stand Up)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = InkNavy.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.4f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrassGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = "${venue.title} · +%${venue.qualityBonus} İlham",
                            style = MaterialTheme.typography.labelMedium,
                            color = ParchmentLight
                        )
                        if (isFlowState) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(ModaSage)
                            )
                            Text("Akış Hali", fontSize = 10.sp, color = ModaSage, fontWeight = FontWeight.Bold)
                        }
                    }
                }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                // Focus Mode Toggle
                Surface(
                    onClick = { isFullScreenFocus = !isFullScreenFocus },
                    shape = RoundedCornerShape(50),
                    color = SurfaceWhite.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, ParchmentBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            if (isFullScreenFocus) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                            contentDescription = "Odak Modu",
                            tint = InkNavy,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            if (isFullScreenFocus) "Masa Görünümü" else "Odak Modu",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkNavy
                        )
                    }
                }

                // Close Button
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SurfaceWhite.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, ParchmentBorder)
                ) {
                    IconButton(
                        onClick = onStandUp,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("stand_up_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Masadan Kalk", tint = InkNavy, modifier = Modifier.size(20.dp))
                    }
                }
            }
            }

            if (moodBonusLabel.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (moodBonusPct >= 0) ModaSage.copy(alpha = 0.92f) else Terracotta.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("writing_mood_bonus_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ParchmentLight, modifier = Modifier.size(13.dp))
                        Text(
                            text = moodBonusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = ParchmentLight,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Paper-Styled Professional Manuscript Editor Panel
        Surface(
            color = ParchmentLight,
            shape = if (isFullScreenFocus) RoundedCornerShape(0.dp) else RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            shadowElevation = 18.dp,
            border = BorderStroke(1.dp, ParchmentBorder),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(if (isFullScreenFocus) 0.92f else 0.68f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Title and Genre Line
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BasicTextField(
                        value = title,
                        onValueChange = {
                            if (it.length <= 100) {
                                title = it
                                onTypingPulse()
                            }
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = InkNavy
                        ),
                        cursorBrush = SolidColor(Terracotta),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("editor_title_input"),
                        decorationBox = { inner ->
                            if (title.isEmpty()) {
                                Text(
                                    "Eserinin Başlığı...",
                                    fontFamily = EditorialSerif,
                                    fontSize = 22.sp,
                                    color = InkMuted.copy(alpha = 0.55f)
                                )
                            }
                            inner()
                        }
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = InkNavy,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = selectedGenre,
                            fontSize = 11.sp,
                            color = ParchmentLight,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Genre Chips Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LITERARY_GENRES.forEach { genre ->
                        FilterChip(
                            selected = selectedGenre == genre,
                            onClick = { selectedGenre = genre },
                            label = { Text(genre, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Terracotta,
                                selectedLabelColor = SurfaceWhite
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedGenre == genre,
                                borderColor = ParchmentBorder
                            )
                        )
                    }
                }

                // Daily Word Target & Literary Metrics Strip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ParchmentWarm,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MetricChip("Kelime", "${report.wordCount}")
                            MetricChip("Hedef", "$wordGoal")
                            MetricChip("Çeşitlilik", "%${report.lexicalDiversityPct}")
                            MetricChip("Süre", "~$readingTimeMin dk")
                            MetricChip("Diyalog", "${report.dialogueCount}")

                            val qualityBadge = when {
                                report.totalQuality >= 80 -> "Başyapıt" to Terracotta
                                report.totalQuality >= 60 -> "Usta İşi" to ModaSage
                                report.totalQuality >= 40 -> "Gelişen" to MarmaraTeal
                                else -> "Taslak" to InkMuted
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = qualityBadge.second.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "Kalite ${report.totalQuality} · ${qualityBadge.first}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = qualityBadge.second,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Target Progress Bar
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LinearProgressIndicator(
                                progress = { goalProgress },
                                color = if (isGoalReached) ModaSage else Terracotta,
                                trackColor = SurfaceWhite,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                            if (isGoalReached) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ModaSage, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Hedef Tamamlandı!", fontSize = 10.sp, color = ModaSage, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Text("${(goalProgress * 100).toInt()}%", fontSize = 10.sp, color = InkMuted)
                            }
                        }
                    }
                }

                // Inspiration & Typographic Helpers Toolbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Quick Typographic Insert Buttons
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TypoButton("— ") { text += "— " }
                        TypoButton("“ ”") { text += "“ ”" }
                        TypoButton("...") { text += "..." }
                        TypoButton("¶") { text += "\n\n" }
                        TypoButton("* * *") { text += "\n\n* * *\n\n" }
                    }

                    // Prompt Generator Toggle Button
                    OutlinedButton(
                        onClick = { showPromptBar = !showPromptBar },
                        border = BorderStroke(1.dp, BrassGold),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = BrassGold, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showPromptBar) "İlhamı Gizle" else "İlham Kıvılcımı", fontSize = 11.sp, color = InkNavy)
                    }
                }

                // Expandable Istanbul Literary Prompt Box
                AnimatedVisibility(
                    visible = showPromptBar,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ModaSageSoft,
                        border = BorderStroke(1.dp, ModaSage.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("İstanbul Edebi İlhamı", style = MaterialTheme.typography.labelSmall, color = ModaSage, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        "Metne Ekle",
                                        fontSize = 11.sp,
                                        color = Terracotta,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clip(RoundedCornerShape(4.dp)).padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                    IconButton(
                                        onClick = {
                                            currentPromptIndex = (currentPromptIndex + 1) % LITERARY_PROMPTS.size
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = "Yeni Fikir", tint = ModaSage, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            Text(
                                text = LITERARY_PROMPTS[currentPromptIndex],
                                style = TextStyle(fontFamily = EditorialSerif, fontSize = 14.sp, lineHeight = 20.sp, color = InkNavy),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                // Cream Paper Manuscript Area
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, ParchmentBorder),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    BasicTextField(
                        value = text,
                        onValueChange = {
                            if (it.length <= 50000) {
                                text = it
                                onTypingPulse()
                            }
                        },
                        textStyle = TextStyle(
                            fontFamily = EditorialSerif,
                            fontSize = 18.sp,
                            lineHeight = 26.sp,
                            color = InkNavy
                        ),
                        cursorBrush = SolidColor(Terracotta),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .testTag("editor_chapter_input"),
                        decorationBox = { inner ->
                            if (text.isEmpty()) {
                                Text(
                                    text = "“Moda İskelesi'nde akşam güneşi denize kavuşurken, sararmış defterimin kapağını açtım...”\n\nBuraya romanını, hikâyeni veya şiirini yaz. Yazdıkça edebi kaliten, yazar kariyer puanın ve telif değerin artar.",
                                    fontFamily = EditorialSerif,
                                    fontSize = 16.sp,
                                    lineHeight = 24.sp,
                                    color = InkMuted.copy(alpha = 0.6f)
                                )
                            }
                            inner()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Action Row (Save & Publish)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onSaveText(
                                title.trim().ifBlank { "İsimsiz Eser" },
                                text,
                                report.wordCount,
                                report.totalQuality
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("save_manuscript_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Kaydet & Kaliteyi Güncelle", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            onSaveText(
                                title.trim().ifBlank { "İsimsiz Eser" },
                                text,
                                report.wordCount,
                                report.totalQuality
                            )
                            onOpenPublishing()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BrassGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = InkNavy),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("publish_from_editor_button")
                    ) {
                        Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Matbaa & Yayınla", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.labelLarge, color = InkNavy, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = InkMuted, fontSize = 9.sp)
    }
}

@Composable
private fun TypoButton(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = Modifier.height(30.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkNavy)
        }
    }
}
