package dev.cloudgt.ideaxai.kit.web

import dev.datastar.kotlin.sdk.blocking.Request
import htmlflow.HtmlFlow
import htmlflow.HtmlPage
import htmlflow.html
import htmlflow.l
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import org.xmlet.htmlapifaster.EnumTypeScriptType
import org.xmlet.htmlapifaster.Main
import org.xmlet.htmlapifaster.body
import org.xmlet.htmlapifaster.head
import org.xmlet.htmlapifaster.meta
import org.xmlet.htmlapifaster.script
import org.xmlet.htmlapifaster.style
import org.xmlet.htmlapifaster.title
import org.xmlet.htmlflow.datastar.attributes.dataInit
import org.xmlet.htmlflow.datastar.builders.ExpressionScope
import org.xmlet.htmlflow.datastar.expressions.DataStarAction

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
    val view: Main<HtmlPage>.(S) -> Unit,
) {
    init {
        require(name.matches(Regex("[a-z0-9-]+"))) { "A page name is lowercase letters, digits and dashes, got '$name'" }
    }

    fun document(): String =
        render {
            html {
                attrLang("en")
                head {
                    meta { attrCharset("utf-8") }
                    title { text(this@Page.title) }
                    raw(theme.value.styleElement())
                    style { raw(BASE_STYLES + styles) }
                    script {
                        attrType(EnumTypeScriptType.MODULE)
                        attrSrc("../${WebHost.ASSETS_ROUTE}/${WebHost.DATASTAR_ASSET}")
                    }
                }
                body {
                    dataInit { get(EVENTS_ROUTE) }
                    raw(fragment(state.value))
                }
            }
        }

    fun fragment(state: S): String =
        render {
            Main(this)
                .apply {
                    attrId(APP_ELEMENT)
                    view(state)
                }.l
        }

    fun patches(): Flow<String> = merge(theme.map { it.styleElement() }, state.map { fragment(it) })
}

fun ExpressionScope.action(name: String): DataStarAction = post("$ACTIONS_ROUTE/$name")

fun attributeValue(value: String): String =
    value
        .replace("&", "&amp;")
        .replace("\"", "&quot;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")

private fun render(block: HtmlPage.() -> Unit): String = StringBuilder().also { HtmlFlow.doc(it).setIndented(false).block() }.toString()

private const val BASE_STYLES =
    "*{box-sizing:border-box}" +
        "html,body{margin:0;height:100%}" +
        "body{background:var(--ix-bg);color:var(--ix-fg);font-family:var(--ix-font);font-size:var(--ix-font-size)}" +
        "button{font:inherit;color:var(--ix-fg);background:var(--ix-panel);border:1px solid var(--ix-border);border-radius:4px;padding:4px 12px;cursor:pointer}" +
        "button:hover{background:var(--ix-hover)}" +
        "button.primary{background:var(--ix-primary);color:var(--ix-primary-fg);border-color:var(--ix-primary)}"
