package dev.cloudgt.ideaxai.kit.web

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import org.xmlet.htmlapifaster.button
import org.xmlet.htmlapifaster.span
import org.xmlet.htmlflow.datastar.attributes.dataOn
import org.xmlet.htmlflow.datastar.events.Click
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.net.http.HttpResponse.BodyHandlers
import java.time.Duration
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

class WebHostTest {
    private val count = MutableStateFlow(0)
    private val theme = MutableStateFlow(Theme.Dark)
    private val page =
        Page(
            name = "counter",
            title = "Counter",
            state = count,
            theme = theme,
            actions = mapOf("increment" to { count.update { it + 1 } }),
        ) { value ->
            span { text("count $value") }
            button {
                dataOn(Click) { action("increment") }
                text("+")
            }
        }
    private val host = WebHost(listOf(page), keepAlive = 50.milliseconds)
    private val client = HttpClient.newHttpClient()

    @AfterTest
    fun close() {
        host.close()
        client.close()
    }

    private fun get(url: String): HttpResponse<String> = client.send(HttpRequest.newBuilder(URI(url)).build(), BodyHandlers.ofString())

    private fun post(url: String): HttpResponse<String> =
        client.send(HttpRequest.newBuilder(URI(url)).POST(HttpRequest.BodyPublishers.noBody()).build(), BodyHandlers.ofString())

    @Test
    fun `serves the document with the state, the theme and the datastar wiring`() {
        val response = get(host.url("counter"))

        assertEquals(200, response.statusCode())
        assertContains(response.body(), "<main id=\"app\"><span>count 0</span>")
        assertContains(response.body(), "data-on:click=\"@post('actions/increment')\"")
        assertContains(response.body(), "data-init=\"@get('events')\"")
        assertContains(response.body(), "<style id=\"ideaxai-theme\">:root{color-scheme:dark;--ix-bg:#1e1f22;")
        assertContains(response.headers().firstValue("Content-Security-Policy").orElse(""), "default-src 'none'")
    }

    @Test
    fun `serves the datastar bundle it ships`() {
        val response = get(host.url("assets") + "datastar.js")

        assertEquals(200, response.statusCode())
        assertTrue(response.body().startsWith("// Datastar v1.0.5"))
    }

    @Test
    fun `an action changes the state and the stream patches the page`() {
        val events =
            client
                .send(HttpRequest.newBuilder(URI(host.url("counter") + "events")).build(), BodyHandlers.ofLines())
                .body()
                .iterator()
        val seen = mutableListOf<String>()

        fun awaitLine(text: String) {
            while (events.hasNext()) {
                val line = events.next()
                seen += line
                if (text in line) return
            }
            error("The stream ended without '$text', it sent: $seen")
        }

        awaitLine("count 0")
        assertEquals(204, post(host.url("counter") + "actions/increment").statusCode())
        awaitLine("count 1")
        theme.update { it.copy(dark = false) }
        awaitLine("color-scheme:light")
        awaitLine(":")
        assertContains(seen, "event: datastar-patch-elements")
    }

    @Test
    fun `answers not found outside the secret and for unknown routes`() {
        val origin = host.url("counter").split('/').take(3).joinToString("/")

        assertEquals(404, get("$origin/").statusCode())
        assertEquals(404, get("$origin/${"0".repeat(64)}/counter/").statusCode())
        assertEquals(404, get(host.url("missing")).statusCode())
        assertEquals(404, post(host.url("counter") + "actions/missing").statusCode())
        assertEquals(404, get(host.url("counter") + "actions/increment").statusCode())
    }

    @Test
    fun `refuses a request from another origin`() {
        val request =
            HttpRequest
                .newBuilder(URI(host.url("counter") + "actions/increment"))
                .header("Origin", "https://evil.example")
                .timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build()

        assertEquals(403, client.send(request, BodyHandlers.ofString()).statusCode())
        assertEquals(0, count.value)
    }

    @Test
    fun `stops answering once closed`() {
        val url = host.url("counter")
        host.close()

        assertTrue(runCatching { get(url) }.isFailure)
    }
}
