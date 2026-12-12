package dev.cloudgt.ideaxai.reference.web

import dev.cloudgt.ideaxai.kit.web.Page
import dev.cloudgt.ideaxai.kit.web.Theme
import dev.cloudgt.ideaxai.kit.web.action
import dev.cloudgt.ideaxai.reference.core.Counter
import dev.cloudgt.ideaxai.reference.core.CounterEvent
import dev.cloudgt.ideaxai.reference.core.CounterStore
import kotlinx.coroutines.flow.StateFlow
import kotlinx.html.button
import kotlinx.html.classes
import kotlinx.html.div
import kotlinx.html.h1
import kotlinx.html.output
import kotlinx.html.p

const val COUNTER_PAGE = "counter"

fun counterPage(
    store: CounterStore,
    theme: StateFlow<Theme>,
): Page<Counter> =
    Page(
        name = COUNTER_PAGE,
        title = "Reference",
        state = store.state,
        theme = theme,
        styles = STYLES,
        actions =
            mapOf(
                "increment" to { store.dispatch(CounterEvent.Incremented) },
                "decrement" to { store.dispatch(CounterEvent.Decremented) },
                "reset" to { store.dispatch(CounterEvent.Reset) },
            ),
    ) { counter ->
        h1 { +"Reference" }
        p { +"The counter lives in Kotlin. The IDE action and these buttons change it, and the page follows." }
        output { +counter.count.toString() }
        div {
            button {
                attributes["data-on:click"] = action("decrement")
                +"−"
            }
            button {
                attributes["data-on:click"] = action("reset")
                +"Reset"
            }
            button {
                classes = setOf("primary")
                attributes["data-on:click"] = action("increment")
                +"+"
            }
        }
    }

private const val STYLES =
    "main{display:flex;flex-direction:column;align-items:center;gap:12px;padding:24px;text-align:center}" +
        "h1{margin:0;font-size:1.4em}" +
        "p{margin:0;color:var(--ix-muted);max-width:36em}" +
        "output{font-family:var(--ix-mono);font-size:4em;color:var(--ix-accent)}" +
        "div{display:flex;gap:8px}"
