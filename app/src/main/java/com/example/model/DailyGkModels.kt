package com.example.model

enum class DailyGkTab(val labelEn: String, val labelBn: String) {
    TODAY("Today", "আজকের GK"),
    ARCHIVE("Archive", "আর্কাইভ"),
    BOOKMARKS("Saved", "বুকমার্ক"),
    QUIZ("Quiz", "ডেইলি কুইজ")
}

enum class DailyGkCategory(val labelBn: String, val labelEn: String) {
    ALL("সব", "All"),
    BANGLADESH("বাংলাদেশ", "Bangladesh"),
    INTERNATIONAL("আন্তর্জাতিক", "International"),
    ECONOMY_BANK("অর্থনীতি ও ব্যাংক", "Economy & Bank"),
    LAW_JUDICIARY("আইন ও বিচার", "Law & Judiciary"),
    SCIENCE_TECH("বিজ্ঞান ও প্রযুক্তি", "Science & Tech"),
    SPORTS("খেলাধুলা", "Sports");

    companion object {
        fun fromRaw(raw: String): DailyGkCategory {
            val clean = raw.trim().lowercase()
            return when {
                clean.contains("আন্তর্জাতিক") || clean.contains("international") || clean.contains("world") -> INTERNATIONAL
                clean.contains("অর্থনীতি") || clean.contains("ব্যাংক") || clean.contains("econom") || clean.contains("bank") || clean.contains("business") -> ECONOMY_BANK
                clean.contains("আইন") || clean.contains("বিচার") || clean.contains("আদালত") || clean.contains("law") || clean.contains("court") || clean.contains("judic") -> LAW_JUDICIARY
                clean.contains("বিজ্ঞান") || clean.contains("প্রযুক্তি") || clean.contains("science") || clean.contains("tech") -> SCIENCE_TECH
                clean.contains("খেলা") || clean.contains("sport") || clean.contains("cricket") || clean.contains("football") -> SPORTS
                else -> BANGLADESH
            }
        }
    }
}

enum class DailyGkImportance(val labelEn: String, val labelBn: String) {
    HIGH("High", "গুরুত্বপূর্ণ"),
    MEDIUM("Medium", "মাঝারি");

    companion object {
        fun fromRaw(raw: String): DailyGkImportance =
            if (raw.trim().equals("high", ignoreCase = true) || raw.contains("গুরুত্ব")) HIGH else MEDIUM
    }
}

data class RawNewsHeadline(
    val title: String,
    val summary: String,
    val sourceName: String,
    val sourceUrl: String,
    val publishedAt: String
)

data class DailyGkArticle(
    val id: String,
    val dateKey: String,
    val headlineBn: String,
    val headlineEn: String = "",
    val summaryBn: String,
    val keyFactBn: String,
    val category: DailyGkCategory = DailyGkCategory.BANGLADESH,
    val importance: DailyGkImportance = DailyGkImportance.MEDIUM,
    val sourceName: String,
    val sourceUrl: String,
    val publishedAt: String = "",
    val isBookmarked: Boolean = false,
    val isAiCurated: Boolean = true
) {
    fun toShareableText(): String = buildString {
        appendLine("📰 $headlineBn")
        appendLine("🗓 তারিখ: $dateKey | ক্যাটাগরি: ${category.labelBn}")
        if (summaryBn.isNotBlank()) {
            appendLine()
            appendLine(summaryBn)
        }
        if (keyFactBn.isNotBlank()) {
            appendLine()
            appendLine("⭐ মনে রাখার তথ্য: $keyFactBn")
        }
        appendLine()
        appendLine("উৎস: $sourceName")
        if (sourceUrl.startsWith("http")) appendLine(sourceUrl)
    }.trim()
}

data class DailyGkQuizQuestion(
    val id: String,
    val dateKey: String,
    val questionBn: String,
    val optionsBn: List<String>,
    val correctIndex: Int,
    val explanationBn: String,
    val sourceName: String,
    val category: DailyGkCategory = DailyGkCategory.BANGLADESH
) {
    fun toMcqQuestion(targetTrack: ExamTrack = ExamTrack.BCS_PRELIM): McqQuestion {
        val safeOptions = if (optionsBn.size >= 4) optionsBn.take(4) else (optionsBn + List(4 - optionsBn.size) { "—" })
        val safeCorrect = correctIndex.coerceIn(0, 3)
        val actId = when (targetTrack) {
            ExamTrack.BANK_JOB -> "bank_gk"
            ExamTrack.BAR_COUNCIL -> "bar_1972"
            ExamTrack.POLICE_SI -> "psi_gk_math"
            else -> if (category == DailyGkCategory.INTERNATIONAL) "bcs_intl_affairs" else "bcs_bd_affairs"
        }
        val cleanSource = sourceName.ifBlank { "Daily GK" }
        val exp = buildString {
            if (explanationBn.isNotBlank()) append(explanationBn.trim())
            else append("দৈনিক সাম্প্রতিক GK ($dateKey) থেকে সংগৃহীত।")
            append(" (উৎস: $cleanSource)")
        }
        return McqQuestion(
            id = "${id}_${targetTrack.name.lowercase()}",
            actId = actId,
            topicEn = "Daily GK ($dateKey)",
            topicBn = "দৈনিক GK ($dateKey) • ${category.labelBn}",
            questionEn = questionBn,
            questionBn = questionBn,
            optionsEn = safeOptions,
            optionsBn = safeOptions,
            correctIndex = safeCorrect,
            reference = "$cleanSource • $dateKey",
            explanationEn = exp,
            explanationBn = exp,
            isCustom = true,
            track = targetTrack,
            bcsBatch = if (targetTrack == ExamTrack.BCS_PRELIM) "Daily GK $dateKey" else "",
            bankCategory = if (targetTrack == ExamTrack.BANK_JOB) BankCategory.COMBINED_BANK.id else "",
            examTag = "Daily GK • $dateKey"
        )
    }
}

data class DailyGkDayArchive(
    val dateKey: String,
    val lastUpdatedMillis: Long,
    val articles: List<DailyGkArticle>,
    val quizQuestions: List<DailyGkQuizQuestion>,
    val aiCurated: Boolean,
    val modelUsed: String = "",
    val sourcesFetched: List<String> = emptyList(),
    val quizAddedToBank: Boolean = false
)
