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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ACTIVE_CIVIC_REFERENDUMS
import com.example.data.model.ALL_HOME_REGIONS
import com.example.data.model.CampaignPledge
import com.example.data.model.CityPolicyId
import com.example.data.model.CivicPoliticsState
import com.example.data.model.CivicRank
import com.example.data.model.FICTIONAL_POLITICIANS
import com.example.data.model.FictionalPolitician
import com.example.data.model.PlayerProfile
import com.example.data.model.SimCareer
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
fun PoliticsSheet(
    profile: PlayerProfile,
    politicsState: CivicPoliticsState,
    initialTab: Int,
    simDay: Int,
    onClose: () -> Unit,
    onSwitchToPoliticianCareer: () -> Unit,
    onSelectPledge: (CampaignPledge) -> Unit,
    onHoldRally: () -> Unit,
    onRunElection: () -> Unit,
    onBroadcastCampaign: () -> Unit,
    onTogglePolicy: (CityPolicyId) -> Unit,
    onCertifyPolicyAtCourthouse: (CityPolicyId) -> Unit,
    onOpenCourthouse: () -> Unit,
    onChatPolitician: (FictionalPolitician) -> Unit,
    onDebatePolitician: (FictionalPolitician, Boolean) -> Unit,
    onEndorsePolitician: (FictionalPolitician) -> Unit,
    onVoteReferendum: (String) -> Unit,
    onSignSisterCity: (String) -> Unit
) {
    BackHandler { onClose() }
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    val civicRank = politicsState.civicRank
    val rankColor = parseHexColor(civicRank.badgeHex, InkNavy)
    val isPoliticianCareer = profile.careerEnum() == SimCareer.POLITICIAN

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkNavyDeep.copy(alpha = 0.76f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, BrassGold),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .fillMaxHeight(0.92f)
                .testTag("politics_sheet")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InkNavy)
                        .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(rankColor)
                        ) {
                            Icon(
                                Icons.Rounded.AccountBalance,
                                contentDescription = null,
                                tint = ParchmentLight,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Moda Meclis Konağı",
                                fontFamily = EditorialSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = ParchmentLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Kurgusal Yerel Yönetim · ${civicRank.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("politics_close_button")
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Meclis penceresini kapat",
                            tint = ParchmentLight
                        )
                    }
                }

                // Summary stats strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentWarm)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PoliticsStatPill(
                        label = "Halk Desteği",
                        value = "${politicsState.supportPoints}",
                        accent = Color(0xFF245C73),
                        modifier = Modifier.weight(1f)
                    )
                    PoliticsStatPill(
                        label = "Meclis Bütçesi",
                        value = "${politicsState.treasuryBalance} ₺",
                        accent = ModaSage,
                        modifier = Modifier.weight(1f)
                    )
                    PoliticsStatPill(
                        label = "Aktif Yasa",
                        value = "${politicsState.activePolicies.size}/3",
                        accent = Terracotta,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 4 Tabs
                val tabLabels = listOf(
                    "Meclis & Seçim",
                    "Politikacılar",
                    "Yasalar",
                    "Referandum & Basın"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabLabels.forEachIndexed { index, title ->
                        val selected = selectedTab == index
                        FilterChip(
                            selected = selected,
                            onClick = { selectedTab = index },
                            label = {
                                Text(
                                    text = title,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = InkNavy,
                                selectedLabelColor = BrassGold,
                                containerColor = SurfaceWhite,
                                labelColor = InkNavy
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("politics_tab_$index")
                        )
                    }
                }

                HorizontalDivider(color = ParchmentBorder)

                // Tab Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        0 -> CampaignAndElectionTab(
                            profile = profile,
                            politicsState = politicsState,
                            isPoliticianCareer = isPoliticianCareer,
                            civicRank = civicRank,
                            onSwitchToPoliticianCareer = onSwitchToPoliticianCareer,
                            onSelectPledge = onSelectPledge,
                            onHoldRally = onHoldRally,
                            onRunElection = onRunElection,
                            onBroadcastCampaign = onBroadcastCampaign
                        )
                        1 -> PoliticiansCouncilTab(
                            politicsState = politicsState,
                            onChatPolitician = onChatPolitician,
                            onDebatePolitician = onDebatePolitician,
                            onEndorsePolitician = onEndorsePolitician
                        )
                        2 -> CityPoliciesTab(
                            politicsState = politicsState,
                            onTogglePolicy = onTogglePolicy,
                            onCertifyPolicyAtCourthouse = onCertifyPolicyAtCourthouse,
                            onOpenCourthouse = onOpenCourthouse
                        )
                        else -> ReferendumAndPressTab(
                            politicsState = politicsState,
                            simDay = simDay,
                            onVoteReferendum = onVoteReferendum,
                            onSignSisterCity = onSignSisterCity
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PoliticsStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 10.sp, color = InkMuted, maxLines = 1)
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = accent, maxLines = 1)
        }
    }
}

@Composable
private fun CampaignAndElectionTab(
    profile: PlayerProfile,
    politicsState: CivicPoliticsState,
    isPoliticianCareer: Boolean,
    civicRank: CivicRank,
    onSwitchToPoliticianCareer: () -> Unit,
    onSelectPledge: (CampaignPledge) -> Unit,
    onHoldRally: () -> Unit,
    onRunElection: () -> Unit,
    onBroadcastCampaign: () -> Unit
) {
    // Career Card
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Work, contentDescription = null, tint = Color(0xFF245C73), modifier = Modifier.size(18.dp))
                    Text(
                        text = if (isPoliticianCareer) {
                            "${SimCareer.POLITICIAN.title} (Sv. ${profile.careerLevel})"
                        } else {
                            "Meclis Kariyeri: ${profile.careerEnum().title}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkNavy
                    )
                }
                Text(
                    text = if (politicsState.mayorElected) "Başkan ★" else "Aday",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (politicsState.mayorElected) BrassGold else MarmaraTeal
                )
            }

            if (!isPoliticianCareer) {
                Text(
                    text = "Kurgusal semt meclisinde tam zamanlı görev alıp günlük 840 ₺ temel ödenekle kampanya yürütebilirsin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
                OutlinedButton(
                    onClick = onSwitchToPoliticianCareer,
                    border = BorderStroke(1.dp, Color(0xFF245C73)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("politics_switch_career_button")
                ) {
                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Halk Temsilcisi & Başkan Kariyerine Geç", fontWeight = FontWeight.Bold)
                }
            }

            val nextRank = CivicRank.entries.getOrNull(civicRank.ordinal + 1)
            val progress = if (nextRank != null && nextRank.minSupport > civicRank.minSupport) {
                ((politicsState.supportPoints - civicRank.minSupport).toFloat() /
                    (nextRank.minSupport - civicRank.minSupport).toFloat()).coerceIn(0f, 1f)
            } else {
                1f
            }
            LinearProgressIndicator(
                progress = { progress },
                color = parseHexColor(civicRank.badgeHex, MarmaraTeal),
                trackColor = ParchmentWarm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Text(
                text = if (nextRank != null) {
                    "Unvan: ${civicRank.title} · Sonraki hedef: ${nextRank.title} (${nextRank.minSupport} Destek)"
                } else {
                    "Zirve Unvan: ${civicRank.title}!"
                },
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )
        }
    }

    // 3 Campaign Pledges
    Text(
        text = "Seçim Vaadini Seç",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = InkNavy
    )
    CampaignPledge.entries.forEach { pledge ->
        val selected = politicsState.selectedPledge == pledge
        val accent = parseHexColor(pledge.focusArea.badgeHex, InkNavy)
        Surface(
            onClick = { onSelectPledge(pledge) },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) accent.copy(alpha = 0.14f) else SurfaceWhite,
            border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else ParchmentBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("politics_pledge_${pledge.name.lowercase()}")
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(pledge.title, fontWeight = FontWeight.Bold, color = InkNavy, fontSize = 14.sp)
                    if (selected) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Seçili vaat", tint = accent, modifier = Modifier.size(18.dp))
                    }
                }
                Text(pledge.slogan, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic, color = InkMuted)
                Text(
                    text = "Başlangıç yasası: ${pledge.starterPolicy.effectBadge}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = accent
                )
            }
        }
    }

    // Campaign & Election Buttons
    Button(
        onClick = onHoldRally,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF245C73), contentColor = SurfaceWhite),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("politics_rally_button")
    ) {
        Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Meydan Buluşması Düzenle (+16 Destek)", fontWeight = FontWeight.Bold)
    }

    Button(
        onClick = onRunElection,
        colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = InkNavyDeep),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("politics_election_button")
    ) {
        Icon(Icons.Rounded.HowToVote, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (politicsState.mayorElected) "Güven Oylaması & Yeni Dönem Seçimi" else "Belediye Başkanı Seçimine Katıl",
            fontWeight = FontWeight.Bold
        )
    }

    OutlinedButton(
        onClick = onBroadcastCampaign,
        border = BorderStroke(1.dp, MarmaraTeal),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = InkNavy),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("politics_broadcast_button")
    ) {
        Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(18.dp), tint = MarmaraTeal)
        Spacer(modifier = Modifier.width(6.dp))
        Text("Çevrim İçi Meydan Sohbetinde Vaadini Duyur", fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PoliticiansCouncilTab(
    politicsState: CivicPoliticsState,
    onChatPolitician: (FictionalPolitician) -> Unit,
    onDebatePolitician: (FictionalPolitician, Boolean) -> Unit,
    onEndorsePolitician: (FictionalPolitician) -> Unit
) {
    Text(
        text = "Kurgusal Meclis Üyeleriyle Görüş & Münazara Yap",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = InkNavy
    )
    FICTIONAL_POLITICIANS.forEach { politician ->
        val approval = politicsState.politicianApprovals[politician.id] ?: 25
        val accent = parseHexColor(politician.focusArea.badgeHex, InkNavy)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(politician.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkNavy)
                        Text("${politician.roleTitle} · ${politician.factionLabel}", style = MaterialTheme.typography.labelSmall, color = accent)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accent.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "Uyum %$approval",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(politician.bio, style = MaterialTheme.typography.bodySmall, color = InkMuted)

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ParchmentWarm,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Gündem: ${politician.debate.topic}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = InkNavy
                        )
                        Text(
                            text = politician.debate.politicianLine,
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = InkMuted
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onChatPolitician(politician) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, accent),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pol_chat_${politician.id}")
                    ) {
                        Text("Sohbet (+8)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkNavy)
                    }
                    Button(
                        onClick = { onEndorsePolitician(politician) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (approval >= 40) ModaSage else InkMuted,
                            contentColor = SurfaceWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pol_endorse_${politician.id}")
                    ) {
                        Icon(Icons.Rounded.Handshake, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Destek İste", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onDebatePolitician(politician, false) },
                        colors = ButtonDefaults.buttonColors(containerColor = Terracotta, contentColor = SurfaceWhite),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pol_debate_warm_${politician.id}")
                    ) {
                        Text(politician.debate.warmArgLabel, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = { onDebatePolitician(politician, true) },
                        colors = ButtonDefaults.buttonColors(containerColor = InkNavy, contentColor = ParchmentLight),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pol_debate_data_${politician.id}")
                    ) {
                        Text(politician.debate.dataArgLabel, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun CityPoliciesTab(
    politicsState: CivicPoliticsState,
    onTogglePolicy: (CityPolicyId) -> Unit,
    onCertifyPolicyAtCourthouse: (CityPolicyId) -> Unit,
    onOpenCourthouse: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Semt Yasaları (En fazla 3 aktif)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = InkNavy
            )
            Text(
                text = "Her yasa gerçek oyun fiyatlarını, biletleri veya kazançları etkiler.",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
        }
        OutlinedButton(
            onClick = onOpenCourthouse,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFF8C6B32)),
            modifier = Modifier
                .height(48.dp)
                .testTag("politics_open_courthouse_button")
        ) {
            Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF8C6B32))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Adliye", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkNavy)
        }
    }

    CityPolicyId.entries.forEach { policy ->
        val isActive = policy in politicsState.activePolicies
        val isCertified = policy in politicsState.courthouseCertifiedPolicies
        val accent = parseHexColor(policy.focusArea.badgeHex, InkNavy)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isActive) accent.copy(alpha = 0.11f) else SurfaceWhite,
            border = BorderStroke(if (isActive) 1.5.dp else 1.dp, if (isActive) accent else ParchmentBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(policy.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkNavy, modifier = Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accent
                    ) {
                        Text(
                            text = policy.effectBadge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SurfaceWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(policy.summary, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                Text(
                    text = "Gereken Destek: ${policy.minSupportToPropose} · Bütçe Katkısı: ${policy.treasuryCost} ₺",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkNavy
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onTogglePolicy(policy) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isActive) Terracotta else ModaSage,
                            contentColor = SurfaceWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("policy_toggle_${policy.name.lowercase()}")
                    ) {
                        Text(if (isActive) "Yürürlükten Kaldır" else "Yasayı Geçir", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { onCertifyPolicyAtCourthouse(policy) },
                        border = BorderStroke(1.dp, if (isCertified) ModaSage else Color(0xFF8C6B32)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("policy_certify_${policy.name.lowercase()}")
                    ) {
                        Icon(
                            if (isCertified) Icons.Rounded.VerifiedUser else Icons.Rounded.Gavel,
                            contentDescription = null,
                            tint = if (isCertified) ModaSage else Color(0xFF8C6B32),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isCertified) "Adliye Onaylı ✓" else "Adliye Onayı Al",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkNavy
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReferendumAndPressTab(
    politicsState: CivicPoliticsState,
    simDay: Int,
    onVoteReferendum: (String) -> Unit,
    onSignSisterCity: (String) -> Unit
) {
    // Referendum Card
    val referendum = ACTIVE_CIVIC_REFERENDUMS.first()
    val totalVotes = referendum.options.sumOf { opt ->
        politicsState.referendumVotes[opt.id]?.toIntOrNull() ?: 0
    }.coerceAtLeast(1)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.2.dp, MarmaraTeal),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.HowToVote, contentDescription = null, tint = MarmaraTeal, modifier = Modifier.size(18.dp))
                Text(referendum.title, fontWeight = FontWeight.Bold, color = InkNavy, fontSize = 15.sp)
            }
            Text(referendum.question, style = MaterialTheme.typography.bodySmall, color = InkMuted)

            referendum.options.forEach { option ->
                val votes = politicsState.referendumVotes[option.id]?.toIntOrNull() ?: 0
                val pct = (votes * 100) / totalVotes
                val chosen = politicsState.playerReferendumChoice == option.id
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (chosen) MarmaraTeal.copy(alpha = 0.14f) else ParchmentWarm,
                    border = BorderStroke(1.dp, if (chosen) MarmaraTeal else ParchmentBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(option.label, fontWeight = FontWeight.Bold, color = InkNavy, fontSize = 13.sp)
                                Text(option.description, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            }
                            Text("%$pct ($votes)", fontWeight = FontWeight.Bold, color = MarmaraTeal, fontSize = 12.sp)
                        }
                        LinearProgressIndicator(
                            progress = { (votes.toFloat() / totalVotes.toFloat()).coerceIn(0f, 1f) },
                            color = MarmaraTeal,
                            trackColor = SurfaceWhite,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                        Button(
                            onClick = { onVoteReferendum(option.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (chosen) ModaSage else MarmaraTeal,
                                contentColor = SurfaceWhite
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("referendum_vote_${option.id}")
                        ) {
                            Text(if (chosen) "Oyun Burada ✓" else "Bu Projeye Oy Ver", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // Sister Cities
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Rounded.Public, contentDescription = null, tint = Color(0xFF8C6B32), modifier = Modifier.size(18.dp))
        Text("Kardeş Şehir Kültür Protokolleri", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
    }
    ALL_HOME_REGIONS.filter { it.id != "MODA" }.forEach { region ->
        val signed = region.id in politicsState.sisterCityRegionIds
        val accent = parseHexColor(region.roofHex, InkNavy)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, if (signed) ModaSage else ParchmentBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${region.label} (${region.countryBadge})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = InkNavy)
                    Text(region.description, style = MaterialTheme.typography.labelSmall, color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = { onSignSisterCity(region.id) },
                    border = BorderStroke(1.dp, if (signed) ModaSage else accent),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("sister_city_${region.id.lowercase()}")
                ) {
                    Text(
                        text = if (signed) "Kardeş Şehir ✓" else "İmzala (120₺)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (signed) ModaSage else InkNavy
                    )
                }
            }
        }
    }

    // Moda Postası Headlines
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Rounded.Newspaper, contentDescription = null, tint = Terracotta, modifier = Modifier.size(18.dp))
        Text("Moda Postası · Gün $simDay", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
    }
    politicsState.headlines.forEach { headline ->
        val accent = parseHexColor(headline.accentHex, InkNavy)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(headline.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = InkNavy, modifier = Modifier.weight(1f))
                    Text("Gün ${headline.dayNumber}", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = accent)
                }
                Text(headline.subtitle, style = MaterialTheme.typography.bodySmall, color = InkMuted)
            }
        }
    }
}
