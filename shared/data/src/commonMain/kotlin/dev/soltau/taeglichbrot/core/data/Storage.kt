/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

/*
 * Öffentliche Fabriken für die Repositories (D79): Die Klassen selbst bleiben `internal`. Android baut sie in
 * `DataModule` (:core:data, Hilt), iOS im `IosGraph` (:shared:ios).
 */

/** DataStore `settings` (docs/03), im Backup. */
public fun settingsRepository(store: DataStore<Preferences>): SettingsRepository = DataStoreSettingsRepository(store)

/** DataStore `device_state` (docs/03), nicht im Backup. */
public fun deviceStateRepository(store: DataStore<Preferences>): DeviceStateRepository =
    DataStoreDeviceStateRepository(store)

/** Dateinamen der DataStores und der Datenbank, auf die sich die Backup-Regeln beziehen (F09). */
public object StorageFiles {
    public const val SETTINGS: String = DataStoreSettingsRepository.NAME
    public const val DEVICE_STATE: String = DataStoreDeviceStateRepository.NAME
    public const val APP_DB: String = "app.db"
}
