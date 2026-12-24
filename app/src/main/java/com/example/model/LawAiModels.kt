package com.example.model

enum class LawAiFilter {
    ALL,
    BOOKMARKS
}

data class LawActRef(
    val actName: String,
    val year: String = "",
    val section: String = "",
    val rule: String = ""
)

data class LawCaseRef(
    val caseName: String,
    val court: String = "",
    val citation: String = "",
    val ratio: String = ""
)

data class LawGroundingSource(
    val title: String,
    val url: String
)

data class LawAiAnswer(
    val directAnswer: String,
    val relevantActs: List<LawActRef> = emptyList(),
    val caseLaws: List<LawCaseRef> = emptyList(),
    val crossReferences: List<String> = emptyList(),
    val examTip: String = "",
    val groundingSources: List<LawGroundingSource> = emptyList(),
    val isBangla: Boolean = false,
    val modelUsed: String = "",
    val usedGrounding: Boolean = false
)

data class LawAiEntry(
    val id: String,
    val query: String,
    val timestampMillis: Long,
    val isBangla: Boolean,
    val answer: LawAiAnswer,
    val translatedAnswer: LawAiAnswer? = null,
    val showingTranslated: Boolean = false,
    val isBookmarked: Boolean = false,
    val generatedMcqsCount: Int = 0
) {
    val activeAnswer: LawAiAnswer
        get() = if (showingTranslated && translatedAnswer != null) translatedAnswer else answer

    fun toShareableText(): String {
        val a = activeAnswer
        val sb = StringBuilder()
        sb.appendLine("Q: $query")
        sb.appendLine()
        sb.appendLine(if (a.isBangla) "মূল উত্তর:" else "Direct Answer:")
        sb.appendLine(a.directAnswer)
        if (a.relevantActs.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine(if (a.isBangla) "সংশ্লিষ্ট আইন ও ধারা:" else "Relevant Acts & Sections:")
            a.relevantActs.forEach { ref ->
                val head = listOf(ref.actName, ref.year, ref.section).filter { it.isNotBlank() }.joinToString(" • ")
                sb.appendLine("- $head${if (ref.rule.isNotBlank()) ": ${ref.rule}" else ""}")
            }
        }
        if (a.caseLaws.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine(if (a.isBangla) "সংশ্লিষ্ট মামলা / নজির:" else "Related Case Laws & Precedents:")
            a.caseLaws.forEach { c ->
                val meta = listOf(c.court, c.citation).filter { it.isNotBlank() }.joinToString(" | ")
                sb.appendLine("- ${c.caseName}${if (meta.isNotBlank()) " ($meta)" else ""}${if (c.ratio.isNotBlank()) ": ${c.ratio}" else ""}")
            }
        }
        if (a.crossReferences.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine(if (a.isBangla) "সম্পর্কিত অন্যান্য আইন:" else "Cross-References & Related Laws:")
            a.crossReferences.forEach { sb.appendLine("- $it") }
        }
        if (a.examTip.isNotBlank()) {
            sb.appendLine()
            sb.appendLine(if (a.isBangla) "পরীক্ষার টিপস:" else "Bar Council / BJS Exam Tip:")
            sb.appendLine(a.examTip)
        }
        if (a.groundingSources.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine(if (a.isBangla) "উৎস:" else "Sources:")
            a.groundingSources.forEach { s -> sb.appendLine("- ${s.title}: ${s.url}") }
        }
        sb.appendLine()
        sb.appendLine("Note: For exam preparation and legal education only — not formal legal advice.")
        return sb.toString().trim()
    }
}

object LawAiQuickPrompts {
    data class Suggestion(val label: String, val query: String)

    val items: List<Suggestion> = listOf(
        Suggestion("CPC s.11 Res Judicata", "Explain Section 11 Res Judicata under the Code of Civil Procedure, 1908 (Bangladesh)."),
        Suggestion("CrPC s.167 Remand", "Explain Section 167 Police Remand under CrPC 1898 in Bangladesh including time limits."),
        Suggestion("Penal Code s.299 vs 300", "Compare Section 299 (Culpable Homicide) and Section 300 (Murder) of the Penal Code 1860 in Bangladesh."),
        Suggestion("Specific Relief s.42", "Explain Section 42 Declaratory Decree and its proviso under the Specific Relief Act, 1877 (Bangladesh)."),
        Suggestion("Anticipatory Bail s.498", "Explain Anticipatory Bail under Section 498 CrPC 1898 and guiding principles of the Supreme Court of Bangladesh."),
        Suggestion("তামাদি আইন ধারা ৫", "বাংলাদেশের তামাদি আইন, ১৯০৮-এর ধারা ৫ (বিলম্ব মার্জনা) বিস্তারিত ব্যাখ্যা করুন।")
    )
}
