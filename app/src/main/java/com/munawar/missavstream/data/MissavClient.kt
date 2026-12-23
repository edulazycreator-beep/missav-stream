package com.munawar.missavstream.data

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import kotlin.coroutines.resume

/**
 * Klien MissAV.
 *
 * Situs dilindungi Cloudflare, jadi HTML diambil lewat WebView headless
 * (menjalankan JS + menyimpan cookie cf_clearance). Parsing memakai Jsoup.
 */
class MissavClient(private val context: Context) {

    private val base: String get() = Prefs.baseUrl(context)

    // ---------- pengambilan HTML ----------

    @SuppressLint("SetJavaScriptEnabled")
    private suspend fun fetchHtml(url: String): String = withContext(Dispatchers.Main) {
        suspendCancellableCoroutine { cont ->
            val web = WebView(context)
            val cm = CookieManager.getInstance()
            cm.setAcceptCookie(true)
            cm.setAcceptThirdPartyCookies(web, true)

            with(web.settings) {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                loadsImagesAutomatically = false
                userAgentString = UA
            }
            web.setBackgroundColor(0xFF000000.toInt())

            var finished = false
            web.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean = false

                override fun onPageFinished(view: WebView, u: String) {
                    finished = true
                }
            }
            web.loadUrl(url)

            val job = kotlinx.coroutines.CoroutineScope(Dispatchers.Main).launch {
                var waited = 0
                while (waited < 40_000) {
                    delay(600)
                    waited += 600
                    if (!finished) continue
                    val title = eval(web, "document.title") ?: ""
                    val ready = eval(web, "document.readyState") ?: ""
                    val blocked = title.contains("moment", true) || title.contains("Attention", true)
                    if (ready == "complete" && !blocked) {
                        val b64 = eval(
                            web,
                            "btoa(unescape(encodeURIComponent(document.documentElement.outerHTML)))"
                        ) ?: ""
                        val html = decodeBase64(b64)
                        if (html.length > 500) {
                            cm.flush()
                            web.destroy()
                            if (cont.isActive) cont.resume(html)
                            return@launch
                        }
                    }
                }
                web.destroy()
                if (cont.isActive) cont.resume("")
            }
            cont.invokeOnCancellation {
                job.cancel()
                web.destroy()
            }
        }
    }

    private fun decodeBase64(s: String): String = runCatching {
        val clean = s.trim().trim('"').replace("\\n", "")
        String(android.util.Base64.decode(clean, android.util.Base64.DEFAULT), Charsets.UTF_8)
    }.getOrDefault("")

    private suspend fun eval(web: WebView, js: String): String? =
        withContext(Dispatchers.Main) {
            suspendCancellableCoroutine { c ->
                web.evaluateJavascript(js) { value ->
                    if (c.isActive) c.resume(value?.trim('"')?.replace("\\u003C", "<"))
                }
            }
        }

    private suspend fun doc(path: String): Document? {
        val html = fetchHtml(if (path.startsWith("http")) path else base + path)
        if (html.isBlank()) return null
        return Jsoup.parse(html, base)
    }

    // ---------- katalog ----------

    suspend fun list(path: String): List<VideoItem> {
        val d = doc(path) ?: return emptyList()
        return parseList(d)
    }

    /** Halaman daftar + jumlah halaman total yang terbaca dari paginasi situs. */
    suspend fun listPage(path: String): Pair<List<VideoItem>, Int> {
        val d = doc(path) ?: return emptyList<VideoItem>() to 0
        return parseList(d) to parseTotalPages(d)
    }

    /** Situs menulis paginasi sebagai "3 / 2000 Next"; ambil angka terbesarnya. */
    private fun parseTotalPages(d: Document): Int {
        val text = d.body()?.text().orEmpty()
        val max = Regex("/\\s*(\\d{1,5})\\b")
            .findAll(text)
            .mapNotNull { it.groupValues[1].toIntOrNull() }
            .maxOrNull() ?: 0
        return max.coerceIn(0, 2000)
    }

    private fun parseList(d: Document): List<VideoItem> {
        val out = mutableListOf<VideoItem>()
        for (card in d.select("div.thumbnail.group, div.thumbnail")) {
            val a = card.selectFirst("a[href]") ?: continue
            val href = a.attr("href")
            val id = href.trimEnd('/').substringAfterLast('/')
            if (id.isBlank() || id.contains("?")) continue
            val img = card.selectFirst("img") ?: continue
            val thumb = img.attr("data-src").ifBlank { img.attr("src") }
            val title = (img.attr("alt").ifBlank { a.attr("title") })
                .ifBlank { card.selectFirst(".title, h2, h3")?.text() ?: id }
            val dur = Regex("\\d{1,2}:\\d{2}(:\\d{2})?")
                .find(card.text())?.value ?: ""
            out += VideoItem(
                id = id,
                title = title.trim(),
                thumb = thumb,
                duration = dur,
                preview = ""
            )
        }
        return out.distinctBy { it.id }
    }

    suspend fun genres(): List<Genre> {
        val d = doc("/en/genres") ?: return emptyList()
        return d.select("a[href*=/genres/]")
            .mapNotNull { a ->
                val slug = a.attr("href").substringAfter("/genres/").trim('/')
                val name = a.text().trim()
                if (slug.isBlank() || name.isBlank()) null else Genre(name, slug)
            }
            .distinctBy { it.slug }
    }

    suspend fun detail(id: String): VideoDetail? {
        val d = doc("/en/$id") ?: return null
        val cover = d.selectFirst("meta[property=og:image]")?.attr("content") ?: ""
        val title = d.selectFirst("h1")?.text()?.trim()
            ?: d.title().substringBefore(" | ").trim()
        val desc = d.selectFirst("meta[property=og:description]")?.attr("content")
            ?: d.selectFirst("div.text-secondary, .description")?.text() ?: ""
        val genres = d.select("a[href*=/genres/]").mapNotNull { a ->
            val slug = a.attr("href").substringAfter("/genres/").trim('/')
            val name = a.text().trim()
            if (slug.isBlank() || name.isBlank()) null else Genre(name, slug)
        }.distinctBy { it.slug }
        val actresses = d.select("meta[property=og:video:actor]").map { it.attr("content") }
            .filter { it.isNotBlank() }
        val date = d.selectFirst("meta[property=og:video:release_date]")?.attr("content")
            ?: d.selectFirst("time")?.attr("datetime") ?: ""
        val stream = extractStream(d.outerHtml())
        return VideoDetail(
            id = id,
            title = title,
            cover = cover,
            description = desc.trim(),
            genres = genres,
            actresses = actresses,
            releaseDate = date.take(10),
            streamUrl = stream
        )
    }

    /**
     * URL stream di halaman detail disamarkan dengan eval-packer (Dean Edwards).
     * Buka payload-nya, lalu ambil URL playlist.m3u8 / video.m3u8.
     */
    private fun extractStream(html: String): String? {
        val plain = Regex("https://[a-z0-9.]*surrit\\.com/[^\"'\\\\ ]+?\\.m3u8").find(html)?.value
        if (plain != null) return plain

        var from = 0
        while (true) {
            val start = html.indexOf("eval(function(p,a,c,k,e,d)", from)
            if (start < 0) return null
            from = start + 10
            val decoded = unpack(html, start) ?: continue
            val found = Regex("https://[a-z0-9.]*surrit\\.com/[^\"'\\\\ ]+?\\.m3u8").find(decoded)?.value
                ?: continue
            // Utamakan master playlist (adaptif) bila ada.
            return Regex("https://[a-z0-9.]*surrit\\.com/[0-9a-f-]{36}/playlist\\.m3u8")
                .find(decoded)?.value ?: found
        }
    }

    /** Buka satu blok eval-packer; null bila strukturnya tidak sesuai. */
    private fun unpack(html: String, start: Int): String? {
        val payloadStart = html.indexOf("}('", start)
        if (payloadStart < 0) return null
        val payloadFrom = payloadStart + 3
        val sep = html.indexOf("',", payloadFrom)
        if (sep < 0) return null
        val payload = html.substring(payloadFrom, sep)

        val head = Regex("^(\\d+),(\\d+),")
            .find(html.substring(sep + 2, minOf(sep + 40, html.length))) ?: return null
        val radix = head.groupValues[1].toIntOrNull() ?: return null
        if (radix < 2 || radix > 62) return null

        val wordsStart = html.indexOf("'", sep + 2 + head.value.length)
        val wordsEnd = html.indexOf("'.split('|')", wordsStart)
        if (wordsStart < 0 || wordsEnd < 0) return null
        val words = html.substring(wordsStart + 1, wordsEnd).split('|')

        val sb = StringBuilder()
        var i = 0
        while (i < payload.length) {
            val c = payload[i]
            if (c.isLetterOrDigit() || c == '_' || c == '$') {
                var j = i
                while (j < payload.length && (payload[j].isLetterOrDigit() || payload[j] == '_' || payload[j] == '$')) j++
                val token = payload.substring(i, j)
                val idx = decodeToken(token, radix)
                sb.append(
                    if (idx != null && idx < words.size && words[idx].isNotEmpty()) words[idx] else token
                )
                i = j
            } else {
                sb.append(c)
                i++
            }
        }
        return sb.toString()
    }

    /** Angka basis-`radix` ala packer (0-9, a-z, lalu A-Z untuk radix > 36). */
    private fun decodeToken(token: String, radix: Int): Int? {
        var v = 0
        for (ch in token) {
            val d = when {
                ch in '0'..'9' -> ch - '0'
                ch in 'a'..'z' -> ch - 'a' + 10
                ch in 'A'..'Z' -> if (radix > 36) ch - 'A' + 36 else ch - 'A' + 10
                else -> return null
            }
            if (d >= radix) return null
            v = v * radix + d
        }
        return v
    }

    companion object {
        const val UA =
            "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
        const val REFERER = "https://missav.ws/"
    }
}
