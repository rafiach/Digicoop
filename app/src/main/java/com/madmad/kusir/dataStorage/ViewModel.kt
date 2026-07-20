package com.madmad.kusir.dataStorage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.util.copy
import com.madmad.kusir.backend.DetectedSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
class BelanjaViewModel(private val repo: BelanjaRepo) : ViewModel() {

    val listBelanjaAll: StateFlow<List<ListBelanja>> =
        repo.getAll()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun insertBelanja(summaries: List<DetectedSummary>) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.insertOrAddAll(summaries)
        }
    }

    fun update(item: ListBelanja) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.update(item)
        }
    }

    fun delete(item: ListBelanja) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.delete(item)
        }
    }

    fun clearAll() {
        viewModelScope.launch(Dispatchers.IO) {
            repo.clearAll()
        }
    }

    suspend fun findByLabel(label: String): ListBelanja? =
        repo.findByLabel(label)

    fun increaseCount(item: ListBelanja) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedItem = item.copy(count = item.count + 1)
            repo.update(updatedItem)
        }
    }

    fun decreaseCount(item: ListBelanja) {
        viewModelScope.launch(Dispatchers.IO) {
            if (item.count > 1) {
                val updatedItem = item.copy(count = item.count - 1)
                repo.update(updatedItem)
            } else {
                repo.delete(item)
            }
        }
    }
}
