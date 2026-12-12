package dev.cloudgt.ideaxai.datastar

object DatastarClient {
    const val VERSION = "1.0.5"

    val script: ByteArray by lazy {
        checkNotNull(DatastarClient::class.java.getResourceAsStream("datastar.js")) { "datastar.js is missing from the jar" }
            .use { it.readAllBytes() }
    }
}
