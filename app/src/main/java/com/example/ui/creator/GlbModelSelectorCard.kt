package com.example.ui.creator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.unit.dp
import com.example.ui.gl.GlbModelEntry
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta

@Composable
internal fun GlbModelSelectorCard(
    activeGlbModelId: String,
    availableModels: List<GlbModelEntry>,
    animations: List<String>,
    selectedAnimationIndex: Int,
    statusMessage: String?,
    errorMessage: String?,
    onImportGlbClick: () -> Unit,
    onSelectModel: (String) -> Unit,
    onDeleteImportedModel: (String) -> Unit,
    onSelectAnimation: (Int) -> Unit,
    onUseBuiltIn3D: () -> Unit
) {
    val isGlbActive = activeGlbModelId.isNotBlank()

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(
            width = if (isGlbActive) 1.5.dp else 1.dp,
            color = if (isGlbActive) MarmaraTeal else ParchmentBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ViewInAr,
                        contentDescription = null,
                        tint = if (isGlbActive) MarmaraTeal else Terracotta,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Gerçekçi 3D Model (.glb / Filament)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkNavy
                        )
                        Text(
                            text = if (isGlbActive) "Aktif: Google Filament PBR" else "Blender, MakeHuman veya Ready Player Me .glb yükle",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isGlbActive) MarmaraTeal.copy(alpha = 0.14f) else ParchmentLight
                ) {
                    Text(
                        text = if (isGlbActive) "Filament" else "Yerleşik",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isGlbActive) MarmaraTeal else InkMuted,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onImportGlbClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InkNavy),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("studio_import_glb_button")
                ) {
                    Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Model Yükle (.glb)", fontWeight = FontWeight.Bold)
                }
                if (isGlbActive) {
                    OutlinedButton(
                        onClick = onUseBuiltIn3D,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("studio_use_builtin_3d_button")
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Yerleşik")
                    }
                }
            }

            if (availableModels.isNotEmpty()) {
                Text(
                    text = "Kayıtlı & Uygulama İçi Modeller (${availableModels.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkNavy,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    availableModels.forEach { entry ->
                        val isSel = activeGlbModelId == entry.id
                        Surface(
                            onClick = { onSelectModel(entry.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) InkNavy else ParchmentLight,
                            border = BorderStroke(1.dp, if (isSel) BrassGold else ParchmentBorder),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("glb_model_chip_${entry.displayName.lowercase().replace(' ', '_')}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 12.dp, end = if (entry.isBundled) 12.dp else 4.dp)
                            ) {
                                Column {
                                    Text(
                                        text = entry.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSel) ParchmentLight else InkNavy
                                    )
                                    Text(
                                        text = entry.sourceLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSel) BrassGold else InkMuted
                                    )
                                }
                                if (!entry.isBundled) {
                                    IconButton(
                                        onClick = { onDeleteImportedModel(entry.id) },
                                        modifier = Modifier.testTag("glb_delete_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Modeli Sil",
                                            tint = if (isSel) Color(0xFFFFB4A2) else Terracotta,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isGlbActive && animations.isNotEmpty()) {
                Text(
                    text = "Model Animasyonları",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkNavy,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    animations.forEachIndexed { idx, name ->
                        FilterChip(
                            selected = selectedAnimationIndex == idx,
                            onClick = { onSelectAnimation(idx) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MarmaraTeal,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            ),
                            modifier = Modifier.testTag("glb_anim_chip_$idx")
                        )
                    }
                }
            }

            if (!statusMessage.isNullOrBlank()) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = MarmaraTeal,
                    fontWeight = FontWeight.Medium
                )
            }
            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
