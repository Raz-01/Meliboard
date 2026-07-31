package com.meliboard.keyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

/**
 * Launcher-visible settings screen for Meliboard: where the backend lives,
 * an optional auth token for it, and the default enhance mode. Also the
 * quickest path to actually turning the keyboard on.
 */
class SettingsActivity : Activity() {

    private lateinit var backendUrlInput: EditText
    private lateinit var apiTokenInput: EditText
    private lateinit var modeSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pad = 32
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        root.addView(TextView(this).apply {
            text = "Meliboard Settings"
            textSize = 20f
        })

        root.addView(sectionLabel("Backend URL"))
        backendUrlInput = EditText(this).apply {
            hint = MeliboardPrefs.DEFAULT_BACKEND_URL
            setText(MeliboardPrefs.getBackendUrl(this@SettingsActivity))
        }
        root.addView(backendUrlInput)

        root.addView(sectionLabel("API token (optional, only if your backend requires one)"))
        apiTokenInput = EditText(this).apply {
            setText(MeliboardPrefs.getApiToken(this@SettingsActivity))
        }
        root.addView(apiTokenInput)

        root.addView(sectionLabel("Default enhance mode"))
        modeSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@SettingsActivity,
                android.R.layout.simple_spinner_dropdown_item,
                MeliboardPrefs.ENHANCE_MODES
            )
            val current = MeliboardPrefs.getDefaultMode(this@SettingsActivity)
            setSelection(MeliboardPrefs.ENHANCE_MODES.indexOf(current).coerceAtLeast(0))
        }
        root.addView(modeSpinner)

        root.addView(Button(this).apply {
            text = "Save"
            setOnClickListener { saveSettings() }
        })

        root.addView(sectionLabel(""))
        root.addView(Button(this).apply {
            text = "Enable Meliboard in system settings"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "Switch keyboard now"
            setOnClickListener {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        })

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun sectionLabel(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            setPadding(0, 24, 0, 4)
        }
    }

    private fun saveSettings() {
        val url = backendUrlInput.text.toString().trim().ifBlank { MeliboardPrefs.DEFAULT_BACKEND_URL }
        MeliboardPrefs.setBackendUrl(this, url)
        MeliboardPrefs.setApiToken(this, apiTokenInput.text.toString().trim())
        MeliboardPrefs.setDefaultMode(this, MeliboardPrefs.ENHANCE_MODES[modeSpinner.selectedItemPosition])
        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
    }
}
