package com.portfolio.queueflow.data.queue

import androidx.room.withTransaction
import com.portfolio.queueflow.data.local.QueueFlowDatabase
import com.portfolio.queueflow.data.local.QueueTokenDao
import com.portfolio.queueflow.data.local.TokenEntity
import com.portfolio.queueflow.data.local.toDomain
import com.portfolio.queueflow.data.local.toEntity
import com.portfolio.queueflow.data.notifications.NotificationSink
import com.portfolio.queueflow.data.realtime.RealtimeSource
import com.portfolio.queueflow.domain.branch.BranchRepository
import com.portfolio.queueflow.domain.branch.Service
import com.portfolio.queueflow.domain.queue.JoinQueueCommand
import com.portfolio.queueflow.domain.queue.QueueEvent
import com.portfolio.queueflow.domain.queue.QueueRepository
import com.portfolio.queueflow.domain.queue.Token
import com.portfolio.queueflow.domain.queue.TokenStatus
import com.portfolio.queueflow.domain.queue.TokenTimelineEntry
import com.portfolio.queueflow.domain.queue.canTransitionTo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomQueueRepository @Inject constructor(
    private val database: QueueFlowDatabase,
    private val dao: QueueTokenDao,
    private val branches: BranchRepository,
    private val realtime: RealtimeSource,
    private val notifications: NotificationSink,
) : QueueRepository {
    private val offline = MutableStateFlow(false)

    override fun observeTokens(): Flow<List<Token>> =
        dao.observeAll().map { rows -> rows.map(TokenEntity::toDomain) }

    override fun observeEvents(): Flow<QueueEvent> = observeTokens().map { tokens ->
        QueueEvent(tokens.maxOfOrNull(Token::version) ?: 0, tokens)
    }.distinctUntilChanged()

    override fun observeOffline(): Flow<Boolean> = offline

    override suspend fun setOffline(offline: Boolean) {
        this.offline.value = offline
    }

    override suspend fun join(command: JoinQueueCommand): Token {
        require(command.customerId.isNotBlank() && command.idempotencyKey.isNotBlank())
        require(service(command.branchId, command.serviceId) != null) { "Unknown branch or service" }
        val token = database.withTransaction {
            dao.byKey(command.idempotencyKey)?.let { return@withTransaction it.toDomain() }
            val slot = activeSlot(command.customerId, command.branchId, command.serviceId)
            dao.byActiveSlot(slot)?.let { return@withTransaction it.toDomain() }
            val now = System.currentTimeMillis()
            val newToken = Token(
                id = UUID.randomUUID().toString(),
                branchId = command.branchId,
                serviceId = command.serviceId,
                customerId = command.customerId,
                number = (dao.maxNumber(command.branchId, command.serviceId) ?: 0) + 1,
                status = TokenStatus.WAITING,
                version = (dao.maxVersion() ?: 0) + 1,
                createdAtEpochMillis = now,
            )
            dao.insert(newToken.toEntity(command.idempotencyKey))
            newToken
        }
        publishSnapshot()
        return token
    }

    override suspend fun callNext(branchId: String, serviceId: String): Token? {
        val service = service(branchId, serviceId) ?: return null
        val called = database.withTransaction {
            val queue = dao.all().filter { it.branchId == branchId && it.serviceId == serviceId }
            if (queue.any { it.status == TokenStatus.CALLED.name || it.status == TokenStatus.SERVING.name }) {
                return@withTransaction null
            }
            val candidate = queue
                .filter {
                    it.status == TokenStatus.CHECKED_IN.name ||
                        (service.remoteEligible && it.status == TokenStatus.WAITING.name)
                }
                .minByOrNull(TokenEntity::number) ?: return@withTransaction null
            updateStatus(candidate, TokenStatus.CALLED)
        }
        if (called != null) publishSnapshot()
        return called
    }

    override suspend fun transition(tokenId: String, targetStatus: TokenStatus): Token {
        val changed = database.withTransaction {
            val current = requireNotNull(dao.byId(tokenId)) { "Token not found" }
            val status = TokenStatus.valueOf(current.status)
            require(status.canTransitionTo(targetStatus)) { "Invalid transition: $status to $targetStatus" }
            if (targetStatus == TokenStatus.CALLED && status == TokenStatus.WAITING) {
                require(service(current.branchId, current.serviceId)?.remoteEligible == true) {
                    "Check-in required before calling this service"
                }
            }
            if (targetStatus == TokenStatus.CALLED) {
                require(dao.all().none {
                    it.id != tokenId && it.branchId == current.branchId &&
                        it.serviceId == current.serviceId &&
                        (it.status == TokenStatus.CALLED.name || it.status == TokenStatus.SERVING.name)
                }) { "Another token is already being served" }
            }
            updateStatus(current, targetStatus)
        }
        publishSnapshot()
        return changed
    }

    private suspend fun updateStatus(current: TokenEntity, next: TokenStatus): Token {
        val now = System.currentTimeMillis()
        val old = current.toDomain()
        val updated = old.copy(
            status = next,
            version = (dao.maxVersion() ?: 0) + 1,
            timeline = old.timeline + TokenTimelineEntry(next, now),
        )
        dao.update(updated.toEntity(current.idempotencyKey))
        return updated
    }

    private suspend fun service(branchId: String, serviceId: String): Service? =
        branches.observeBranches().first().firstOrNull { it.id == branchId && it.isOpen }
            ?.services?.firstOrNull { it.id == serviceId }

    private suspend fun publishSnapshot() {
        val tokens = dao.all().map(TokenEntity::toDomain)
        realtime.accept(QueueEvent(tokens.maxOfOrNull(Token::version) ?: 0, tokens))
        tokens.filter { it.status == TokenStatus.WAITING || it.status == TokenStatus.CHECKED_IN }
            .forEach { token ->
                val ahead = tokens.count {
                    it.branchId == token.branchId && it.serviceId == token.serviceId &&
                        it.number < token.number && it.status in setOf(
                            TokenStatus.WAITING,
                            TokenStatus.CHECKED_IN,
                            TokenStatus.CALLED,
                            TokenStatus.SERVING,
                        )
                }
                if (ahead == 2) {
                    notifications.notifyTwoAhead(token.id, "Token ${token.number}: two tokens ahead")
                }
            }
    }

    private fun activeSlot(customerId: String, branchId: String, serviceId: String): String =
        "$customerId|$branchId|$serviceId"
}
