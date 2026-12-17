package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [SavedCalculationEntity::class],
    version = 2,
    exportSchema = false
)
abstract class PostCalcDatabase : RoomDatabase() {
    abstract fun savedCalculationDao(): SavedCalculationDao

    companion object {
        @Volatile
        private var INSTANCE: PostCalcDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE saved_calculations ADD COLUMN elevationDirectionName TEXT NOT NULL DEFAULT 'BELOW_ROAD'"
                )
                db.execSQL(
                    "ALTER TABLE saved_calculations ADD COLUMN mountTypeName TEXT NOT NULL DEFAULT 'ANCHOR_BASE'"
                )
            }
        }

        fun getInstance(context: Context): PostCalcDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PostCalcDatabase::class.java,
                    "postcalc_offline.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
