package com.example.ui.creator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Check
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
import com.example.data.model.HairLength
import com.example.data.model.HairTexture
import com.example.data.model.JawShape
import com.example.data.model.LIP_COLORS
import com.example.data.model.LipShape
import com.example.data.model.NecklaceStyle
import com.example.data.model.NoseShape
import com.example.data.model.PiercingStyle
import com.example.data.model.RingAccessory
import com.example.data.model.ShoeStyle
import com.example.data.model.SkinDetail
import com.example.data.model.TopStyle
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

@Composable
internal fun FaceCustomizationTab(
    appear: SimAppearanceParams,
    onUpdate: (SimAppearanceParams) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioSectionTitle("Ten Rengi")
        StudioColorSwatchRow(EXTENDED_SKIN_TONES, appear.skinTone) {
            onUpdate(appear.copy(skinTone = it))
        }

        StudioSectionTitle("Cilt Detayları & Makyaj")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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

        StudioSectionTitle("Göz Şekli")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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

        StudioSectionTitle("Göz Rengi")
        StudioColorSwatchRow(EXTENDED_EYE_COLORS, appear.eyeColor) {
            onUpdate(appear.copy(eyeColor = it))
        }

        StudioSectionTitle("Kaş Şekli")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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
        }

        StudioSectionTitle("Burun Şekli")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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

        StudioSectionTitle("Dudak Şekli & Rengi")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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

        StudioSectionTitle("Çene & Yüz Şekli")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, ParchmentBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
        }

        StudioSectionTitle("Sakal & Bıyık")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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

@Composable
internal fun HairCustomizationTab(
    appear: SimAppearanceParams,
    onUpdate: (SimAppearanceParams) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioSectionTitle("Saç Kesimi & Stili")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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

        StudioSectionTitle("Saç Uzunluğu")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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
        }

        StudioSectionTitle("Saç Dokusu & Hacim")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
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

        StudioSectionTitle("Saç Rengi")
        StudioColorSwatchRow(EXTENDED_HAIR_COLORS, appear.hairColor) {
            onUpdate(appear.copy(hairColor = it))
        }
    }
}

@Composable
internal fun BodyCustomizationTab(
    appear: SimAppearanceParams,
    onUpdate: (SimAppearanceParams) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioSectionTitle("Vücut Tipi Hazır Ayarları")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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

        StudioSectionTitle("Anatomik Oranlar")
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, ParchmentBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
}

@Composable
internal fun WardrobeCustomizationTab(
    appear: SimAppearanceParams,
    onUpdate: (SimAppearanceParams) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioSectionTitle("Üst Giyim (Crop, Kazak, Hırka, Ceket)")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            TopStyle.entries.forEach { t ->
                FilterChip(
                    selected = appear.topStyle == t.name,
                    onClick = {
                        onUpdate(appear.copy(topStyle = t.name, outfitStyle = t.legacyOutfit))
                    },
                    label = { Text(t.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Terracotta,
                        selectedLabelColor = ParchmentLight
                    )
                )
            }
        }

        StudioSectionTitle("Dış Katman / Hırka / Ceket Rengi")
        StudioColorSwatchRow(EXTENDED_OUTFIT_COLORS, appear.outfitColor) {
            onUpdate(appear.copy(outfitColor = it))
        }

        StudioSectionTitle("İç Üst / Tişört / Crop Rengi")
        StudioColorSwatchRow(EXTENDED_OUTFIT_COLORS, appear.topColor) {
            onUpdate(appear.copy(topColor = it))
        }

        StudioSectionTitle("Alt Giyim (Bol Paça Jean, Dar Jean, Etek)")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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

        StudioSectionTitle("Alt Giyim Rengi")
        StudioColorSwatchRow(EXTENDED_OUTFIT_COLORS, appear.bottomColor) {
            onUpdate(appear.copy(bottomColor = it))
        }

        StudioSectionTitle("Ayakkabılar")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            ShoeStyle.entries.forEach { s ->
                FilterChip(
                    selected = appear.shoeStyle == s.name,
                    onClick = { onUpdate(appear.copy(shoeStyle = s.name)) },
                    label = { Text(s.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MarmaraTeal,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        StudioSectionTitle("Çantalar")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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

        StudioSectionTitle("Piercing")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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

        StudioSectionTitle("Kolye")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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

        StudioSectionTitle("Küpe & Yüzük")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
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

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, ParchmentBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Pirinç Çerçeve Gözlük", style = MaterialTheme.typography.titleSmall, color = InkNavy)
                    Text("Karakter yüzünde 3D gözlük takar", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                }
                Switch(
                    checked = appear.glassesOn,
                    onCheckedChange = { onUpdate(appear.copy(glassesOn = it)) },
                    modifier = Modifier.testTag("studio_glasses_switch")
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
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
    onSelect: (String) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState())
    ) {
        colors.forEach { hex ->
            val selected = hex.equals(selectedHex, ignoreCase = true)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(hex))
                    .border(
                        width = if (selected) 3.dp else 1.5.dp,
                        color = if (selected) InkNavy else ParchmentBorder,
                        shape = CircleShape
                    )
                    .clickable { onSelect(hex) }
            ) {
                if (selected) {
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
