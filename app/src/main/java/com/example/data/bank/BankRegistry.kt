package com.example.data.bank

import com.example.model.BankCategory
import com.example.model.LawAct

object BankRegistry {
    val allSubjects: List<LawAct> = listOf(
        LawAct(
            id = "bank_bangla",
            shortCode = "Bangla",
            nameEn = "Bangla Language & Grammar",
            nameBn = "বাংলা ভাষা ও ব্যাকরণ",
            year = 0,
            marksWeight = 20
        ),
        LawAct(
            id = "bank_english",
            shortCode = "English",
            nameEn = "English Grammar, Vocabulary & Comprehension",
            nameBn = "ইংরেজি ব্যাকরণ, ভোকাবুলারি ও কম্প্রিহেনশন",
            year = 0,
            marksWeight = 20
        ),
        LawAct(
            id = "bank_math",
            shortCode = "Math",
            nameEn = "General Math & Quantitative Aptitude",
            nameBn = "সাধারণ গণিত ও Quantitative Aptitude",
            year = 0,
            marksWeight = 20
        ),
        LawAct(
            id = "bank_gk",
            shortCode = "GK & Bank",
            nameEn = "General Knowledge, Banking & Finance",
            nameBn = "সাধারণ জ্ঞান ও ব্যাংকিং/ফিন্যান্স",
            year = 0,
            marksWeight = 20
        ),
        LawAct(
            id = "bank_ict",
            shortCode = "ICT",
            nameEn = "Computer & Information Technology",
            nameBn = "কম্পিউটার ও তথ্যপ্রযুক্তি",
            year = 0,
            marksWeight = 10
        ),
        LawAct(
            id = "bank_analytical",
            shortCode = "Analytical",
            nameEn = "Analytical Skill & Mental Ability",
            nameBn = "Analytical Skill ও মানসিক দক্ষতা",
            year = 0,
            marksWeight = 10
        )
    )

    val allSubjectIds: Set<String> = allSubjects.map { it.id }.toSet()

    // Official 100-Mark Bank Mock distribution totaling exactly 100
    val mockDistribution: Map<String, Int> = mapOf(
        "bank_bangla" to 20,
        "bank_english" to 20,
        "bank_math" to 20,
        "bank_gk" to 20,
        "bank_ict" to 10,
        "bank_analytical" to 10
    )

    fun findById(id: String): LawAct? = allSubjects.find { it.id == id }

    fun classifySubject(rawSubject: String, questionHint: String = ""): String {
        val hay = "$rawSubject $questionHint".lowercase()
        return when {
            rawSubject in allSubjectIds -> rawSubject
            hay.containsAny("bangla", "bengali", "বাংলা", "ব্যাকরণ", "সমাস", "সন্ধি", "বানান", "বাগধারা", "কারক") -> "bank_bangla"
            hay.containsAny("english", "synonym", "antonym", "preposition", "idiom", "analogy", "grammar", "vocabulary", "comprehension", "ইংরেজি") -> "bank_english"
            hay.containsAny("math", "quantitative", "profit", "loss", "interest", "speed", "distance", "ratio", "percentage", "algebra", "geometry", "গণিত", "শতকরা", "সুদ", "অনুপাত", "লাভ") -> "bank_math"
            hay.containsAny("computer", "ict", "software", "hardware", "cpu", "ram", "rom", "sql", "database", "network", "protocol", "cyber", "excel", "কম্পিউটার", "তথ্যপ্রযুক্তি") -> "bank_ict"
            hay.containsAny("analytical", "puzzle", "critical", "reasoning", "sufficiency", "syllogism", "mental", "series", "ধাঁধা", "মানসিক", "যুক্তি") -> "bank_analytical"
            hay.containsAny("bank", "monetary", "repo", "treasury", "inflation", "gdp", "remittance", "swift", "basel", "lc ", "cheque", "fx", "central", "bangladesh", "international", "ব্যাংক", "মুদ্রানীতি", "বাজেট", "সাধারণ জ্ঞান") -> "bank_gk"
            else -> "bank_gk"
        }
    }

    fun classifyCategory(raw: String): String =
        BankCategory.fromId(raw)?.id ?: BankCategory.COMBINED_BANK.id

    private fun String.containsAny(vararg needles: String): Boolean =
        needles.any { this.contains(it) }
}
