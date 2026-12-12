package dev.cloudgt.ideaxai.kit.web

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import dev.cloudgt.ideaxai.datastar.DatastarClient
import dev.cloudgt.ideaxai.datastar.datastarRequest
import dev.cloudgt.ideaxai.datastar.datastarResponse
import dev.datastar.kotlin.sdk.blocking.ServerSentEventGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.security.SecureRandom
import java.util.HexFormat
import java.util.concurrent.Executors
import kotlin.text.Charsets.UTF_8
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class WebHost(
    pages: List<Page<*>>,
    private val keepAlive: Duration = 15.seconds,
) : AutoCloseable {
    private val pages = pages.associateBy { it.name }
    private val secret = HexFormat.of().formatHex(ByteArray(SECRET_BYTES).also { SecureRandom().nextBytes(it) })
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val executor = Executors.newVirtualThreadPerTaskExecutor()
    private val server = HttpServer.create(InetSocketAddress(InetAddress.getByAddress(LOOPBACK), 0), 0)
    private val authority = "$LOOPBACK_NAME:${server.address.port}"
    private val guard = Guard(authority, secret)
    private val log = System.getLogger(WebHost::class.java.name)

    init {
        require(this.pages.size == pages.size) { "Page names must be unique" }
        require(ASSETS_ROUTE !in this.pages) { "'$ASSETS_ROUTE' is not a page name" }
        server.executor = executor
        server.createContext("/") { exchange ->
            try {
                serve(exchange)
            } catch (failure: Exception) {
                log.log(System.Logger.Level.WARNING, "${exchange.requestMethod} failed", failure)
                runCatching { exchange.empty(SERVER_ERROR) }
                exchange.close()
            }
        }
        server.start()
    }

    fun url(page: String): String = "http://$authority/$secret/$page/"

    override fun close() {
        scope.cancel()
        server.stop(0)
        executor.shutdownNow()
    }

    private fun serve(exchange: HttpExchange) {
        val method = exchange.requestMethod
        when (val admission = guard.admit(method, exchange.requestURI.path, exchange.requestHeaders::getFirst)) {
            is Admission.Refused -> exchange.empty(admission.status)
            is Admission.Admitted -> route(exchange, method, admission.route.split('/'))
        }
    }

    private fun route(
        exchange: HttpExchange,
        method: String,
        route: List<String>,
    ) {
        if (method == "GET" && route == listOf(ASSETS_ROUTE, DATASTAR_ASSET)) {
            return exchange.send("text/javascript; charset=utf-8", DatastarClient.script)
        }
        val page = pages[route.first()] ?: return exchange.empty(Guard.NOT_FOUND)
        val rest = route.drop(1)
        when {
            method == "GET" && rest == listOf("") -> exchange.send("text/html; charset=utf-8", page.document().toByteArray(UTF_8), DOCUMENT_POLICY)
            method == "GET" && rest == listOf(EVENTS_ROUTE) -> stream(exchange, page)
            method == "POST" && rest.size == 2 && rest[0] == ACTIONS_ROUTE -> act(exchange, page, rest[1])
            else -> exchange.empty(Guard.NOT_FOUND)
        }
    }

    private fun act(
        exchange: HttpExchange,
        page: Page<*>,
        name: String,
    ) {
        val action = page.actions[name] ?: return exchange.empty(Guard.NOT_FOUND)
        action(exchange.datastarRequest())
        exchange.empty(NO_CONTENT)
    }

    private fun stream(
        exchange: HttpExchange,
        page: Page<*>,
    ) {
        scope.launch {
            try {
                val response = exchange.datastarResponse()
                val events = ServerSentEventGenerator(response)
                merge(page.patches(), beats().map { null }).collect { patch ->
                    if (patch == null) {
                        response.write(":\n\n")
                        response.flush()
                    } else {
                        events.patchElements(patch)
                    }
                }
            } catch (_: IOException) {
            } finally {
                exchange.close()
            }
        }
    }

    private fun beats() =
        flow {
            while (true) {
                delay(keepAlive)
                emit(Unit)
            }
        }

    private fun HttpExchange.send(
        contentType: String,
        body: ByteArray,
        policy: String? = null,
    ) {
        common()
        responseHeaders["Content-Type"] = contentType
        policy?.let { responseHeaders["Content-Security-Policy"] = it }
        sendResponseHeaders(OK, body.size.toLong())
        responseBody.use { it.write(body) }
    }

    private fun HttpExchange.empty(status: Int) {
        common()
        sendResponseHeaders(status, -1)
        close()
    }

    private fun HttpExchange.common() {
        responseHeaders["Cache-Control"] = "no-store"
        responseHeaders["Referrer-Policy"] = "no-referrer"
        responseHeaders["X-Content-Type-Options"] = "nosniff"
    }

    companion object {
        const val ASSETS_ROUTE = "assets"
        const val DATASTAR_ASSET = "datastar.js"
        private const val LOOPBACK_NAME = "127.0.0.1"
        private val LOOPBACK = byteArrayOf(127, 0, 0, 1)
        private const val SECRET_BYTES = 32
        private const val OK = 200
        private const val NO_CONTENT = 204
        private const val SERVER_ERROR = 500
        private const val DOCUMENT_POLICY =
            "default-src 'none'; script-src 'self' 'unsafe-eval'; style-src 'unsafe-inline'; connect-src 'self'; " +
                "img-src 'self' data:; base-uri 'none'; form-action 'none'; frame-ancestors 'none'"
    }
}
