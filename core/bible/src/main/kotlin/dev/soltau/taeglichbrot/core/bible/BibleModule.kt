/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.bible

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
public object BibleModule {
    @Provides
    @Singleton
    public fun provideBibleRepository(@ApplicationContext context: Context): BibleRepository =
        createBibleRepository(context)

    internal fun createBibleRepository(context: Context): BibleRepository = AndroidBible.repository(context)
}
