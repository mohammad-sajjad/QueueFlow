package com.portfolio.queueflow.data.notifications

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

interface NotificationSink {
    val latest: StateFlow<String?>
    fun notifyTwoAhead(tokenId: String, message: String)
}

@Singleton
class InAppNotificationSink @Inject constructor() : NotificationSink {
    private val notified = mutableSetOf<String>()
    private val mutable = MutableStateFlow<String?>(null)
    override val latest: StateFlow<String?> = mutable

    override fun notifyTwoAhead(tokenId: String, message: String) {
        synchronized(notified) {
            if (notified.add(tokenId)) mutable.value = message
        }
    }
}
