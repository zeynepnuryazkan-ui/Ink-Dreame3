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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.example.data.model.OfflineSummary
import com.example.data.model.RING_OPTIONS
import com.example.data.model.RingOption
import com.example.data.model.ShowcaseBook
import com.example.data.model.VenueId
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.MarmaraTealSoft
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ModaSageSoft
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaSoft
import com.example.ui.world.parseHexColor

private enum class ShowcaseFilter(val label: String) {
    ALL("Tümü"),
    PLAYERS("Oyuncular"),
    BESTSELLERS("Çok Satanlar"),
    MINE("Benim Kitaplarım"),
    OWNED("Kütüphanem")
}

@Composable
fun ShowcaseSheet(
    books: List<ShowcaseBook>,
    currentUserId: String,
    money: Long,
    ownedBookIds: Set<String>,
    onBuyBook: (ShowcaseBook) -> Unit,
    onReadBook: (ShowcaseBook) -> Unit,
    onPromoteBook: (ShowcaseBook) -> Unit,
    onOpenLibraryDesk: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    var selectedFilter by remember { mutableStateOf(ShowcaseFilter.ALL) }
    var selectedBook by remember { mutableStateOf<ShowcaseBook?>(null) }

    val filteredBooks = remember(books, selectedFilter, currentUserId, ownedBookIds) {
        when (selectedFilter) {
            ShowcaseFilter.ALL -> books.sortedByDescending {
                (if (it.userId == currentUserId || !it.userId.startsWith("npc_")) 1_000_000 else 0) + it.copiesSold
            }
            ShowcaseFilter.PLAYERS -> books.filter { !it.userId.startsWith("npc_") }.sortedByDescending { it.updatedAtMs }
            ShowcaseFilter.BESTSELLERS -> books.sortedByDescending { it.copiesSold }
            ShowcaseFilter.MINE -> books.filter { it.userId == currentUserId }.sortedByDescending { it.updatedAtMs }
            ShowcaseFilter.OWNED -> books.filter { it.id in ownedBookIds }.sortedByDescending { it.quality }
        }
    }

    val liveSelectedBook = selectedBook?.let { current ->
        books.firstOrNull { it.id == current.id } ?: current
    }

    Surface(
        color = ParchmentLight,
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Editorial Header
            Surface(color = SurfaceWhite, shadowElevation = 1.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Sahaflar & Ortak Vitrin",
                                style = MaterialTheme.typography.headlineSmall,
                                color = InkNavy
                            )
                            Text(
                                "Başka oyuncuların kitaplarını al, oku ve kendi eserini sergile.",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkMuted
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = BrassGoldSoft,
                            border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.6f))
                        ) {
                            Text(
                                "$money ₺",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkNavy,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(onClick = onClose, modifier = Modifier.testTag("close_showcase_sheet")) {
                            Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = InkNavy)
                        }
                    }

                    // Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ShowcaseFilter.entries.forEach { filter ->
                            val isSelected = selectedFilter == filter
                            val count = when (filter) {
                                ShowcaseFilter.ALL -> books.size
                                ShowcaseFilter.PLAYERS -> books.count { !it.userId.startsWith("npc_") }
                                ShowcaseFilter.BESTSELLERS -> books.size
                                ShowcaseFilter.MINE -> books.count { it.userId == currentUserId }
                                ShowcaseFilter.OWNED -> books.count { it.id in ownedBookIds }
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedFilter = filter },
                                label = {
                                    Text(
                                        "${filter.label} ($count)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = InkNavy,
                                    selectedLabelColor = ParchmentLight,
                                    containerColor = ParchmentWarm,
                                    labelColor = InkNavy
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = ParchmentBorder,
                                    selectedBorderColor = BrassGold
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("showcase_filter_${filter.name.lowercase()}")
                            )
                        }
                    }

                    // Quick library writing bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Aynı Wi-Fi ve bulut oyuncuları burada görünür.",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onOpenLibraryDesk,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MarmaraTeal),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("showcase_open_library_desk")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = MarmaraTeal, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sessiz Masada Yaz", style = MaterialTheme.typography.labelMedium, color = MarmaraTeal, fontWeight = FontWeight.Bold)
                        }
                    }
                    HorizontalDivider(color = ParchmentBorder)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (filteredBooks.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, ParchmentBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (selectedFilter == ShowcaseFilter.OWNED) Icons.Rounded.MenuBook else Icons.Rounded.Storefront,
                                    contentDescription = null,
                                    tint = BrassGold,
                                    modifier = Modifier.size(40.dp)
                                )
                                Text(
                                    text = when (selectedFilter) {
                                        ShowcaseFilter.MINE -> "Henüz yayımlanmış kitabın yok"
                                        ShowcaseFilter.OWNED -> "Kütüphanen henüz boş"
                                        ShowcaseFilter.PLAYERS -> "Henüz oyuncu kitabı eklenmedi"
                                        else -> "Vitrin ilk kitabını bekliyor"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkNavy,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = when (selectedFilter) {
                                        ShowcaseFilter.MINE -> "Yayıncılık sekmesinden bir dosyanı yayımladığında burada satışa çıkar ve diğer oyuncular satın alabilir."
                                        ShowcaseFilter.OWNED -> "Vitrin sekmesinden diğer yazarların kitaplarını satın alıp okuyarak +İlham kazanabilirsin."
                                        ShowcaseFilter.PLAYERS -> "Bir eser yayımladığında veya aynı Wi-Fi'daki arkadaşın kitap bastığında burada görünür."
                                        else -> "Bir dosyayı tüm aşamalardan geçirip yayımladığında diğer oyuncular burada görecek."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(filteredBooks, key = { it.id }) { book ->
                        val isMine = book.userId == currentUserId
                        val isOwned = book.id in ownedBookIds
                        val isPlayerBook = !book.userId.startsWith("npc_")
                        ShowcaseBookCard(
                            book = book,
                            isMine = isMine,
                            isOwned = isOwned,
                            isPlayerBook = isPlayerBook,
                            canAfford = money >= book.unitPrice,
                            onInspect = { selectedBook = book },
                            onBuy = { onBuyBook(book) },
                            onRead = { onReadBook(book) },
                            onPromote = { onPromoteBook(book) }
                        )
                    }
                }
            }
        }
    }

    liveSelectedBook?.let { book ->
        val isMine = book.userId == currentUserId
        val isOwned = book.id in ownedBookIds
        BookDetailDialog(
            book = book,
            isMine = isMine,
            isOwned = isOwned,
            money = money,
            onBuy = { onBuyBook(book) },
            onRead = { onReadBook(book) },
            onPromote = { onPromoteBook(book) },
            onDismiss = { selectedBook = null }
        )
    }
}

@Composable
private fun ShowcaseBookCard(
    book: ShowcaseBook,
    isMine: Boolean,
    isOwned: Boolean,
    isPlayerBook: Boolean,
    canAfford: Boolean,
    onInspect: () -> Unit,
    onBuy: () -> Unit,
    onRead: () -> Unit,
    onPromote: () -> Unit
) {
    val coverColor = parseHexColor(book.coverHex)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(
            width = if (isMine) 1.5.dp else 1.dp,
            color = if (isMine) BrassGold else if (isOwned) ModaSage.copy(alpha = 0.65f) else ParchmentBorder
        ),
        shadowElevation = if (isMine) 2.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect)
            .testTag("showcase_book_card_${book.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                // Stylized book cover with spine & brass band
                Box(
                    modifier = Modifier
                        .width(56.dp)
                        .height(82.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(coverColor)
                ) {
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .height(82.dp)
                            .background(InkNavy.copy(alpha = 0.25f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .align(Alignment.BottomCenter)
                            .background(BrassGold.copy(alpha = 0.85f))
                    )
                    Text(
                        text = book.title.take(1).uppercase(),
                        color = ParchmentLight.copy(alpha = 0.90f),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(start = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Badges row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val (badgeText, badgeBg, badgeFg) = when {
                            isMine -> Triple("Senin Eserin", BrassGoldSoft, InkNavy)
                            isPlayerBook && book.authorPlatform == "WIFI" -> Triple("Wi-Fi Oyuncusu", MarmaraTealSoft, MarmaraTeal)
                            isPlayerBook -> Triple("Oyuncu Yazarı", TerracottaSoft, Terracotta)
                            else -> Triple("Klasik Seçki", ParchmentWarm, InkMuted)
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = badgeBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (isPlayerBook && !isMine && book.authorPlatform == "WIFI") {
                                    Icon(Icons.Rounded.Wifi, contentDescription = null, tint = badgeFg, modifier = Modifier.size(11.dp))
                                }
                                Text(
                                    badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeFg,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (isOwned) {
                            Surface(shape = RoundedCornerShape(6.dp), color = ModaSageSoft) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ModaSage, modifier = Modifier.size(11.dp))
                                    Text("Sende", style = MaterialTheme.typography.labelSmall, color = ModaSage, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Text(
                        book.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkNavy,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${book.authorName} · ${book.publisherName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Terracotta,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(book.genre, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = BrassGold, modifier = Modifier.size(13.dp))
                            Text("${book.quality}", style = MaterialTheme.typography.labelSmall, color = InkNavy, fontWeight = FontWeight.SemiBold)
                        }
                        Text("${book.copiesSold} satış", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                    }
                }
            }

            if (book.synopsis.isNotBlank()) {
                Text(
                    text = book.synopsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onInspect,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ParchmentBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("İncele", style = MaterialTheme.typography.labelMedium, color = InkNavy, fontWeight = FontWeight.SemiBold)
                }

                when {
                    isMine -> {
                        Button(
                            onClick = onPromote,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = InkNavy),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(48.dp)
                                .testTag("promote_book_${book.id}")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("İmza Günü (150 ₺)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    isOwned -> {
                        Button(
                            onClick = onRead,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MarmaraTeal, contentColor = ParchmentLight),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(48.dp)
                                .testTag("read_book_${book.id}")
                        ) {
                            Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Oku (+İlham)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {
                        Button(
                            onClick = onBuy,
                            enabled = canAfford,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Terracotta, contentColor = ParchmentLight),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(48.dp)
                                .testTag("buy_book_${book.id}")
                        ) {
                            Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (canAfford) "Satın Al · ${book.unitPrice} ₺" else "${book.unitPrice} ₺ (Yetersiz)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookDetailDialog(
    book: ShowcaseBook,
    isMine: Boolean,
    isOwned: Boolean,
    money: Long,
    onBuy: () -> Unit,
    onRead: () -> Unit,
    onPromote: () -> Unit,
    onDismiss: () -> Unit
) {
    val coverColor = parseHexColor(book.coverHex)
    val estTotalRoyalty = (book.copiesSold * book.unitPrice * 0.60).toLong()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ParchmentLight,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(70.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(coverColor),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .align(Alignment.BottomCenter)
                            .background(BrassGold)
                    )
                    Text(
                        book.title.take(1).uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = ParchmentLight,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(book.title, style = MaterialTheme.typography.titleLarge, color = InkNavy)
                    Text("${book.authorName} · ${book.publisherName}", style = MaterialTheme.typography.labelMedium, color = Terracotta)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BookMetaChip(book.genre)
                    BookMetaChip("Kalite ${book.quality}/100")
                    BookMetaChip("${book.copiesSold} Satış")
                    BookMetaChip("${book.unitPrice} ₺")
                }

                if (book.synopsis.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = book.synopsis,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkNavy,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (book.isbn.isNotBlank()) {
                    Text("ISBN: ${book.isbn}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                }

                if (isMine) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrassGoldSoft,
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Bu kitap senin eserin! Tahmini toplam vitrin telifi: $estTotalRoyalty ₺. İmza günü düzenleyerek +3 ile +7 arası yeni satış ve +8 itibar kazanabilirsin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkNavy,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else if (isOwned) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ModaSageSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Bu kitap kütüphanende bulunuyor. İstediğin zaman okuyarak +${(18 + book.quality / 5).coerceIn(18, 38)} İlham ve eğlence kazanabilirsin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkNavy,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    val royaltyShare = (book.unitPrice * 0.65).toLong().coerceAtLeast(15L)
                    Text(
                        if (!book.userId.startsWith("npc_")) {
                            "Satın aldığında kitap kütüphanene eklenir ve yazarına +$royaltyShare ₺ telif gider."
                        } else {
                            "Satın aldığında kitap kütüphanene eklenir ve okuyarak yüksek +İlham bonusu alabilirsin."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Kapat", color = InkNavy)
            }
        },
        confirmButton = {
            when {
                isMine -> {
                    Button(
                        onClick = { onPromote() },
                        colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = InkNavy),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("İmza Günü (150 ₺)", fontWeight = FontWeight.Bold)
                    }
                }
                isOwned -> {
                    Button(
                        onClick = { onRead(); onDismiss() },
                        colors = ButtonDefaults.buttonColors(containerColor = MarmaraTeal, contentColor = ParchmentLight),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Oku (+İlham)", fontWeight = FontWeight.Bold)
                    }
                }
                else -> {
                    Button(
                        onClick = { onBuy(); onDismiss() },
                        enabled = money >= book.unitPrice,
                        colors = ButtonDefaults.buttonColors(containerColor = Terracotta, contentColor = ParchmentLight),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Satın Al · ${book.unitPrice} ₺", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    )
}

@Composable
private fun BookMetaChip(label: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ParchmentWarm,
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = InkNavy,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun JewelerDialog(
    money: Long,
    ownedRing: String,
    onBuyRing: (RingOption) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ParchmentLight,
        title = { Text("Lale Kuyumculuk", style = MaterialTheme.typography.headlineSmall, color = InkNavy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Bakiye: $money ₺ · Yüzük seçip Evlilik İskelesi'nde teklif edebilirsin.", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                RING_OPTIONS.forEach { ring ->
                    val owned = ownedRing == ring.name || ownedRing == ring.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ring.name, style = MaterialTheme.typography.titleSmall, color = InkNavy)
                                Text(ring.description, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onBuyRing(ring) },
                                enabled = !owned && money >= ring.price,
                                colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(if (owned) "Sende" else "${ring.price} ₺", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = InkNavy)) {
                Text("Kapat")
            }
        }
    )
}

@Composable
fun OfflineWelcomeDialog(
    summary: OfflineSummary,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ParchmentLight,
        icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrassGold) },
        title = { Text("Tekrar Hoş Geldin!", style = MaterialTheme.typography.headlineSmall, color = InkNavy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Sen yokken Kadıköy–Moda'da ${summary.elapsedMinutes} dakika geçti:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ParchmentWarm,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("• Satılan kitap: ${summary.copiesSold} adet", style = MaterialTheme.typography.bodyMedium, color = InkNavy)
                        Text("• Kazanılan telif: +${summary.royaltyEarned} ₺", style = MaterialTheme.typography.bodyMedium, color = ModaSage)
                        Text("• Yenilenen enerji: +${summary.energyRestored}", style = MaterialTheme.typography.bodyMedium, color = InkNavy)
                        if (summary.advancedStages.isNotEmpty()) {
                            summary.advancedStages.forEach { line ->
                                Text("• $line", style = MaterialTheme.typography.bodyMedium, color = Terracotta)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = Terracotta)) {
                Text("Moda'ya Dön")
            }
        }
    )
}
