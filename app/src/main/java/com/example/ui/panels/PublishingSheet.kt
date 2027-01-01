package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.BINDING_TYPES
import com.example.data.model.COVER_COLORS
import com.example.data.model.GENRES
import com.example.data.model.Manuscript
import com.example.data.model.PAPER_TYPES
import com.example.data.model.PublisherHouse
import com.example.data.model.PublisherMode
import com.example.data.model.PublishingStage
import com.example.data.model.SIGNABLE_AUTHORS
import com.example.data.model.SignableAuthor
import com.example.data.model.TURKISH_PUBLISHERS
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor

@Composable
fun PublishingSheet(
    money: Long,
    manuscripts: List<Manuscript>,
    initialTab: Int = 0,
    onClose: () -> Unit,
    onCreateDraft: (title: String, genre: String, synopsis: String, coverHex: String) -> Unit,
    onOpenWritingDesk: (Manuscript) -> Unit,
    onSubmitToPublisher: (Manuscript, PublisherHouse) -> Unit,
    onStartSelfPublish: (Manuscript, String, String, Int, Int) -> Unit,
    onAdvanceStage: (Manuscript) -> Unit,
    onFastForwardStage: (Manuscript) -> Unit = {},
    onCompleteRevision: (Manuscript) -> Unit = {},
    onHostSigning: (Manuscript) -> Unit = {},
    onCollectRoyalty: (Manuscript) -> Unit = {},
    onOrderReprint: (Manuscript) -> Unit = {},
    onSignAuthor: (SignableAuthor) -> Unit
) {
    BackHandler { onClose() }
    var tabIndex by remember { mutableIntStateOf(initialTab) }
    var showNewDraft by remember { mutableStateOf(false) }

    val pressPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_cagaloglu_press_1798635457203) else null

    Surface(
        color = ParchmentLight,
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceWhite)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Yayıncılık & Dosyalar", style = MaterialTheme.typography.headlineSmall, color = InkNavy)
                    Text("Bakiye: $money ₺", style = MaterialTheme.typography.labelLarge, color = Terracotta)
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("close_publishing_sheet")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = InkNavy)
                }
            }

            TabRow(
                selectedTabIndex = tabIndex,
                containerColor = SurfaceWhite,
                contentColor = Terracotta
            ) {
                Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Dosyalarım") })
                Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Matbaa & Basım") })
                Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text("Yazar Keşfet") })
            }

            when (tabIndex) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            if (showNewDraft) {
                                NewDraftCard(
                                    onCancel = { showNewDraft = false },
                                    onCreate = { title, genre, synopsis, hex ->
                                        onCreateDraft(title, genre, synopsis, hex)
                                        showNewDraft = false
                                    }
                                )
                            } else {
                                Button(
                                    onClick = { showNewDraft = true },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = InkNavy),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("new_manuscript_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Yeni Taslak Başlat")
                                }
                            }
                        }

                        if (manuscripts.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, ParchmentBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = BrassGold, modifier = Modifier.size(36.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Henüz bir dosyan yok", style = MaterialTheme.typography.titleLarge, color = InkNavy)
                                        Text(
                                            "Yukarıdan yeni bir taslak açıp Moda Stüdyon veya Kütüphane masasında yazmaya başla.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkMuted
                                        )
                                    }
                                }
                            }
                        } else {
                            items(manuscripts, key = { it.id }) { ms ->
                                ManuscriptPipelineCard(
                                    ms = ms,
                                    onWrite = { onOpenWritingDesk(ms) },
                                    onSubmit = { house -> onSubmitToPublisher(ms, house) },
                                    onAdvance = { onAdvanceStage(ms) },
                                    onFastForward = { onFastForwardStage(ms) },
                                    onCompleteRevision = { onCompleteRevision(ms) },
                                    onHostSigning = { onHostSigning(ms) },
                                    onCollectRoyalty = { onCollectRoyalty(ms) },
                                    onOrderReprint = { onOrderReprint(ms) },
                                    onGoToPress = { tabIndex = 1 }
                                )
                            }
                        }
                    }
                }

                1 -> {
                    val readyDrafts = manuscripts.filter { it.stageEnum() == PublishingStage.DRAFT }
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            AsyncImage(
                                model = R.drawable.img_cagaloglu_press_1798635457203,
                                contentDescription = "Cağaloğlu Matbaası",
                                placeholder = pressPainter,
                                error = pressPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(18.dp))
                            )
                        }
                        item {
                            Text(
                                "Kendi Yayınevinden Baskı (Cağaloğlu)",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkNavy
                            )
                            Text(
                                "Kâğıt, cilt, tiraj, ISBN ve Kültür Bakanlığı bandrol maliyetini hesapla.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted
                            )
                        }

                        if (readyDrafts.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ParchmentWarm,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "Baskıya hazır taslak yok. Önce Dosyalarım sekmesinden bir taslak oluştur.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(readyDrafts, key = { it.id }) { draft ->
                                SelfPublishCalculatorCard(
                                    ms = draft,
                                    money = money,
                                    onConfirm = { paper, binding, run, price ->
                                        onStartSelfPublish(draft, paper, binding, run, price)
                                        tabIndex = 0
                                    }
                                )
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                "Edebiyat Ajansı · Yeni Yazarlarla Anlaş",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkNavy
                            )
                            Text(
                                "Genç kalemlerin eserlerini kendi yayınevin adına basıp sürekli telif geliri kazan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted
                            )
                        }

                        items(SIGNABLE_AUTHORS, key = { it.bookTitle }) { author ->
                            val alreadySigned = manuscripts.any { it.title == author.bookTitle }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, ParchmentBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .width(48.dp)
                                            .height(68.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(parseHexColor(author.coverHex))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(author.bookTitle, style = MaterialTheme.typography.titleLarge, color = InkNavy)
                                        Text("${author.name} · ${author.genre} · Kalite ${author.quality}", style = MaterialTheme.typography.labelMedium, color = Terracotta)
                                        Text(author.synopsis, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(
                                            onClick = { onSignAuthor(author) },
                                            enabled = !alreadySigned && money >= author.signingCost,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ModaSage)
                                        ) {
                                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (alreadySigned) "Anlaşıldı" else "İmzala (${author.signingCost} ₺)")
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
private fun NewDraftCard(
    onCancel: () -> Unit,
    onCreate: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var synopsis by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf(GENRES.first()) }
    var coverHex by remember { mutableStateOf(COVER_COLORS.first()) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.5.dp, Terracotta),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Yeni Kitap Taslağı", style = MaterialTheme.typography.titleLarge, color = InkNavy)
            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 120) title = it },
                label = { Text("Kitap Adı") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GENRES.forEach { g ->
                    FilterChip(selected = genre == g, onClick = { genre = g }, label = { Text(g) })
                }
            }
            OutlinedTextField(
                value = synopsis,
                onValueChange = { if (it.length <= 500) synopsis = it },
                label = { Text("Kısa Sinopsis") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                COVER_COLORS.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(parseHexColor(hex))
                            .clickable { coverHex = hex }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Vazgeç") }
                Button(
                    onClick = { onCreate(title.ifBlank { "Moda'da Bir Akşam" }, genre, synopsis, coverHex) },
                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                    modifier = Modifier.weight(1f)
                ) { Text("Oluştur") }
            }
        }
    }
}

@Composable
private fun ManuscriptPipelineCard(
    ms: Manuscript,
    onWrite: () -> Unit,
    onSubmit: (PublisherHouse) -> Unit,
    onAdvance: () -> Unit,
    onFastForward: () -> Unit,
    onCompleteRevision: () -> Unit,
    onHostSigning: () -> Unit,
    onCollectRoyalty: () -> Unit,
    onOrderReprint: () -> Unit,
    onGoToPress: () -> Unit
) {
    val stage = ms.stageEnum()
    val totalSteps = PublishingStage.entries.size
    val stockCapacity = (ms.printRun.coerceAtLeast(250)) * ms.edition.coerceAtLeast(1)
    val canReprint = ms.copiesSold >= (stockCapacity * 0.75f).toInt()
    var showPublishers by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(
            width = if (ms.revisionRequired) 1.5.dp else 1.dp,
            color = if (ms.revisionRequired) BrassGold else ParchmentBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(58.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(parseHexColor(ms.coverHex))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            ms.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = InkNavy,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (stage == PublishingStage.PUBLISHED || ms.edition > 1) {
                            Surface(shape = RoundedCornerShape(50), color = BrassGold.copy(alpha = 0.25f)) {
                                Text(
                                    "${ms.edition}. Baskı",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkNavy,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        "${ms.genre} · ${ms.authorName} · ${ms.wordCount} kelime · Kalite ${ms.quality}",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkMuted
                    )
                    val meta = buildString {
                        append(stage.label)
                        if (ms.publisherName.isNotBlank()) append(" · ${ms.publisherName}")
                        if (stage != PublishingStage.DRAFT) append(" · %${ms.royaltyRate} telif · ${ms.contractYears} yıl")
                    }
                    Text(
                        meta,
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            ms.revisionRequired -> BrassGold
                            stage == PublishingStage.PUBLISHED -> ModaSage
                            else -> Terracotta
                        }
                    )
                }
            }

            if (ms.revisionRequired) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrassGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Editör Revizyon Talebi",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            ms.revisionNote.ifBlank { "1. ve 3. bölümlerde tempo ve karakter derinliğini güçlendir." },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkNavy
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onWrite,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Masada Düzenle")
                            }
                            Button(
                                onClick = onCompleteRevision,
                                colors = ButtonDefaults.buttonColors(containerColor = ModaSage),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .testTag("complete_revision_button")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Revizyonu Tamamla")
                            }
                        }
                    }
                }
            } else if (stage != PublishingStage.DRAFT && stage != PublishingStage.PUBLISHED) {
                LinearProgressIndicator(
                    progress = { (ms.stageProgress / 100f).coerceIn(0f, 1f) },
                    color = Terracotta,
                    trackColor = ParchmentWarm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Text(
                    "Adım ${stage.ordinal + 1}/$totalSteps · ${stage.description} (%${ms.stageProgress})",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
                if (ms.stageProgress >= 100) {
                    Button(
                        onClick = onAdvance,
                        colors = ButtonDefaults.buttonColors(containerColor = ModaSage),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("advance_stage_button")
                    ) {
                        Text("Sonraki Aşama: ${stage.nextStage()?.label ?: "Yayımla"}")
                    }
                } else {
                    OutlinedButton(
                        onClick = onFastForward,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Terracotta.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("fast_forward_stage_button")
                    ) {
                        Icon(Icons.Rounded.FastForward, contentDescription = null, tint = Terracotta, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("İncelemeyi Hızlandır (%100)", color = InkNavy)
                    }
                }
            }

            if (stage == PublishingStage.PUBLISHED) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ParchmentWarm)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Satış / Tiraj", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        Text("${ms.copiesSold} / $stockCapacity", style = MaterialTheme.typography.titleSmall, color = InkNavy)
                    }
                    Column {
                        Text("Toplam Gelir", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        Text("${ms.totalRevenue} ₺", style = MaterialTheme.typography.titleSmall, color = ModaSage)
                    }
                    Column {
                        Text("ISBN", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        Text(ms.isbn.ifBlank { "978-625-..." }, style = MaterialTheme.typography.labelSmall, color = InkNavy)
                    }
                }

                if (ms.pendingRoyalty > 0) {
                    Button(
                        onClick = onCollectRoyalty,
                        colors = ButtonDefaults.buttonColors(containerColor = ModaSage),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("collect_royalty_button")
                    ) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Telif Hakedişi Al (+${ms.pendingRoyalty} ₺)", fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!ms.signingEventDone) {
                        OutlinedButton(
                            onClick = onHostSigning,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BrassGold),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("host_signing_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrassGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("İmza Günü")
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ParchmentWarm,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ModaSage, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("İmza Yapıldı", style = MaterialTheme.typography.labelMedium, color = InkNavy)
                            }
                        }
                    }

                    if (canReprint) {
                        Button(
                            onClick = onOrderReprint,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InkNavy),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("order_reprint_button")
                        ) {
                            Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${ms.edition + 1}. Baskı")
                        }
                    }
                }
            }

            if (stage == PublishingStage.DRAFT) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onWrite, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Masada Yaz")
                    }
                    Button(
                        onClick = { showPublishers = !showPublishers },
                        colors = ButtonDefaults.buttonColors(containerColor = InkNavy),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Yayınevine Sun")
                    }
                }
                OutlinedButton(onClick = onGoToPress, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kendi Yayınevimde Bas")
                }

                if (showPublishers) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        TURKISH_PUBLISHERS.forEach { pub ->
                            Surface(
                                onClick = {
                                    onSubmit(pub)
                                    showPublishers = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = ParchmentWarm,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pub.name, style = MaterialTheme.typography.titleSmall, color = InkNavy)
                                        Text("${pub.specialty} · Min kalite ${pub.minQuality}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                    }
                                    Text("%${pub.royaltyRate} telif", style = MaterialTheme.typography.labelLarge, color = Terracotta)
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
private fun SelfPublishCalculatorCard(
    ms: Manuscript,
    money: Long,
    onConfirm: (paper: String, binding: String, printRun: Int, unitPrice: Int) -> Unit
) {
    var paperIdx by remember { mutableIntStateOf(0) }
    var bindingIdx by remember { mutableIntStateOf(0) }
    var printRun by remember { mutableIntStateOf(500) }
    val paper = PAPER_TYPES[paperIdx]
    val binding = BINDING_TYPES[bindingIdx]
    val isbnBandrolFee = 850
    val unitCost = paper.second + binding.second
    val totalCost = unitCost * printRun + isbnBandrolFee
    val suggestedPrice = (unitCost * 3.8f + 95).toInt()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(ms.title, style = MaterialTheme.typography.titleLarge, color = InkNavy)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PAPER_TYPES.forEachIndexed { idx, (label, _) ->
                    FilterChip(selected = paperIdx == idx, onClick = { paperIdx = idx }, label = { Text(label) })
                }
            }
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BINDING_TYPES.forEachIndexed { idx, (label, _) ->
                    FilterChip(selected = bindingIdx == idx, onClick = { bindingIdx = idx }, label = { Text(label) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(250, 500, 1000, 2000).forEach { run ->
                    FilterChip(selected = printRun == run, onClick = { printRun = run }, label = { Text("$run adet") })
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ParchmentWarm)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Baskı + Bandrol: $totalCost ₺", style = MaterialTheme.typography.labelLarge, color = Terracotta)
                Text("Etiket: $suggestedPrice ₺", style = MaterialTheme.typography.labelLarge, color = MarmaraTeal)
            }
            Button(
                onClick = { onConfirm(paper.first, binding.first, printRun, suggestedPrice) },
                enabled = money >= totalCost,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (money >= totalCost) "Bandrol Al & Baskıya Gönder" else "Yetersiz Bakiye")
            }
        }
    }
}
