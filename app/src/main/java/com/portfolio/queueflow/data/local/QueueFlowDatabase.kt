package com.portfolio.queueflow.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "queue_tokens",
    indices = [
        Index(value = ["idempotencyKey"], unique = true),
        Index(value = ["activeSlot"], unique = true),
        Index(value = ["branchId", "serviceId", "number"], unique = true),
    ],
)
data class TokenEntity(
    @PrimaryKey val id: String,
    val branchId: String,
    val serviceId: String,
    val customerId: String,
    val idempotencyKey: String,
    val activeSlot: String?,
    val number: Int,
    val status: String,
    val version: Long,
    val createdAtEpochMillis: Long,
    val timeline: String,
)

@Dao
interface QueueTokenDao {
    @Query("SELECT * FROM queue_tokens ORDER BY createdAtEpochMillis, number")
    fun observeAll(): Flow<List<TokenEntity>>

    @Query("SELECT * FROM queue_tokens ORDER BY createdAtEpochMillis, number")
    suspend fun all(): List<TokenEntity>

    @Query("SELECT * FROM queue_tokens WHERE id = :id LIMIT 1")
    suspend fun byId(id: String): TokenEntity?

    @Query("SELECT * FROM queue_tokens WHERE idempotencyKey = :key LIMIT 1")
    suspend fun byKey(key: String): TokenEntity?

    @Query("SELECT * FROM queue_tokens WHERE activeSlot = :slot LIMIT 1")
    suspend fun byActiveSlot(slot: String): TokenEntity?

    @Query("SELECT MAX(number) FROM queue_tokens WHERE branchId = :branchId AND serviceId = :serviceId")
    suspend fun maxNumber(branchId: String, serviceId: String): Int?

    @Query("SELECT MAX(version) FROM queue_tokens")
    suspend fun maxVersion(): Long?

    @Insert
    suspend fun insert(token: TokenEntity)

    @Update
    suspend fun update(token: TokenEntity)
}

@Database(entities = [TokenEntity::class], version = 1, exportSchema = true)
abstract class QueueFlowDatabase : RoomDatabase() {
    abstract fun tokens(): QueueTokenDao
}
