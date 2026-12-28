package com.bschorno.remind_me.data.local

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

// Schema changes: see Migrations.kt for the steps.
@Database(
    entities = [ToDoEntity::class],
    version = 5,
    exportSchema = true,
    autoMigrations = [
        // 1 -> 2: nullable todo_items.recurrenceAnchorMillis (null = anchored at due date).
        AutoMigration(from = 1, to = 2),
        // 2 -> 3: nullable todo_items.snoozedUntilMillis (null = not snoozed).
        AutoMigration(from = 2, to = 3),
        // 3 -> 4: recurrenceEvery INTEGER NOT NULL DEFAULT 1 (every N units); drops
        // recurrenceAnchorMillis, unused since next dates count from the completion day.
        AutoMigration(from = 3, to = 4, spec = Migration3To4::class),
        // 4 -> 5: repeatReminderDaily INTEGER NOT NULL DEFAULT 0 (off for existing tasks).
        AutoMigration(from = 4, to = 5)
    ]
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun toDoDao(): ToDoDao

    companion object {
        const val DATABASE_NAME = "remind_me_db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).addMigrations(*ALL_MIGRATIONS).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
