package com.madmad.kusir.dataStorage

import androidx.room.*
import com.madmad.kusir.dataStorage.ListBelanja
import kotlinx.coroutines.flow.Flow

@Dao
interface ListBelanjaDao {

    @Query("SELECT * FROM list_belanja ORDER BY id DESC")
    fun getAll(): Flow<List<ListBelanja>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ListBelanja)

    @Update
    suspend fun update(item: ListBelanja)

    @Delete
    suspend fun delete(item: ListBelanja)

    @Query("DELETE FROM list_belanja")
    suspend fun clearAll()

    // Optimasi insert: update jika sudah ada
    @Query("UPDATE list_belanja SET count = count + :count WHERE label = :label")
    suspend fun increment(label: String, count: Int): Int

    @Query("SELECT * FROM list_belanja WHERE label = :label LIMIT 1")
    suspend fun findByLabel(label: String): ListBelanja?
}
