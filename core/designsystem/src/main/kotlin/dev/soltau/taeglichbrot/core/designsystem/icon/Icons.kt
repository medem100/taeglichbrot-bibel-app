/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.designsystem.icon

import androidx.annotation.DrawableRes
import dev.soltau.taeglichbrot.core.designsystem.R

/**
 * Die erlaubten Icons (docs/04-design-system.md): Material Symbols Rounded, FILL 0, wght 400, GRAD 0, opsz 24,
 * unverändert aus github.com/google/material-design-icons (Apache 2.0). Andere Icons gibt es nicht.
 */
public object TbIcons {
    @DrawableRes public val lock: Int = R.drawable.ic_lock

    @DrawableRes public val lockOpen: Int = R.drawable.ic_lock_open

    @DrawableRes public val menuBook: Int = R.drawable.ic_menu_book

    @DrawableRes public val timer: Int = R.drawable.ic_timer

    @DrawableRes public val block: Int = R.drawable.ic_block

    @DrawableRes public val settings: Int = R.drawable.ic_settings

    @DrawableRes public val arrowBack: Int = R.drawable.ic_arrow_back

    @DrawableRes public val chevronRight: Int = R.drawable.ic_chevron_right

    @DrawableRes public val check: Int = R.drawable.ic_check

    @DrawableRes public val checkCircle: Int = R.drawable.ic_check_circle

    @DrawableRes public val error: Int = R.drawable.ic_error

    @DrawableRes public val search: Int = R.drawable.ic_search

    @DrawableRes public val home: Int = R.drawable.ic_home

    @DrawableRes public val formatSize: Int = R.drawable.ic_format_size

    @DrawableRes public val darkMode: Int = R.drawable.ic_dark_mode

    @DrawableRes public val autoStories: Int = R.drawable.ic_auto_stories

    @DrawableRes public val description: Int = R.drawable.ic_description

    @DrawableRes public val bookmark: Int = R.drawable.ic_bookmark

    @DrawableRes public val upload: Int = R.drawable.ic_upload

    @DrawableRes public val download: Int = R.drawable.ic_download

    @DrawableRes public val policy: Int = R.drawable.ic_policy

    @DrawableRes public val code: Int = R.drawable.ic_code

    @DrawableRes public val close: Int = R.drawable.ic_close

    @DrawableRes public val pauseCircle: Int = R.drawable.ic_pause_circle

    @DrawableRes public val accessibilityNew: Int = R.drawable.ic_accessibility_new
}
