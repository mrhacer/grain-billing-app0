
package com.nabiul.grainbilling

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*
import android.text.InputType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("GrainBilling", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(248, 249, 250))
        }

        fun addText(value: String, size: Float, bold: Boolean = false): TextView {
            return TextView(this).apply {
                text = value
                textSize = size
                setTextColor(Color.BLACK)
                if (bold) setTypeface(null, Typeface.BOLD)
                setPadding(8, 12, 8, 12)
                gravity = Gravity.CENTER
            }.also { layout.addView(it) }
        }

        addText("🌾 Grain Billing App", 26f, true)
        addText("Rice & Wheat Billing", 16f)

        val choice = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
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
        }
        layout.addView(weight)

        val result = addText("Total: ₹0.00", 24f, true)

        val calculate = Button(this).apply {
            text = "CALCULATE & SAVE BILL"
        }
        layout.addView(calculate)

        val history = addText("BILLING HISTORY", 21f, true)
        history.gravity = Gravity.START

        val historyText = addText("", 15f)
        historyText.gravity = Gravity.START

        fun refreshHistory() {
            val records = prefs.getString("records", "") ?: ""
            historyText.text = if (records.isBlank()) {
                "No saved bills yet."
            } else {
                records
            }
        }

        calculate.setOnClickListener {
            val kg = weight.text.toString().toDoubleOrNull()

            if (kg == null || kg <= 0) {
                Toast.makeText(
                    this, "Enter valid weight", Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val item = if (wheat.isChecked) "Wheat" else "Rice"
            val rate = if (wheat.isChecked) 28.30 else 28.0
            val total = kg * rate

            val date = SimpleDateFormat(
                "dd-MM-yyyy HH:mm:ss",
                Locale.getDefault()
            ).format(Date())

            result.text = String.format(
                Locale.US,
                "Weight: %.2f kg\nRate: ₹%.2f/kg\nTotal: ₹%.2f",
                kg, rate, total
            )

            val bill = String.format(
                Locale.US,
                "%s | %s | %.2f kg | ₹%.2f/kg | ₹%.2f",
                date, item, kg, rate, total
            )

            val oldRecords = prefs.getString("records", "") ?: ""
            val updated = if (oldRecords.isBlank()) {
                bill
            } else {
                "$bill\n\n$oldRecords"
            }

            prefs.edit().putString("records", updated).apply()

            refreshHistory()

            Toast.makeText(
                this, "Bill saved successfully!",
                Toast.LENGTH_SHORT
            ).show()

            weight.text.clear()
        }

        refreshHistory()

        scroll.addView(layout)
        setContentView(scroll)
    }
}
