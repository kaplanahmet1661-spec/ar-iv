package com.kurumsal.arsiv.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

val CATEGORIES = listOf("Sözleşme", "Fatura", "Yazışma", "Rapor", "İK", "Diğer")

@Entity(tableName = "documents")
data class ArchiveDoc(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val refNo: String,
    val category: String,
    val docDate: Long,
    val description: String,
    val fileName: String? = null,
    val filePath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface DocDao {
    @Query(
        """SELECT * FROM documents
           WHERE (:cat = '' OR category = :cat)
           AND (title LIKE '%' || :q || '%' OR refNo LIKE '%' || :q || '%' OR description LIKE '%' || :q || '%')
           ORDER BY docDate DESC, id DESC"""
    )
    fun observe(q: String, cat: String): Flow<List<ArchiveDoc>>

    @Query("SELECT * FROM documents WHERE id = :id")
    fun observeOne(id: Long): Flow<ArchiveDoc?>

    @Query("SELECT COUNT(*) FROM documents")
    fun count(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(doc: ArchiveDoc): Long

    @Delete
    suspend fun delete(doc: ArchiveDoc)
}

@Database(entities = [ArchiveDoc::class], version = 1, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): DocDao

    companion object {
        @Volatile private var inst: AppDb? = null
        fun get(ctx: Context): AppDb = inst ?: synchronized(this) {
            inst ?: Room.databaseBuilder(ctx.applicationContext, AppDb::class.java, "arsiv.db")
                .build().also { inst = it }
        }
    }
}
