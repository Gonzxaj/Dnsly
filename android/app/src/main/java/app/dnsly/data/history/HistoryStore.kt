package app.dnsly.data.history

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Persistent history (ARCHITECTURE §4, Room). Writes are fire-and-forget on an IO scope:
 * a lost entry is better than blocking the engine thread.
 */
object HistoryStore {
    private const val RETENTION_MS = 90L * 24 * 60 * 60 * 1000
    private const val MAX_ENTRIES = 500
    /** The retention delete runs once every this many inserts, not on each one. */
    private const val PURGE_EVERY = 25

    private var db: AppDatabase? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val insertsSincePurge = AtomicInteger(0)

    @Synchronized
    private fun database(context: Context): AppDatabase =
        db ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "dnsly.db")
            .build().also { db = it }

    /** Newest first. */
    fun events(context: Context): Flow<List<HistoryEntry>> = database(context).history().recent(MAX_ENTRIES)

    internal fun record(context: Context, record: HistoryRecord) {
        val d = database(context)
        scope.launch {
            val dao = d.history()
            dao.insert(HistoryEntry(timestampMs = System.currentTimeMillis(), kind = record.kind, detail = record.detail))
            if (insertsSincePurge.incrementAndGet() >= PURGE_EVERY) {
                insertsSincePurge.set(0)
                dao.deleteOlderThan(System.currentTimeMillis() - RETENTION_MS)
            }
        }
    }
}
