package com.portfolio.queueflow.data.realtime

import com.portfolio.queueflow.domain.queue.QueueEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

interface RealtimeSource {
    val events: StateFlow<QueueEvent>
    fun accept(event: QueueEvent): Boolean
}

@Singleton
class InProcessRealtimeSource @Inject constructor() : RealtimeSource {
    private val mutable = MutableStateFlow(QueueEvent(0, emptyList()))
    override val events: StateFlow<QueueEvent> = mutable

    override fun accept(event: QueueEvent): Boolean {
        while (true) {
            val current = mutable.value
            if (event.version <= current.version) return false
            if (mutable.compareAndSet(current, event)) return true
        }
    }
}
