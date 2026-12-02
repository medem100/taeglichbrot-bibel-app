/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.feature.settings

import android.content.Context
import android.net.Uri
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.soltau.taeglichbrot.core.data.IoDispatcher
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** Sicherungsdatei über das Storage Access Framework lesen und schreiben, ohne Speicher-Permission (F09). */
internal interface BackupDocuments {
    /** Schreibt [text] als UTF-8 und ersetzt den bisherigen Inhalt. Wirft bei Fehlern. */
    suspend fun write(uri: Uri, text: String)

    /**
     * Liest höchstens [maxChars] + 1 Zeichen (docs/12-sicherheit.md): Eine zu große Datei wird nicht ganz in den
     * Speicher geladen, der Import erkennt sie an der Länge. `null`, wenn die Datei nicht lesbar ist.
     */
    suspend fun read(uri: Uri, maxChars: Int): String?
}

internal class ContentResolverBackupDocuments @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val io: CoroutineDispatcher,
) : BackupDocuments {
    override suspend fun write(uri: Uri, text: String): Unit = withContext(io) {
        val out = requireNotNull(context.contentResolver.openOutputStream(uri, "wt")) { "Kein Ausgabestrom" }
        out.use { it.write(text.toByteArray(Charsets.UTF_8)) }
    }

    override suspend fun read(uri: Uri, maxChars: Int): String? = withContext(io) {
        runCatching {
            val input = requireNotNull(context.contentResolver.openInputStream(uri)) { "Kein Eingabestrom" }
            input.bufferedReader(Charsets.UTF_8).use { reader ->
                val text = StringBuilder()
                val buffer = CharArray(BUFFER_SIZE)
                while (text.length <= maxChars) {
                    val count = reader.read(buffer)
                    if (count < 0) break
                    text.appendRange(buffer, 0, count)
                }
                text.toString()
            }
        }.getOrNull()
    }

    private companion object {
        const val BUFFER_SIZE = 8 * 1024
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class BackupDocumentsModule {
    @Binds
    abstract fun bindBackupDocuments(documents: ContentResolverBackupDocuments): BackupDocuments
}
