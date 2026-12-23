package com.example.data

import android.content.Context
import android.net.Uri
import com.example.model.ParsedMcqDraft
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

sealed class PdfExtractResult {
    data class Success(val rawText: String, val drafts: List<ParsedMcqDraft>) : PdfExtractResult()
    data class ScannedOrEmpty(val fileName: String) : PdfExtractResult()
    data class Error(val message: String) : PdfExtractResult()
}

object PdfExtractor {
    @Volatile
    private var initialized = false

    suspend fun extractFromUri(
        context: Context,
        uri: Uri,
        defaultActId: String,
        fileName: String
    ): PdfExtractResult = withContext(Dispatchers.IO) {
        try {
            if (!initialized) {
                PDFBoxResourceLoader.init(context.applicationContext)
                initialized = true
            }
            val input = context.contentResolver.openInputStream(uri)
                ?: return@withContext PdfExtractResult.Error("Unable to open the selected PDF file.")
            input.use { stream ->
                PDDocument.load(stream).use { document ->
                    val stripper = PDFTextStripper()
                    stripper.sortByPosition = true
                    val extracted = stripper.getText(document).orEmpty().trim()
                    val meaningfulChars = extracted.count { !it.isWhitespace() }
                    if (meaningfulChars < 30) {
                        return@withContext PdfExtractResult.ScannedOrEmpty(fileName)
                    }
                    val drafts = parseMcqBlocks(extracted, defaultActId)
                    PdfExtractResult.Success(rawText = extracted, drafts = drafts)
                }
            }
        } catch (t: Throwable) {
            PdfExtractResult.Error(t.localizedMessage ?: "Failed to read PDF document.")
        }
    }

    /**
     * Parses numbered MCQ blocks supporting English and Bangla markers:
     * 1. Question text...
     * A) / (A) / ক) option 1
     * B) / (B) / খ) option 2
     * C) / (C) / গ) option 3
     * D) / (D) / ঘ) option 4
     * Ans: / Answer: / উত্তর: B
     * Explanation: / ব্যাখ্যা: ...
     */
    fun parseMcqBlocks(rawText: String, defaultActId: String): List<ParsedMcqDraft> {
        val normalized = rawText
            .replace("\r\n", "\n")
            .replace("\r", "\n")
        val blockStartRegex = Regex("""(?m)^\s*(?:\d{1,4}|[০-৯]{1,4})\s*[.):]\s+""")
        val matches = blockStartRegex.findAll(normalized).toList()
        if (matches.isEmpty()) return emptyList()

        val drafts = mutableListOf<ParsedMcqDraft>()
        for (i in matches.indices) {
            val start = matches[i].range.last + 1
            val end = if (i + 1 < matches.size) matches[i + 1].range.first else normalized.length
            val block = normalized.substring(start, end).trim()
            if (block.length < 15) continue

            val draft = parseSingleBlock(block, defaultActId)
            if (draft != null) {
                drafts.add(draft)
            }
        }
        return drafts
    }

    private fun parseSingleBlock(block: String, defaultActId: String): ParsedMcqDraft? {
        val optRegex = Regex(
            """(?m)^\s*[\(\[]?([A-Da-dকখগঘ])[\)\].:]\s*(.+)$"""
        )
        val ansRegex = Regex(
            """(?im)(?:ans|answer|correct\s*answer|উত্তর)\s*[:\-–=]\s*[\(\[]?([A-Da-dকখগঘ1-4১-৪])[\)\]]?"""
        )
        val expRegex = Regex(
            """(?is)(?:explanation|exp|note|ব্যাখ্যা)\s*[:\-–]\s*(.+)$"""
        )
        val refRegex = Regex(
            """(?im)(?:ref|reference|sec|section|order|ধারা|আদেশ)\s*[:\-–]\s*([^\n]+)"""
        )

        val optionMatches = optRegex.findAll(block).toList()
        if (optionMatches.size < 4) return null

        val firstOptStart = optionMatches.first().range.first
        val questionText = block.substring(0, firstOptStart)
            .replace(Regex("""\s+"""), " ")
            .trim()
        if (questionText.length < 6) return null

        val options = MutableList(4) { "" }
        optionMatches.take(4).forEachIndexed { idx, m ->
            val rawLabel = m.groupValues[1].uppercase()
            val slot = when (rawLabel) {
                "A", "ক" -> 0
                "B", "খ" -> 1
                "C", "গ" -> 2
                "D", "ঘ" -> 3
                else -> idx
            }
            var value = m.groupValues[2].trim()
            // Strip inline answer/explanation if stuck on same line
            value = value.replace(Regex("""(?i)\s+(?:ans|answer|উত্তর)\s*[:\-–].*$"""), "").trim()
            options[slot] = value
        }
        if (options.any { it.isBlank() }) return null

        val ansMatch = ansRegex.find(block)
        val correctIndex = when (ansMatch?.groupValues?.get(1)?.uppercase()) {
            "A", "ক", "1", "১" -> 0
            "B", "খ", "2", "২" -> 1
            "C", "গ", "3", "৩" -> 2
            "D", "ঘ", "4", "৪" -> 3
            else -> 0
        }

        val expRaw = expRegex.find(block)?.groupValues?.get(1)?.trim()
            ?.replace(Regex("""\s+"""), " ")
            ?: ""
        val refRaw = refRegex.find(block)?.groupValues?.get(1)?.trim()
            ?.take(80)
            ?: "PDF Imported"

        return ParsedMcqDraft(
            id = "pdf_${UUID.randomUUID().toString().take(8)}",
            actId = defaultActId,
            topicEn = "PDF Imported",
            questionText = questionText,
            options = options,
            correctIndex = correctIndex,
            reference = refRaw,
            explanation = expRaw,
            selected = true
        )
    }
}
