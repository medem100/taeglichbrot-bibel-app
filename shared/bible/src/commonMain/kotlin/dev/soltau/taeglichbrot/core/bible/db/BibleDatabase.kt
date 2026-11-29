/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.bible.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

/**
 * Luther 1912, schreibgeschützt (erzeugt von :tools:bible-import). Android öffnet sie aus dem Asset
 * `bible/luther1912.db`, iOS aus dem App-Bundle (docs/10-ios.md).
 */
@Database(entities = [BookEntity::class, VerseEntity::class, MetaEntity::class], version = 1, exportSchema = true)
@ConstructedBy(BibleDatabaseConstructor::class)
internal abstract class BibleDatabase : RoomDatabase() {
    abstract fun dao(): BibleDao

    companion object {
        const val ASSET_PATH = "bible/luther1912.db"
        const val FILE_NAME = "luther1912.db"
        const val VERSES_OF_THE_DAY = "bible/verses_of_the_day.txt"
    }
}

/** Von Room (KSP) je Plattform erzeugt; nötig für die Nicht-Android-Ziele (Room KMP). */
@Suppress("KotlinNoActualForExpect")
internal expect object BibleDatabaseConstructor : RoomDatabaseConstructor<BibleDatabase> {
    override fun initialize(): BibleDatabase
}
