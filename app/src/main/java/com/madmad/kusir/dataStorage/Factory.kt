package com.madmad.kusir.dataStorage

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class BelanjaViewModelFactory(private val context: Context) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(BelanjaViewModel::class.java)) {

            val db = ListBelanjaDb.getInstance(context)
            val repo = BelanjaRepo(db.belanjaDao())

            @Suppress("UNCHECKED_CAST")
            return BelanjaViewModel(repo) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
