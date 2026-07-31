package com.meliboard.keyboard

import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

private enum class ShiftState { OFF, ON, LOCKED }
private enum class LayoutMode { LETTERS, SYMBOLS }

/**
 * A working keyboard: letters + shift/caps-lock, a symbols layer, long-press
 * backspace repeat, and haptic/visual key feedback. Plus the one feature that
 * makes this Meliboard rather than a generic keyboard: an Enhance key that
 * sends the current selection to the backend and replaces it with the
 * AI-rewritten result, in a cycle-able mode (improve/grammar/formal/casual).
 */
class MeliboardIME : InputMethodService() {

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val handler = Handler(Looper.getMainLooper())

    private var enhanceInFlight = false
    private var shiftState = ShiftState.OFF
    private var layoutMode = LayoutMode.LETTERS
    private var currentMode = MeliboardPrefs.DEFAULT_MODE

    private lateinit var keyboardContainer: LinearLayout
    private var enhanceButton: Button? = null

    private val letterRows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
    private val symbolTopRow = "1234567890"
    private val symbolMidRow = "@#\$%&*-+="
    private val symbolBottomRow = "!?,.:;\"'()"

    private val backspaceRepeat = object : Runnable {
        override fun run() {
            onBackspace()
            handler.postDelayed(this, 50)
        }
    }

    override fun onCreateInputView(): View {
        currentMode = MeliboardPrefs.getDefaultMode(this)
        keyboardContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF1E1E1E.toInt())
            setPadding(8, 8, 8, 8)
        }
        rebuildKeyboard()
        return keyboardContainer
    }

    private fun rebuildKeyboard() {
        keyboardContainer.removeAllViews()
        keyboardContainer.addView(buildTopRow())
        when (layoutMode) {
            LayoutMode.LETTERS -> {
                letterRows.forEachIndexed { index, row -> keyboardContainer.addView(buildLetterRow(row, index)) }
                keyboardContainer.addView(buildLettersBottomRow())
            }
            LayoutMode.SYMBOLS -> {
                keyboardContainer.addView(buildSymbolRow(symbolTopRow))
                keyboardContainer.addView(buildSymbolRow(symbolMidRow))
                keyboardContainer.addView(buildSymbolRow(symbolBottomRow))
                keyboardContainer.addView(buildSymbolsBottomRow())
            }
        }
    }

    // ---- Rows ----------------------------------------------------------

    private fun buildTopRow(): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            val enhance = keyButton("✨ Enhance", weight = 2f, special = true) { onEnhance() }
            enhanceButton = enhance
            addView(enhance)
            addView(keyButton(modeLabel(currentMode), weight = 1f, special = true) { onCycleMode() })
        }
    }

    private fun buildLetterRow(letters: String, rowIndex: Int): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            // Row 2 (z..m) also carries shift on the left and backspace on the right.
            if (rowIndex == letterRows.lastIndex) {
                addView(shiftButton())
            }
            letters.forEach { c ->
                val label = if (shiftState != ShiftState.OFF) c.uppercaseChar() else c
                addView(keyButton(label.toString(), weight = 1f) { onLetterKey(c) })
            }
            if (rowIndex == letterRows.lastIndex) {
                addView(backspaceButton())
            }
        }
    }

    private fun buildLettersBottomRow(): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(keyButton("123", weight = 1f, special = true) { onToggleLayout() })
            addView(keyButton(",", weight = 1f) { onSymbolKey(",") })
            addView(keyButton("space", weight = 4f) { onSpace() })
            addView(keyButton(".", weight = 1f) { onSymbolKey(".") })
            addView(keyButton("⏎", weight = 1f, special = true) { onEnter() })
        }
    }

    private fun buildSymbolRow(symbols: String): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            symbols.forEach { c -> addView(keyButton(c.toString(), weight = 1f) { onSymbolKey(c.toString()) }) }
        }
    }

    private fun buildSymbolsBottomRow(): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(keyButton("ABC", weight = 1f, special = true) { onToggleLayout() })
            addView(backspaceButton())
            addView(keyButton("space", weight = 4f) { onSpace() })
            addView(keyButton("⏎", weight = 1f, special = true) { onEnter() })
        }
    }

    // ---- Key factories ---------------------------------------------------

    private fun shiftButton(): Button {
        val label = when (shiftState) {
            ShiftState.OFF -> "⇧"
            ShiftState.ON -> "⇧"
            ShiftState.LOCKED -> "⇪"
        }
        return keyButton(label, weight = 1f, special = shiftState != ShiftState.OFF, onClick = { onShiftTap() })
            .apply { setOnLongClickListener { onShiftLongPress(); true } }
    }

    private fun backspaceButton(): Button {
        return keyButton("⌫", weight = 1f, special = true) {}.apply {
            setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        onBackspace()
                        handler.postDelayed(backspaceRepeat, 400)
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        handler.removeCallbacks(backspaceRepeat)
                    }
                }
                true
            }
        }
    }

    private fun keyButton(label: String, weight: Float, special: Boolean = false, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 14f
            isAllCaps = false
            isHapticFeedbackEnabled = true
            setTextColor(if (special) 0xFFBB86FC.toInt() else 0xFFFFFFFF.toInt())
            background = keyBackground()
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight).apply {
                setMargins(2, 2, 2, 2)
            }
            setOnClickListener {
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                onClick()
            }
        }
    }

    private fun keyBackground(): StateListDrawable {
        val normal = GradientDrawable().apply { setColor(0xFF333333.toInt()); cornerRadius = 6f }
        val pressed = GradientDrawable().apply { setColor(0xFF4A4A4A.toInt()); cornerRadius = 6f }
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressed)
            addState(intArrayOf(), normal)
        }
    }

    private fun modeLabel(mode: String): String = when (mode) {
        "improve" -> "Improve ▾"
        "grammar" -> "Grammar ▾"
        "formal" -> "Formal ▾"
        "casual" -> "Casual ▾"
        else -> "$mode ▾"
    }

    // ---- Key actions -------------------------------------------------------

    private fun onLetterKey(c: Char) {
        val actual = if (shiftState != ShiftState.OFF) c.uppercaseChar() else c
        currentInputConnection?.commitText(actual.toString(), 1)
        if (shiftState == ShiftState.ON) {
            shiftState = ShiftState.OFF
            rebuildKeyboard()
        }
    }

    private fun onSymbolKey(symbol: String) {
        currentInputConnection?.commitText(symbol, 1)
    }

    private fun onSpace() {
        currentInputConnection?.commitText(" ", 1)
    }

    private fun onBackspace() {
        currentInputConnection?.deleteSurroundingText(1, 0)
    }

    private fun onEnter() {
        currentInputConnection?.commitText("\n", 1)
    }

    private fun onShiftTap() {
        shiftState = if (shiftState == ShiftState.OFF) ShiftState.ON else ShiftState.OFF
        rebuildKeyboard()
    }

    private fun onShiftLongPress() {
        shiftState = ShiftState.LOCKED
        rebuildKeyboard()
    }

    private fun onToggleLayout() {
        layoutMode = if (layoutMode == LayoutMode.LETTERS) LayoutMode.SYMBOLS else LayoutMode.LETTERS
        rebuildKeyboard()
    }

    private fun onCycleMode() {
        val modes = MeliboardPrefs.ENHANCE_MODES
        val next = modes[(modes.indexOf(currentMode) + 1) % modes.size]
        currentMode = next
        MeliboardPrefs.setDefaultMode(this, next)
        rebuildKeyboard()
    }

    private fun onEnhance() {
        val ic = currentInputConnection ?: return
        if (enhanceInFlight) return

        val selected = ic.getSelectedText(0)?.toString()
        if (selected.isNullOrBlank()) {
            Toast.makeText(this, "Select some text first", Toast.LENGTH_SHORT).show()
            return
        }

        enhanceInFlight = true
        enhanceButton?.text = "Enhancing…"
        enhanceButton?.isEnabled = false

        serviceScope.launch {
            try {
                val improved = EnhanceClient.enhance(applicationContext, selected, currentMode)
                // commitText replaces the currently selected text, which is
                // what makes this a "select then enhance" flow.
                currentInputConnection?.commitText(improved, 1)
            } catch (e: Exception) {
                Toast.makeText(this@MeliboardIME, "Enhance failed: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                enhanceInFlight = false
                enhanceButton?.text = "✨ Enhance"
                enhanceButton?.isEnabled = true
            }
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        serviceScope.cancel()
        super.onDestroy()
    }
}
