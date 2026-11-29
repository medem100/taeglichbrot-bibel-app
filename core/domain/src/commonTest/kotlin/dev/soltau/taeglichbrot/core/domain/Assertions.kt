/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.domain

import kotlin.test.assertEquals
import kotlin.test.assertNull

/*
 * Kleiner Ersatz für Truth (nur JVM) in commonTest, damit die Regel-Tests auch im iOS-Simulator laufen
 * (docs/10-ios.md). Enthält nur, was die Tests hier brauchen.
 */

class Subject(private val actual: Any?) {
    fun isEqualTo(expected: Any?) = assertEquals(expected, actual)

    fun isNull() = assertNull(actual)

    fun isTrue() = assertEquals(true, actual)

    fun isFalse() = assertEquals(false, actual)
}

class IterableSubject(private val actual: Iterable<*>) {
    fun isEqualTo(expected: Any?) = assertEquals(expected, actual)

    fun hasSize(expected: Int) = assertEquals(expected, actual.count(), "Größe von $actual")

    /** Gleiche Elemente in beliebiger Reihenfolge; mit [Ordered.inOrder] auch in dieser Reihenfolge. */
    fun containsExactly(vararg expected: Any?): Ordered {
        val actualList = actual.toList()
        val expectedList = expected.toList()
        assertEquals(counts(expectedList), counts(actualList), "Inhalt von $actualList")
        return Ordered { assertEquals(expectedList, actualList, "Reihenfolge") }
    }

    private fun counts(list: List<Any?>): Map<Any?, Int> = list.groupingBy { it }.eachCount()

    fun interface Ordered {
        fun inOrder()
    }
}

fun assertThat(actual: Iterable<*>): IterableSubject = IterableSubject(actual)

fun assertThat(actual: Any?): Subject = Subject(actual)
