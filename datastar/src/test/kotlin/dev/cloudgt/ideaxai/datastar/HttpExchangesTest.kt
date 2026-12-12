package dev.cloudgt.ideaxai.datastar

import com.sun.net.httpserver.HttpServer
import dev.datastar.kotlin.sdk.blocking.Request
import dev.datastar.kotlin.sdk.blocking.ServerSentEventGenerator
import dev.datastar.kotlin.sdk.blocking.readSignals
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse.BodyHandlers
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HttpExchangesTest {
    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
    private val client = HttpClient.newHttpClient()
    private val seen = mutableListOf<Pair<Request.Method, String>>()

    init {
        server.createContext("/signals") { exchange ->
            val request = exchange.datastarRequest()
            seen += request.method() to readSignals<String>(request) { it }
            exchange.sendResponseHeaders(204, -1)
            exchange.close()
        }
        server.createContext("/events") { exchange ->
            exchange.use { ServerSentEventGenerator(it.datastarResponse()).patchElements("<p id=\"greeting\">héllo</p>") }
        }
        server.start()
    }

    @AfterTest
    fun close() {
        server.stop(0)
        client.close()
    }

    private fun url(path: String) = URI("http://127.0.0.1:${server.address.port}$path")

    @Test
    fun `reads signals from the url-decoded datastar parameter of a get`() {
        client.send(HttpRequest.newBuilder(url("/signals?other=1&datastar=%7B%22name%22%3A%22a%26b%22%7D")).build(), BodyHandlers.discarding())

        assertEquals(listOf(Request.Method.GET to """{"name":"a&b"}"""), seen)
    }

    @Test
    fun `reads signals from the body of a post`() {
        val body = HttpRequest.BodyPublishers.ofString("""{"name":"é"}""")
        client.send(HttpRequest.newBuilder(url("/signals")).POST(body).build(), BodyHandlers.discarding())

        assertEquals(listOf(Request.Method.POST to """{"name":"é"}"""), seen)
    }

    @Test
    fun `streams a patch as a server-sent event`() {
        val response = client.send(HttpRequest.newBuilder(url("/events")).build(), BodyHandlers.ofString())

        assertEquals("text/event-stream", response.headers().firstValue("Content-Type").orElse(""))
        assertEquals("event: datastar-patch-elements\ndata: elements <p id=\"greeting\">héllo</p>\n\n", response.body())
    }

    @Test
    fun `ships the datastar client bundle of the declared version`() {
        assertTrue(DatastarClient.script.toString(Charsets.UTF_8).startsWith("// Datastar v${DatastarClient.VERSION}"))
    }
}
