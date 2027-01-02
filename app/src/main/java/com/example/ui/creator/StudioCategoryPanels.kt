package com.example.ui.creator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ACCESSORY_COLORS
import com.example.data.model.BagStyle
import com.example.data.model.BodyTypePreset
import com.example.data.model.BottomStyle
import com.example.data.model.EXTENDED_EYE_COLORS
import com.example.data.model.EXTENDED_HAIR_COLORS
import com.example.data.model.EXTENDED_HAIR_STYLES
import com.example.data.model.EXTENDED_OUTFIT_COLORS
import com.example.data.model.EXTENDED_SKIN_TONES
import com.example.data.model.EarringStyle
import com.example.data.model.EyeShape
import com.example.data.model.EyebrowShape
import com.example.data.model.FACIAL_HAIR_STYLES
import com.example.data.model.GlassesStyle
import com.example.data.model.HAIR_HIGHLIGHT_COLORS
import com.example.data.model.HairLength
import com.example.data.model.HairTexture
import com.example.data.model.JawShape
import com.example.data.model.LIP_COLORS
import com.example.data.model.LipShape
import com.example.data.model.NecklaceStyle
import com.example.data.model.NoseShape
import com.example.data.model.OutfitPresetSlot
import com.example.data.model.PiercingStyle
import com.example.data.model.RingAccessory
import com.example.data.model.ShoeStyle
import com.example.data.model.SkinDetail
import com.example.data.model.StudioExpressionPreview
import com.example.data.model.TopStyle
import com.example.data.model.applyOutfitPreset
import com.example.ui.gl.SimAppearanceParams
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FaceCustomizationTab(
    appear: SimAppearanceParams,
    expressionPreview: StudioExpressionPreview = StudioExpressionPreview.NEUTRAL,
    onExpressionChange: (StudioExpressionPreview) -> Unit = {},
    onUpdate: (SimAppearanceParams) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioGroupCard(title = "Yüz İfadesi Önizleme") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                StudioExpressionPreview.entries.forEach { expr ->
                    FilterChip(
                        selected = expressionPreview == expr,
                        onClick = { onExpressionChange(expr) },
                        label = { Text(expr.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrassGold,
                            selectedLabelColor = InkNavy
                        ),
                        modifier = Modifier.testTag("face_expr_${expr.name.lowercase()}")
                    )
                }
            }
        }

        StudioGroupCard(title = "Ten & Cilt Detayları") {
            StudioColorSwatchRow(EXTENDED_SKIN_TONES, appear.skinTone) {
                onUpdate(appear.copy(skinTone = it))
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SkinDetail.entries.forEach { d ->
                    FilterChip(
                        selected = appear.skinDetail == d.name,
                        onClick = { onUpdate(appear.copy(skinDetail = d.name)) },
                        label = { Text(d.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Terracotta,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
            }
        }

        StudioGroupCard(title = "Makyaj") {
            StudioToggleRow(
                title = "Allık",
                subtitle = "Elmacık kemiklerine doğal sıcak ton",
                checked = appear.blushOn,
                testTag = "studio_blush_switch",
                onCheckedChange = { onUpdate(appear.copy(blushOn = it)) }
            )
            StudioToggleRow(
                title = "Göz Kalemi",
                subtitle = "Göz kapağı hattını belirginleştirir",
                checked = appear.eyelinerOn,
                testTag = "studio_eyeliner_switch",
                onCheckedChange = { onUpdate(appear.copy(eyelinerOn = it)) }
            )
            StudioToggleRow(
                title = "Parlak Ruj",
                subtitle = "Dudaklarda ıslak / saten parlaklık",
                checked = appear.lipGloss,
                testTag = "studio_lip_gloss_switch",
                onCheckedChange = { onUpdate(appear.copy(lipGloss = it)) }
            )
        }

        StudioGroupCard(title = "Gözler") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EyeShape.entries.forEach { e ->
                    FilterChip(
                        selected = appear.eyeShape == e.name,
                        onClick = { onUpdate(appear.copy(eyeShape = e.name)) },
                        label = { Text(e.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = InkNavy,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
            }
            StudioColorSwatchRow(EXTENDED_EYE_COLORS, appear.eyeColor) {
                onUpdate(appear.copy(eyeColor = it))
            }
        }

        StudioGroupCard(title = "Kaş Şekli & Rengi") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EyebrowShape.entries.forEach { b ->
                    FilterChip(
                        selected = appear.eyebrowShape == b.name,
                        onClick = { onUpdate(appear.copy(eyebrowShape = b.name)) },
                        label = { Text(b.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = InkNavy,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
                FilterChip(
                    selected = appear.eyebrowColor.isBlank(),
                    onClick = { onUpdate(appear.copy(eyebrowColor = "")) },
                    label = { Text("Saçla Eşleştir") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MarmaraTeal,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("studio_eyebrow_match_hair")
                )
            }
            StudioColorSwatchRow(EXTENDED_HAIR_COLORS, appear.eyebrowColor.ifBlank { appear.hairColor }) {
                onUpdate(appear.copy(eyebrowColor = it))
            }
        }

        StudioGroupCard(title = "Burun & Dudak") {
            Text("Burun Şekli", style = MaterialTheme.typography.labelMedium, color = InkMuted)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                NoseShape.entries.forEach { n ->
                    FilterChip(
                        selected = appear.noseShape == n.name,
                        onClick = { onUpdate(appear.copy(noseShape = n.name)) },
                        label = { Text(n.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MarmaraTeal,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
            Text("Dudak Şekli & Rengi", style = MaterialTheme.typography.labelMedium, color = InkMuted)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LipShape.entries.forEach { l ->
                    FilterChip(
                        selected = appear.lipShape == l.name,
                        onClick = { onUpdate(appear.copy(lipShape = l.name)) },
                        label = { Text(l.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Terracotta,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
            }
            StudioColorSwatchRow(LIP_COLORS, appear.lipColor) {
                onUpdate(appear.copy(lipColor = it))
            }
        }

        StudioGroupCard(title = "Çene & Yüz Hatları") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                JawShape.entries.forEach { j ->
                    FilterChip(
                        selected = appear.jawShape == j.name,
                        onClick = { onUpdate(appear.copy(jawShape = j.name)) },
                        label = { Text(j.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = InkNavy,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
            }
            StudioMorphSlider("Yüz Dolgunluğu", appear.faceRoundness, 0.88f..1.14f) {
                onUpdate(appear.copy(faceRoundness = it))
            }
            StudioMorphSlider("Elmacık Kemikleri", appear.cheekboneProminence, 0.85f..1.25f) {
                onUpdate(appear.copy(cheekboneProminence = it))
            }
            StudioMorphSlider("Burun Boyutu", appear.noseSize, 0.80f..1.25f) {
                onUpdate(appear.copy(noseSize = it))
            }
        }

        StudioGroupCard(title = "Sakal & Bıyık") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FACIAL_HAIR_STYLES.forEach { (label, code) ->
                    FilterChip(
                        selected = appear.facialHair == code,
                        onClick = { onUpdate(appear.copy(facialHair = code)) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrassGold,
                            selectedLabelColor = InkNavy
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HairCustomizationTab(
    appear: SimAppearanceParams,
    onUpdate: (SimAppearanceParams) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioGroupCard(title = "Saç Kesimi & Stili") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EXTENDED_HAIR_STYLES.forEach { (label, code) ->
                    FilterChip(
                        selected = appear.hairStyle == code,
                        onClick = { onUpdate(appear.copy(hairStyle = code)) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = InkNavy,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
            }
        }

        StudioGroupCard(title = "Uzunluk & Doku") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HairLength.entries.forEach { len ->
                    FilterChip(
                        selected = appear.hairLength == len.name,
                        onClick = { onUpdate(appear.copy(hairLength = len.name)) },
                        label = { Text(len.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Terracotta,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
                HairTexture.entries.forEach { tex ->
                    FilterChip(
                        selected = appear.hairTexture == tex.name,
                        onClick = { onUpdate(appear.copy(hairTexture = tex.name)) },
                        label = { Text(tex.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MarmaraTeal,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        StudioGroupCard(title = "Ana Saç Rengi") {
            StudioColorSwatchRow(EXTENDED_HAIR_COLORS, appear.hairColor) {
                onUpdate(appear.copy(hairColor = it))
            }
        }

        StudioGroupCard(title = "İki Ton / Röfle (Ombre)") {
            Text(
                text = "Saç tepesine ve uçlarına ikinci renk ışıltısı ekler.",
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )
            StudioColorSwatchRow(
                colors = HAIR_HIGHLIGHT_COLORS,
                selectedHex = appear.hairHighlightColor,
                allowNoneSwatch = true
            ) {
                onUpdate(appear.copy(hairHighlightColor = it))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BodyCustomizationTab(
    appear: SimAppearanceParams,
    onUpdate: (SimAppearanceParams) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioGroupCard(title = "Vücut Tipi Hazır Ayarları") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BodyTypePreset.entries.forEach { bt ->
                    val isClose = kotlin.math.abs(appear.bodyBuild - bt.build) < 0.03f &&
                        kotlin.math.abs(appear.waistWidth - bt.waist) < 0.04f &&
                        kotlin.math.abs(appear.hipWidth - bt.hip) < 0.04f
                    FilterChip(
                        selected = isClose,
                        onClick = {
                            onUpdate(
                                appear.copy(
                                    bodyBuild = bt.build,
                                    waistWidth = bt.waist,
                                    hipWidth = bt.hip,
                                    shoulderWidth = bt.shoulder,
                                    chestSize = bt.chest
                                )
                            )
                        },
                        label = { Text(bt.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Terracotta,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
            }
        }

        StudioGroupCard(title = "Anatomik Oranlar") {
            StudioMorphSlider("Boy", appear.bodyHeight, 0.88f..1.14f) {
                onUpdate(appear.copy(bodyHeight = it))
            }
            StudioMorphSlider("Vücut Yapısı", appear.bodyBuild, 0.84f..1.22f) {
                onUpdate(appear.copy(bodyBuild = it))
            }
            StudioMorphSlider("Omuz Genişliği", appear.shoulderWidth, 0.86f..1.22f) {
                onUpdate(appear.copy(shoulderWidth = it))
            }
            StudioMorphSlider("Bel İnceliği", appear.waistWidth, 0.78f..1.20f) {
                onUpdate(appear.copy(waistWidth = it))
            }
            StudioMorphSlider("Kalça Oranı", appear.hipWidth, 0.84f..1.22f) {
                onUpdate(appear.copy(hipWidth = it))
            }
            StudioMorphSlider("Göğüs Hacmi", appear.chestSize, 0.84f..1.22f) {
                onUpdate(appear.copy(chestSize = it))
            }
            StudioMorphSlider("Kol Uzunluğu", appear.armLength, 0.88f..1.14f) {
                onUpdate(appear.copy(armLength = it))
            }
            StudioMorphSlider("Bacak Uzunluğu", appear.legLength, 0.88f..1.16f) {
                onUpdate(appear.copy(legLength = it))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WardrobeCustomizationTab(
    appear: SimAppearanceParams,
    onFocusShoes: () -> Unit = {},
    onUpdate: (SimAppearanceParams) -> Unit
) {
    val activeGlasses = if (!appear.glassesOn) {
        GlassesStyle.NONE
    } else {
        GlassesStyle.entries.firstOrNull { it.name == appear.glassesStyle && it != GlassesStyle.NONE }
            ?: GlassesStyle.ROUND_BRASS
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioGroupCard(title = "Hazır Durum Kombinleri") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                OutfitPresetSlot.entries.forEach { slot ->
                    FilterChip(
                        selected = false,
                        onClick = { onUpdate(applyOutfitPreset(appear, slot)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(slot.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ParchmentLight,
                            labelColor = InkNavy,
                            iconColor = BrassGold
                        ),
                        modifier = Modifier.testTag("outfit_preset_${slot.name.lowercase()}")
                    )
                }
            }
        }

        StudioGroupCard(title = "Üst Giyim & Renkler") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TopStyle.entries.forEach { t ->
                    FilterChip(
                        selected = appear.topStyle == t.name,
                        onClick = { onUpdate(appear.copy(topStyle = t.name, outfitStyle = t.legacyOutfit)) },
                        label = { Text(t.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Terracotta,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
            }
            Text("Dış Katman / Ceket Rengi", style = MaterialTheme.typography.labelMedium, color = InkMuted)
            StudioColorSwatchRow(EXTENDED_OUTFIT_COLORS, appear.outfitColor) {
                onUpdate(appear.copy(outfitColor = it))
            }
            Text("İç Üst / Tişört / Crop Rengi", style = MaterialTheme.typography.labelMedium, color = InkMuted)
            StudioColorSwatchRow(EXTENDED_OUTFIT_COLORS, appear.topColor) {
                onUpdate(appear.copy(topColor = it))
            }
        }

        StudioGroupCard(title = "Alt Giyim & Renk") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BottomStyle.entries.forEach { b ->
                    FilterChip(
                        selected = appear.bottomStyle == b.name,
                        onClick = { onUpdate(appear.copy(bottomStyle = b.name)) },
                        label = { Text(b.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = InkNavy,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
            }
            StudioColorSwatchRow(EXTENDED_OUTFIT_COLORS, appear.bottomColor) {
                onUpdate(appear.copy(bottomColor = it))
            }
        }

        StudioGroupCard(title = "Ayakkabı & Renk") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ShoeStyle.entries.forEach { s ->
                    FilterChip(
                        selected = appear.shoeStyle == s.name,
                        onClick = {
                            onUpdate(appear.copy(shoeStyle = s.name))
                            onFocusShoes()
                        },
                        label = { Text(s.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MarmaraTeal,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                FilterChip(
                    selected = false,
                    onClick = onFocusShoes,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.CenterFocusStrong,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("Ayağa Odaklan") },
                    modifier = Modifier.testTag("studio_focus_shoes_chip")
                )
            }
            StudioColorSwatchRow(ACCESSORY_COLORS, appear.shoeColor) {
                onUpdate(appear.copy(shoeColor = it))
            }
        }

        StudioGroupCard(title = "Çanta & Renk") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BagStyle.entries.forEach { b ->
                    FilterChip(
                        selected = appear.bagStyle == b.name,
                        onClick = { onUpdate(appear.copy(bagStyle = b.name)) },
                        label = { Text(b.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = InkNavy,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
            }
            if (appear.bagStyle != BagStyle.NONE.name) {
                StudioColorSwatchRow(ACCESSORY_COLORS, appear.bagColor) {
                    onUpdate(appear.copy(bagColor = it))
                }
            }
        }

        StudioGroupCard(title = "Gözlük Modelleri & Çerçeve Rengi") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                GlassesStyle.entries.forEach { gs ->
                    FilterChip(
                        selected = activeGlasses == gs,
                        onClick = {
                            onUpdate(
                                appear.copy(
                                    glassesOn = gs != GlassesStyle.NONE,
                                    glassesStyle = gs.name
                                )
                            )
                        },
                        label = { Text(gs.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = InkNavy,
                            selectedLabelColor = ParchmentLight
                        ),
                        modifier = Modifier.testTag("glasses_style_${gs.name.lowercase()}")
                    )
                }
            }
            if (activeGlasses != GlassesStyle.NONE) {
                StudioColorSwatchRow(ACCESSORY_COLORS, appear.glassesColor) {
                    onUpdate(appear.copy(glassesColor = it))
                }
            }
        }

        StudioGroupCard(title = "Takı & Piercing") {
            Text("Piercing", style = MaterialTheme.typography.labelMedium, color = InkMuted)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PiercingStyle.entries.forEach { p ->
                    FilterChip(
                        selected = appear.piercingStyle == p.name,
                        onClick = { onUpdate(appear.copy(piercingStyle = p.name)) },
                        label = { Text(p.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrassGold,
                            selectedLabelColor = InkNavy
                        )
                    )
                }
            }
            Text("Kolye", style = MaterialTheme.typography.labelMedium, color = InkMuted)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                NecklaceStyle.entries.forEach { n ->
                    FilterChip(
                        selected = appear.necklaceStyle == n.name,
                        onClick = { onUpdate(appear.copy(necklaceStyle = n.name)) },
                        label = { Text(n.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = InkNavy,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
            }
            Text("Küpe & Yüzük", style = MaterialTheme.typography.labelMedium, color = InkMuted)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EarringStyle.entries.forEach { e ->
                    FilterChip(
                        selected = appear.earringStyle == e.name,
                        onClick = { onUpdate(appear.copy(earringStyle = e.name)) },
                        label = { Text(e.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Terracotta,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
                RingAccessory.entries.forEach { r ->
                    FilterChip(
                        selected = appear.ringAccessory == r.name,
                        onClick = { onUpdate(appear.copy(ringAccessory = r.name)) },
                        label = { Text(r.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrassGold,
                            selectedLabelColor = InkNavy
                        )
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
internal fun StudioGroupCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            StudioSectionTitle(title)
            content()
        }
    }
}

@Composable
private fun StudioToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = InkNavy)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = InkMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
internal fun StudioMorphSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = InkNavy, modifier = Modifier.width(114.dp))
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = Terracotta, activeTrackColor = Terracotta),
            modifier = Modifier.weight(1f)
        )
        Text("${((value - 1f) * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = InkMuted, modifier = Modifier.width(40.dp))
    }
}

@Composable
internal fun StudioSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = InkNavy,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
internal fun StudioColorSwatchRow(
    colors: List<String>,
    selectedHex: String,
    allowNoneSwatch: Boolean = false,
    onSelect: (String) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState())
    ) {
        colors.forEach { hex ->
            val isNone = allowNoneSwatch && hex.isBlank()
            val selected = if (isNone) selectedHex.isBlank() else hex.equals(selectedHex, ignoreCase = true)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isNone) ParchmentLight else parseHexColor(hex))
                    .border(
                        width = if (selected) 3.dp else 1.5.dp,
                        color = if (selected) InkNavy else ParchmentBorder,
                        shape = CircleShape
                    )
                    .clickable { onSelect(hex) }
            ) {
                if (isNone) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Yok",
                        tint = if (selected) InkNavy else InkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                } else if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Seçili",
                        tint = if (hex.startsWith("#F") || hex.startsWith("#E") || hex.startsWith("#D")) InkNavy else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
