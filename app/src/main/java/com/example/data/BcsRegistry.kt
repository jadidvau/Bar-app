package com.example.data

import com.example.data.bank.BankRegistry
import com.example.data.jobs.MoreJobsRegistry
import com.example.data.police_si.PoliceSiRegistry
import com.example.model.CustomJobTrack
import com.example.model.ExamTrack
import com.example.model.LawAct

object BcsRegistry {
    val allSubjects: List<LawAct> = listOf(
        LawAct(
            id = "bcs_bangla",
            shortCode = "Bangla",
            nameEn = "Bangla Language & Literature",
            nameBn = "বাংলা ভাষা ও সাহিত্য",
            year = 0,
            marksWeight = 35
        ),
        LawAct(
            id = "bcs_english",
            shortCode = "English",
            nameEn = "English Language & Literature",
            nameBn = "ইংরেজি ভাষা ও সাহিত্য",
            year = 0,
            marksWeight = 35
        ),
        LawAct(
            id = "bcs_bd_affairs",
            shortCode = "BD Affairs",
            nameEn = "Bangladesh Affairs",
            nameBn = "বাংলাদেশ বিষয়াবলি",
            year = 0,
            marksWeight = 30
        ),
        LawAct(
            id = "bcs_intl_affairs",
            shortCode = "Intl Affairs",
            nameEn = "International Affairs",
            nameBn = "আন্তর্জাতিক বিষয়াবলি",
            year = 0,
            marksWeight = 20
        ),
        LawAct(
            id = "bcs_geography",
            shortCode = "Geography",
            nameEn = "Geography, Environment & Disaster Management",
            nameBn = "ভূগোল, পরিবেশ ও দুর্যোগ ব্যবস্থাপনা",
            year = 0,
            marksWeight = 10
        ),
        LawAct(
            id = "bcs_science",
            shortCode = "Science",
            nameEn = "General Science",
            nameBn = "সাধারণ বিজ্ঞান",
            year = 0,
            marksWeight = 15
        ),
        LawAct(
            id = "bcs_ict",
            shortCode = "ICT",
            nameEn = "Computer & Information Technology",
            nameBn = "কম্পিউটার ও তথ্যপ্রযুক্তি",
            year = 0,
            marksWeight = 15
        ),
        LawAct(
            id = "bcs_math",
            shortCode = "Math",
            nameEn = "Mathematical Reasoning",
            nameBn = "গাণিতিক যুক্তি",
            year = 0,
            marksWeight = 15
        ),
        LawAct(
            id = "bcs_mental",
            shortCode = "Mental",
            nameEn = "Mental Ability",
            nameBn = "মানসিক দক্ষতা",
            year = 0,
            marksWeight = 15
        ),
        LawAct(
            id = "bcs_ethics",
            shortCode = "Ethics",
            nameEn = "Ethics, Values & Good Governance",
            nameBn = "নৈতিকতা, মূল্যবোধ ও সুশাসন",
            year = 0,
            marksWeight = 10
        )
    )

    val allSubjectIds: Set<String> = allSubjects.map { it.id }.toSet()

    fun findById(id: String): LawAct? = allSubjects.find { it.id == id }

    fun findUnitAnywhere(id: String, userCustomTracks: List<CustomJobTrack> = emptyList()): LawAct? =
        ActsRegistry.findById(id)
            ?: findById(id)
            ?: BankRegistry.findById(id)
            ?: PoliceSiRegistry.findById(id)
            ?: MoreJobsRegistry.findSubjectAnywhere(id, userCustomTracks)

    fun unitsForTrack(track: ExamTrack, customTrack: CustomJobTrack? = null): List<LawAct> = when (track) {
        ExamTrack.BAR_COUNCIL -> ActsRegistry.allActs
        ExamTrack.BCS_PRELIM -> allSubjects
        ExamTrack.BANK_JOB -> BankRegistry.allSubjects
        ExamTrack.POLICE_SI -> PoliceSiRegistry.allSubjects
        ExamTrack.CUSTOM_JOBS -> customTrack?.subjects ?: MoreJobsRegistry.templateTracks.first().subjects
    }

    fun classifySubject(rawSubject: String, questionHint: String = ""): String {
        val hay = "$rawSubject $questionHint".lowercase()
        return when {
            rawSubject in allSubjectIds -> rawSubject
            hay.containsAny("bangla", "bengali", "বাংলা", "সাহিত্য", "ব্যাকরণ", "রবীন্দ্র", "নজরুল", "চর্যাপদ") -> "bcs_bangla"
            hay.containsAny("english", "grammar", "vocabulary", "synonym", "antonym", "shakespeare", "ইংরেজি", "literature") &&
                !hay.containsAny("বাংলা", "bangla") -> "bcs_english"
            hay.containsAny("computer", "ict", "software", "hardware", "network", "database", "internet", "cyber", "কম্পিউটার", "তথ্যপ্রযুক্তি", "ইন্টারনেট") -> "bcs_ict"
            hay.containsAny("science", "physics", "chemistry", "biology", "vitamin", "blood", "acid", "বিজ্ঞান", "পদার্থ", "রসায়ন", "জীববিজ্ঞান") -> "bcs_science"
            hay.containsAny("geography", "environment", "disaster", "climate", "cyclone", "river", "ভূগোল", "পরিবেশ", "দুর্যোগ", "জলবায়ু") -> "bcs_geography"
            hay.containsAny("math", "algebra", "geometry", "trigonometry", "logarithm", "probability", "গণিত", "গাণিতিক", "শতকরা", "অনুপাত", "বীজগণিত") -> "bcs_math"
            hay.containsAny("mental", "reasoning", "iq", "puzzle", "mirror", "analogy", "মানসিক", "দক্ষতা", "ধাঁধা") -> "bcs_mental"
            hay.containsAny("ethics", "values", "governance", "integrity", "নৈতিকতা", "মূল্যবোধ", "সুশাসন") -> "bcs_ethics"
            hay.containsAny("international", "un ", "united nations", "nato", "world", "treaty", "capital", "আন্তর্জাতিক", "জাতিসংঘ", "বিশ্ব") -> "bcs_intl_affairs"
            hay.containsAny("bangladesh", "liberation", "constitution", "1971", "1952", "district", "সংবিধান", "মুক্তিযুদ্ধ", "বাংলাদেশ") -> "bcs_bd_affairs"
            else -> "bcs_bd_affairs"
        }
    }

    fun normalizeBatchLabel(raw: String, fileHint: String = ""): String {
        val candidate = raw.ifBlank { fileHint }.trim()
        val match = Regex("""\b([1-5]0|[1-4][0-9])(?:th|st|nd|rd)?\b""").find(candidate)
        if (match != null) {
            val n = match.groupValues[1].toIntOrNull() ?: return candidate
            return "${n}${ordinalSuffix(n)} BCS"
        }
        val bnMatch = Regex("""([১-৫][০-৯])""").find(candidate)
        if (bnMatch != null) {
            val enDigits = bnMatch.groupValues[1].map { ch ->
                when (ch) {
                    '০' -> '0'; '১' -> '1'; '২' -> '2'; '৩' -> '3'; '৪' -> '4'
                    '৫' -> '5'; '৬' -> '6'; '৭' -> '7'; '৮' -> '8'; '৯' -> '9'
                    else -> ch
                }
            }.joinToString("").toIntOrNull()
            if (enDigits != null && enDigits in 10..55) {
                return "${enDigits}${ordinalSuffix(enDigits)} BCS"
            }
        }
        val clean = candidate.lowercase()
        val looksRawFile = clean.contains("canonical") ||
            clean.contains("merged") ||
            clean.contains(".json") ||
            clean.contains(".csv") ||
            clean.contains("dataset") ||
            (candidate.count { it == '_' } >= 2 && !candidate.contains(' '))
        if (looksRawFile || candidate.isBlank()) {
            return "BCS Preliminary"
        }
        return candidate.take(24)
    }

    private fun ordinalSuffix(n: Int): String = when {
        n % 100 in 11..13 -> "th"
        n % 10 == 1 -> "st"
        n % 10 == 2 -> "nd"
        n % 10 == 3 -> "rd"
        else -> "th"
    }

    private fun String.containsAny(vararg needles: String): Boolean =
        needles.any { this.contains(it) }
}
