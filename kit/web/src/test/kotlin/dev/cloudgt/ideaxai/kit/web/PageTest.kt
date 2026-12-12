package dev.cloudgt.ideaxai.kit.web

import htmlflow.HtmlPage
import kotlinx.coroutines.flow.MutableStateFlow
import org.xmlet.htmlapifaster.Main
import org.xmlet.htmlapifaster.span
import kotlin.test.Test
import kotlin.test.assertEquals

class PageTest {
    private fun fragment(view: Main<HtmlPage>.(String) -> Unit): String {
        val page = Page(name = "page", title = "Page", state = MutableStateFlow("<b>\"&"), theme = MutableStateFlow(Theme.Dark), view = view)
        return page.fragment(page.state.value)
    }

    @Test
    fun `escapes text`() {
        assertEquals("<main id=\"app\"><span>&lt;b&gt;&quot;&amp;</span></main>", fragment { value -> span { text(value) } })
    }

    @Test
    fun `escapes an attribute value passed through attributeValue`() {
        assertEquals(
            "<main id=\"app\"><span title=\"&lt;b&gt;&quot;&amp;\"></span></main>",
            fragment { value -> span { attrTitle(attributeValue(value)) } },
        )
    }
}
