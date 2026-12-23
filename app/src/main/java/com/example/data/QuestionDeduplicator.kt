package com.example.data

import com.example.model.McqQuestion
import java.security.MessageDigest

object QuestionDeduplicator {
    private val stopWords = setOf(
        "the", "of", "in", "to", "a", "an", "is", "are", "was", "were", "be", "been", "by",
        "for", "on", "at", "from", "with", "under", "which", "what", "who", "when", "where",
        "how", "following", "according", "act", "code", "section", "order", "rule", "article",
        "bangladesh", "cpc", "crpc", "penal", "evidence", "limitation", "specific", "relief",
        "bar", "council", "1908", "1898", "1860", "1872", "1877", "1972", "does", "not", "or",
        "and", "that", "this", "it", "as", "if", "any", "such", "may", "shall", "can", "must"
    )

    fun normalize(text: String): String {
        return text.lowercase()
            .replace(Regex("""[^\p{L}\p{N}\s]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    fun fingerprint(text: String): String {
        val norm = normalize(text)
        val bytes = MessageDigest.getInstance("SHA-256").digest(norm.toByteArray(Charsets.UTF_8))
        return bytes.take(12).joinToString("") { "%02x".format(it) }
    }

    fun meaningfulTokens(text: String): Set<String> {
        return normalize(text)
            .split(" ")
            .filter { it.length >= 3 && it !in stopWords }
            .toSet()
    }

    fun jaccardSimilarity(tokensA: Set<String>, tokensB: Set<String>): Double {
        if (tokensA.isEmpty() || tokensB.isEmpty()) return 0.0
        val intersection = tokensA.intersect(tokensB).size.toDouble()
        val union = tokensA.union(tokensB).size.toDouble()
        return if (union == 0.0) 0.0 else intersection / union
    }

    fun isDuplicate(
        candidateText: String,
        existingFingerprints: Set<String>,
        existingTokenSets: List<Set<String>>,
        similarityThreshold: Double = 0.62
    ): Boolean {
        val fp = fingerprint(candidateText)
        if (fp in existingFingerprints) return true
        val candTokens = meaningfulTokens(candidateText)
        if (candTokens.size < 3) return false
        return existingTokenSets.any { jaccardSimilarity(candTokens, it) >= similarityThreshold }
    }

    fun filterUnique(
        candidates: List<McqQuestion>,
        existingQuestions: List<McqQuestion>,
        seenFingerprints: Set<String>
    ): List<McqQuestion> {
        val fps = seenFingerprints.toMutableSet()
        val tokenSets = mutableListOf<Set<String>>()
        existingQuestions.forEach { q ->
            fps.add(fingerprint(q.questionEn))
            tokenSets.add(meaningfulTokens(q.questionEn))
        }
        val accepted = mutableListOf<McqQuestion>()
        for (q in candidates) {
            if (!isDuplicate(q.questionEn, fps, tokenSets)) {
                fps.add(fingerprint(q.questionEn))
                tokenSets.add(meaningfulTokens(q.questionEn))
                accepted.add(q)
            }
        }
        return accepted
    }
}
