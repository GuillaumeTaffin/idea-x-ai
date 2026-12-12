package dev.cloudgt.ideaxai.kit.web

import kotlin.test.Test
import kotlin.test.assertEquals

class GuardTest {
    private val guard = Guard("127.0.0.1:4100", "s3cret")

    private fun admit(
        method: String = "GET",
        path: String = "/s3cret/counter/",
        headers: Map<String, String> = emptyMap(),
    ) = guard.admit(method, path) { name -> (mapOf("Host" to "127.0.0.1:4100") + headers)[name] }

    @Test
    fun `admits a request under the secret and returns its route`() {
        assertEquals(Admission.Admitted("counter/"), admit())
    }

    @Test
    fun `admits a same-origin post`() {
        val headers = mapOf("Origin" to "http://127.0.0.1:4100", "Sec-Fetch-Site" to "same-origin")
        assertEquals(Admission.Admitted("counter/actions/increment"), admit("POST", "/s3cret/counter/actions/increment", headers))
    }

    @Test
    fun `refuses another host name, which a rebound DNS name would send`() {
        assertEquals(Admission.Refused(403), admit(headers = mapOf("Host" to "evil.example:4100")))
        assertEquals(Admission.Refused(403), admit(headers = mapOf("Host" to "localhost:4100")))
    }

    @Test
    fun `refuses a request from another origin even with the secret`() {
        assertEquals(Admission.Refused(403), admit("POST", headers = mapOf("Origin" to "https://evil.example")))
        assertEquals(Admission.Refused(403), admit(headers = mapOf("Sec-Fetch-Site" to "cross-site")))
        assertEquals(Admission.Refused(403), admit(headers = mapOf("Sec-Fetch-Site" to "same-site")))
    }

    @Test
    fun `hides everything outside the secret`() {
        assertEquals(Admission.Refused(404), admit(path = "/"))
        assertEquals(Admission.Refused(404), admit(path = "/counter/"))
        assertEquals(Admission.Refused(404), admit(path = "/wrong/counter/"))
        assertEquals(Admission.Refused(404), admit(path = "/s3cret"))
    }

    @Test
    fun `refuses methods other than get and post`() {
        assertEquals(Admission.Refused(405), admit("DELETE"))
    }
}
