import kotlinx.coroutines.*
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.net.URL
import java.util.*

class WebAppAnalyzer(private val url: String) {

    private val client = OkHttpClient()
    private val document = Jsoup.connect(url).get()

    suspend fun analyzeApp() = coroutineScope {
        val tasks = listOf(
            async { analyzeHTML() },
            async { analyzeCSS() },
            async { analyzeJS() },
            async { analyzeMetaTags() },
            async { analyzeHTTPHeaders() }
        )
        tasks.awaitAll()
    }

    private suspend fun analyzeHTML() {
        val htmlElements = document.getElementsByTag("html")
        println("HTML Elements: ${htmlElements.size}")
    }

    private suspend fun analyzeCSS() {
        val cssFiles = document.select("link[rel=stylesheet]")
        println("CSS Files: ${cssFiles.size}")
        cssFiles.forEach { println("  - ${it.attr("href")}") }
    }

    private suspend fun analyzeJS() {
        val jsFiles = document.select("script[src]")
        println("JS Files: ${jsFiles.size}")
        jsFiles.forEach { println("  - ${it.attr("src")}") }
    }

    private suspend fun analyzeMetaTags() {
        val metaTags = document.select("meta")
        println("Meta Tags: ${metaTags.size}")
        metaTags.forEach { println("  - ${it.attr("name")}=${it.attr("content")}") }
    }

    private suspend fun analyzeHTTPHeaders() {
        val request = Request.Builder().url(url).build()
        val response = client.newCall(request).execute()
        val headers = response.headers
        println("HTTP Headers: ${headers.size}")
        headers.forEach { println("  - ${it.first}:${it.second}") }
    }
}

fun main() {
    val url = "https://example.com"
    val analyzer = WebAppAnalyzer(url)
    runBlocking { analyzer.analyzeApp() }
}