package com.example.data.police_si

import com.example.model.LawAct

object PoliceSiRegistry {
    val allSubjects: List<LawAct> = listOf(
        LawAct(
            id = "psi_bangla",
            shortCode = "Bangla",
            nameEn = "Bangla Language, Grammar & Composition",
            nameBn = "বাংলা ভাষা, ব্যাকরণ ও রচনাভিত্তিক MCQ",
            year = 0,
            marksWeight = 20
        ),
        LawAct(
            id = "psi_english",
            shortCode = "English",
            nameEn = "English Grammar, Vocabulary & Translation",
            nameBn = "ইংরেজি ব্যাকরণ, ভোকাবুলারি ও অনুবাদ MCQ",
            year = 0,
            marksWeight = 20
        ),
        LawAct(
            id = "psi_gk_math",
            shortCode = "GK & Math",
            nameEn = "General Knowledge, Math & Science",
            nameBn = "সাধারণ জ্ঞান, গণিত ও বিজ্ঞান",
            year = 0,
            marksWeight = 25
        ),
        LawAct(
            id = "psi_psychology",
            shortCode = "Psychology",
            nameEn = "Psychology, Analytical & IQ Test",
            nameBn = "মনস্তত্ত্ব ও বুদ্ধিমত্তা (IQ Test)",
            year = 0,
            marksWeight = 20
        ),
        LawAct(
            id = "psi_law",
            shortCode = "Police Law",
            nameEn = "Basic Law & Policing Knowledge",
            nameBn = "মৌলিক আইন ও পুলিশি জ্ঞান",
            year = 0,
            marksWeight = 15
        )
    )

    val allSubjectIds: Set<String> = allSubjects.map { it.id }.toSet()

    // Balanced 100-Mark / 60-Min Preset
    val mockDistribution: Map<String, Int> = mapOf(
        "psi_bangla" to 20,
        "psi_english" to 20,
        "psi_gk_math" to 25,
        "psi_psychology" to 20,
        "psi_law" to 15
    )

    fun findById(id: String): LawAct? = allSubjects.find { it.id == id }

    fun classifySubject(rawSubject: String, questionHint: String = ""): String {
        val hay = "$rawSubject $questionHint".lowercase()
        return when {
            rawSubject in allSubjectIds -> rawSubject
            hay.containsAny("law", "penal", "crpc", "evidence", "police act", "prb", "fir", "arrest", "cognizable", "আইন", "ফৌজদারি", "দণ্ডবিধি", "সাক্ষ্য", "পুলিশ") -> "psi_law"
            hay.containsAny("psych", "iq", "mental", "analogy", "series", "puzzle", "mirror", "blood relation", "direction", "মনস্তত্ত্ব", "বুদ্ধিমত্তা", "ধাঁধা", "সম্পর্ক") -> "psi_psychology"
            hay.containsAny("bangla", "bengali", "বাংলা", "সাহিত্য", "ব্যাকরণ", "বানান", "সন্ধি", "সমাস") -> "psi_bangla"
            hay.containsAny("english", "grammar", "vocabulary", "synonym", "antonym", "translation", "preposition", "idiom", "ইংরেজি") -> "psi_english"
            else -> "psi_gk_math"
        }
    }

    private fun String.containsAny(vararg needles: String): Boolean =
        needles.any { this.contains(it) }
}
