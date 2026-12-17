package org.umn.multimedianusantaraclinic.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.local.auth.AuthDao
import org.umn.multimedianusantaraclinic.data.local.auth.UserIdLookupDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActivityRealtimeSyncManager @Inject constructor(
    private val supabase: SupabaseClient,
    private val authDao: AuthDao,
    private val activityRepository: ActivityRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var isStarted = false

    @OptIn(ExperimentalCoroutinesApi::class)
    fun start() {
        if (isStarted) return
        isStarted = true

        scope.launch {
            authDao.observeCurrentAuth()
                .distinctUntilChangedBy { it?.id }
                .collectLatest { auth ->
                    if (auth == null) return@collectLatest
                    listenForUserActivityUpdates(auth.id)
                }
        }
    }

    private suspend fun listenForUserActivityUpdates(authUid: String) {
        while (true) {
            val channel = supabase.channel("activity-updates-$authUid")
            try {
                val remoteUserId = supabase.postgrest.from("users")
                    .select(columns = Columns.list("user_id")) {
                        filter { eq("auth_id", authUid) }
                        limit(1)
                    }
                    .decodeSingleOrNull<UserIdLookupDto>()
                    ?.userId

                if (remoteUserId == null) {
                    delay(10_000L)
                    continue
                }

                runCatching { activityRepository.refreshUserActivities() }

                coroutineScope {
                    channel.postgresChangeFlow<PostgresAction.Update>(schema = "public") {
                        table = "activity_details"
                        filter("user_id", FilterOperator.EQ, remoteUserId)
                    }
                        .onEach {
                            runCatching { activityRepository.refreshUserActivities() }
                        }
                        .launchIn(this)

                    channel.subscribe(blockUntilSubscribed = true)
                    awaitCancellation()
                }
            } catch (e: CancellationException) {
                runCatching { supabase.realtime.removeChannel(channel) }
                throw e
            } catch (_: Exception) {
                runCatching { supabase.realtime.removeChannel(channel) }
                delay(5_000L)
            }
        }
    }
}