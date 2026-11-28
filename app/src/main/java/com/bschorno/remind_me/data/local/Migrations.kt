package com.bschorno.remind_me.data.local

import androidx.room.DeleteColumn
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration

/**
 * Every hand-written migration, registered on the database builder and exercised by
 * MigrationTest. There is no destructive fallback, so a schema change without a migration
 * crashes on upgrade instead of silently deleting the user's to-dos.
 *
 * To change the schema:
 * 1. Edit the entity and bump [AppDatabase] `version`.
 * 2. Build once: Room writes `app/schemas/<package>.AppDatabase/<version>.json`. Commit it.
 * 3. Add the migration:
 *    - Additive changes (new column with a default, new table): prefer an auto-migration,
 *      `autoMigrations = [AutoMigration(from = 1, to = 2)]` on @Database.
 *    - Renames, deletes or data rewrites: write one here, e.g.
 *      ```
 *      val MIGRATION_1_2 = object : Migration(1, 2) {
 *          override fun migrate(db: SupportSQLiteDatabase) {
 *              db.execSQL("ALTER TABLE todo_items ADD COLUMN snoozedUntilMillis INTEGER")
 *          }
 *      }
 *      ```
 *      and add it to [ALL_MIGRATIONS].
 * 4. Run MigrationTest (connectedDebugAndroidTest).
 */
val ALL_MIGRATIONS: Array<Migration> = arrayOf()

/** Auto-migration 3 -> 4 needs to be told the dropped column is intentional. */
@DeleteColumn(tableName = "todo_items", columnName = "recurrenceAnchorMillis")
class Migration3To4 : AutoMigrationSpec
