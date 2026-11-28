/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AppSelectionTest {
    private val roles = SystemRoles(
        ownPackage = "dev.soltau.taeglichbrot",
        launchers = setOf("com.google.android.apps.nexuslauncher"),
        dialers = setOf("com.google.android.dialer"),
        contacts = setOf("com.google.android.contacts"),
        settings = setOf("com.samsung.android.settings"),
        defaultSms = "com.google.android.apps.messaging",
        keyboards = setOf("com.google.android.inputmethod.latin"),
    )

    @Test
    fun excludedPackagesAreNeverSelectable() {
        val excluded = listOf(
            "dev.soltau.taeglichbrot",
            "com.google.android.apps.nexuslauncher",
            "com.google.android.dialer",
            "com.google.android.contacts",
            "com.samsung.android.settings",
            "com.android.settings",
            "com.android.systemui",
            "com.android.emergency",
            "com.google.android.apps.messaging",
            "com.google.android.inputmethod.latin",
        )
        excluded.forEach { assertThat(AppSelection.isSelectable(it, roles)).isFalse() }
        assertThat(AppSelection.isSelectable("com.instagram.android", roles)).isTrue()
        assertThat(AppSelection.isSelectable("com.instagram.android", SystemRoles("x"))).isTrue()
    }

    @Test
    fun searchIgnoresCaseButNotUmlauts() {
        assertThat(AppSelection.matches("Instagram", "insta")).isTrue()
        assertThat(AppSelection.matches("TikTok", "tik")).isTrue()
        assertThat(AppSelection.matches("YouTube", "you")).isTrue()
        assertThat(AppSelection.matches("YouTube", "yöu")).isFalse()
        assertThat(AppSelection.matches("Übersetzer", "über")).isTrue()
        assertThat(AppSelection.matches("YouTube", "  ")).isTrue()
    }

    @Test
    fun distractingAppsComeFirstAndOnlyOnce() {
        val apps = listOf("com.a", "com.instagram.android", "com.b", "com.zhiliaoapp.musically")
        val sections = AppSelection.sections(
            apps,
            listOf("com.zhiliaoapp.musically", "com.instagram.android", "com.not.installed", "com.instagram.android"),
        ) { it }
        assertThat(sections.distracting).containsExactly("com.zhiliaoapp.musically", "com.instagram.android").inOrder()
        assertThat(sections.all).containsExactly("com.a", "com.b").inOrder()
    }

    @Test
    fun packageListIgnoresCommentsAndBlankLines() {
        val list = AppSelection.parsePackageList(
            "# Kopf\ncom.instagram.android\n\ncom.zhiliaoapp.musically   # TikTok\n",
        )
        assertThat(list).containsExactly("com.instagram.android", "com.zhiliaoapp.musically").inOrder()
    }
}
