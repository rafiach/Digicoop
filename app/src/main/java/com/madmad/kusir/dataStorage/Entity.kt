package com.madmad.kusir.dataStorage

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "list_belanja")
data class ListBelanja(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String,
    val count: Int
)