package com.dairy.ksheera.ui.home

import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.*
import android.widget.*
import androidx.navigation.fragment.findNavController
import com.dairy.ksheera.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddEntryBottomSheet : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val ll = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 40, 48, 48)
        }

        // Title
        val title = TextView(requireContext()).apply {
            text = "What would you like to add?"
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A1A1A"))
            setPadding(0, 0, 0, 20)
        }
        ll.addView(title)

        // Options
        val options = listOf(
            Triple("🐄", "Add Cow", "Register a new cow to your farm"),
            Triple("💰", "Add Income", "Record today's milk sale income"),
            Triple("📋", "Add Expense", "Record a farm expense")
        )

        options.forEachIndexed { index, (emoji, label, desc) ->
            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 16, 0, 16)
                gravity = android.view.Gravity.CENTER_VERTICAL
                isClickable = true
                isFocusable = true
                setBackgroundResource(android.R.drawable.list_selector_background)
                setOnClickListener {
                    dismiss()
                    when (index) {
                        0 -> findNavController().navigate(R.id.action_home_to_addEntry,
                            Bundle().apply { putString("tab", "cows") })
                        1 -> findNavController().navigate(R.id.action_home_to_addEntry,
                            Bundle().apply { putString("tab", "income") })
                        2 -> findNavController().navigate(R.id.action_home_to_addEntry,
                            Bundle().apply { putString("tab", "expense") })
                    }
                }
            }

            // Icon box
            val iconBox = LinearLayout(requireContext()).apply {
                setPadding(0, 0, 16, 0)
                gravity = android.view.Gravity.CENTER
            }
            val tvIcon = TextView(requireContext()).apply {
                text = emoji
                textSize = 28f
            }
            iconBox.addView(tvIcon)

            // Text
            val textLayout = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val tvLabel = TextView(requireContext()).apply {
                text = label
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#1A1A1A"))
            }
            val tvDesc = TextView(requireContext()).apply {
                text = desc
                textSize = 12f
                setTextColor(Color.parseColor("#888888"))
            }
            val tvArrow = TextView(requireContext()).apply {
                text = "›"
                textSize = 22f
                setTextColor(Color.parseColor("#BBBBBB"))
            }

            textLayout.addView(tvLabel)
            textLayout.addView(tvDesc)
            row.addView(iconBox)
            row.addView(textLayout)
            row.addView(tvArrow)
            ll.addView(row)

            // Divider (except last)
            if (index < options.size - 1) {
                val divider = View(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1)
                    setBackgroundColor(Color.parseColor("#F0F0F0"))
                }
                ll.addView(divider)
            }
        }

        return ll
    }
}