package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "creations")
data class CreationEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val mediaType: String,
  val prompt: String,
  val modelId: String,
  val localFilePath: String,
  val remoteUrl: String? = null,
  val extraMeta: String = "",
  val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface CreationDao {
  @Query("SELECT * FROM creations ORDER BY createdAt DESC")
  fun getAllCreations(): Flow<List<CreationEntity>>

  @Query("SELECT * FROM creations WHERE mediaType = :mediaType ORDER BY createdAt DESC")
  fun getCreationsByType(mediaType: String): Flow<List<CreationEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(creation: CreationEntity): Long

  @Query("DELETE FROM creations WHERE id = :id")
  suspend fun deleteById(id: Long)
}

@Database(entities = [CreationEntity::class], version = 1, exportSchema = false)
abstract class OxionDatabase : RoomDatabase() {
  abstract fun creationDao(): CreationDao

  companion object {
    @Volatile
    private var INSTANCE: OxionDatabase? = null

    fun getInstance(context: Context): OxionDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          OxionDatabase::class.java,
          "oxion_studio_db"
        ).build().also { INSTANCE = it }
      }
    }
  }
}
