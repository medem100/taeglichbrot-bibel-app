// This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
// Generiert von :tools:ios-resources aus core/designsystem/res/drawable (D66). Nicht von Hand ändern.

import SwiftUI

/// Icons aus der Icon-Liste in docs/04 (Material Symbols Rounded), als Template eingefärbt.
enum TbIcon: String, CaseIterable {
    case accessibilityNew = "ic_accessibility_new"
    case arrowBack = "ic_arrow_back"
    case autoStories = "ic_auto_stories"
    case block = "ic_block"
    case bookmark = "ic_bookmark"
    case check = "ic_check"
    case checkCircle = "ic_check_circle"
    case chevronRight = "ic_chevron_right"
    case close = "ic_close"
    case code = "ic_code"
    case darkMode = "ic_dark_mode"
    case description = "ic_description"
    case download = "ic_download"
    case error = "ic_error"
    case formatSize = "ic_format_size"
    case home = "ic_home"
    case lock = "ic_lock"
    case lockOpen = "ic_lock_open"
    case menuBook = "ic_menu_book"
    case pauseCircle = "ic_pause_circle"
    case policy = "ic_policy"
    case search = "ic_search"
    case settings = "ic_settings"
    case timer = "ic_timer"
    case upload = "ic_upload"

    var image: Image { Image(rawValue).renderingMode(.template) }
}
