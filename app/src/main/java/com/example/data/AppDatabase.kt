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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "levels")
data class LevelEntity(
    @PrimaryKey val id: String,
    val levelNumber: Int,
    val title: String,
    val requiredSeconds: Long,
    val subtitle: String,
    val loveLetter: String,
    val iconKey: String,
    val isCustom: Boolean = false,
    val isClaimed: Boolean = false,
    val customNote: String = "",
)

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val filePath: String,
    val caption: String,
    val location: String,
    val dateEpochMillis: Long,
    val levelId: String?,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Dao
interface LevelDao {
    @Query("SELECT * FROM levels ORDER BY requiredSeconds ASC, levelNumber ASC")
    fun observeAll(): Flow<List<LevelEntity>>

    @Query("SELECT COUNT(*) FROM levels")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(levels: List<LevelEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(level: LevelEntity)

    @Query("UPDATE levels SET isClaimed = :claimed WHERE id = :id")
    suspend fun setClaimed(id: String, claimed: Boolean)

    @Query("UPDATE levels SET customNote = :note WHERE id = :id")
    suspend fun updateCustomNote(id: String, note: String)

    @Query("UPDATE levels SET loveLetter = :letter, title = :title, subtitle = :subtitle WHERE id = :id")
    suspend fun updateDetails(id: String, title: String, subtitle: String, letter: String)

    @Query("DELETE FROM levels WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustom(id: String)
}

@Dao
interface MemoryDao {
    @Query("SELECT * FROM memories ORDER BY dateEpochMillis DESC, createdAt DESC")
    fun observeAll(): Flow<List<MemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(memory: MemoryEntity): Long

    @Query("UPDATE memories SET caption = :caption, location = :location, levelId = :levelId, dateEpochMillis = :dateEpochMillis, isFavorite = :isFavorite WHERE id = :id")
    suspend fun update(
        id: Long,
        caption: String,
        location: String,
        levelId: String?,
        dateEpochMillis: Long,
        isFavorite: Boolean,
    )

    @Query("UPDATE memories SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE memories SET levelId = NULL WHERE levelId = :levelId")
    suspend fun unlinkLevel(levelId: String)

    @Query("DELETE FROM memories WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM memories WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): MemoryEntity?
}

@Database(
    entities = [LevelEntity::class, MemoryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun levelDao(): LevelDao
    abstract fun memoryDao(): MemoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bizim_hikaye.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
