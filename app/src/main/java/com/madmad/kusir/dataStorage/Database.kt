package com.madmad.kusir.dataStorage

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ListBelanja::class],
    version = 1,
    exportSchema = false
)
abstract class ListBelanjaDb : RoomDatabase() {

    abstract fun belanjaDao(): ListBelanjaDao

    companion object {
        @Volatile private var INSTANCE: ListBelanjaDb? = null

        fun getInstance(context: Context): ListBelanjaDb =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    ListBelanjaDb::class.java,
                    "list_belanja_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
