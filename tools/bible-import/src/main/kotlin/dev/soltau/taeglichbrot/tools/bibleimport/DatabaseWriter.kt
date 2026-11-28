/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.tools.bibleimport

import java.io.File
import java.sql.Connection
import java.sql.DriverManager
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Schreibt die SQLite-Datei. Die Tabellen entstehen aus dem von Room exportierten Schema (L8), nicht aus eigenem SQL,
 * damit Room die Datei mit `createFromAsset` ohne Abweichung öffnet.
 */
internal object DatabaseWriter {
    // JDBC-Parameter zählen ab 1.
    private const val THIRD = 3
    private const val FOURTH = 4
    private const val FIFTH = 5

    fun write(bible: CleanBible, roomSchema: File, meta: Map<String, String>, output: File) {
        val schema = Json.parseToJsonElement(roomSchema.readText()).jsonObject.getValue("database").jsonObject
        val version = schema.getValue("version").jsonPrimitive.int
        output.parentFile.mkdirs()
        output.delete()
        DriverManager.getConnection("jdbc:sqlite:${output.absolutePath}").use { db ->
            db.autoCommit = false
            db.createStatement().use { statement ->
                schema.getValue("entities").jsonArray.map { it.jsonObject }.forEach { entity ->
                    val table = entity.getValue("tableName").jsonPrimitive.content
                    val sql = entity.getValue("createSql").jsonPrimitive.content.replace("\${TABLE_NAME}", table)
                    statement.execute(sql)
                }
                schema.getValue("setupQueries").jsonArray.forEach { statement.execute(it.jsonPrimitive.content) }
            }
            insertBooks(db, bible)
            insertVerses(db, bible)
            insertMeta(db, meta)
            db.commit()
            db.autoCommit = true
            db.createStatement().use {
                it.execute("PRAGMA user_version = $version")
                it.execute("VACUUM")
            }
        }
    }

    private fun insertBooks(db: Connection, bible: CleanBible) {
        db.prepareStatement("INSERT INTO book (id, name, short_name, testament, chapter_count) VALUES (?, ?, ?, ?, ?)")
            .use { insert ->
                bible.books.forEach { book ->
                    insert.setInt(1, book.info.id)
                    insert.setString(2, book.info.name)
                    insert.setString(THIRD, book.info.shortName)
                    insert.setString(FOURTH, book.info.testament)
                    insert.setInt(FIFTH, book.chapterCount)
                    insert.addBatch()
                }
                insert.executeBatch()
            }
    }

    private fun insertVerses(db: Connection, bible: CleanBible) {
        db.prepareStatement("INSERT INTO verse (book_id, chapter, verse, text) VALUES (?, ?, ?, ?)").use { insert ->
            bible.verses.forEach { verse ->
                insert.setInt(1, verse.bookId)
                insert.setInt(2, verse.chapter)
                insert.setInt(THIRD, verse.verse)
                insert.setString(FOURTH, verse.text)
                insert.addBatch()
            }
            insert.executeBatch()
        }
    }

    private fun insertMeta(db: Connection, meta: Map<String, String>) {
        db.prepareStatement("INSERT INTO meta (`key`, value) VALUES (?, ?)").use { insert ->
            meta.forEach { (key, value) ->
                insert.setString(1, key)
                insert.setString(2, value)
                insert.addBatch()
            }
            insert.executeBatch()
        }
    }
}
