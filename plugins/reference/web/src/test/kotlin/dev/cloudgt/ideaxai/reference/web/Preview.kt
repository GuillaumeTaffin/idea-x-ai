package dev.cloudgt.ideaxai.reference.web

import dev.cloudgt.ideaxai.kit.web.Theme
import dev.cloudgt.ideaxai.kit.web.WebHost
import dev.cloudgt.ideaxai.reference.core.CounterStore
import kotlinx.coroutines.flow.MutableStateFlow

fun main() {
    val host = WebHost(listOf(counterPage(CounterStore(), MutableStateFlow(Theme.Dark))))
    println("Reference page: ${host.url(COUNTER_PAGE)}")
    Thread.currentThread().join()
}
