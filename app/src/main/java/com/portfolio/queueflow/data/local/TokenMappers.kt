package com.portfolio.queueflow.data.local

import com.portfolio.queueflow.domain.queue.Token
import com.portfolio.queueflow.domain.queue.TokenStatus
import com.portfolio.queueflow.domain.queue.TokenTimelineEntry
import com.portfolio.queueflow.domain.queue.isActive

internal fun TokenEntity.toDomain(): Token = Token(
    id = id,
    branchId = branchId,
    serviceId = serviceId,
    customerId = customerId,
    number = number,
    status = TokenStatus.valueOf(status),
    version = version,
    createdAtEpochMillis = createdAtEpochMillis,
    timeline = timeline.split('|').map { encoded ->
        val (savedStatus, savedAt) = encoded.split(',', limit = 2)
        TokenTimelineEntry(TokenStatus.valueOf(savedStatus), savedAt.toLong())
    },
)

internal fun Token.toEntity(idempotencyKey: String): TokenEntity = TokenEntity(
    id = id,
    branchId = branchId,
    serviceId = serviceId,
    customerId = customerId,
    idempotencyKey = idempotencyKey,
    activeSlot = if (status.isActive) "$customerId|$branchId|$serviceId" else null,
    number = number,
    status = status.name,
    version = version,
    createdAtEpochMillis = createdAtEpochMillis,
    timeline = timeline.joinToString("|") { "${it.status.name},${it.occurredAtEpochMillis}" },
)
