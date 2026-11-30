/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.soltau.taeglichbrot.core.data.db.AppDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import okio.Path.Companion.toPath
import platform.Foundation.NSFileManager

/**
 * Speicherorte auf iOS (docs/10-ios.md): alles unter [directory] (Application Support der App), wie auf Android
 * `datastore/<name>.preferences_pb` und `app.db`. Room nutzt das mitgelieferte SQLite (`BundledSQLiteDriver`, D80).
 * iCloud-/Geräte-Backup sichert den Ordner automatisch (D73).
 */
public object IosStorage {
    public fun settingsRepository(directory: String): SettingsRepository =
        settingsRepository(dataStore(directory, StorageFiles.SETTINGS))

    public fun deviceStateRepository(directory: String): DeviceStateRepository =
        deviceStateRepository(dataStore(directory, StorageFiles.DEVICE_STATE))

    public fun progressRepository(directory: String): ProgressRepository = RoomProgressRepository(
        Room.databaseBuilder<AppDatabase>(name = "${ensureDirectory(directory)}/${StorageFiles.APP_DB}")
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build(),
    )

    /** SQLite legt keine Ordner an; Application Support gibt es beim ersten Start noch nicht. */
    @OptIn(ExperimentalForeignApi::class)
    private fun ensureDirectory(directory: String): String {
        NSFileManager.defaultManager.createDirectoryAtPath(
            directory,
            withIntermediateDirectories = true,
            attributes = null,
            error = null,
        )
        return directory
    }

    private fun dataStore(directory: String, name: String): DataStore<Preferences> =
        PreferenceDataStoreFactory.createWithPath(
            produceFile = { "$directory/datastore/$name.preferences_pb".toPath() },
        )
}
