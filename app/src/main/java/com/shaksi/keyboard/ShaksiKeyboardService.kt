package com.shaksi.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

class ShaksiKeyboardService : InputMethodService() {
    private val gold = Color.rgb(212, 175, 55)
    private val panel = Color.rgb(25, 25, 25)
    private val keyColor = Color.rgb(48, 48, 48)
    private var arabic = true
    private var symbols = false

    override fun onCreateInputView(): View {
        return buildKeyboard()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
    }

    private fun buildKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4, 8, 4, 8)
            setBackgroundColor(panel)
        }
        val rows = if (symbols) {
            listOf(listOf("1","2","3","4","5","6","7","8","9","0"),
                listOf("@","#","$","%","&","-","+","(",")","/"))
        } else if (arabic) {
            listOf("ض ص ث ق ف غ ع ه خ ح ج".split(" "),
                "ش س ي ب ل ا ت ن م ك ط".split(" "),
                "ئ ء ؤ ر لا ى ة و ز ظ".split(" "))
        } else {
            listOf("q w e r t y u i o p".split(" "),
                "a s d f g h j k l".split(" "),
                "z x c v b n m".split(" "))
        }
        rows.forEach { row -> root.addView(makeRow(row)) }
        val controls = listOf("🌙", "😊", if (arabic) "EN" else "ع", "?123", "⌫")
        root.addView(makeRow(controls, special = true))
        root.addView(makeRow(listOf("🌐", ",", "English / عربي", ".", "↵"), special = true))
        return root
    }

    private fun makeRow(labels: List<String>, special: Boolean = false): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        labels.forEach { label ->
            val button = Button(this).apply {
                text = label
                isAllCaps = false
                textSize = if (label.length > 2) 13f else 18f
                setTextColor(if (special) gold else Color.WHITE)
                typeface = Typeface.DEFAULT_BOLD
                setBackgroundTintList(android.content.res.ColorStateList.valueOf(if (special) Color.rgb(65, 54, 25) else keyColor))
                setPadding(2, 0, 2, 0)
                setOnClickListener { handleKey(label) }
            }
            row.addView(button, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, if (label == "English / عربي") 2f else 1f).apply {
                setMargins(2, 3, 2, 3)
            })
        }
        return row
    }

    private fun handleKey(key: String) {
        val ic = currentInputConnection ?: return
        when (key) {
            "⌫" -> ic.deleteSurroundingText(1, 0)
            "↵" -> ic.commitText("\n", 1)
            "🌙" -> { /* dark gold theme is the default */ }
            "😊" -> ic.commitText("😀", 1)
            "🌐", "EN", "ع", "English / عربي" -> {
                arabic = !arabic
                setInputView(buildKeyboard())
            }
            "?123" -> {
                symbols = !symbols
                setInputView(buildKeyboard())
            }
            "," , "." -> ic.commitText(key, 1)
            else -> ic.commitText(key, 1)
        }
    }
}
