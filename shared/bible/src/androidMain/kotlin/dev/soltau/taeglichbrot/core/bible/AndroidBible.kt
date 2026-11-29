/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.bible

import android.content.Context
import androidx.room.Room
import dev.soltau.taeglichbrot.core.bible.db.BibleDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Bibel auf Android wie vor dem KMP-Umbau: Room `createFromAsset` aus `bible/luther1912.db`, Vers-des-Tages-Liste
 * aus `bible/verses_of_the_day.txt`. Die Assets liegen in :core:bible.
 */
public object AndroidBible {
    public fun repository(context: Context): BibleRepository = RoomBibleRepository(
        dao = Room.databaseBuilder(context, BibleDatabase::class.java, BibleDatabase.FILE_NAME)
            .createFromAsset(BibleDatabase.ASSET_PATH)
            .build()
            .dao(),
        verseRefs = {
            withContext(Dispatchers.IO) {
                context.assets.open(BibleDatabase.VERSES_OF_THE_DAY).bufferedReader().use {
                    parseVerseRefs(it.readText())
                }
            }
        },
    )
}
