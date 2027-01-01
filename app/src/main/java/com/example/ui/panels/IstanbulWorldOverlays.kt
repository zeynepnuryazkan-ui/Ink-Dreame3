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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DistrictVenue
import com.example.data.model.Manuscript
import com.example.data.model.MeetingChoice
import com.example.data.model.MeetingDialogueLine
import com.example.data.model.MeetingStep
import com.example.data.model.PublisherMeetingState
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

private val MAP_FILTERS = listOf(
    "Tümü",
    "Yayınevleri",
    "Tarihi Gar",
    "Boğaz & Adalar",
    "Kadıköy–Moda",
    "Cağaloğlu",
    "Beyoğlu",
    "Karaköy"
)

@Composable
fun IstanbulDistrictMapSheet(
    venues: List<DistrictVenue>,
    money: Long,
    onClose: () -> Unit,
    onWalkTo: (DistrictVenue) -> Unit,
    onFastTravel: (DistrictVenue) -> Unit
) {
    BackHandler { onClose() }
    var selectedFilter by remember { mutableStateOf("Tümü") }
    var searchQuery by remember { mutableStateOf("") }
    var favorites by remember { mutableStateOf(setOf<String>()) }

    val filteredVenues = remember(venues, selectedFilter, searchQuery, favorites) {
        val base = when (selectedFilter) {
            "Tümü" -> venues
            "Yayınevleri" -> venues.filter { it.isPublisher }
            "Tarihi Gar" -> venues.filter {
                it == DistrictVenue.HAYDARPASA_STATION ||
                    it.districtLabel.contains("Gar", ignoreCase = true) ||
                    it == DistrictVenue.PIER
            }
            "Boğaz & Adalar" -> venues.filter {
                it.districtLabel.contains("Üsküdar", ignoreCase = true) ||
                    it.districtLabel.contains("Salacak", ignoreCase = true) ||
                    it.districtLabel.contains("Eminönü", ignoreCase = true) ||
                    it.districtLabel.contains("Büyükada", ignoreCase = true) ||
                    it.districtLabel.contains("Adalar", ignoreCase = true) ||
                    it.districtLabel.contains("Beşiktaş", ignoreCase = true) ||
                    it == DistrictVenue.PIER
            }
            "Kadıköy–Moda" -> venues.filter {
                it.districtLabel.contains("Kadıköy", ignoreCase = true) ||
                    it.districtLabel.contains("Moda", ignoreCase = true) ||
                    it.districtLabel.contains("Bahariye", ignoreCase = true) ||
                    it.districtLabel.contains("Marmara", ignoreCase = true)
            }
            "Cağaloğlu" -> venues.filter { it.districtLabel.contains("Cağaloğlu", ignoreCase = true) }
            "Beyoğlu" -> venues.filter {
                it.districtLabel.contains("Beyoğlu", ignoreCase = true) ||
                    it.districtLabel.contains("Pera", ignoreCase = true)
            }
            "Karaköy" -> venues.filter {
                it.districtLabel.contains("Karaköy", ignoreCase = true) ||
                    it.districtLabel.contains("Galata", ignoreCase = true) ||
                    it.districtLabel.contains("Beşiktaş", ignoreCase = true)
            }
            else -> venues
        }
        val searched = if (searchQuery.isBlank()) base else base.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.subtitle.contains(searchQuery, ignoreCase = true) ||
                it.districtLabel.contains(searchQuery, ignoreCase = true)
        }
        searched.sortedByDescending { favorites.contains(it.name) }
    }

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
                .testTag("istanbul_world_map_sheet")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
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
                                    Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = BrassGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "İstanbul Açık Dünya",
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = ParchmentLight
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Kadıköy–Moda · Cağaloğlu · Beyoğlu · Galata · Beşiktaş · Bakiye: $money ₺",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("close_world_map_button")
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Haritayı Kapat",
                                tint = ParchmentLight
                            )
                        }
                    }
                }

                // Search Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentWarm)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Mekân, yayınevi veya semt ara...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = InkNavy) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("map_search_input")
                    )
                }

                // Filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentWarm)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MAP_FILTERS.forEach { filter ->
                        val selected = selectedFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = filter },
                            label = {
                                Text(
                                    text = filter,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (filter == "Yayınevleri") BrassGold else Terracotta,
                                selectedLabelColor = if (filter == "Yayınevleri") InkNavyDeep else SurfaceWhite,
                                containerColor = SurfaceWhite,
                                labelColor = InkNavy
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ParchmentBorder
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("map_filter_${filter.lowercase()}")
                        )
                    }
                }

                // Venue List
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ModaSageSoft,
                            border = BorderStroke(1.dp, ModaSage.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.DirectionsBoat,
                                    contentDescription = null,
                                    tint = ModaSage,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Galata Kulesi, Moda Çay Bahçesi, nostaljik tramvay ve 2 Boğaz vapuru aktif! Yürüyerek gidebilir veya hızlı ulaşım kullanabilirsin.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkNavy
                                )
                            }
                        }
                    }

                    items(filteredVenues, key = { it.name }) { venue ->
                        val isFavorite = favorites.contains(venue.name)
                        VenueDirectoryCard(
                            venue = venue,
                            isFavorite = isFavorite,
                            onToggleFavorite = {
                                favorites = if (isFavorite) favorites - venue.name else favorites + venue.name
                            },
                            onWalkTo = { onWalkTo(venue) },
                            onFastTravel = { onFastTravel(venue) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VenueDirectoryCard(
    venue: DistrictVenue,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onWalkTo: () -> Unit,
    onFastTravel: () -> Unit
) {
    val accentColor = remember(venue.roofHex) { parseHexColor(venue.roofHex, Terracotta) }
    val publisherHouse = remember(venue.publisherHouseName) {
        if (venue.isPublisher) {
            TURKISH_PUBLISHERS.firstOrNull { it.name.equals(venue.publisherHouseName, ignoreCase = true) }
        } else null
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(
            width = if (venue.isPublisher) 1.5.dp else 1.dp,
            color = if (venue.isPublisher) accentColor.copy(alpha = 0.55f) else ParchmentBorder
        ),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("venue_card_${venue.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.16f))
                ) {
                    Icon(
                        imageVector = if (venue.isPublisher) Icons.Rounded.MenuBook else Icons.Rounded.Storefront,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = venue.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            color = InkNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    Text(
                        text = venue.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ParchmentWarm
                        ) {
                            Text(
                                text = venue.districtLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkNavy,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (venue.isPublisher) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = BrassGold.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = "Yayınevi · Kurulla Görüş",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkNavyDeep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = "Favoriye Ekle",
                        tint = if (isFavorite) BrassGold else InkMuted
                    )
                }
            }

            if (publisherHouse != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ParchmentWarm)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Editör: ${publisherHouse.editorName}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkNavy
                    )
                    Text(
                        text = "Telif %${publisherHouse.royaltyRate} · Avans ${publisherHouse.advanceBase} ₺ · Min Kalite ${publisherHouse.minQuality}",
                        fontSize = 10.sp,
                        color = InkMuted
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onWalkTo,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, accentColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = InkNavy),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("walk_to_${venue.name.lowercase()}")
                ) {
                    Icon(
                        Icons.Rounded.DirectionsWalk,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Yürü", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }

                Button(
                    onClick = onFastTravel,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (venue.isPublisher) InkNavy else MarmaraTeal,
                        contentColor = SurfaceWhite
                    ),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("travel_to_${venue.name.lowercase()}")
                ) {
                    Icon(
                        Icons.Rounded.DirectionsBoat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tramvay / Vapur",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun PublisherMeetingSheet(
    meeting: PublisherMeetingState,
    manuscripts: List<Manuscript>,
    writerName: String = "Yazar",
    onClose: () -> Unit,
    onSelectManuscript: (Manuscript) -> Unit,
    onSelectContractYears: (Int) -> Unit = {},
    onAnswerChoice: (MeetingChoice) -> Unit = {},
    onAcceptRevision: () -> Unit = {},
    onFinalizeDeal: () -> Unit,
    onOpenWritingDesk: () -> Unit
) {
    BackHandler { onClose() }
    val accentColor = remember(meeting.house.accentHex) { parseHexColor(meeting.house.accentHex, Terracotta) }
    val isNegotiating = meeting.decision == "NEGOTIATING"
    val isRevisionOffer = meeting.decision == "REVISION"
    val selectedMs = manuscripts.firstOrNull { it.id == meeting.selectedManuscriptId }
    val listState = rememberLazyListState()

    LaunchedEffect(meeting.transcript.size) {
        if (meeting.transcript.isNotEmpty()) {
            listState.animateScrollToItem(meeting.transcript.lastIndex)
        }
    }

    val editorInitials = remember(meeting.house.editorName) {
        meeting.house.editorName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "ED" }
    }
    val writerInitials = remember(writerName) {
        writerName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "YZ" }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.58f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, BrassGold.copy(alpha = 0.85f)),
            shadowElevation = 22.dp,
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("publisher_meeting_sheet")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header + Step Indicator
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InkNavy)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(accentColor)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = meeting.house.name,
                                fontFamily = EditorialSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = ParchmentLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${meeting.house.districtLabel} · ${meeting.house.specialty}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = when (meeting.decision) {
                                "ACCEPTED" -> ModaSage
                                "REVISION" -> BrassGold
                                "REJECTED" -> Terracotta
                                else -> accentColor
                            }
                        ) {
                            Text(
                                text = when (meeting.decision) {
                                    "ACCEPTED" -> "İmzalandı"
                                    "REVISION" -> "Revizyon Şartlı"
                                    "REJECTED" -> "Kapanış"
                                    else -> "Adım ${meeting.step.orderNumber}/5"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isRevisionOffer) InkNavyDeep else SurfaceWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("close_publisher_meeting_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Görüşmeyi Kapat", tint = ParchmentLight)
                        }
                    }

                    // 5-Step Progress Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MeetingStep.entries.forEach { st ->
                            val isCurrent = st == meeting.step && isNegotiating
                            val isDone = st.ordinal < meeting.step.ordinal || !isNegotiating
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = when {
                                    isCurrent -> BrassGold
                                    isDone -> ModaSage.copy(alpha = 0.85f)
                                    else -> InkNavyDeep.copy(alpha = 0.7f)
                                }
                            ) {
                                Text(
                                    text = "${st.orderNumber}. ${st.label}",
                                    fontSize = 10.sp,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isCurrent) InkNavyDeep else ParchmentLight,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Face-to-Face Stage Banner
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(InkNavyDeep.copy(alpha = 0.65f))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(accentColor)
                            ) {
                                Text(editorInitials, color = SurfaceWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Column {
                                Text(
                                    text = meeting.house.editorName,
                                    color = ParchmentLight,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = meeting.editorPersonality.label,
                                    color = BrassGold,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Icon(
                                if (meeting.decision == "ACCEPTED") Icons.Rounded.Handshake else Icons.Rounded.LocalCafe,
                                contentDescription = null,
                                tint = BrassGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = meeting.step.label,
                                color = ParchmentLight.copy(alpha = 0.8f),
                                fontSize = 9.sp
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = writerName.ifBlank { "Yazar" },
                                    color = ParchmentLight,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (meeting.moodBonusPct >= 0) "Ruh Hali +%${meeting.moodBonusPct}" else "Ruh Hali %${meeting.moodBonusPct}",
                                    color = if (meeting.moodBonusPct >= 0) Color(0xFF8BE08E) else Color(0xFFF6A5A5),
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Terracotta)
                            ) {
                                Text(writerInitials, color = SurfaceWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Live Metrics & Terms Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentWarm)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactTermPill(Icons.Rounded.VerifiedUser, "Güven %${meeting.trustScore}", if (meeting.trustScore >= 52) ModaSage else Terracotta)
                    CompactTermPill(Icons.Rounded.RecordVoiceOver, "İkna %${meeting.persuasionScore}", if (meeting.persuasionScore >= 55) ModaSage else BrassGold)
                    CompactTermPill(Icons.Rounded.Percent, "Telif %${meeting.offeredRoyalty}", MarmaraTeal)
                    CompactTermPill(Icons.Rounded.Payments, "${meeting.offeredAdvance} ₺", InkNavy)
                    CompactTermPill(Icons.Rounded.Print, "${meeting.offeredPrintRun} ad.", InkNavy)
                    CompactTermPill(Icons.Rounded.Handshake, "${meeting.offeredContractYears} yıl", InkNavy)
                    if (meeting.promoSupportGranted) {
                        CompactTermPill(Icons.Rounded.AutoAwesome, "Tanıtım ✓", ModaSage)
                    }
                }

                // Manuscript picker (compact, always accessible before signing)
                if (isNegotiating && meeting.step == MeetingStep.GREETING) {
                    if (manuscripts.isEmpty()) {
                        Surface(
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, ParchmentBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Önce masada bir taslak başlatabilirsin.", style = MaterialTheme.typography.bodySmall, color = InkNavy, modifier = Modifier.weight(1f))
                                OutlinedButton(onClick = onOpenWritingDesk, modifier = Modifier.height(48.dp)) {
                                    Text("Yazı Masası", fontSize = 12.sp)
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Dosya:", style = MaterialTheme.typography.labelSmall, color = InkMuted, fontWeight = FontWeight.Bold)
                            manuscripts.forEach { ms ->
                                val selected = ms.id == meeting.selectedManuscriptId
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectManuscript(ms) },
                                    label = { Text("${ms.title.ifBlank { "İsimsiz" }} (K:${ms.quality})", maxLines = 1, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = accentColor,
                                        selectedLabelColor = SurfaceWhite,
                                        containerColor = SurfaceWhite,
                                        labelColor = InkNavy
                                    ),
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }
                }

                // Live Dialogue Transcript
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(meeting.transcript) { line ->
                        DialogueBubbleRow(line = line, editorAccent = accentColor)
                    }
                }

                // Bottom Response & Negotiation Area
                Surface(
                    color = SurfaceWhite,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, ParchmentBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        if (isNegotiating && meeting.step == MeetingStep.NEGOTIATION) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Sözleşme Süresi · Kalan Pazarlık Hakkı: ${meeting.roundsLeft}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf(2, 3, 5).forEach { yrs ->
                                        val selected = meeting.offeredContractYears == yrs
                                        FilterChip(
                                            selected = selected,
                                            onClick = { onSelectContractYears(yrs) },
                                            label = { Text("$yrs Yıl", fontSize = 10.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = InkNavy,
                                                selectedLabelColor = SurfaceWhite,
                                                containerColor = ParchmentWarm,
                                                labelColor = InkNavy
                                            ),
                                            modifier = Modifier.height(48.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (isNegotiating && meeting.currentChoices.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                meeting.currentChoices.forEach { choice ->
                                    DialogueChoiceCard(
                                        choice = choice,
                                        accentColor = if (meeting.step == MeetingStep.NEGOTIATION) InkNavy else accentColor,
                                        onClick = { onAnswerChoice(choice) }
                                    )
                                }
                            }
                        }

                        // Primary Decision / Finalize / Revision Button
                        val showPrimary = meeting.step == MeetingStep.NEGOTIATION ||
                            meeting.step == MeetingStep.DECISION ||
                            !isNegotiating
                        if (showPrimary) {
                            Button(
                                onClick = {
                                    when {
                                        isNegotiating -> onFinalizeDeal()
                                        isRevisionOffer -> onAcceptRevision()
                                        else -> onClose()
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when (meeting.decision) {
                                        "ACCEPTED" -> ModaSage
                                        "REVISION" -> Terracotta
                                        else -> BrassGold
                                    },
                                    contentColor = if (meeting.decision == "ACCEPTED" || isRevisionOffer) SurfaceWhite else InkNavyDeep
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("finalize_publisher_deal_button")
                            ) {
                                Icon(
                                    when {
                                        isNegotiating -> Icons.Rounded.Handshake
                                        isRevisionOffer -> Icons.Rounded.Edit
                                        else -> Icons.Rounded.CheckCircle
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when (meeting.decision) {
                                        "ACCEPTED" -> "Görüşmeyi Tamamla"
                                        "REVISION" -> "Revizyon Listesini Kabul Et (2. Randevu)"
                                        "REJECTED" -> "Görüşmeyi Tamamla"
                                        else -> if (selectedMs != null) "Teklifi Gör & Karara Geç" else "Karara Geç (Dosya Seç)"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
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

@Composable
private fun CompactTermPill(icon: ImageVector, text: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
            Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = InkNavy, maxLines = 1)
        }
    }
}

@Composable
private fun DialogueBubbleRow(
    line: MeetingDialogueLine,
    editorAccent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (line.isEditor) Arrangement.Start else Arrangement.End
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (line.isEditor) 4.dp else 16.dp,
                bottomEnd = if (line.isEditor) 16.dp else 4.dp
            ),
            color = if (line.isEditor) SurfaceWhite else InkNavy,
            border = BorderStroke(
                1.dp,
                if (line.isEditor) editorAccent.copy(alpha = 0.4f) else BrassGold.copy(alpha = 0.55f)
            ),
            modifier = Modifier.widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = line.speaker,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (line.isEditor) editorAccent else BrassGold
                    )
                    if (line.toneTag.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (line.isEditor) ParchmentWarm else InkNavyDeep
                        ) {
                            Text(
                                text = line.toneTag,
                                fontSize = 9.sp,
                                color = if (line.isEditor) InkMuted else ParchmentLight,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = line.text,
                    fontFamily = if (line.isEditor) EditorialSerif else MaterialTheme.typography.bodyMedium.fontFamily,
                    fontStyle = if (line.isEditor) FontStyle.Italic else FontStyle.Normal,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = if (line.isEditor) InkNavy else ParchmentLight
                )
            }
        }
    }
}

@Composable
private fun DialogueChoiceCard(
    choice: MeetingChoice,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = ParchmentWarm,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("meeting_choice_${choice.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = choice.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkNavy
                )
                if (choice.subtitle.isNotBlank()) {
                    Text(
                        text = choice.subtitle,
                        fontSize = 11.sp,
                        color = InkMuted,
                        maxLines = 2
                    )
                }
            }
            if (choice.toneTag.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accentColor
                ) {
                    Text(
                        text = choice.toneTag,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SurfaceWhite,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
