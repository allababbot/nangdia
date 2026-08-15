package com.arisman.nangdia.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.arisman.nangdia.data.local.dao.WatchlistDao
import com.arisman.nangdia.data.local.entity.WatchlistEntity

@Database(
    entities = [WatchlistEntity::class],
    version = 4,
    exportSchema = false
)
abstract class PilemDatabase : RoomDatabase() {
    abstract val watchlistDao: WatchlistDao

    companion object {
        const val DATABASE_NAME = "pilem_db"

        /**
         * Explicit migrations for schema changes. The schema has been stable at
         * version 4 since the app's first release, so no migrations exist yet.
         * Any future version bump MUST add a [androidx.room.migration.Migration]
         * here instead of relying on destructive fallback.
         */
        val MIGRATIONS: Array<androidx.room.migration.Migration> = arrayOf()
    }
}

