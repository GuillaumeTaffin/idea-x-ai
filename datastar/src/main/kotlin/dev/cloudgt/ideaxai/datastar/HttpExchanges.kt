package dev.cloudgt.ideaxai.datastar

import com.sun.net.httpserver.HttpExchange
import dev.datastar.kotlin.sdk.blocking.Request
import dev.datastar.kotlin.sdk.blocking.Response
import java.net.URLDecoder
import kotlin.text.Charsets.UTF_8

fun HttpExchange.datastarRequest(): Request =
    object : Request {
        override fun bodyString(): String = requestBody.readAllBytes().toString(UTF_8)

        override fun method(): Request.Method = Request.Method.valueOf(requestMethod.uppercase())

        override fun readParam(string: String): String =
            requestURI.rawQuery
                .orEmpty()
                .split('&')
                .map { it.substringBefore('=') to it.substringAfter('=', "") }
                .firstOrNull { (name, _) -> URLDecoder.decode(name, UTF_8) == string }
                ?.let { (_, value) -> URLDecoder.decode(value, UTF_8) }
                .orEmpty()
    }

fun HttpExchange.datastarResponse(): Response =
    object : Response {
        override fun sendConnectionHeaders(
            status: Int,
            headers: Map<String, List<String>>,
        ) {
            responseHeaders.putAll(headers)
            sendResponseHeaders(status, 0)
        }

        override fun write(text: String) = responseBody.write(text.toByteArray(UTF_8))

        override fun flush() = responseBody.flush()
    }
