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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.example.data.model.AppellateOutcome
import com.example.data.model.CourtCaseChoice
import com.example.data.model.CourthouseRole
import com.example.data.model.CourthouseSessionState
import com.example.data.model.JudicialRank
import com.example.data.model.PlayerProfile
import com.example.data.model.SimCareer
import com.example.data.model.TrialStage
import com.example.data.model.WitnessQuestion
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta

@Composable
fun CourthouseSheet(
    profile: PlayerProfile,
    session: CourthouseSessionState,
    onClose: () -> Unit,
    onSelectCase: (String) -> Unit,
    onAdvanceStage: (TrialStage) -> Unit,
    onInspectEvidence: (String) -> Unit,
    onAskQuestion: (String, WitnessQuestion) -> Unit,
    onHireLawyer: () -> Unit,
    onSubmitVerdict: (CourtCaseChoice) -> Unit,
    onNextCase: () -> Unit,
    onSignPrenup: () -> Unit
) {
    BackHandler { onClose() }
    val isJudge = profile.careerEnum() == SimCareer.JUDGE
    val activeCase = session.currentCase
    val rank = JudicialRank.forPoints(session.judgePoints)
    var showArchive by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkNavyDeep.copy(alpha = 0.74f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, BrassGold),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .testTag("courthouse_sheet")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header: Court Division, Judicial Rank & İstinaf Stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(InkNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Gavel,
                                contentDescription = null,
                                tint = BrassGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = activeCase.courtDivision,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = InkNavy
                            )
                            Text(
                                text = "Gün ${session.scheduledDay} · ${session.scheduledTimeLabel} · ${activeCase.salonLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Terracotta,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${rank.title} · ${session.casesSolved} Dava · İstinaf ${session.appealsAffirmed} Onama / ${session.appealsOverturned} Bozma",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("courthouse_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = InkNavy)
                    }
                }

                // Role Badge & Preparation Meter
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = InkNavy,
                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Balance, contentDescription = null, tint = BrassGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Rolün: ${session.role.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = BrassGold
                                )
                            }
                            Text(
                                text = "Hazırlık %${session.preparationScore} · ${session.discoveredContradictions} Çelişki",
                                style = MaterialTheme.typography.labelSmall,
                                color = ParchmentLight,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { session.preparationScore / 100f },
                            color = if (session.preparationScore >= 45) ModaSage else BrassGold,
                            trackColor = InkNavyDeep,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        CourtroomSeatingBench(
                            plaintiff = activeCase.plaintiff,
                            defendant = activeCase.defendant,
                            lawyerHired = session.lawyerHired,
                            activeSpeaker = session.activeSpeakerName,
                            role = session.role
                        )
                    }
                }

                // Docket Selector (Personal City-Linked Lawsuits + Istanbul Docket)
                if (session.docketCases.size > 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Günün Duruşma Listesi (Dosya Seç):",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = InkNavy
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            session.docketCases.forEach { docketCase ->
                                val selected = docketCase.id == activeCase.id
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        selected -> InkNavy
                                        docketCase.isPersonalPlayerCase -> Terracotta.copy(alpha = 0.14f)
                                        else -> SurfaceWhite
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            selected -> BrassGold
                                            docketCase.isPersonalPlayerCase -> Terracotta
                                            else -> ParchmentBorder
                                        }
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .heightIn(min = 48.dp)
                                        .clickable { onSelectCase(docketCase.id) }
                                        .testTag("courthouse_docket_${docketCase.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = if (docketCase.isPersonalPlayerCase) "★ Kişisel Dava · ${docketCase.scheduledTimeLabel}" else "${docketCase.category} · ${docketCase.scheduledTimeLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) BrassGold else if (docketCase.isPersonalPlayerCase) Terracotta else MarmaraTeal
                                        )
                                        Text(
                                            text = docketCase.title,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (selected) ParchmentLight else InkNavy,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 190.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Multi-Stage Trial Stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TrialStage.entries.forEach { stage ->
                        val active = session.trialStage == stage
                        val passed = stage.stepIndex < session.trialStage.stepIndex
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                active -> InkNavy
                                passed -> ModaSage.copy(alpha = 0.22f)
                                else -> SurfaceWhite
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    active -> BrassGold
                                    passed -> ModaSage
                                    else -> ParchmentBorder
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .clickable { onAdvanceStage(stage) }
                                .testTag("courthouse_stage_${stage.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "${stage.stepIndex}. ${stage.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) BrassGold else InkNavy,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Live Speaker / Clerk Transcript Banner
                if (!session.lastTestimonyReply.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MarmaraTeal.copy(alpha = 0.13f),
                        border = BorderStroke(1.dp, MarmaraTeal.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Rounded.RecordVoiceOver,
                                contentDescription = null,
                                tint = MarmaraTeal,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Zabıt · ${session.activeSpeakerName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MarmaraTeal
                                )
                                Text(
                                    text = session.lastTestimonyReply,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkNavy
                                )
                            }
                        }
                    }
                }

                // Stage-specific interactive panel
                when (session.trialStage) {
                    TrialStage.DOCKET_OPENING -> {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, ParchmentBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(activeCase.lawReference, style = MaterialTheme.typography.labelMedium, color = Terracotta, fontWeight = FontWeight.Bold)
                                    Text("Esas: ${activeCase.docketNumber}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                }
                                Text(activeCase.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkNavy)
                                Text("Davacı: ${activeCase.plaintiff}  •  Davalı: ${activeCase.defendant}", style = MaterialTheme.typography.labelMedium, color = MarmaraTeal)
                                Text(activeCase.summary, style = MaterialTheme.typography.bodyMedium, color = InkNavy)
                                Text(
                                    text = "Şehir Etkisi: ${activeCase.worldEffectHint}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontStyle = FontStyle.Italic,
                                    color = InkMuted
                                )
                            }
                        }

                        if (session.role != CourthouseRole.HAKIM && session.selectedChoice == null) {
                            if (session.lawyerHired) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ModaSage.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, ModaSage),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = ModaSage, modifier = Modifier.size(18.dp))
                                        Text(
                                            "Av. Selim Erdem duruşmada yanında (+20 Hazırlık & vekalet koruması)",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InkNavy
                                        )
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = onHireLawyer,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MarmaraTeal),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite, contentColor = MarmaraTeal),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("courthouse_hire_lawyer_button")
                                ) {
                                    Text(
                                        "Av. Selim Erdem'i Vekil Tut (${activeCase.lawyerRetainerCost} ₺ · +20 Hazırlık)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { onAdvanceStage(TrialStage.EVIDENCE_EXAM) },
                            colors = ButtonDefaults.buttonColors(containerColor = InkNavy, contentColor = ParchmentLight),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("courthouse_to_evidence_button")
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Duruşmayı Başlat → Delilleri İncele", fontWeight = FontWeight.Bold)
                        }
                    }

                    TrialStage.EVIDENCE_EXAM -> {
                        Text(
                            text = "Dosyadaki Delilleri Tek Tek İncele (${session.inspectedEvidenceIds.size}/${activeCase.evidenceItems.size}):",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = InkNavy
                        )
                        activeCase.evidenceItems.forEach { ev ->
                            val inspected = session.inspectedEvidenceIds.contains(ev.id)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (inspected && ev.isContradiction) BrassGold.copy(alpha = 0.16f) else SurfaceWhite,
                                border = BorderStroke(
                                    1.2.dp,
                                    when {
                                        inspected && ev.isContradiction -> Terracotta
                                        inspected -> ModaSage
                                        else -> ParchmentBorder
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clickable { onInspectEvidence(ev.id) }
                                    .testTag("courthouse_evidence_${ev.id}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(
                                                imageVector = if (inspected && ev.isContradiction) Icons.Rounded.WarningAmber else Icons.Rounded.Description,
                                                contentDescription = null,
                                                tint = if (inspected && ev.isContradiction) Terracotta else InkNavy,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(ev.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
                                        }
                                        Text(
                                            text = if (inspected) "İncelendi ✓" else "İncele (+${ev.weightPoints})",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (inspected) ModaSage else MarmaraTeal
                                        )
                                    }
                                    Text("${ev.documentType} · ${ev.summary}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                    if (inspected) {
                                        HorizontalDivider(color = ParchmentBorder)
                                        Text(
                                            text = ev.inspectionNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (ev.isContradiction) Terracotta else InkNavy
                                        )
                                    }
                                }
                            }
                        }
                        Button(
                            onClick = { onAdvanceStage(TrialStage.WITNESS_EXAM) },
                            colors = ButtonDefaults.buttonColors(containerColor = InkNavy, contentColor = ParchmentLight),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("courthouse_to_witness_button")
                        ) {
                            Icon(Icons.Rounded.QuestionAnswer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tanık & Taraf Sorgusuna Geç →", fontWeight = FontWeight.Bold)
                        }
                    }

                    TrialStage.WITNESS_EXAM -> {
                        Text(
                            text = "Kürsüdeki Tanıkları & Tarafları Sorgula:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = InkNavy
                        )
                        activeCase.witnesses.forEach { witness ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, ParchmentBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.Person, contentDescription = null, tint = MarmaraTeal, modifier = Modifier.size(18.dp))
                                        Column {
                                            Text(witness.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
                                            Text(witness.roleTitle, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                        }
                                    }
                                    Text(
                                        text = "İlk Beyan: “${witness.initialStatement}”",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = InkNavy
                                    )
                                    witness.questions.forEach { q ->
                                        val asked = session.askedQuestionIds.contains(q.id)
                                        OutlinedButton(
                                            onClick = { onAskQuestion(witness.name, q) },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, if (asked) ModaSage else InkNavy.copy(alpha = 0.55f)),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = if (asked) ModaSage.copy(alpha = 0.14f) else ParchmentLight,
                                                contentColor = InkNavy
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("courthouse_question_${q.id}")
                                        ) {
                                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                                                Text(
                                                    text = if (asked) "✓ Soruldu: ${q.prompt}" else "Soru Sor: ${q.prompt}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = InkNavy
                                                )
                                                if (asked) {
                                                    Text(
                                                        text = "Yanıt: ${q.answer}",
                                                        fontSize = 11.sp,
                                                        color = if (q.isBreakthrough) Terracotta else InkMuted
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Button(
                            onClick = { onAdvanceStage(TrialStage.VERDICT) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = InkNavyDeep),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("courthouse_to_verdict_button")
                        ) {
                            Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Karar Oturumuna Geç →", fontWeight = FontWeight.Bold)
                        }
                    }

                    TrialStage.VERDICT -> {
                        val feedback = session.verdictFeedback
                        val appeal = session.lastAppellateOutcome
                        if (feedback != null && session.selectedChoice != null) {
                            val outcomeColor = when (appeal) {
                                AppellateOutcome.ONANDI -> ModaSage
                                AppellateOutcome.KESINLESTI -> MarmaraTeal
                                AppellateOutcome.BOZULDU, null -> Terracotta
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = outcomeColor.copy(alpha = 0.14f),
                                border = BorderStroke(1.2.dp, outcomeColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = outcomeColor, modifier = Modifier.size(18.dp))
                                            Text("Duruşma Zaptı Mühürlendi", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
                                        }
                                        if (appeal != null) {
                                            Text(appeal.label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = outcomeColor)
                                        }
                                    }
                                    Text(
                                        text = "Hüküm: ${session.selectedChoice.label} (${session.selectedChoice.legalBasis.ifBlank { activeCase.lawReference }})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InkNavy
                                    )
                                    Text(feedback, style = MaterialTheme.typography.bodySmall, color = InkNavy)
                                    Button(
                                        onClick = onNextCase,
                                        colors = ButtonDefaults.buttonColors(containerColor = InkNavy),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("courthouse_next_case_button")
                                    ) {
                                        Text("Sıradaki Dava Dosyasını Aç", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = if (session.role == CourthouseRole.HAKIM) {
                                    "Kürsü Kararını Açıkla (Hazırlık %${session.preparationScore}):"
                                } else {
                                    "Mahkeme Talebini / Nihai Savunmanı Sun (Hazırlık %${session.preparationScore}):"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = InkNavy
                            )
                            activeCase.choices.forEach { choice ->
                                val roleMul = when (session.role) {
                                    CourthouseRole.HAKIM -> 1.0f
                                    CourthouseRole.DAVACI -> if (session.lawyerHired) 1.15f else 0.90f
                                    CourthouseRole.DAVALI -> if (session.lawyerHired) 1.05f else 0.80f
                                    CourthouseRole.DANISMAN -> if (session.lawyerHired) 0.72f else 0.58f
                                }
                                val displayReward = (choice.rewardMoney * roleMul).toLong().coerceAtLeast(350L)
                                OutlinedButton(
                                    onClick = { onSubmitVerdict(choice) },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.2.dp, InkNavy.copy(alpha = 0.65f)),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite, contentColor = InkNavy),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 64.dp)
                                        .testTag("court_choice_${choice.id}")
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(choice.label, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("~+${displayReward} ₺", fontWeight = FontWeight.Bold, color = ModaSage, fontSize = 12.sp)
                                        }
                                        Text(choice.summary, fontSize = 11.sp, color = InkMuted, maxLines = 2)
                                        if (choice.legalBasis.isNotBlank()) {
                                            Text("Dayanak: ${choice.legalBasis}", fontSize = 10.sp, color = MarmaraTeal, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Signed Minutes Archive Toggle (İmzalı Duruşma Zabıtları)
                if (session.minutesArchive.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { showArchive = !showArchive },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ParchmentBorder),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite, contentColor = InkNavy),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("courthouse_archive_toggle")
                    ) {
                        Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (showArchive) "Duruşma Zabıtlarını Gizle (${session.minutesArchive.size})"
                            else "İmzalı Duruşma Zabıtları (${session.minutesArchive.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (showArchive) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, ParchmentBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                session.minutesArchive.take(5).forEach { entry ->
                                    Column {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Gün ${entry.simDay} · ${entry.docketNumber}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = InkNavy)
                                            Text(entry.appellateOutcome.label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (entry.appellateOutcome == AppellateOutcome.BOZULDU) Terracotta else ModaSage)
                                        }
                                        Text("${entry.caseTitle} — ${entry.verdictLabel} (+${entry.netMoneyDelta} ₺)", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                    }
                                    HorizontalDivider(color = ParchmentBorder)
                                }
                            }
                        }
                    }
                }

                // Prenup / Marriage Property Separation Section (TMK m.242)
                if (profile.spouseName.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = InkNavy,
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Balance, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Text("Mal Ayrılığı Sözleşmesi (TMK m.242)", style = MaterialTheme.typography.titleSmall, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                                if (profile.prenupSigned) {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = "Onaylı", tint = ModaSage, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                text = "Kendi Varlığın: ${profile.money} ₺ · Eşin (${profile.spouseName}) Varlığı: ${profile.spouseMoney} ₺",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrassGold
                            )
                            if (profile.prenupSigned) {
                                Text(
                                    text = "Noter onaylı Mal Ayrılığı Sözleşmesi yürürlükte. Eşinin varlığı ve kendi birikimin birbirinden ayrı güvence altında.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF9DE6B8)
                                )
                            } else {
                                val feeText = if (isJudge) "Ücretsiz (Hakim)" else "650 ₺ Harç"
                                Button(
                                    onClick = onSignPrenup,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = InkNavyDeep),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("courthouse_sign_prenup_button")
                                ) {
                                    Text("Mal Ayrılığı Sözleşmesini İmzala ($feeText)", fontWeight = FontWeight.Bold)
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
private fun CourtroomSeatingBench(
    plaintiff: String,
    defendant: String,
    lawyerHired: Boolean,
    activeSpeaker: String,
    role: CourthouseRole
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        BenchSeatTile(
            seatLabel = "Hakim Kürsüsü",
            occupant = if (role == CourthouseRole.HAKIM) "Sen (Hakim)" else "Heyet Başkanı",
            highlighted = activeSpeaker.contains("Hakim", ignoreCase = true) || activeSpeaker.contains("Heyet", ignoreCase = true),
            modifier = Modifier.weight(1f)
        )
        BenchSeatTile(
            seatLabel = "Davacı",
            occupant = plaintiff,
            highlighted = activeSpeaker.contains(plaintiff.take(6), ignoreCase = true),
            modifier = Modifier.weight(1f)
        )
        BenchSeatTile(
            seatLabel = if (lawyerHired) "Av. Selim" else "Davalı",
            occupant = if (lawyerHired) "Vekil Hazır" else defendant,
            highlighted = lawyerHired && activeSpeaker.contains("Selim", ignoreCase = true),
            modifier = Modifier.weight(1f)
        )
        BenchSeatTile(
            seatLabel = "Zabıt Katibi",
            occupant = "Kayıt Aktif",
            highlighted = activeSpeaker.contains("Bilirkişi", ignoreCase = true) || activeSpeaker.contains("Zabıt", ignoreCase = true),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun BenchSeatTile(
    seatLabel: String,
    occupant: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (highlighted) BrassGold.copy(alpha = 0.24f) else InkNavyDeep.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, if (highlighted) BrassGold else BrassGold.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = seatLabel,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = BrassGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = occupant,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.5.sp,
                color = ParchmentLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun HospitalSheet(
    profile: PlayerProfile,
    onClose: () -> Unit,
    onTreatStandard: () -> Unit,
    onTreatVip: () -> Unit
) {
    BackHandler { onClose() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkNavyDeep.copy(alpha = 0.70f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, Color(0xFFD64545)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .testTag("hospital_sheet")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.LocalHospital, contentDescription = null, tint = Color(0xFFD64545), modifier = Modifier.size(26.dp))
                        Column {
                            Text("Moda Hastanesi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkNavy)
                            Text("Bütçe: ${profile.money} ₺ · Enerji %${profile.energy} · Hijyen %${profile.hygiene}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("hospital_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = InkNavy)
                    }
                }

                VenueServiceCard(
                    title = "Genel Doktor Muayenesi & Serum",
                    subtitle = "+48 Enerji, +30 Hijyen · Hızlı toparlanma",
                    priceLabel = "160 ₺",
                    btnColor = MarmaraTeal,
                    tag = "hospital_standard_btn",
                    onClick = onTreatStandard
                )
                VenueServiceCard(
                    title = "VIP Check-Up & Tam Yenilenme",
                    subtitle = "Açlık, Enerji ve Hijyen %100 doldurulur!",
                    priceLabel = "420 ₺",
                    btnColor = Color(0xFFD64545),
                    tag = "hospital_vip_btn",
                    onClick = onTreatVip
                )
            }
        }
    }
}

@Composable
fun PharmacySheet(
    profile: PlayerProfile,
    onClose: () -> Unit,
    onBuyItem: (String) -> Unit
) {
    BackHandler { onClose() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkNavyDeep.copy(alpha = 0.70f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, Color(0xFF2E8B57)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .testTag("pharmacy_sheet")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Medication, contentDescription = null, tint = Color(0xFF2E8B57), modifier = Modifier.size(26.dp))
                        Column {
                            Text("Moda Eczanesi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkNavy)
                            Text("Bütçe: ${profile.money} ₺ · Vitamin & bakım ürünleri", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("pharmacy_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = InkNavy)
                    }
                }

                VenueServiceCard(
                    title = "Yazar Multivitamin Kompleksi",
                    subtitle = "+34 Enerji, +18 İlham · Zihin açıklığı",
                    priceLabel = "110 ₺",
                    btnColor = Color(0xFF2E8B57),
                    tag = "pharmacy_vitamin_btn",
                    onClick = { onBuyItem("vitamin") }
                )
                VenueServiceCard(
                    title = "İstanbul Kolonya & Hijyen Seti",
                    subtitle = "Hijyen %100 yenilenir · Ferah kokulu",
                    priceLabel = "95 ₺",
                    btnColor = MarmaraTeal,
                    tag = "pharmacy_hygiene_btn",
                    onClick = { onBuyItem("hygiene_kit") }
                )
                VenueServiceCard(
                    title = "Bağışıklık & Enerji Şurubu",
                    subtitle = "+45 Enerji, +16 Açlık",
                    priceLabel = "145 ₺",
                    btnColor = Terracotta,
                    tag = "pharmacy_syrup_btn",
                    onClick = { onBuyItem("syrup") }
                )
            }
        }
    }
}

@Composable
fun CinemaSheet(
    profile: PlayerProfile,
    onClose: () -> Unit,
    onWatchMovie: (title: String, genre: String, buyPopcorn: Boolean) -> Unit
) {
    BackHandler { onClose() }
    var buyPopcorn by remember { mutableStateOf(true) }
    val movies = remember {
        listOf(
            Triple("Boğaz'da Son Vapur", "Romantik Dram", "20:00 Seansı"),
            Triple("Adliye Gölgesinde", "Polisiye & Hukuk", "21:15 Seansı"),
            Triple("Piksel Şövalyeleri", "Espor Belgeseli", "22:30 Seansı")
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkNavyDeep.copy(alpha = 0.72f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = InkNavyDeep,
            border = BorderStroke(1.5.dp, BrassGold),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .testTag("cinema_sheet")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Movie, contentDescription = null, tint = Color(0xFFE86F82), modifier = Modifier.size(26.dp))
                        Column {
                            Text("Moda Sineması", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ParchmentLight)
                            Text("Bütçe: ${profile.money} ₺ · +Eğlence & +28 İlham", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("cinema_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = buyPopcorn,
                        onCheckedChange = { buyPopcorn = it },
                        colors = CheckboxDefaults.colors(checkedColor = BrassGold, checkmarkColor = InkNavyDeep)
                    )
                    Text("Büyük boy patlamış mısır ekle (+65 ₺, +24 Açlık)", style = MaterialTheme.typography.bodySmall, color = ParchmentLight)
                }

                val ticketCost = 150L + if (buyPopcorn) 65L else 0L
                movies.forEach { (title, genre, timeLabel) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = InkNavy,
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ParchmentLight)
                                Text("$genre · $timeLabel", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                            }
                            Button(
                                onClick = { onWatchMovie(title, genre, buyPopcorn) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8F2438)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("cinema_watch_${title.take(6)}")
                            ) {
                                Text("İzle ($ticketCost₺)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VenueServiceCard(
    title: String,
    subtitle: String,
    priceLabel: String,
    btnColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = InkMuted)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = btnColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag(tag)
            ) {
                Text(priceLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}
