package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SavedCalculationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PostCalcDatabase : RoomDatabase() {
    abstract fun savedCalculationDao(): SavedCalculationDao

    companion object {
        @Volatile
        private var INSTANCE: PostCalcDatabase? = null

        fun getInstance(context: Context): PostCalcDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PostCalcDatabase::class.java,
                    "postcalc_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
