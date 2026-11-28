/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.bible.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

// Schema der schreibgeschützten Bibel-Datenbank (docs/03-datenmodell.md). Diese Entities sind die Quelle:
// Room exportiert daraus core/bible/schemas/…/1.json, und :tools:bible-import legt die Tabellen mit genau diesem SQL an.

@Entity(tableName = "book")
internal data class BookEntity(
    @PrimaryKey val id: Int,
    val name: String,
    @ColumnInfo(name = "short_name") val shortName: String,
    val testament: String,
    @ColumnInfo(name = "chapter_count") val chapterCount: Int,
)

@Entity(
    tableName = "verse",
    primaryKeys = ["book_id", "chapter", "verse"],
    foreignKeys = [ForeignKey(entity = BookEntity::class, parentColumns = ["id"], childColumns = ["book_id"])],
)
internal data class VerseEntity(
    @ColumnInfo(name = "book_id") val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val text: String,
)

@Entity(tableName = "meta")
internal data class MetaEntity(
    @PrimaryKey val key: String,
    val value: String,
)
