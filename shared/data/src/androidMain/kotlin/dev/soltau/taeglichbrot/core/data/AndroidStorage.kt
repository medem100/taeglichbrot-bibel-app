/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import dev.soltau.taeglichbrot.core.data.db.AppDatabase

/** Android-Speicherorte wie bisher: `datastore/<name>.preferences_pb` und `databases/app.db` (F09). */
public object AndroidStorage {
    public fun settingsRepository(context: Context): SettingsRepository = settingsRepository(
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile(StorageFiles.SETTINGS) },
    )

    public fun deviceStateRepository(context: Context): DeviceStateRepository = deviceStateRepository(
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile(StorageFiles.DEVICE_STATE) },
    )

    /** Room über das System-SQLite von Android, wie vor dem KMP-Umbau (D59). */
    public fun progressRepository(context: Context): ProgressRepository = RoomProgressRepository(
        Room.databaseBuilder(context, AppDatabase::class.java, StorageFiles.APP_DB).build(),
    )
}
