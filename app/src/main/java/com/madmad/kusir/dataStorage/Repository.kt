package com.madmad.kusir.dataStorage

import com.madmad.kusir.backend.DetectedSummary
import kotlinx.coroutines.flow.Flow
class BelanjaRepo(private val dao: ListBelanjaDao) {

    // Ambil semua data
    fun getAll(): Flow<List<ListBelanja>> = dao.getAll()

    // Insert atau tambah jumlah jika label sudah ada
    suspend fun insertOrAdd(label: String, count: Int) {
        val updatedRows = dao.increment(label, count)
        if (updatedRows == 0) {
            dao.insert(ListBelanja(label = label, count = count))
        }
    }

    // Insert list DetectedSummary (lebih efisien, dipakai untuk kamera)
    suspend fun insertOrAddAll(list: List<DetectedSummary>) {
        list.forEach { summary ->
            insertOrAdd(summary.label, summary.count)
        }
    }

    // Update item secara manual
    suspend fun update(item: ListBelanja) = dao.update(item)

    // Hapus satu item
    suspend fun delete(item: ListBelanja) = dao.delete(item)

    // Hapus semua item
    suspend fun clearAll() = dao.clearAll()

    // Ambil item berdasarkan label
    suspend fun findByLabel(label: String): ListBelanja? =
        dao.findByLabel(label)
}
