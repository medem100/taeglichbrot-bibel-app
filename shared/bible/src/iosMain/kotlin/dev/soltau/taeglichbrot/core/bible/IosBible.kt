/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.bible

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.soltau.taeglichbrot.core.bible.db.BibleDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey

/**
 * Bibel auf iOS (docs/10-ios.md): Die mitgelieferte `luther1912.db` aus dem App-Bundle wird beim ersten Start
 * nach [directory] kopiert (Room braucht eine beschreibbare Datei für seine Identitätsprüfung) und vom Backup
 * ausgenommen. [versesOfTheDay] ist der Inhalt von `verses_of_the_day.txt` aus dem Bundle.
 */
public object IosBible {
    @OptIn(ExperimentalForeignApi::class)
    public fun repository(bundledDatabasePath: String, directory: String, versesOfTheDay: String): BibleRepository {
        val target = "$directory/${BibleDatabase.FILE_NAME}"
        val files = NSFileManager.defaultManager
        if (!files.fileExistsAtPath(target)) {
            files.createDirectoryAtPath(directory, withIntermediateDirectories = true, attributes = null, error = null)
            check(files.copyItemAtPath(bundledDatabasePath, toPath = target, error = null)) {
                "Bibel-Datenbank konnte nicht kopiert werden: $bundledDatabasePath"
            }
            NSURL.fileURLWithPath(target).setResourceValue(true, forKey = NSURLIsExcludedFromBackupKey, error = null)
        }
        val refs = parseVerseRefs(versesOfTheDay)
        return RoomBibleRepository(
            dao = Room.databaseBuilder<BibleDatabase>(name = target)
                .setDriver(BundledSQLiteDriver())
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()
                .dao(),
            verseRefs = { refs },
        )
    }
}
