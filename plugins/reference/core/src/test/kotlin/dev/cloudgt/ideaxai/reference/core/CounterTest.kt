package dev.cloudgt.ideaxai.reference.core

import kotlin.test.Test
import kotlin.test.assertEquals

class CounterTest {
    @Test
    fun `each event leads to the next counter`() {
        assertEquals(Counter(3), Counter(2).after(CounterEvent.Incremented))
        assertEquals(Counter(1), Counter(2).after(CounterEvent.Decremented))
        assertEquals(Counter(0), Counter(2).after(CounterEvent.Reset))
    }

    @Test
    fun `the store publishes the counter after each dispatched event`() {
        val store = CounterStore()

        store.dispatch(CounterEvent.Incremented)
        store.dispatch(CounterEvent.Incremented)
        store.dispatch(CounterEvent.Decremented)

        assertEquals(Counter(1), store.state.value)
    }
}
