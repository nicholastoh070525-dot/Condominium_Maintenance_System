package com.example.condominium_maintenance_system.data.remote

import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

class RealtimeSyncRepository {
    private val changes = MutableSharedFlow<Unit>(extraBufferCapacity = 64)
    private val jobs = mutableListOf<Job>()

    @OptIn(FlowPreview::class)
    @Synchronized
    fun start(scope: CoroutineScope, onRefresh: () -> Unit) {
        if (!SupabaseProvider.isConfigured || jobs.isNotEmpty()) return
        jobs += scope.launch {
            changes
                .debounce(300.milliseconds)
                .collect { onRefresh() }
        }
        RealtimeSyncRules.tables.forEach { table ->
            jobs += scope.launch {
                val channel = SupabaseProvider.client.channel(
                    "condotrack-$table-${UUID.randomUUID()}"
                )
                val changeFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                    this.table = table
                }
                channel.subscribe()
                try {
                    changeFlow.collect { changes.tryEmit(Unit) }
                } finally {
                    channel.unsubscribe()
                }
            }
        }
    }

    @Synchronized
    fun stop() {
        jobs.forEach(Job::cancel)
        jobs.clear()
    }
}
