package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.curriculum.ExamBank
import com.example.data.curriculum.ExamEvaluation
import com.example.data.curriculum.SectionScoreBreakdown
import com.example.data.model.ExamAttempt
import com.example.data.model.ExamBlueprint
import com.example.ui.theme.KintsugiGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ToriiVermilion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Model data sertifikat simulasi ujian resmi (JFT-Basic, JLPT N5-N1, SSW Tokutei Ginou).
 */
data class ExamCertificateSpec(
    val examType: String,
    val examTitle: String,
    val authorityHeaderJp: String,
    val authorityHeaderEn: String,
    val documentTitleJp: String,
    val documentTitleId: String,
    val levelOrFieldLabel: String,
    val registrationNumber: String,
    val certificateId: String,
    val examDateJp: String,
    val examDateId: String,
    val totalScore: Int,
    val maxScore: Int,
    val passingScore: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val passed: Boolean,
    val verdictJp: String,
    val verdictEn: String,
    val verdictExplanationId: String,
    val cefrBadge: String,
    val sectionBreakdowns: List<SectionScoreBreakdown>,
    val hankoKanjiTop: String,
    val hankoKanjiBottom: String
)

object ExamCertificateBuilder {

    fun fromLiveResult(
        blueprint: ExamBlueprint,
        evaluation: ExamEvaluation,
        durationSeconds: Int,
        timestampMillis: Long = System.currentTimeMillis()
    ): ExamCertificateSpec {
        return buildSpec(
            examType = blueprint.examType,
            examTitle = blueprint.title,
            totalScore = evaluation.totalScore,
            maxScore = evaluation.maxScore,
            passingScore = blueprint.passingScore,
            correctCount = evaluation.correctCount,
            totalQuestions = evaluation.totalQuestions,
            passed = evaluation.passed,
            cefrBadge = evaluation.cefrBadge ?: inferCefrBadge(blueprint.examType, evaluation.totalScore, evaluation.passed),
            sectionBreakdowns = evaluation.sectionBreakdowns,
            seedKey = "${blueprint.examType}_${evaluation.totalScore}_${evaluation.correctCount}_$durationSeconds",
            timestampMillis = timestampMillis
        )
    }

    fun fromHistoricalAttempt(attempt: ExamAttempt): ExamCertificateSpec {
        val blueprint = ExamBank.allExams.firstOrNull { it.examType == attempt.examType }
        val maxScore = attempt.maxScore.toInt().coerceAtLeast(1)
        val totalScore = attempt.score.toInt().coerceIn(0, maxScore)
        val passingScore = blueprint?.passingScore ?: ((maxScore * 75) / 100)
        val totalQ = attempt.totalQuestions.toInt().coerceAtLeast(1)
        val correctQ = attempt.correctCount.toInt().coerceIn(0, totalQ)
        val timestampMs = attempt.createdAt?.toDate()?.time ?: System.currentTimeMillis()

        val reconstructedSections = reconstructSectionsFromAttempt(
            blueprint = blueprint,
            totalScore = totalScore,
            maxScore = maxScore,
            correctCount = correctQ,
            totalQuestions = totalQ,
            passed = attempt.passed
        )

        return buildSpec(
            examType = attempt.examType,
            examTitle = attempt.examTitle.ifBlank { blueprint?.title ?: "Simulasi Ujian Jepang" },
            totalScore = totalScore,
            maxScore = maxScore,
            passingScore = passingScore,
            correctCount = correctQ,
            totalQuestions = totalQ,
            passed = attempt.passed,
            cefrBadge = inferCefrBadge(attempt.examType, totalScore, attempt.passed),
            sectionBreakdowns = reconstructedSections,
            seedKey = attempt.id.ifBlank { "${attempt.examType}_${attempt.score}_${attempt.durationSeconds}" },
            timestampMillis = timestampMs
        )
    }

    private fun reconstructSectionsFromAttempt(
        blueprint: ExamBlueprint?,
        totalScore: Int,
        maxScore: Int,
        correctCount: Int,
        totalQuestions: Int,
        passed: Boolean
    ): List<SectionScoreBreakdown> {
        val rules = blueprint?.sectionRules.orEmpty()
        if (rules.isEmpty()) {
            return listOf(
                SectionScoreBreakdown(
                    code = "TOTAL",
                    label = "Penilaian Keseluruhan (総合評価)",
                    correctCount = correctCount,
                    totalCount = totalQuestions,
                    scaledScore = totalScore,
                    maxScore = maxScore,
                    passingScore = (maxScore * 70) / 100,
                    passedSection = passed
                )
            )
        }
        val ratio = (totalScore.toFloat() / maxScore.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        val questionsPerSec = (totalQuestions / rules.size.coerceAtLeast(1)).coerceAtLeast(1)
        return rules.mapIndexed { idx, rule ->
            val secCorrect = (questionsPerSec * ratio).roundToInt().coerceIn(0, questionsPerSec)
            val secScore = if (idx == rules.lastIndex && rules.sumOf { it.maxScore } == maxScore) {
                (rule.maxScore * ratio).roundToInt().coerceIn(0, rule.maxScore)
            } else {
                (rule.maxScore * ratio).roundToInt().coerceIn(0, rule.maxScore)
            }
            SectionScoreBreakdown(
                code = rule.code,
                label = rule.label,
                correctCount = secCorrect,
                totalCount = questionsPerSec,
                scaledScore = secScore,
                maxScore = rule.maxScore,
                passingScore = rule.passingScore,
                passedSection = secScore >= rule.passingScore
            )
        }
    }

    private fun buildSpec(
        examType: String,
        examTitle: String,
        totalScore: Int,
        maxScore: Int,
        passingScore: Int,
        correctCount: Int,
        totalQuestions: Int,
        passed: Boolean,
        cefrBadge: String,
        sectionBreakdowns: List<SectionScoreBreakdown>,
        seedKey: String,
        timestampMillis: Long
    ): ExamCertificateSpec {
        val hashNum = abs(seedKey.hashCode()) % 90000 + 10000
        val dateObj = Date(timestampMillis)
        val dateJp = SimpleDateFormat("yyyy年MM月dd日", Locale.US).format(dateObj)
        val dateId = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(dateObj)
        val yearCode = SimpleDateFormat("yyMM", Locale.US).format(dateObj)

        val isJft = examType.startsWith("JFT")
        val isJlpt = examType.startsWith("JLPT")

        val authorityHeaderJp: String
        val authorityHeaderEn: String
        val documentTitleJp: String
        val documentTitleId: String
        val levelOrFieldLabel: String
        val regPrefix: String
        val verdictJp: String
        val verdictEn: String
        val verdictExplanationId: String
        val hankoTop: String
        val hankoBottom: String

        when {
            isJft -> {
                authorityHeaderJp = "独立行政法人国際交流基金（シミュレーション）"
                authorityHeaderEn = "THE JAPAN FOUNDATION • CBT ASSESSMENT SIMULATION"
                documentTitleJp = "国際交流基金日本語基礎テスト 判定結果通知書"
                documentTitleId = "Sertifikat Hasil Simulasi JFT-Basic (Notification of Assessment Results)"
                levelOrFieldLabel = "JFT-Basic • CEFR A2 (Syarat Bahasa Tokutei Ginou)"
                regPrefix = "JFT-ID"
                verdictJp = if (passed) "基準達成" else "基準未達成"
                verdictEn = if (passed) "MEETS A2 REQUIREMENT (PASSED)" else "BELOW A2 THRESHOLD"
                verdictExplanationId = if (passed) {
                    "Telah mencapai batas kelulusan resmi ≥ $passingScore/$maxScore poin (setara CEFR A2: mampu berkomunikasi dalam situasi harian & tempat kerja di Jepang)."
                } else {
                    "Skor saat ini $totalScore/$maxScore poin (batas kelulusan resmi JFT-Basic A2 adalah ≥ $passingScore poin)."
                }
                hankoTop = if (passed) "基準" else "受験"
                hankoBottom = if (passed) "達成" else "証明"
            }

            isJlpt -> {
                val jlptLevel = examType.removePrefix("JLPT_").ifBlank { "N5" }
                authorityHeaderJp = "日本国際教育支援協会 • 国際交流基金（模擬試験）"
                authorityHeaderEn = "JLPT • JAPANESE-LANGUAGE PROFICIENCY TEST SIMULATION"
                documentTitleJp = "日本語能力試験 合否結果通知書"
                documentTitleId = "Sertifikat Hasil & Rincian Nilai Simulasi JLPT $jlptLevel"
                levelOrFieldLabel = "認定レベル / Level: JLPT $jlptLevel"
                regPrefix = "JLPT-$jlptLevel"
                verdictJp = if (passed) "合 格" else "不合格"
                verdictEn = if (passed) "PASSED (CERTIFIED $jlptLevel)" else "NOT PASSED"
                verdictExplanationId = if (passed) {
                    "Memenuhi syarat nilai total (≥ $passingScore/$maxScore) dan melampaui batas nilai minimum (基準点) di seluruh seksi ujian JLPT $jlptLevel."
                } else {
                    "Belum memenuhi syarat kelulusan nilai total (≥ $passingScore/$maxScore) atau terdapat seksi di bawah batas minimum resmi."
                }
                hankoTop = if (passed) "合格" else "成績"
                hankoBottom = if (passed) "之印" else "通知"
            }

            else -> {
                val sectorLabel = examTitle.removePrefix("Simulasi SSW ").ifBlank { examTitle }
                authorityHeaderJp = "特定技能1号技能測定試験（模擬認定センター）"
                authorityHeaderEn = "SPECIFIED SKILLED WORKER (SSW) SKILL ASSESSMENT SIMULATION"
                documentTitleJp = "特定技能評価試験 合格証書・結果通知書"
                documentTitleId = "Sertifikat Hasil Uji Kompetensi SSW (Tokutei Ginou)"
                levelOrFieldLabel = "試験分野 / Bidang: $sectorLabel"
                regPrefix = "SSW-TG"
                verdictJp = if (passed) "合 格" else "不合格"
                verdictEn = if (passed) "PASSED • SSW QUALIFIED" else "NOT PASSED"
                verdictExplanationId = if (passed) {
                    "Dinyatakan LULUS standar kompetensi teknis & bahasa kerja bidang $sectorLabel (skor $totalScore/$maxScore, syarat ≥ $passingScore)."
                } else {
                    "Skor $totalScore/$maxScore belum mencapai batas lulus bidang $sectorLabel (syarat ≥ $passingScore)."
                }
                hankoTop = if (passed) "合格" else "技能"
                hankoBottom = if (passed) "証印" else "測定"
            }
        }

        return ExamCertificateSpec(
            examType = examType,
            examTitle = examTitle,
            authorityHeaderJp = authorityHeaderJp,
            authorityHeaderEn = authorityHeaderEn,
            documentTitleJp = documentTitleJp,
            documentTitleId = documentTitleId,
            levelOrFieldLabel = levelOrFieldLabel,
            registrationNumber = "$regPrefix-$yearCode-$hashNum",
            certificateId = "ND-CERT-$yearCode-${(hashNum * 7) % 89999 + 10000}",
            examDateJp = dateJp,
            examDateId = dateId,
            totalScore = totalScore,
            maxScore = maxScore,
            passingScore = passingScore,
            correctCount = correctCount,
            totalQuestions = totalQuestions,
            passed = passed,
            verdictJp = verdictJp,
            verdictEn = verdictEn,
            verdictExplanationId = verdictExplanationId,
            cefrBadge = cefrBadge,
            sectionBreakdowns = sectionBreakdowns,
            hankoKanjiTop = hankoTop,
            hankoKanjiBottom = hankoBottom
        )
    }

    private fun inferCefrBadge(examType: String, totalScore: Int, passed: Boolean): String {
        return when {
            examType.startsWith("JFT") -> if (passed || totalScore >= 200) "CEFR A2 (Standar Lulus)" else "Pra-A2 / A1"
            examType == "JLPT_N5" -> if (passed) "CEFR A1" else "Pra-A1"
            examType == "JLPT_N4" -> if (passed) "CEFR A2" else "CEFR A1"
            examType == "JLPT_N3" -> if (passed) "CEFR B1" else "CEFR A2"
            examType == "JLPT_N2" -> if (passed) "CEFR B2" else "CEFR B1"
            examType == "JLPT_N1" -> if (passed) "CEFR C1" else "CEFR B2"
            else -> if (passed) "Standar Kerja Tokutei Ginou (SSW-1)" else "Perlu Penguatan Teknis"
        }
    }

    fun formatShareableText(spec: ExamCertificateSpec, candidateName: String): String {
        val sb = StringBuilder()
        sb.appendLine("【${spec.documentTitleJp}】")
        sb.appendLine(spec.documentTitleId)
        sb.appendLine("━━━━━━━━━━━━━━━━━━━━")
        sb.appendLine("氏名 / Nama Peserta : $candidateName")
        sb.appendLine("受験番号 / No. Reg  : ${spec.registrationNumber}")
        sb.appendLine("試験日 / Tanggal    : ${spec.examDateJp} (${spec.examDateId})")
        sb.appendLine("試験区分 / Ujian    : ${spec.levelOrFieldLabel}")
        sb.appendLine("━━━━━━━━━━━━━━━━━━━━")
        sb.appendLine("判定結果 / Hasil    : ${spec.verdictJp} • ${spec.verdictEn}")
        sb.appendLine("総合得点 / Skor     : ${spec.totalScore} / ${spec.maxScore} (Batas Lulus: ${spec.passingScore})")
        sb.appendLine("参照レベル / Level  : ${spec.cefrBadge}")
        if (spec.sectionBreakdowns.isNotEmpty()) {
            sb.appendLine("────────────────────")
            sb.appendLine("Rincian Skor per Seksi:")
            spec.sectionBreakdowns.forEach { sec ->
                sb.appendLine("• ${sec.label}: ${sec.scaledScore}/${sec.maxScore} (Benar ${sec.correctCount}/${sec.totalCount})")
            }
        }
        sb.appendLine("━━━━━━━━━━━━━━━━━━━━")
        sb.appendLine("No. Sertifikat Simulasi: ${spec.certificateId}")
        sb.append("Diterbitkan oleh Otodidak Kuasai Bahasa Jepang (Nihongo Dojo CBT)")
        return sb.toString()
    }
}

@Composable
fun ExamCertificateDialog(
    spec: ExamCertificateSpec,
    initialCandidateName: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var candidateName by remember(initialCandidateName) {
        mutableStateOf(initialCandidateName.trim().ifEmpty { "Pelajar Nihongo" })
    }
    var isEditingName by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 18.dp)
                .testTag("exam_certificate_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Action Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = if (spec.passed) MatchaGreen else KintsugiGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Simulasi Sertifikat Resmi",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Format lembar hasil resmi Jepang (合否結果通知書)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = { isEditingName = !isEditingName },
                            modifier = Modifier.testTag("certificate_edit_name_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Ubah nama peserta di sertifikat"
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("certificate_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Tutup sertifikat"
                            )
                        }
                    }
                }
                SketchDivider()

                if (isEditingName) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = candidateName,
                                onValueChange = { if (it.length <= 60) candidateName = it },
                                label = { Text("Nama Peserta di Sertifikat (氏名)") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("certificate_candidate_name_input")
                            )
                            Button(
                                onClick = { isEditingName = false },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Selesai")
                            }
                        }
                    }
                    SketchDivider()
                }

                // Scrollable Official Certificate Paper
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OfficialJapaneseCertificatePaper(
                        spec = spec,
                        candidateName = candidateName
                    )
                }

                SketchDivider()
                // Bottom Share / Copy Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val text = ExamCertificateBuilder.formatShareableText(spec, candidateName)
                            copyCertificateToClipboard(context, text)
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("certificate_copy_button")
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Salin Sertifikat")
                    }
                    Button(
                        onClick = {
                            val text = ExamCertificateBuilder.formatShareableText(spec, candidateName)
                            shareCertificateText(context, text)
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("certificate_share_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bagikan")
                    }
                }
            }
        }
    }
}

@Composable
fun OfficialJapaneseCertificatePaper(
    spec: ExamCertificateSpec,
    candidateName: String,
    modifier: Modifier = Modifier
) {
    val paperBg = Color(0xFFFAF6EC)
    val inkDark = Color(0xFF1E1B18)
    val inkMuted = Color(0xFF5A534A)
    val borderGold = Color(0xFFB5892E)
    val passAccent = if (spec.passed) Color(0xFF1F6E43) else Color(0xFFB8332A)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(paperBg)
            .drawBehind {
                val strokeOuter = 2.6.dp.toPx()
                val strokeInner = 1.1.dp.toPx()
                val inset1 = 6.dp.toPx()
                val inset2 = 12.dp.toPx()

                // Outer frame (Sumi Ink)
                drawRect(
                    color = inkDark,
                    topLeft = Offset(inset1, inset1),
                    size = Size(size.width - inset1 * 2, size.height - inset1 * 2),
                    style = Stroke(width = strokeOuter)
                )
                // Inner ornamental frame (Kintsugi Gold)
                drawRect(
                    color = borderGold,
                    topLeft = Offset(inset2, inset2),
                    size = Size(size.width - inset2 * 2, size.height - inset2 * 2),
                    style = Stroke(width = strokeInner)
                )

                // Traditional Japanese corner Kaku-mon ornaments
                val cornerLen = 14.dp.toPx()
                val corners = listOf(
                    Offset(inset2, inset2) to Offset(1f, 1f),
                    Offset(size.width - inset2, inset2) to Offset(-1f, 1f),
                    Offset(inset2, size.height - inset2) to Offset(1f, -1f),
                    Offset(size.width - inset2, size.height - inset2) to Offset(-1f, -1f)
                )
                corners.forEach { (origin, dir) ->
                    drawRect(
                        color = borderGold,
                        topLeft = Offset(
                            if (dir.x > 0) origin.x else origin.x - cornerLen,
                            if (dir.y > 0) origin.y else origin.y - cornerLen
                        ),
                        size = Size(cornerLen, cornerLen),
                        style = Stroke(width = strokeInner * 1.2f)
                    )
                }
            }
            .padding(22.dp)
            .testTag("official_certificate_paper")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Official Issuing Organization & Watermark Header
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = spec.authorityHeaderJp,
                    style = MaterialTheme.typography.labelSmall,
                    color = inkMuted,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = spec.authorityHeaderEn,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFontFamily,
                        fontSize = 9.sp
                    ),
                    color = borderGold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = spec.documentTitleJp,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    ),
                    color = inkDark,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = spec.documentTitleId,
                    style = MaterialTheme.typography.bodySmall,
                    color = inkMuted,
                    textAlign = TextAlign.Center
                )
            }

            // Gold rule divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(borderGold.copy(alpha = 0.7f))
            )

            // 2. Candidate Identity & Registration Table (受験者情報)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, inkDark.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .background(Color(0xFFF4EFE0), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                CertificateInfoRow(
                    labelJp = "氏 名",
                    labelId = "Nama Peserta",
                    value = candidateName.uppercase(),
                    valueBold = true,
                    inkDark = inkDark,
                    inkMuted = inkMuted
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.8.dp)
                        .background(inkDark.copy(alpha = 0.15f))
                )
                CertificateInfoRow(
                    labelJp = "受験番号",
                    labelId = "No. Registrasi",
                    value = spec.registrationNumber,
                    mono = true,
                    inkDark = inkDark,
                    inkMuted = inkMuted
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.8.dp)
                        .background(inkDark.copy(alpha = 0.15f))
                )
                CertificateInfoRow(
                    labelJp = "試 験 日",
                    labelId = "Tanggal Ujian",
                    value = "${spec.examDateJp} (${spec.examDateId})",
                    inkDark = inkDark,
                    inkMuted = inkMuted
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.8.dp)
                        .background(inkDark.copy(alpha = 0.15f))
                )
                CertificateInfoRow(
                    labelJp = "試験区分",
                    labelId = "Kategori & Level",
                    value = spec.levelOrFieldLabel,
                    inkDark = inkDark,
                    inkMuted = inkMuted
                )
            }

            // 3. Official Assessment Result & Total Score Box (判定結果・総合得点)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.6.dp, passAccent, RoundedCornerShape(10.dp))
                    .background(passAccent.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "合否・判定結果 / ASSESSMENT RESULT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp
                            ),
                            color = inkMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = spec.verdictJp,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = passAccent
                        )
                        Text(
                            text = spec.verdictEn,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = passAccent
                        )
                    }

                    // Score Box on Right
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .border(1.2.dp, inkDark.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .background(paperBg, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "総合得点 / TOTAL SCORE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontSize = 9.sp
                            ),
                            color = inkMuted
                        )
                        Text(
                            text = "${spec.totalScore} / ${spec.maxScore}",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = inkDark
                        )
                        Text(
                            text = "基準点 (Min. Lulus): ${spec.passingScore}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp
                            ),
                            color = inkMuted
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = borderGold.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, borderGold)
                    ) {
                        Text(
                            text = "参照枠: ${spec.cefrBadge}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = inkDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "Jawaban Benar: ${spec.correctCount}/${spec.totalQuestions} Soal",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = inkMuted
                    )
                }

                Text(
                    text = spec.verdictExplanationId,
                    style = MaterialTheme.typography.bodySmall,
                    color = inkDark
                )
            }

            // 4. Section Score Breakdown Table (パート別・得点区分別得点)
            if (spec.sectionBreakdowns.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, inkDark.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                        .background(Color(0xFFF6F1E3), RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "得点区分別成績 • RINCIAN SKOR PER SEKSI",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = inkDark
                        )
                        Text(
                            text = "SKOR / MAKS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp
                            ),
                            color = inkMuted
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(inkDark.copy(alpha = 0.25f))
                    )

                    spec.sectionBreakdowns.forEachIndexed { idx, sec ->
                        val ratio = (sec.scaledScore.toFloat() / sec.maxScore.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        val pct = (ratio * 100).roundToInt()
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sec.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = inkDark
                                    )
                                    Text(
                                        text = if (sec.passingScore > 0) {
                                            "Benar ${sec.correctCount}/${sec.totalCount} • Batas minimum seksi ≥ ${sec.passingScore}"
                                        } else {
                                            "Benar ${sec.correctCount}/${sec.totalCount} soal ($pct%)"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = inkMuted
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${sec.scaledScore} / ${sec.maxScore}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (sec.passedSection) Color(0xFF1F6E43) else Color(0xFFB8332A)
                                )
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = if (sec.passedSection) Color(0xFF1F6E43) else Color(0xFFB8332A),
                                trackColor = inkDark.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                        if (idx < spec.sectionBreakdowns.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(0.7.dp)
                                    .background(inkDark.copy(alpha = 0.12f))
                            )
                        }
                    }
                }
            }

            // 5. Official Statement & Traditional Red Hanko Seal (証明文・印章)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "上記の者は、日本語道場CBT模擬試験において頭書の成績を収めたことを証明します。",
                        style = MaterialTheme.typography.labelSmall,
                        color = inkMuted,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "No. Dokumen: ${spec.certificateId}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp
                        ),
                        color = inkDark
                    )
                    // Verification barcode matrix drawn cleanly in Canvas
                    VerificationCodeStrip(
                        codeSeed = spec.certificateId,
                        inkColor = inkDark,
                        modifier = Modifier
                            .width(136.dp)
                            .height(22.dp)
                    )
                    Text(
                        text = "*Sertifikat simulasi latihan CBT untuk persiapan ujian resmi.",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = inkMuted
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Traditional Red Hanko Stamp (印鑑 / 角印)
                TraditionalHankoSeal(
                    topKanji = spec.hankoKanjiTop,
                    bottomKanji = spec.hankoKanjiBottom,
                    isPassed = spec.passed
                )
            }
        }
    }
}

@Composable
private fun CertificateInfoRow(
    labelJp: String,
    labelId: String,
    value: String,
    valueBold: Boolean = false,
    mono: Boolean = false,
    inkDark: Color,
    inkMuted: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.width(118.dp)) {
            Text(
                text = labelJp,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = inkDark
            )
            Text(
                text = labelId,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = inkMuted
            )
        }
        Text(
            text = value,
            style = if (mono) {
                MaterialTheme.typography.bodySmall.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            } else {
                MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (valueBold) FontWeight.ExtraBold else FontWeight.SemiBold
                )
            },
            color = inkDark,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TraditionalHankoSeal(
    topKanji: String,
    bottomKanji: String,
    isPassed: Boolean
) {
    val sealRed = if (isPassed) ToriiVermilion else Color(0xFF9E3B33)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(68.dp)
            .drawBehind {
                val outerStroke = 2.4.dp.toPx()
                val innerStroke = 1.dp.toPx()
                val pad = 3.dp.toPx()
                val innerPad = 6.5.dp.toPx()
                drawRect(
                    color = sealRed,
                    topLeft = Offset(pad, pad),
                    size = Size(size.width - pad * 2, size.height - pad * 2),
                    style = Stroke(width = outerStroke)
                )
                drawRect(
                    color = sealRed.copy(alpha = 0.75f),
                    topLeft = Offset(innerPad, innerPad),
                    size = Size(size.width - innerPad * 2, size.height - innerPad * 2),
                    style = Stroke(width = innerStroke)
                )
            }
            .padding(6.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = topKanji,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = sealRed,
                lineHeight = 16.sp
            )
            Text(
                text = bottomKanji,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = sealRed,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun VerificationCodeStrip(
    codeSeed: String,
    inkColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barCount = 34
        val step = size.width / barCount
        for (i in 0 until barCount) {
            val ch = codeSeed[i % codeSeed.length].code
            val thick = ((ch + i * 7) % 3) + 1
            val barW = (step * (0.32f * thick)).coerceAtMost(step * 0.82f)
            val x = i * step
            drawRect(
                color = inkColor.copy(alpha = 0.78f),
                topLeft = Offset(x, 0f),
                size = Size(barW, size.height)
            )
        }
    }
}

private fun copyCertificateToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("Sertifikat Simulasi Ujian Jepang", text))
    Toast.makeText(context, "Rincian sertifikat disalin ke papan klip", Toast.LENGTH_SHORT).show()
}

private fun shareCertificateText(context: Context, text: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Sertifikat Hasil Simulasi Ujian Bahasa Jepang")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan Sertifikat Hasil Ujian"))
    }
}
