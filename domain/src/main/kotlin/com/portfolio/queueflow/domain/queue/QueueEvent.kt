package com.portfolio.queueflow.domain.queue

data class QueueEvent(
    val version: Long,
    val tokens: List<Token>,
)
