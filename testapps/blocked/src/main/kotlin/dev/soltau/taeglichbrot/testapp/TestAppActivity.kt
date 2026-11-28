/* This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/. */

package dev.soltau.taeglichbrot.testapp

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Testapp A und B (F03-Akzeptanzkriterien): ein Text, ein Eingabefeld (öffnet die Tastatur) und ein Button,
 * der einen Dialog zeigt. Tastatur und Dialog dürfen die Sperre nicht auslösen.
 */
class TestAppActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val padding = (PADDING_DP * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding, padding, padding)
        }
        layout.addView(TextView(this).apply { setText(R.string.testapp_name) })
        layout.addView(EditText(this).apply { setHint(R.string.testapp_input) })
        layout.addView(
            Button(this).apply {
                setText(R.string.testapp_dialog)
                setOnClickListener {
                    AlertDialog.Builder(this@TestAppActivity)
                        .setMessage(R.string.testapp_name)
                        .setPositiveButton(android.R.string.ok, null)
                        .show()
                }
            },
        )
        setContentView(layout)
    }

    private companion object {
        const val PADDING_DP = 24
    }
}
