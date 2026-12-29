package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.SignalResult
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "practice_runs")
data class PracticeRunEntity(
    @PrimaryKey val id: String,
    val timestamp: Long,
    val payloadJson: String
)

@Dao
interface PracticeRunDao {
    @Query("SELECT * FROM practice_runs ORDER BY timestamp DESC LIMIT 12")
    fun getRecentRuns(): Flow<List<PracticeRunEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRun(run: PracticeRunEntity)

    @Query("DELETE FROM practice_runs WHERE id NOT IN (SELECT id FROM practice_runs ORDER BY timestamp DESC LIMIT 12)")
    suspend fun trimToLatest12()

    @Query("DELETE FROM practice_runs")
    suspend fun clearAll()
}

@Database(entities = [PracticeRunEntity::class], version = 1, exportSchema = false)
abstract class PracticeHistoryDatabase : RoomDatabase() {
    abstract fun practiceRunDao(): PracticeRunDao

    companion object {
        @Volatile
        private var INSTANCE: PracticeHistoryDatabase? = null

        fun getInstance(context: Context): PracticeHistoryDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PracticeHistoryDatabase::class.java,
                    "trading_signal_bot.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class PracticeHistoryRepository(private val dao: PracticeRunDao) {
    private val moshi = Moshi.Builder().build()
    private val adapter = moshi.adapter(SignalResult::class.java)

    val recentRuns: Flow<List<SignalResult>> = dao.getRecentRuns().map { entities ->
        entities.mapNotNull { entity ->
            runCatching { adapter.fromJson(entity.payloadJson) }.getOrNull()
        }
    }

    suspend fun saveRun(result: SignalResult) {
        val json = adapter.toJson(result)
        dao.insertRun(
            PracticeRunEntity(
                id = result.id,
                timestamp = result.timestamp,
                payloadJson = json
            )
        )
        dao.trimToLatest12()
    }

    suspend fun clearHistory() {
        dao.clearAll()
    }
}
