package dev.cloudgt.ideaxai.reference.web

import dev.cloudgt.ideaxai.kit.web.Theme
import dev.cloudgt.ideaxai.reference.core.Counter
import dev.cloudgt.ideaxai.reference.core.CounterStore
import dev.datastar.kotlin.sdk.blocking.Request
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class CounterPageTest {
    private val store = CounterStore(Counter(41))
    private val page = counterPage(store, MutableStateFlow(Theme.Dark))
    private val request =
        object : Request {
            override fun bodyString() = ""

            override fun method() = Request.Method.POST

            override fun readParam(string: String) = ""
        }

    @Test
    fun `shows the counter and a button for each action`() {
        val fragment = page.fragment(store.state.value)

        assertContains(fragment, "<output>41</output>")
        page.actions.keys.forEach { assertContains(fragment, "data-on:click=\"@post('actions/$it')\"") }
    }

    @Test
    fun `each action dispatches its event`() {
        page.actions.getValue("increment")(request)
        assertEquals(Counter(42), store.state.value)

        page.actions.getValue("decrement")(request)
        assertEquals(Counter(41), store.state.value)

        page.actions.getValue("reset")(request)
        assertEquals(Counter(0), store.state.value)
    }
}
