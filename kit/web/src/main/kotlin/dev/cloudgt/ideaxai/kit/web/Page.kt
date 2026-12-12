package dev.cloudgt.ideaxai.kit.web

import dev.datastar.kotlin.sdk.blocking.Request
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.html.MAIN
import kotlinx.html.body
import kotlinx.html.head
import kotlinx.html.html
import kotlinx.html.id
import kotlinx.html.lang
import kotlinx.html.main
import kotlinx.html.meta
import kotlinx.html.script
import kotlinx.html.stream.createHTML
import kotlinx.html.style
import kotlinx.html.title
import kotlinx.html.unsafe

const val APP_ELEMENT = "app"
const val EVENTS_ROUTE = "events"
const val ACTIONS_ROUTE = "actions"

class Page<S>(
    val name: String,
    val title: String,
    val state: StateFlow<S>,
    val theme: StateFlow<Theme>,
    val styles: String = "",
    val actions: Map<String, (Request) -> Unit> = emptyMap(),
    val view: MAIN.(S) -> Unit,
) {
    init {
        require(name.matches(Regex("[a-z0-9-]+"))) { "A page name is lowercase letters, digits and dashes, got '$name'" }
    }

    fun document(): String =
        "<!doctype html>" +
            createHTML(prettyPrint = false).html {
                lang = "en"
                head {
                    meta(charset = "utf-8")
                    title(this@Page.title)
                    unsafe { +theme.value.styleElement() }
                    style { unsafe { +(BASE_STYLES + styles) } }
                    script(type = "module", src = "../${WebHost.ASSETS_ROUTE}/${WebHost.DATASTAR_ASSET}") {}
                }
                body {
                    attributes["data-init"] = "@get('$EVENTS_ROUTE')"
                    unsafe { +fragment(state.value) }
                }
            }

    fun fragment(state: S): String =
        createHTML(prettyPrint = false).main {
            id = APP_ELEMENT
            view(state)
        }

    fun patches(): Flow<String> = merge(theme.map { it.styleElement() }, state.map { fragment(it) })
}

fun action(name: String): String = "@post('$ACTIONS_ROUTE/$name')"

private const val BASE_STYLES =
    "*{box-sizing:border-box}" +
        "html,body{margin:0;height:100%}" +
        "body{background:var(--ix-bg);color:var(--ix-fg);font-family:var(--ix-font);font-size:var(--ix-font-size)}" +
        "button{font:inherit;color:var(--ix-fg);background:var(--ix-panel);border:1px solid var(--ix-border);border-radius:4px;padding:4px 12px;cursor:pointer}" +
        "button:hover{background:var(--ix-hover)}" +
        "button.primary{background:var(--ix-primary);color:var(--ix-primary-fg);border-color:var(--ix-primary)}"
