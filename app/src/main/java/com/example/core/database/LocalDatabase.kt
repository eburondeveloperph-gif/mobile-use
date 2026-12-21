package com.example.core.database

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

@Entity(tableName = "cached_conversations")
data class CachedConversationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val lastMessagePreview: String,
    val archived: Boolean,
    val pinned: Boolean,
    val messageCount: Long,
    val modelUsed: String,
    val updatedAtMillis: Long,
)

@Entity(tableName = "cached_messages")
data class CachedMessageEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val conversationId: String,
    val role: String,
    val text: String,
    val modality: String,
    val modelName: String?,
    val createdAtMillis: Long,
)

@Dao
interface NovaCacheDao {
    @Query("SELECT * FROM cached_conversations WHERE userId = :uid ORDER BY pinned DESC, updatedAtMillis DESC")
    fun observeConversations(uid: String): Flow<List<CachedConversationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConversations(items: List<CachedConversationEntity>)

    @Query("DELETE FROM cached_conversations WHERE id = :id")
    suspend fun deleteConversation(id: String)

    @Query("SELECT * FROM cached_messages WHERE userId = :uid AND conversationId = :convId ORDER BY createdAtMillis ASC")
    fun observeMessages(uid: String, convId: String): Flow<List<CachedMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessages(items: List<CachedMessageEntity>)

    @Query("SELECT * FROM cached_messages WHERE userId = :uid AND text LIKE '%' || :query || '%' ORDER BY createdAtMillis DESC LIMIT 20")
    suspend fun searchMessages(uid: String, query: String): List<CachedMessageEntity>

    @Query("DELETE FROM cached_conversations WHERE userId = :uid")
    suspend fun clearUserConversations(uid: String)

    @Query("DELETE FROM cached_messages WHERE userId = :uid")
    suspend fun clearUserMessages(uid: String)
}

@Database(
    entities = [CachedConversationEntity::class, CachedMessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NovaRoomDatabase : RoomDatabase() {
    abstract fun cacheDao(): NovaCacheDao

    companion object {
        @Volatile
        private var INSTANCE: NovaRoomDatabase? = null

        fun getInstance(context: Context): NovaRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NovaRoomDatabase::class.java,
                    "nova_live_cache.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
