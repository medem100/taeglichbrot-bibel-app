/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.bible.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** Luther 1912, schreibgeschützt, aus dem Asset `bible/luther1912.db` (erzeugt von :tools:bible-import). */
@Database(entities = [BookEntity::class, VerseEntity::class, MetaEntity::class], version = 1, exportSchema = true)
internal abstract class BibleDatabase : RoomDatabase() {
    abstract fun dao(): BibleDao

    companion object {
        const val ASSET_PATH = "bible/luther1912.db"
        private const val FILE_NAME = "luther1912.db"

        fun create(context: Context): BibleDatabase =
            Room.databaseBuilder(context, BibleDatabase::class.java, FILE_NAME)
                .createFromAsset(ASSET_PATH)
                .build()
    }
}
