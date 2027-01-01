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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlayerProfile
import com.example.data.model.VISUAL_NOVEL_STORIES
import com.example.data.model.VisualNovelUiState
import com.example.data.model.VnChoice
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentLight
import com.example.ui.world.parseHexColor

@Composable
fun VisualNovelSheet(
    state: VisualNovelUiState,
    profile: PlayerProfile,
    onClose: () -> Unit,
    onSelectStory: (String) -> Unit,
    onChooseOption: (VnChoice) -> Unit,
    onRestart: () -> Unit
) {
    BackHandler { onClose() }
    val activeStory = VISUAL_NOVEL_STORIES.firstOrNull { it.id == state.selectedStoryId } ?: VISUAL_NOVEL_STORIES.first()
    val currentNode = activeStory.nodes[state.currentNodeId] ?: activeStory.nodes[activeStory.startNodeId]
    val accentColor = parseHexColor(currentNode?.accentHex ?: activeStory.coverHex, InkNavy)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkNavyDeep.copy(alpha = 0.80f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = InkNavyDeep,
            border = BorderStroke(1.5.dp, BrassGold),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .testTag("visual_novel_sheet")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = BrassGold, modifier = Modifier.size(24.dp))
                        Column {
                            Text("GÖRSEL ROMAN · İSTANBUL", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BrassGold)
                            Text("İlham %${profile.inspiration} · İtibar ${profile.reputation}", style = MaterialTheme.typography.labelSmall, color = ParchmentLight.copy(alpha = 0.8f))
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("vn_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                    }
                }

                // Story Selector Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VISUAL_NOVEL_STORIES.forEach { story ->
                        val isSelected = story.id == activeStory.id
                        val isDone = state.completedStories.contains(story.id)
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectStory(story.id) },
                            leadingIcon = if (isDone) {
                                { Icon(Icons.Rounded.CheckCircle, contentDescription = "Tamamlandı", modifier = Modifier.size(16.dp)) }
                            } else null,
                            label = { Text(story.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrassGold,
                                selectedLabelColor = InkNavyDeep,
                                containerColor = InkNavy,
                                labelColor = ParchmentLight
                            ),
                            modifier = Modifier.testTag("vn_story_${story.id}")
                        )
                    }
                }

                // Atmospheric Scene Card
                if (currentNode != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.8f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(
                                        listOf(accentColor.copy(alpha = 0.36f), InkNavy)
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = RoundedCornerShape(50), color = accentColor) {
                                    Text(
                                        text = currentNode.scenePlace,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(activeStory.genre, style = MaterialTheme.typography.labelSmall, color = BrassGold)
                            }

                            Column {
                                Text(
                                    text = currentNode.speaker,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = BrassGold
                                )
                                Text(
                                    text = currentNode.speakerTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ParchmentLight.copy(alpha = 0.72f)
                                )
                            }

                            Text(
                                text = "“${currentNode.dialogue}”",
                                fontFamily = EditorialSerif,
                                fontStyle = FontStyle.Italic,
                                fontSize = 16.sp,
                                lineHeight = 23.sp,
                                color = ParchmentLight
                            )
                        }
                    }

                    // Choices or Ending Actions
                    if (currentNode.isEnding || currentNode.choices.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ModaSage.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, ModaSage),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Text("Bölüm Sonu! +10 İtibar ve İlham kazanıldı.", style = MaterialTheme.typography.titleSmall, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = onRestart,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = InkNavyDeep),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("vn_restart_button")
                                ) {
                                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Farklı Seçimler İçin Baştan Oku", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        Text("Kararın Nedir?", style = MaterialTheme.typography.labelLarge, color = BrassGold, fontWeight = FontWeight.Bold)
                        currentNode.choices.forEach { choice ->
                            Button(
                                onClick = { onChooseOption(choice) },
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.White),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("vn_choice_${choice.id}")
                            ) {
                                Text(choice.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
