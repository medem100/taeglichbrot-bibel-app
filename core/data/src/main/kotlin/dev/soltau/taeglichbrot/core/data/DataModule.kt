/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

import android.content.Context
import android.os.SystemClock
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.soltau.taeglichbrot.core.data.db.AppDatabase
import dev.soltau.taeglichbrot.core.model.AppClock
import dev.soltau.taeglichbrot.core.model.ElapsedTimeSource
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.datetime.TimeZone

/** Scope, der so lange lebt wie der App-Prozess. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
public annotation class ApplicationScope

/** Systemuhr in der aktuellen Zeitzone des Handys (R19, R21). */
public object SystemAppClock : AppClock {
    override fun now(): Instant = Clock.System.now()

    override fun timeZone(): TimeZone = TimeZone.currentSystemDefault()
}

@Module
@InstallIn(SingletonComponent::class)
public object DataModule {
    @Provides
    @Singleton
    @ApplicationScope
    public fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Provides
    public fun provideClock(): AppClock = SystemAppClock

    @Provides
    public fun provideElapsedTimeSource(): ElapsedTimeSource = ElapsedTimeSource { SystemClock.elapsedRealtime() }

    @Provides
    @Singleton
    public fun provideSettingsRepository(@ApplicationContext context: Context): SettingsRepository =
        DataStoreSettingsRepository(
            PreferenceDataStoreFactory.create {
                context.preferencesDataStoreFile(DataStoreSettingsRepository.NAME)
            },
        )

    @Provides
    @Singleton
    public fun provideDeviceStateRepository(@ApplicationContext context: Context): DeviceStateRepository =
        DataStoreDeviceStateRepository(
            PreferenceDataStoreFactory.create {
                context.preferencesDataStoreFile(DataStoreDeviceStateRepository.NAME)
            },
        )

    @Provides
    @Singleton
    public fun provideProgressRepository(@ApplicationContext context: Context): ProgressRepository =
        RoomProgressRepository(AppDatabase.create(context))

    @Provides
    @Singleton
    public fun provideLockStateHolder(
        settings: SettingsRepository,
        progress: ProgressRepository,
        device: DeviceStateRepository,
        clock: AppClock,
        @ApplicationScope scope: CoroutineScope,
    ): LockStateHolder = LockStateHolder(settings, progress, device, clock, scope)

    @Provides
    public fun provideInstalledApps(@ApplicationContext context: Context): InstalledApps =
        PackageManagerInstalledApps(context)

    @Provides
    public fun provideLockedPackagesCleanup(
        settings: SettingsRepository,
        installed: InstalledApps,
    ): LockedPackagesCleanup = LockedPackagesCleanup(settings, installed)

    @Provides
    public fun provideBackupRepository(
        settings: SettingsRepository,
        progress: ProgressRepository,
        installed: InstalledApps,
        clock: AppClock,
    ): BackupRepository = BackupRepository(settings, progress, installed, clock)

    @Provides
    @Singleton
    public fun provideAccessibilityStatus(@ApplicationContext context: Context): AccessibilityStatus =
        AccessibilityStatus(context)

    @Provides
    public fun provideSystemRestrictions(@ApplicationContext context: Context): SystemRestrictions =
        AndroidSystemRestrictions(context)

    @Provides
    @Singleton
    public fun provideDayRolloverScheduler(
        @ApplicationContext context: Context,
        clock: AppClock,
    ): DayRolloverScheduler = DayRolloverScheduler(context, clock)
}
