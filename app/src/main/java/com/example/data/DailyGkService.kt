package com.example.data

import com.example.model.AiProviderConfig
import com.example.model.DailyGkArticle
import com.example.model.DailyGkCategory
import com.example.model.DailyGkDayArchive
import com.example.model.DailyGkImportance
import com.example.model.DailyGkQuizQuestion
import com.example.model.RawNewsHeadline
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed class DailyGkFetchResult {
    data class Success(
        val archive: DailyGkDayArchive,
        val missingAiKey: Boolean = false,
        val aiFallbackWarning: String? = null
    ) : DailyGkFetchResult()

    data class Failure(val message: String) : DailyGkFetchResult()
}

object DailyGkService {

    private data class NewsFeedSource(
        val name: String,
        val rssUrl: String
    )

    private val sources = listOf(
        NewsFeedSource("Prothom Alo", "https://www.prothomalo.com/feed/"),
        NewsFeedSource("BBC Bangla", "https://feeds.bbci.co.uk/bengali/rss.xml"),
        NewsFeedSource("The Daily Star", "https://www.thedailystar.net/frontpage/rss.xml"),
        NewsFeedSource("Dhaka Tribune", "https://www.dhakatribune.com/feed/")
    )

    private const val MAX_ITEMS_PER_FEED = 16
    private const val MAX_HEADLINES_FOR_AI = 38

    fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))

    suspend fun fetchAndCurateTodayGk(
        config: AiProviderConfig,
        existingDateKey: String = todayDateKey(),
        onStatusUpdate: ((String) -> Unit)? = null
    ): DailyGkFetchResult = withContext(Dispatchers.IO) {
        onStatusUpdate?.invoke("Fetching headlines from Bangladeshi news portals...")

        val fetchedLists = coroutineScope {
            sources.map { source ->
                async {
                    source.name to fetchSingleFeedWithFallback(source)
                }
            }.awaitAll()
        }

        val activeSources = fetchedLists.filter { it.second.isNotEmpty() }.map { it.first }
        val allRaw = fetchedLists.flatMap { it.second }
        if (allRaw.isEmpty()) {
            return@withContext DailyGkFetchResult.Failure(
                "Could not reach news portals. Check your internet connection and tap Refresh."
            )
        }

        val deduped = deduplicateHeadlines(allRaw).take(MAX_HEADLINES_FOR_AI)
        val now = System.currentTimeMillis()

        // If no AI API key is configured, return raw headlines gracefully
        if (!config.hasAnyKey) {
            val rawArticles = deduped.take(15).mapIndexed { idx, h ->
                DailyGkArticle(
                    id = "gk_${existingDateKey}_raw_${idx}_${UUID.randomUUID().toString().take(6)}",
                    dateKey = existingDateKey,
                    headlineBn = h.title,
                    headlineEn = h.title,
                    summaryBn = h.summary.ifBlank { "${h.sourceName} থেকে সংগৃহীত সাম্প্রতিক সংবাদ।" },
                    keyFactBn = "উৎস: ${h.sourceName} — AI সারাংশ ও কুইজের জন্য Settings-এ একটি ফ্রি API key যোগ করুন।",
                    category = inferCategoryFromText("${h.title} ${h.summary}"),
                    importance = DailyGkImportance.MEDIUM,
                    sourceName = h.sourceName,
                    sourceUrl = h.sourceUrl,
                    publishedAt = h.publishedAt,
                    isAiCurated = false
                )
            }
            return@withContext DailyGkFetchResult.Success(
                archive = DailyGkDayArchive(
                    dateKey = existingDateKey,
                    lastUpdatedMillis = now,
                    articles = rawArticles,
                    quizQuestions = emptyList(),
                    aiCurated = false,
                    modelUsed = "",
                    sourcesFetched = activeSources
                ),
                missingAiKey = true
            )
        }

        onStatusUpdate?.invoke("Curating Bangla GK & Daily Quiz with AI...")

        val digest = buildString {
            deduped.forEachIndexed { i, h ->
                appendLine("[${i + 1}] Source: ${h.sourceName}")
                appendLine("Title: ${h.title}")
                if (h.summary.isNotBlank()) appendLine("Summary: ${h.summary.take(260)}")
                if (h.sourceUrl.isNotBlank()) appendLine("URL: ${h.sourceUrl}")
                if (h.publishedAt.isNotBlank()) appendLine("Published: ${h.publishedAt}")
                appendLine()
            }
        }

        val systemPrompt = """
You are an expert Bangladesh competitive exam Current Affairs & GK editor (BCS Preliminary, Bangladesh Bank / Combined Bank, Bar Council, and Govt Jobs).
From the provided real news headlines, filter out gossip, lifestyle fluff, ads, and trivial entertainment.
Select the 10–15 most exam-important stories and rewrite them strictly in clear, natural, accurate **Bangla**.
Then generate 6–10 **Daily GK MCQs in Bangla** grounded STRICTLY in those selected stories.
Return ONLY valid JSON matching the requested schema (no markdown fences, no commentary).
""".trimIndent()

        val userPrompt = """
TODAY'S DATE: $existingDateKey
NEWS HEADLINES FROM BANGLADESHI & INTERNATIONAL PORTALS:
$digest

Return ONLY valid JSON object:
{
  "articles": [
    {
      "headlineBn": "Natural, crisp Bangla news headline",
      "headlineEn": "Optional short English headline",
      "summaryBn": "2-3 clear sentences in Bangla summarizing the exact facts of the news.",
      "keyFactBn": "One-line exam-ready fact/date/number/person/law to memorize in Bangla.",
      "category": "One of: বাংলাদেশ | আন্তর্জাতিক | অর্থনীতি ও ব্যাংক | আইন ও বিচার | বিজ্ঞান ও প্রযুক্তি | খেলাধুলা",
      "importance": "High or Medium",
      "sourceName": "Exact source portal name from the input",
      "sourceUrl": "Exact article URL from the input"
    }
  ],
  "quizQuestions": [
    {
      "questionBn": "Exam-ready MCQ question in Bangla strictly grounded in today's news above",
      "optionsBn": ["Option 1", "Option 2", "Option 3", "Option 4"],
      "correctIndex": 0,
      "explanationBn": "Clear 2-3 sentence Bangla explanation of why this answer is correct.",
      "sourceName": "Exact source portal name",
      "category": "One of: বাংলাদেশ | আন্তর্জাতিক | অর্থনীতি ও ব্যাংক | আইন ও বিচার | বিজ্ঞান ও প্রযুক্তি | খেলাধুলা"
    }
  ]
}
RULES:
- Every fact, number, person, and URL MUST come directly from the headlines above. Never invent URLs or fake facts.
- Aim for 10-15 articles and 6-10 MCQs.
- Ensure every MCQ has exactly 4 distinct Bangla options and a valid correctIndex (0..3).
""".trimIndent()

        val aiResp = AiProviderRouter.generate(
            config = config,
            systemPrompt = systemPrompt,
            userPrompt = userPrompt,
            temperature = 0.25,
            maxOutputTokens = 6144,
            expectJson = true,
            jsonSchema = null,
            tryGoogleGrounding = false,
            readTimeoutMs = 65_000,
            onStatusUpdate = onStatusUpdate
        )

        when (aiResp) {
            is AiRawResult.Ok -> {
                val parsed = parseAiCuratedPayload(
                    rawText = aiResp.text,
                    dateKey = existingDateKey,
                    fallbackHeadlines = deduped
                )
                if (parsed.first.isEmpty()) {
                    // Fallback gracefully to raw headlines if AI returned unexpected empty JSON
                    val rawFallback = buildRawFallbackArticles(existingDateKey, deduped)
                    DailyGkFetchResult.Success(
                        archive = DailyGkDayArchive(
                            dateKey = existingDateKey,
                            lastUpdatedMillis = now,
                            articles = rawFallback,
                            quizQuestions = emptyList(),
                            aiCurated = false,
                            modelUsed = "",
                            sourcesFetched = activeSources
                        ),
                        aiFallbackWarning = "AI could not structure today's GK. Showing raw headlines."
                    )
                } else {
                    DailyGkFetchResult.Success(
                        archive = DailyGkDayArchive(
                            dateKey = existingDateKey,
                            lastUpdatedMillis = now,
                            articles = parsed.first,
                            quizQuestions = parsed.second,
                            aiCurated = true,
                            modelUsed = "${aiResp.provider.shortEn} • ${aiResp.modelUsed}",
                            sourcesFetched = activeSources
                        )
                    )
                }
            }
            is AiRawResult.Fail -> {
                val rawFallback = buildRawFallbackArticles(existingDateKey, deduped)
                DailyGkFetchResult.Success(
                    archive = DailyGkDayArchive(
                        dateKey = existingDateKey,
                        lastUpdatedMillis = now,
                        articles = rawFallback,
                        quizQuestions = emptyList(),
                        aiCurated = false,
                        modelUsed = "",
                        sourcesFetched = activeSources
                    ),
                    missingAiKey = aiResp.isMissingKey,
                    aiFallbackWarning = aiResp.message
                )
            }
        }
    }

    private fun buildRawFallbackArticles(
        dateKey: String,
        headlines: List<RawNewsHeadline>
    ): List<DailyGkArticle> = headlines.take(15).mapIndexed { idx, h ->
        DailyGkArticle(
            id = "gk_${dateKey}_raw_${idx}_${UUID.randomUUID().toString().take(6)}",
            dateKey = dateKey,
            headlineBn = h.title,
            headlineEn = h.title,
            summaryBn = h.summary.ifBlank { "${h.sourceName} থেকে সংগৃহীত সাম্প্রতিক সংবাদ।" },
            keyFactBn = "উৎস: ${h.sourceName}",
            category = inferCategoryFromText("${h.title} ${h.summary}"),
            importance = DailyGkImportance.MEDIUM,
            sourceName = h.sourceName,
            sourceUrl = h.sourceUrl,
            publishedAt = h.publishedAt,
            isAiCurated = false
        )
    }

    private fun fetchSingleFeedWithFallback(source: NewsFeedSource): List<RawNewsHeadline> {
        // 1. Direct RSS/Atom XML fetch (native Android has zero CORS restriction!)
        val direct = runCatching { fetchDirectRss(source) }.getOrDefault(emptyList())
        if (direct.isNotEmpty()) return direct.take(MAX_ITEMS_PER_FEED)

        // 2. Fallback: CORS-safe rss2json bridge
        val bridged = runCatching { fetchViaRss2Json(source) }.getOrDefault(emptyList())
        return bridged.take(MAX_ITEMS_PER_FEED)
    }

    private fun fetchDirectRss(source: NewsFeedSource): List<RawNewsHeadline> {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(source.rssUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 9_000
                readTimeout = 11_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) BD-Bar-Council-Prep/${AppVersion.APP_VERSION}")
                setRequestProperty("Accept", "application/rss+xml,application/atom+xml,application/xml,text/xml,*/*")
            }
            if (conn.responseCode !in 200..299) return emptyList()
            val xml = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            parseRssOrAtomXml(xml, source.name)
        } finally {
            conn?.disconnect()
        }
    }

    private fun fetchViaRss2Json(source: NewsFeedSource): List<RawNewsHeadline> {
        val encoded = URLEncoder.encode(source.rssUrl, "UTF-8")
        val bridgeUrl = "https://api.rss2json.com/v1/api.json?rss_url=$encoded"
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(bridgeUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 9_000
                readTimeout = 11_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "BD-Bar-Council-Prep/${AppVersion.APP_VERSION}")
            }
            if (conn.responseCode !in 200..299) return emptyList()
            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            val obj = JSONObject(body)
            val items = obj.optJSONArray("items") ?: return emptyList()
            val out = mutableListOf<RawNewsHeadline>()
            for (i in 0 until items.length()) {
                val it = items.optJSONObject(i) ?: continue
                val title = stripHtml(it.optString("title", "")).trim()
                val link = it.optString("link", "").trim()
                if (title.isBlank()) continue
                val rawDesc = it.optString("description", "").ifBlank { it.optString("content", "") }
                out.add(
                    RawNewsHeadline(
                        title = title,
                        summary = stripHtml(rawDesc).take(320),
                        sourceName = source.name,
                        sourceUrl = link,
                        publishedAt = it.optString("pubDate", "").trim()
                    )
                )
            }
            out
        } finally {
            conn?.disconnect()
        }
    }

    private fun parseRssOrAtomXml(xml: String, sourceName: String): List<RawNewsHeadline> {
        val out = mutableListOf<RawNewsHeadline>()
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        var inItem = false
        var title = ""
        var summary = ""
        var link = ""
        var pubDate = ""

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && out.size < MAX_ITEMS_PER_FEED) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.lowercase()
                    if (tag == "item" || tag == "entry") {
                        inItem = true
                        title = ""
                        summary = ""
                        link = ""
                        pubDate = ""
                    } else if (inItem) {
                        when (tag) {
                            "title" -> title = runCatching { stripHtml(parser.nextText()) }.getOrDefault("")
                            "description", "summary", "content:encoded" -> {
                                val txt = runCatching { stripHtml(parser.nextText()) }.getOrDefault("")
                                if (txt.length > summary.length) summary = txt.take(320)
                            }
                            "link" -> {
                                val href = parser.getAttributeValue(null, "href")
                                if (!href.isNullOrBlank()) {
                                    link = href.trim()
                                } else {
                                    val txt = runCatching { parser.nextText().trim() }.getOrDefault("")
                                    if (txt.startsWith("http")) link = txt
                                }
                            }
                            "pubdate", "published", "updated" -> {
                                if (pubDate.isBlank()) {
                                    pubDate = runCatching { parser.nextText().trim() }.getOrDefault("")
                                }
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name.lowercase()
                    if ((tag == "item" || tag == "entry") && inItem) {
                        inItem = false
                        if (title.isNotBlank()) {
                            out.add(
                                RawNewsHeadline(
                                    title = title.trim(),
                                    summary = summary.trim(),
                                    sourceName = sourceName,
                                    sourceUrl = link.trim(),
                                    publishedAt = pubDate.trim()
                                )
                            )
                        }
                    }
                }
            }
            event = parser.next()
        }
        return out
    }

    private fun parseAiCuratedPayload(
        rawText: String,
        dateKey: String,
        fallbackHeadlines: List<RawNewsHeadline>
    ): Pair<List<DailyGkArticle>, List<DailyGkQuizQuestion>> {
        val cleaned = rawText
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val jsonSlice = extractFirstJsonObject(cleaned)
        return runCatching {
            val obj = JSONObject(jsonSlice)
            val articlesArr = obj.optJSONArray("articles") ?: JSONArray()
            val articles = mutableListOf<DailyGkArticle>()
            for (i in 0 until articlesArr.length()) {
                val a = articlesArr.optJSONObject(i) ?: continue
                val headlineBn = a.optString("headlineBn", "").trim()
                if (headlineBn.isBlank()) continue
                val sourceUrlRaw = a.optString("sourceUrl", "").trim()
                val sourceNameRaw = a.optString("sourceName", "").trim().ifBlank {
                    fallbackHeadlines.firstOrNull { it.sourceUrl == sourceUrlRaw }?.sourceName ?: "News Portal"
                }
                val safeUrl = if (sourceUrlRaw.startsWith("http")) sourceUrlRaw else ""
                articles.add(
                    DailyGkArticle(
                        id = "gk_${dateKey}_${i}_${UUID.randomUUID().toString().take(6)}",
                        dateKey = dateKey,
                        headlineBn = headlineBn,
                        headlineEn = a.optString("headlineEn", "").trim(),
                        summaryBn = a.optString("summaryBn", "").trim(),
                        keyFactBn = a.optString("keyFactBn", "").trim(),
                        category = DailyGkCategory.fromRaw(a.optString("category", "")),
                        importance = DailyGkImportance.fromRaw(a.optString("importance", "Medium")),
                        sourceName = sourceNameRaw,
                        sourceUrl = safeUrl,
                        publishedAt = dateKey,
                        isAiCurated = true
                    )
                )
            }

            val quizArr = obj.optJSONArray("quizQuestions") ?: JSONArray()
            val quizList = mutableListOf<DailyGkQuizQuestion>()
            for (i in 0 until quizArr.length()) {
                val q = quizArr.optJSONObject(i) ?: continue
                val qText = q.optString("questionBn", "").trim()
                val optsArr = q.optJSONArray("optionsBn") ?: continue
                val opts = (0 until optsArr.length())
                    .map { optsArr.optString(it, "").trim() }
                    .filter { it.isNotBlank() }
                if (qText.isBlank() || opts.size < 4) continue
                val idx = q.optInt("correctIndex", 0).coerceIn(0, 3)
                quizList.add(
                    DailyGkQuizQuestion(
                        id = "gkq_${dateKey}_${i}_${UUID.randomUUID().toString().take(6)}",
                        dateKey = dateKey,
                        questionBn = qText,
                        optionsBn = opts.take(4),
                        correctIndex = idx,
                        explanationBn = q.optString("explanationBn", "").trim(),
                        sourceName = q.optString("sourceName", "Daily GK").trim().ifBlank { "Daily GK" },
                        category = DailyGkCategory.fromRaw(q.optString("category", ""))
                    )
                )
            }
            articles to quizList
        }.getOrDefault(emptyList<DailyGkArticle>() to emptyList())
    }

    private fun deduplicateHeadlines(items: List<RawNewsHeadline>): List<RawNewsHeadline> {
        val kept = mutableListOf<RawNewsHeadline>()
        val keptTokenSets = mutableListOf<Set<String>>()
        for (item in items) {
            val tokens = tokenizeTitle(item.title)
            if (tokens.isEmpty()) continue
            val isDup = keptTokenSets.any { existing -> jaccardSimilarity(tokens, existing) >= 0.62 }
            if (!isDup) {
                kept.add(item)
                keptTokenSets.add(tokens)
            }
        }
        return kept
    }

    private fun tokenizeTitle(raw: String): Set<String> =
        raw.lowercase()
            .replace(Regex("""[^\p{L}\p{N}\s]"""), " ")
            .split(Regex("""\s+"""))
            .filter { it.length >= 3 }
            .toSet()

    private fun jaccardSimilarity(a: Set<String>, b: Set<String>): Double {
        if (a.isEmpty() || b.isEmpty()) return 0.0
        val intersection = a.count { it in b }.toDouble()
        val union = (a.size + b.size - intersection).coerceAtLeast(1.0)
        return intersection / union
    }

    private fun inferCategoryFromText(raw: String): DailyGkCategory {
        val t = raw.lowercase()
        return when {
            t.containsAny("court", "supreme court", "high court", "law", "judge", "verdict", "bill", "আদালত", "আইন", "বিচার", "মামলা", "রায়", "হাইকোর্ট", "সুপ্রিম") ->
                DailyGkCategory.LAW_JUDICIARY
            t.containsAny("bank", "economy", "inflation", "gdp", "remittance", "reserve", "budget", "tax", "market", "ব্যাংক", "অর্থনীতি", "মুদ্রাস্ফীতি", "রেমিট্যান্স", "রিজার্ভ", "বাজেট") ->
                DailyGkCategory.ECONOMY_BANK
            t.containsAny("cricket", "football", "match", "tournament", "goal", "run", "wicket", "fifa", "icc", "ক্রিকেট", "ফুটবল", "খেলা", "ম্যাচ", "গোল") ->
                DailyGkCategory.SPORTS
            t.containsAny("ai ", "tech", "google", "meta", "satellite", "cyber", "science", "space", "প্রযুক্তি", "বিজ্ঞান", "কৃত্রিম বুদ্ধিমত্তা", "ইন্টারনেট") ->
                DailyGkCategory.SCIENCE_TECH
            t.containsAny("israel", "gaza", "ukraine", "russia", "china", "india", "trump", "biden", "un ", "united nations", "যুক্তরাষ্ট্র", "ভারত", "চীন", "রাশিয়া", "জাতিসংঘ", "আন্তর্জাতিক") ->
                DailyGkCategory.INTERNATIONAL
            else -> DailyGkCategory.BANGLADESH
        }
    }

    private fun String.containsAny(vararg needles: String): Boolean =
        needles.any { this.contains(it) }

    private fun stripHtml(raw: String): String {
        if (raw.isBlank()) return ""
        return raw
            .replace(Regex("""<!\[CDATA\[(.*?)]]>""", RegexOption.DOT_MATCHES_ALL), "$1")
            .replace(Regex("""<[^>]+>"""), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun extractFirstJsonObject(text: String): String {
        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        return if (start >= 0 && end > start) text.substring(start, end + 1) else text
    }
}
