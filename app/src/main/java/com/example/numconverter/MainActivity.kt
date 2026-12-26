package com.example.numconverter

import android.content.ClipData
import android.content.ClipboardManager
import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.GridLayout
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import com.example.numconverter.databinding.ActivityMainBinding
import com.example.numconverter.databinding.RowNumberBinding
import com.google.android.material.button.MaterialButton

private const val MAX_LENGTH = 64
private const val DELETE = "⌫"
private const val CLEAR = "AC"

enum class Base(val radix: Int, @StringRes val label: Int, @ColorRes val color: Int, @ColorRes val soft: Int) {
    DECIMAL(10, R.string.Decimal, R.color.decimal, R.color.decimal_soft),
    BINARY(2, R.string.Binary, R.color.binary, R.color.binary_soft),
    OCTAL(8, R.string.Octal, R.color.octal, R.color.octal_soft),
    HEX(16, R.string.Hexadecimal, R.color.hex, R.color.hex_soft)
}

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var rows: Map<Base, RowNumberBinding>
    private val keys = mutableMapOf<String, MaterialButton>()

    // The number as it was typed, and the base it was typed in. The other rows are worked out
    // from it, so switching between them never loses precision.
    private var typed = "0"
    private var typedBase = Base.DECIMAL
    private var active = Base.DECIMAL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        savedInstanceState?.let {
            typed = it.getString("typed", typed)
            typedBase = Base.values()[it.getInt("typedBase")]
            active = Base.values()[it.getInt("active")]
        }
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        rows = mapOf(
            Base.DECIMAL to binding.decimal,
            Base.BINARY to binding.binary,
            Base.OCTAL to binding.octal,
            Base.HEX to binding.hex
        )
        rows.forEach { (base, row) ->
            row.label.setText(base.label)
            row.label.setTextColor(color(base.color))
            row.root.setOnClickListener {
                active = base
                render()
            }
            row.copy.contentDescription = getString(R.string.copy, getString(base.label))
            row.copy.setOnClickListener { copy(base) }
        }
        buildKeypad()
        render()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("typed", typed)
        outState.putInt("typedBase", typedBase.ordinal)
        outState.putInt("active", active.ordinal)
    }

    private fun valueIn(base: Base) = convert(typed, typedBase.radix, base.radix)

    private fun buildKeypad() {
        val gap = (4 * resources.displayMetrics.density).toInt()
        listOf(
            "A", "B", "7", "8", "9",
            "C", "D", "4", "5", "6",
            "E", "F", "1", "2", "3",
            CLEAR, DELETE, ".", "0"
        ).forEach { key ->
            val button = MaterialButton(this).apply {
                text = key
                textSize = 20f
                isAllCaps = false
                insetTop = 0
                insetBottom = 0
                minWidth = 0
                minimumWidth = 0
                setPadding(0, 0, 0, 0)
                cornerRadius = 4 * gap
                stateListAnimator = null
                if (key == DELETE) contentDescription = getString(R.string.delete)
                if (key == CLEAR) contentDescription = getString(R.string.clear)
                setOnClickListener { press(key) }
            }
            keys[key] = button
            val columns = if (key == "0") 2 else 1
            binding.keypad.addView(button, GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED, 1f),
                GridLayout.spec(GridLayout.UNDEFINED, columns, columns.toFloat())
            ).apply {
                width = 0
                height = 0
                setMargins(gap, gap, gap, gap)
            })
        }
    }

    private fun press(key: String) {
        val current = valueIn(active)
        val next = when (key) {
            CLEAR -> "0"
            DELETE -> current.dropLast(1).ifEmpty { "0" }
            "." -> if ('.' in current) return else "$current."
            else -> if (current == "0") key else current + key
        }
        if (next.length > maxOf(MAX_LENGTH, current.length)) return
        typed = next
        typedBase = active
        render()
    }

    private fun render() {
        rows.forEach { (base, row) ->
            val selected = base == active
            row.number.text = valueIn(base)
            row.root.setCardBackgroundColor(color(if (selected) base.soft else R.color.panel))
            row.root.strokeColor = color(if (selected) base.color else R.color.panel)
            row.root.isSelected = selected
        }
        keys.forEach { (key, button) ->
            val digit = key.singleOrNull()?.digitToIntOrNull(16)
            val enabled = digit == null || digit < active.radix
            val action = digit == null && key != "."
            button.isEnabled = enabled
            button.alpha = if (enabled) 1f else 0.35f
            button.backgroundTintList = ColorStateList.valueOf(color(if (action) active.soft else R.color.panel))
            button.setTextColor(color(if (action) active.color else R.color.etText))
        }
    }

    private fun copy(base: Base) {
        val label = getString(base.label)
        getSystemService<ClipboardManager>()?.setPrimaryClip(ClipData.newPlainText(label, valueIn(base)))
        Toast.makeText(this, getString(R.string.copied, label), Toast.LENGTH_SHORT).show()
    }

    private fun color(@ColorRes id: Int) = ContextCompat.getColor(this, id)
}
