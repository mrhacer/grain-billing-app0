
package com.nabiul.grainbilling

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*
import android.graphics.Color
import android.text.InputType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val ricePrice = 28.0
    private val wheatPrice = 28.30
    private var selectedPrice = ricePrice

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(Color.rgb(248, 249, 250))
        }

        fun addText(value: String, size: Float, bold: Boolean = false) {
            val text = TextView(this).apply {
                text = value
                textSize = size
                setTextColor(Color.BLACK)
                if (bold) setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(8, 12, 8, 12)
            }
            layout.addView(text)
        }

        addText("🌾 Grain Billing App", 26f, true)
        addText("Rice & Wheat Billing Calculator", 15f)

        val choice = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val rice = RadioButton(this).apply {
            text = "Rice ₹28/kg"
            isChecked = true
        }

        val wheat = RadioButton(this).apply {
            text = "Wheat ₹28.30/kg"
        }

        choice.addView(rice)
        choice.addView(wheat)
        layout.addView(choice)

        val weight = EditText(this).apply {
            hint = "Enter weight (e.g. 213.6)"
            inputType = InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_FLAG_DECIMAL
            textSize = 18f
            setSingleLine(true)
        }
        layout.addView(weight)

        val result = TextView(this).apply {
            text = "Total: ₹0.00"
            textSize = 25f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(20, 120, 60))
            setPadding(8, 24, 8, 24)
        }
        layout.addView(result)

        val calculate = Button(this).apply {
            text = "CALCULATE BILL"
        }
        layout.addView(calculate)

        calculate.setOnClickListener {
            val kg = weight.text.toString().toDoubleOrNull()

            if (kg == null || kg <= 0) {
                Toast.makeText(
                    this,
                    "Enter a valid weight",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            selectedPrice = if (wheat.isChecked) wheatPrice else ricePrice

            val total = kg * selectedPrice

            result.text = String.format(
                Locale.US,
                "Weight: %.2f kg\nRate: ₹%.2f/kg\nTotal: ₹%.2f",
                kg,
                selectedPrice,
                total
            )
        }

        setContentView(layout)
    }
}
