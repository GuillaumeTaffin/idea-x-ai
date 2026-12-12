package dev.cloudgt.ideaxai.reference.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CounterStore(
    initial: Counter = Counter(),
) {
    private val counter = MutableStateFlow(initial)

    val state: StateFlow<Counter> = counter.asStateFlow()

    fun dispatch(event: CounterEvent) = counter.update { it.after(event) }
}
