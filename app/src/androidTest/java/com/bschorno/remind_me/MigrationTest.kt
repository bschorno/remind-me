package com.bschorno.remind_me

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.bschorno.remind_me.data.local.ALL_MIGRATIONS
import com.bschorno.remind_me.data.local.AppDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Upgrades a database created from the oldest exported schema (app/schemas) to the current
 * version through ALL_MIGRATIONS and checks that Room accepts the result and no data is lost.
 *
 * For migrations that transform data, add a dedicated test that
 * uses helper.runMigrationsAndValidate(TEST_DB, toVersion, true, MIGRATION_x_y) and checks
 * the transformed rows.
 */
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @Test
    fun migrateFromOldestSchemaToLatestKeepsToDos() {
        helper.createDatabase(TEST_DB, OLDEST_VERSION).apply {
            // Columns as they exist in schemas/.../1.json.
            execSQL(
                """
                INSERT INTO todo_items (id, title, description, dueDateMillis, recurrenceInterval,
                    iconName, category, priority, isCompleted, completedAtMillis, createdAtMillis,
                    notificationEnabled)
                VALUES (1, 'Water plants', '', 1767225600000, 'WEEKLY', 'home', 'Home', 'MEDIUM',
                    0, NULL, 1767000000000, 1)
                """.trimIndent()
            )
            close()
        }

        // Opening through Room runs every migration and validates the final schema against
        // the current entities; a missing or wrong migration fails here.
        val db = Room.databaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AppDatabase::class.java,
            TEST_DB
        ).addMigrations(*ALL_MIGRATIONS).build()

        try {
            val item = runBlocking { db.toDoDao().getToDoByIdDirect(1) }
            assertNotNull(item)
            assertEquals("Water plants", item!!.title)
            assertEquals("WEEKLY", item.recurrenceInterval)
            assertEquals(1767225600000, item.dueDateMillis)
            // Added in v3; pre-existing rows are not snoozed.
            assertNull(item.snoozedUntilMillis)
            // Added in v4 (recurrenceAnchorMillis dropped); existing series repeat every 1 unit.
            assertEquals(1, item.recurrenceEvery)
            // Added in v5; existing tasks don't repeat their reminder daily.
            assertEquals(false, item.repeatReminderDaily)
        } finally {
            db.close()
        }
    }

    private companion object {
        const val TEST_DB = "migration-test"
        const val OLDEST_VERSION = 1
    }
}
