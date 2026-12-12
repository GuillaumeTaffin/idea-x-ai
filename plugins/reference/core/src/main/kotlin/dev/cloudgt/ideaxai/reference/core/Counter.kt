package dev.cloudgt.ideaxai.reference.core

data class Counter(
    val count: Int = 0,
)

enum class CounterEvent {
    Incremented,
    Decremented,
    Reset,
}

fun Counter.after(event: CounterEvent): Counter =
    when (event) {
        CounterEvent.Incremented -> copy(count = count + 1)
        CounterEvent.Decremented -> copy(count = count - 1)
        CounterEvent.Reset -> Counter()
    }
