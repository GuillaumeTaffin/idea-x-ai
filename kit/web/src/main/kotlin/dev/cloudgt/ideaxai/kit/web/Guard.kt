package dev.cloudgt.ideaxai.kit.web

import java.security.MessageDigest

sealed interface Admission {
    data class Admitted(
        val route: String,
    ) : Admission

    data class Refused(
        val status: Int,
    ) : Admission
}

class Guard(
    private val authority: String,
    private val secret: String,
) {
    fun admit(
        method: String,
        path: String,
        header: (String) -> String?,
    ): Admission {
        if (header("Host") != authority) return Admission.Refused(FORBIDDEN)
        header("Origin")?.let { if (it != "http://$authority") return Admission.Refused(FORBIDDEN) }
        header("Sec-Fetch-Site")?.let { if (it != "same-origin" && it != "none") return Admission.Refused(FORBIDDEN) }
        val segments = path.removePrefix("/").split('/', limit = 2)
        if (segments.size < 2 || !same(segments[0], secret)) return Admission.Refused(NOT_FOUND)
        if (method != "GET" && method != "POST") return Admission.Refused(METHOD_NOT_ALLOWED)
        return Admission.Admitted(segments[1])
    }

    private fun same(
        given: String,
        expected: String,
    ): Boolean = MessageDigest.isEqual(given.toByteArray(), expected.toByteArray())

    companion object {
        const val FORBIDDEN = 403
        const val NOT_FOUND = 404
        const val METHOD_NOT_ALLOWED = 405
    }
}
