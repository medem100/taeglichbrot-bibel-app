/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import dev.soltau.taeglichbrot.core.data.db.AppDatabase
import dev.soltau.taeglichbrot.core.model.AppClock
import java.io.File
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

internal val BERLIN: TimeZone = TimeZone.of("Europe/Berlin")

internal fun at(year: Int, month: Int, day: Int, hour: Int = 12, minute: Int = 0): Instant =
    LocalDateTime(year, month, day, hour, minute).toInstant(BERLIN)

internal class TestClock(var instant: Instant, var zone: TimeZone = BERLIN) : AppClock {
    override fun now(): Instant = instant

    override fun timeZone(): TimeZone = zone
}

internal fun context(): Context = ApplicationProvider.getApplicationContext()

internal fun inMemoryDatabase(): AppDatabase =
    Room.inMemoryDatabaseBuilder(context(), AppDatabase::class.java).allowMainThreadQueries().build()

/** DataStore in einer eigenen Datei pro Test. */
internal fun testDataStore(scope: CoroutineScope, name: String): DataStore<Preferences> {
    val file = File(context().filesDir, "test-$name-${System.nanoTime()}.preferences_pb")
    return PreferenceDataStoreFactory.create(scope = scope) { file }
}
