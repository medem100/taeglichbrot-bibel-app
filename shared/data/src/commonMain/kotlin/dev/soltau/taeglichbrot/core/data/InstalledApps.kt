/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.core.data

/**
 * Installierte Apps, auf die sich gesperrte Pakete beziehen. Android: Launcher-Apps über `<queries>`, ohne
 * `QUERY_ALL_PACKAGES`. iOS hat keine Paketnamen und liefert eine leere Menge (docs/10-ios.md).
 */
public fun interface InstalledApps {
    public fun launchablePackages(): Set<String>
}
