package com.portfolio.queueflow.di

import android.content.Context
import androidx.room.Room
import com.portfolio.queueflow.data.branch.LocalBranchRepository
import com.portfolio.queueflow.data.auth.DemoAuthRepository
import com.portfolio.queueflow.data.checkin.BranchCodeScanner
import com.portfolio.queueflow.data.checkin.ManualBranchCodeScanner
import com.portfolio.queueflow.data.local.QueueFlowDatabase
import com.portfolio.queueflow.data.local.QueueTokenDao
import com.portfolio.queueflow.data.notifications.InAppNotificationSink
import com.portfolio.queueflow.data.notifications.NotificationSink
import com.portfolio.queueflow.data.queue.RoomQueueRepository
import com.portfolio.queueflow.data.realtime.InProcessRealtimeSource
import com.portfolio.queueflow.data.realtime.RealtimeSource
import com.portfolio.queueflow.domain.branch.BranchRepository
import com.portfolio.queueflow.domain.auth.AuthRepository
import com.portfolio.queueflow.domain.queue.QueueRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class QueueBindings {
    @Binds abstract fun auth(impl: DemoAuthRepository): AuthRepository
    @Binds abstract fun branches(impl: LocalBranchRepository): BranchRepository
    @Binds abstract fun queue(impl: RoomQueueRepository): QueueRepository
    @Binds abstract fun realtime(impl: InProcessRealtimeSource): RealtimeSource
    @Binds abstract fun notifications(impl: InAppNotificationSink): NotificationSink
    @Binds abstract fun scanner(impl: ManualBranchCodeScanner): BranchCodeScanner
}

@Module
@InstallIn(SingletonComponent::class)
object QueueDatabaseModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): QueueFlowDatabase =
        Room.databaseBuilder(context, QueueFlowDatabase::class.java, "queueflow-v2.db").build()

    @Provides
    fun tokens(database: QueueFlowDatabase): QueueTokenDao = database.tokens()
}
