package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlayerProfile
import com.example.data.model.RoutineActivity
import com.example.data.model.SimNpcState
import com.example.data.model.SimRole
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.CharacterPreviewCanvas
import com.example.ui.world.parseHexColor

enum class NpcDialogueTopicKey {
    LITERATURE,
    NEIGHBORHOOD,
    DEEP_TALK,
    ROMANCE,
    TREAT
}

data class NpcDialogueChoice(
    val key: NpcDialogueTopicKey,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val cost: Long = 0L,
    val isRomantic: Boolean = false,
    val rewardLabel: String
)

@Composable
fun NpcChatSheet(
    sim: SimNpcState,
    profile: PlayerProfile,
    onClose: () -> Unit,
    onTopicSelected: (NpcDialogueTopicKey, Long) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    var lastSpokenTopic by remember { mutableStateOf<NpcDialogueTopicKey?>(null) }
    var spokenResponseText by remember { mutableStateOf<String?>(null) }
    var rewardFeedbackText by remember { mutableStateOf<String?>(null) }
    var conversationTurnCount by remember { mutableStateOf(0) }

    val initialGreeting = remember(sim.npcId, sim.role) {
        when {
            sim.role == SimRole.SPOUSE -> "Canım! Seni görmek günümü anında aydınlattı. Birlikte bir kahve içip dertleşelim mi?"
            sim.role == SimRole.CHILD -> "Geldin mi! Birlikte oyun oynayalım mı, bana yeni yazdığın kitaptan masallar anlatır mısın?"
            sim.npcId.contains("defne") -> "Ah merhaba! Moda sahilinde vapur seslerini dinlerken tam da edebiyat üzerine düşünüyordum. Gel, biraz sohbet edelim!"
            sim.npcId.contains("mert") -> "Selam! Moda tramvayının sesinde yeni bir mimari proje eskizi çiziyordum. Sohbet etmek zihnimi açar doğrusu."
            sim.npcId.contains("zeynep") -> "Harika denk geldik! Çay Bahçesi'nde taze demli çayımı yudumluyordum. Anlat bakalım, hayat nasıl gidiyor?"
            sim.npcId.contains("caner") -> "Hoş geldin! Fırından yeni çıkmış sıcak simit kokusu mahalleyi sarmışken seni görmek ne güzel oldu!"
            sim.npcId.contains("emre") -> "Selam komşu! Sahilde güzel bir yürüyüş sonrası Moda'nın sakinliği harika hissettiriyor. Neler yapıyorsun?"
            else -> "Merhaba! Moda'nın bu güzel saatinde seninle karşılaşmak ne hoş. Vaktin varsa biraz konuşalım!"
        }
    }

    val currentBubbleText = spokenResponseText ?: initialGreeting

    val topics = remember(sim.role, sim.isChild, profile.money) {
        val list = mutableListOf<NpcDialogueChoice>()

        list.add(
            NpcDialogueChoice(
                key = NpcDialogueTopicKey.LITERATURE,
                title = if (sim.isChild) "📚 Masal ve Hikaye Anlat" else "📚 Edebiyat & Roman Sohbeti",
                subtitle = if (sim.isChild) "Moda martıları ve gizli adalar masalı" else "Yazarlık, şiirler ve ilham arayışı üzerine konuş",
                icon = Icons.Rounded.MenuBook,
                accentColor = MarmaraTeal,
                rewardLabel = "+15 Dostluk  •  +20 İlham  •  +20 Sosyal"
            )
        )

        list.add(
            NpcDialogueChoice(
                key = NpcDialogueTopicKey.NEIGHBORHOOD,
                title = if (sim.isChild) "🎈 Moda Parkı'nda Oyunlar" else "☕ Moda Dedikoduları & Günlük Yaşam",
                subtitle = if (sim.isChild) "Salıncaklar, kediler ve sahil neşesi" else "Sahil kafesi, vapur hatları ve semt havadisleri",
                icon = Icons.Rounded.LocalCafe,
                accentColor = ModaSage,
                rewardLabel = "+12 Dostluk  •  +24 Sosyal  •  +16 Eğlence"
            )
        )

        list.add(
            NpcDialogueChoice(
                key = NpcDialogueTopicKey.DEEP_TALK,
                title = "💡 İçini Dök & Samimi Dertleş",
                subtitle = "Hayaller, hedefler ve yazarlık telaşlarını paylaş",
                icon = Icons.Rounded.Psychology,
                accentColor = BrassGold,
                rewardLabel = "+18 Dostluk  •  +14 İlham  •  +18 Sosyal"
            )
        )

        if (!sim.isChild) {
            val isSpouse = sim.role == SimRole.SPOUSE
            list.add(
                NpcDialogueChoice(
                    key = NpcDialogueTopicKey.ROMANCE,
                    title = if (isSpouse) "💖 Aşkını Tazeleyen İltifat" else "🌸 Zarif İltifat & Romantik Yakınlaşma",
                    subtitle = if (isSpouse) "Birlikte kurduğunuz güzel hayatı kutla" else "Gözlerindeki ışıltı ve zarafetine iltifat et",
                    icon = Icons.Rounded.Favorite,
                    accentColor = Terracotta,
                    isRomantic = true,
                    rewardLabel = "+16 Romantizm  •  +10 Dostluk  •  +22 Sosyal"
                )
            )
        }

        list.add(
            NpcDialogueChoice(
                key = NpcDialogueTopicKey.TREAT,
                title = "🥯 Çay & Çıtır Simit Ismarla (30 ₺)",
                subtitle = "Sahil esintisine karşı tavşan kanı çay keyfi",
                icon = Icons.Rounded.SentimentSatisfiedAlt,
                accentColor = BrassGold,
                cost = 30L,
                rewardLabel = "+22 Dostluk  •  +28 Sosyal  •  +15 Eğlence"
            )
        )

        list
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(14.dp)
            .testTag("npc_chat_sheet"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, BrassGold),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Bar with Avatar & Relationship Info
                Surface(
                    color = InkNavyDeep,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            // Avatar Box
                            Surface(
                                shape = CircleShape,
                                color = parseHexColor(sim.outfitColor, InkNavy),
                                border = BorderStroke(1.5.dp, BrassGold),
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CharacterPreviewCanvas(
                                        skinToneHex = sim.skinTone,
                                        hairStyle = sim.hairStyle,
                                        hairColorHex = sim.hairColor,
                                        eyeColorHex = "#2B1D14",
                                        outfitStyle = sim.outfitStyle,
                                        outfitColorHex = sim.outfitColor,
                                        glassesOn = false,
                                        modifier = Modifier.size(48.dp)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = sim.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = EditorialSerif,
                                        fontWeight = FontWeight.Bold,
                                        color = ParchmentLight
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = when {
                                            sim.role == SimRole.SPOUSE -> Terracotta
                                            sim.romance >= 50 -> Terracotta.copy(alpha = 0.85f)
                                            sim.friendship >= 50 -> ModaSage
                                            else -> MarmaraTeal.copy(alpha = 0.75f)
                                        }
                                    ) {
                                        Text(
                                            text = sim.statusBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ParchmentLight,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "${sim.traitLabel}  •  ${sim.routine.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrassGold
                                )
                            }
                        }

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("npc_chat_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Sohbeti Kapat",
                                tint = ParchmentLight
                            )
                        }
                    }
                }

                // Relationship Progress Indicators
                Surface(
                    color = InkNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Friendship Bar
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = BrassGold, modifier = Modifier.size(13.dp))
                                    Text("Dostluk", style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                                }
                                Text("%${sim.friendship}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = BrassGold)
                            }
                            LinearProgressIndicator(
                                progress = { (sim.friendship / 100f).coerceIn(0f, 1f) },
                                color = BrassGold,
                                trackColor = ParchmentLight.copy(alpha = 0.18f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }

                        // Romance Bar (if adult)
                        if (!sim.isChild) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFF6C2CB), modifier = Modifier.size(13.dp))
                                        Text("Romantizm", style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                                    }
                                    Text("%${sim.romance}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFF6C2CB))
                                }
                                LinearProgressIndicator(
                                    progress = { (sim.romance / 100f).coerceIn(0f, 1f) },
                                    color = Terracotta,
                                    trackColor = ParchmentLight.copy(alpha = 0.18f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                            }
                        }
                    }
                }

                // Speech Bubble Container
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // NPC Speech Bubble
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.2.dp, ParchmentBorder),
                        shadowElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = MarmaraTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${sim.name} diyor ki:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkNavy
                                )
                            }

                            Text(
                                text = "“$currentBubbleText”",
                                style = MaterialTheme.typography.bodyLarge,
                                fontFamily = EditorialSerif,
                                fontStyle = FontStyle.Italic,
                                color = InkNavyDeep,
                                lineHeight = 22.sp
                            )

                            // Reward Feedback Pill
                            rewardFeedbackText?.let { reward ->
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn() + slideInVertically()
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = ModaSage.copy(alpha = 0.15f),
                                        border = BorderStroke(1.dp, ModaSage.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = ModaSage,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = reward,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = InkNavy
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Conversation Progress Notice
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Forum, contentDescription = null, tint = MarmaraTeal, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Sohbet Konuları (${conversationTurnCount} etkileşim yapıldı)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkNavy
                            )
                        }

                        if (conversationTurnCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BrassGold.copy(alpha = 0.20f)
                            ) {
                                Text(
                                    text = "Aktif Sohbet",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkNavy,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Topic Buttons List
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        topics.forEach { choice ->
                            val canAfford = profile.money >= choice.cost

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (lastSpokenTopic == choice.key) choice.accentColor.copy(alpha = 0.12f) else SurfaceWhite,
                                border = BorderStroke(
                                    width = if (lastSpokenTopic == choice.key) 1.5.dp else 1.dp,
                                    color = if (lastSpokenTopic == choice.key) choice.accentColor else ParchmentBorder
                                ),
                                shadowElevation = 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dialogue_topic_${choice.key.name.lowercase()}")
                                    .clickable(enabled = canAfford) {
                                        lastSpokenTopic = choice.key
                                        conversationTurnCount++
                                        rewardFeedbackText = choice.rewardLabel

                                        // Set rich narrative voice response
                                        spokenResponseText = generateNpcVoiceReply(sim, choice.key)
                                        onTopicSelected(choice.key, choice.cost)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = choice.accentColor.copy(alpha = 0.15f),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = choice.icon,
                                                contentDescription = null,
                                                tint = choice.accentColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = choice.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (canAfford) InkNavy else InkMuted
                                        )
                                        Text(
                                            text = choice.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = choice.rewardLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = choice.accentColor
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "İlerle",
                                        tint = if (canAfford) choice.accentColor else InkMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Advance / Continue & Wrap Up Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onClose,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("npc_chat_leave_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ParchmentBorder)
                        ) {
                            Text(
                                text = "Sohbeti Bitir",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = InkNavy
                            )
                        }

                        Button(
                            onClick = {
                                val affordableTopics = topics.filter { profile.money >= it.cost }
                                val currentIdx = affordableTopics.indexOfFirst { it.key == lastSpokenTopic }
                                val nextTopic = if (affordableTopics.isNotEmpty()) {
                                    affordableTopics[(currentIdx + 1) % affordableTopics.size]
                                } else {
                                    topics.first()
                                }
                                lastSpokenTopic = nextTopic.key
                                conversationTurnCount++
                                rewardFeedbackText = nextTopic.rewardLabel
                                spokenResponseText = generateNpcVoiceReply(sim, nextTopic.key)
                                onTopicSelected(nextTopic.key, nextTopic.cost)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MarmaraTeal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("npc_chat_advance_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = ParchmentLight,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (conversationTurnCount == 0) "Sohbete Başla" else "İlerle & Sohbet Et",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ParchmentLight
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun generateNpcVoiceReply(sim: SimNpcState, key: NpcDialogueTopicKey): String {
    val isChild = sim.isChild
    val isSpouse = sim.role == SimRole.SPOUSE
    val id = sim.npcId.lowercase()

    return when (key) {
        NpcDialogueTopicKey.LITERATURE -> when {
            isChild -> "Çok güzel bir masaldı! Moda vapurundaki martıların dostluğunu ben de resmedeceğim!"
            isSpouse -> "Romanının yeni bölümünü okudum canım... Karakterlerin derinliği ve kurduğun o atmosfer beni yine büyüledi."
            id.contains("defne") -> "Yazdığın o son sahne beni o kadar etkiledi ki! Kelimelerin sanki Moda'nın akşam esintisini taşıyor. Yazmaktan asla vazgeçme."
            id.contains("mert") -> "Hikayenin kurgusu tıpkı iyi tasarlanmış bir mimari yapı gibi; temeli çok sağlam. İlhamın hiç tükenmesin dostum!"
            id.contains("zeynep") -> "Harika bir edebi vizyonun var! Moda Kitapçısı'ndaki herkes senin romanından bahsediyor!"
            id.contains("caner") -> "Yazılarındaki lezzet ve samimiyet insanı sarıp sarmalıyor, okurken insanın içi ısınıyor."
            else -> "Fikirlerin ve edebi bakış açın bana çok ilham verdi. Seninle sohbet etmek her zaman zihnimi tazeliyor."
        }

        NpcDialogueTopicKey.NEIGHBORHOOD -> when {
            isChild -> "Parktaki kedilere simit verdik! Sahilde koşmak dünyanın en eğlenceli şeyi!"
            isSpouse -> "Moda'da seninle bu huzurlu yuvayı paylaşmak hayatımın en büyük şansı. Akşam sahilde yürüyüşe çıkalım mı?"
            id.contains("defne") -> "Bugün Moda burnu o kadar sakindi ki... Rüzgar sararmış yaprakları tramvay yoluna savuruyordu. Kadıköy'ün bu saatleri paha biçilemez."
            id.contains("mert") -> "Tarihi tramvay hattının sesini dinlemek insanı dinlendiriyor. Bahariye Caddesi'nin telaşından uzaklaşıp Moda'ya sığınmak gibisi yok."
            id.contains("zeynep") -> "Duyduğuma göre bu pazar Moda Parkı'nda sokak müzisyenleri sahne alacakmış! Kesinlikle kaçırmamalıyız!"
            id.contains("caner") -> "Ali Baba Bakkalı'na taze Ezine peyniri gelmiş! Sahil pikniği için tam aradığımız şey, mutlaka uğra derim."
            else -> "Moda sokaklarında seninle karşılaşmak günümün en güzel anı oldu. Semtin havası dostlarla bir başka güzel."
        }

        NpcDialogueTopicKey.DEEP_TALK -> when {
            isChild -> "Büyüyünce ben de senin gibi cesur, üretken ve neşeli biri olacağım!"
            isSpouse -> "Her telaşında ve hayalinde her zaman arkandayım. Sen yeter ki yazmaya ve hayal etmeye devam et sevgilim."
            id.contains("defne") -> "Bazen bir yazarın kalbi çok yalnızlaşabiliyor. Ama ne zaman dertleşmek istersen buradayım; hayallerin bana umut veriyor."
            id.contains("mert") -> "Kariyer hedefleri bazen insanı yoruyor ama senin gibi kalpten dinleyen bir dostla konuşmak tüm yorgunluğu alıyor."
            id.contains("zeynep") -> "Senin bu samimi, içten tavrın insana öyle bir güven veriyor ki... Bütün sıkıntılarım bir anda dağıldı."
            id.contains("caner") -> "Hayat dostlarla paylaşılan demli bir çay gibi olmalı. Kapım sana her daim açık dostum."
            else -> "Bana içini döktüğün için teşekkür ederim. Aramızdaki bu samimi bağ benim için çok kıymetli."
        }

        NpcDialogueTopicKey.ROMANCE -> when {
            isSpouse -> "(Gözlerinin içine sevgiyle bakar) Birlikte geçirdiğimiz her an, ilk karşılaştığımız gün kadar taze ve büyülü..."
            id.contains("defne") -> "(Hafifçe tebessüm ederek gözlerini kaçırır) Bana öyle zarif baktığında Moda sahilinin tüm ışıkları sönük kalıyor..."
            id.contains("zeynep") -> "(Neşeyle güler ve hafifçe kızarır) Kalbimi böyle hızlı çarptırmayı nasıl başarıyorsun bilmiyorum ama çok hoşuma gidiyor..."
            id.contains("mert") -> "(Sıcak bir bakışla elini sıkar) Senin yanındayken tüm iş telaşımı bir anda unutuyorum... Bu hissi çok sevdim."
            else -> "(Gözleri parlayarak gülümser) İltifatın içimi ısıttı. Seninle konuşurken zamanın nasıl geçtiğini hiç anlamıyorum..."
        }

        NpcDialogueTopicKey.TREAT -> when {
            isChild -> "Çıtır simit ve taze meyve suyu! Harikasın, çok teşekkürler!"
            isSpouse -> "Tavşan kanı bir çay ve çıtır simit... Senin elinden olunca her şey iki kat daha lezzetli canım."
            id.contains("defne") -> "Vapur iskelesi kenarında demli çay ve çıtır simit! Seninle bu anı paylaşmak günün en güzel armağanı oldu."
            id.contains("caner") -> "Vay canına, tam kıvamında sıcak bir simit! İşte gerçek bir dost sofrası, ellerine sağlık!"
            else -> "Sıcak çayın ve ikramın için çok teşekkür ederim! Boğaz esintisine karşı sohbet etmek harika geldi."
        }
    }
}
