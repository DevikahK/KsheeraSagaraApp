package com.dairy.ksheera.utils

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class MonthPickerDialog(
    context: Context,
    private val currentMonth: String,
    private val onMonthSelected: (String) -> Unit
) : Dialog(context) {

    private val months = listOf(
        "JAN","FEB","MAR","APR","MAY","JUN",
        "JUL","AUG","SEP","OCT","NOV","DEC"
    )
    private var selectedYear = currentMonth.substring(0, 4).toInt()
    private var selectedMonthIndex = currentMonth.substring(5, 7).toInt() - 1
    private lateinit var tvYear: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            setBackgroundColor(Color.WHITE)
        }

        // Year row
        val yearRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val btnPrev = Button(context).apply {
            text = "◀"
            setOnClickListener {
                selectedYear--
                tvYear.text = selectedYear.toString()
            }
        }

        tvYear = TextView(context).apply {
            text = selectedYear.toString()
            textSize = 18f
            setPadding(40, 0, 40, 0)
            gravity = Gravity.CENTER
        }

        val btnNext = Button(context).apply {
            text = "▶"
            setOnClickListener {
                selectedYear++
                tvYear.text = selectedYear.toString()
            }
        }

        yearRow.addView(btnPrev)
        yearRow.addView(tvYear)
        yearRow.addView(btnNext)
        layout.addView(yearRow)

        // Month grid
        val grid = GridLayout(context).apply {
            columnCount = 3
            setPadding(0, 20, 0, 20)
        }

        months.forEachIndexed { index, month ->
            val btn = Button(context).apply {
                text = month
                textSize = 12f
                if (index == selectedMonthIndex) {
                    setBackgroundColor(Color.parseColor("#2E7D32"))
                    setTextColor(Color.WHITE)
                } else {
                    setBackgroundColor(Color.parseColor("#F5F5F5"))
                    setTextColor(Color.parseColor("#1A1A1A"))
                }
                setOnClickListener {
                    selectedMonthIndex = index
                    val result = String.format("%04d-%02d", selectedYear, index + 1)
                    onMonthSelected(result)
                    dismiss()
                }
            }
            val params = GridLayout.LayoutParams().apply {
                width = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(4, 4, 4, 4)
            }
            grid.addView(btn, params)
        }
        layout.addView(grid)

        // Cancel / Done buttons
        val btnRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
        }

        val btnCancel = Button(context).apply {
            text = "CANCEL"
            setOnClickListener { dismiss() }
        }

        val btnDone = Button(context).apply {
            text = "DONE"
            setBackgroundColor(Color.parseColor("#2E7D32"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                val result = String.format("%04d-%02d", selectedYear, selectedMonthIndex + 1)
                onMonthSelected(result)
                dismiss()
            }
        }

        btnRow.addView(btnCancel)
        btnRow.addView(btnDone)
        layout.addView(btnRow)

        setContentView(layout)
    }
}