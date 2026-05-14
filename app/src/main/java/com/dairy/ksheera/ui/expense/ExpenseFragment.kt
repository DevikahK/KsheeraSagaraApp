package com.dairy.ksheera.ui.expense

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.dairy.ksheera.KsheeraApp
import com.dairy.ksheera.R
import com.dairy.ksheera.databinding.FragmentExpenseBinding
import com.dairy.ksheera.utils.DateUtils
import com.dairy.ksheera.utils.MonthPickerDialog
import kotlinx.coroutines.launch

class ExpenseFragment : Fragment() {

    private var _binding: FragmentExpenseBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: com.dairy.ksheera.data.repository.AppRepository
    private var currentMonth = DateUtils.getCurrentMonth()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = (requireActivity().application as KsheeraApp).repository

        binding.tvMonthSelector.text = DateUtils.formatMonthForDisplay(currentMonth)
        binding.btnBack.setOnClickListener { findNavController().popBackStack() }

        binding.tvMonthSelector.setOnClickListener {
            MonthPickerDialog(requireContext(), currentMonth) { month ->
                currentMonth = month
                binding.tvMonthSelector.text = DateUtils.formatMonthForDisplay(month)
                loadHistory()
            }.show()
        }

        // Bottom nav
        binding.bottomNav.navHome.setOnClickListener {
            findNavController().navigate(R.id.action_expense_to_home)
        }
        binding.bottomNav.navCows.setOnClickListener {
            findNavController().navigate(R.id.action_expense_to_cows)
        }
        binding.bottomNav.navIncome.setOnClickListener {
            findNavController().navigate(R.id.action_expense_to_income)
        }
        binding.bottomNav.navExpense.setOnClickListener { }
        binding.bottomNav.navReport.setOnClickListener {
            findNavController().navigate(R.id.action_expense_to_report)
        }

        loadHistory()
    }

    private fun loadHistory() {
        repository.getExpenseEntriesByMonth(currentMonth)
            .observe(viewLifecycleOwner) { entries ->
                binding.expenseListContainer.removeAllViews()
                var total = 0.0

                if (entries.isEmpty()) {
                    val tv = TextView(requireContext()).apply {
                        text = "No expenses recorded for this month.\nTap + to add expense."
                        textSize = 14f
                        setTextColor(Color.parseColor("#888888"))
                        gravity = android.view.Gravity.CENTER
                        setPadding(0, 100, 0, 0)
                    }
                    binding.expenseListContainer.addView(tv)
                } else {
                    entries.forEach { entry ->
                        total += entry.amount
                        addExpenseRow(entry)
                    }
                }

                binding.tvTotalExpenses.text = "₹ ${String.format("%.2f", total)}"
            }
    }

    private fun addExpenseRow(entry: com.dairy.ksheera.data.model.ExpenseEntry) {
        val card = androidx.cardview.widget.CardView(requireContext()).apply {
            radius = 10f
            cardElevation = 2f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 8) }
        }

        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(16, 16, 16, 16)
            gravity = android.view.Gravity.CENTER_VERTICAL
        }

        val tvIcon = TextView(requireContext()).apply {
            text = when (entry.category) {
                "Fodder" -> "🌿"; "Medical" -> "💊"
                "Labor" -> "👷"; "Electricity" -> "⚡"
                else -> "📦"
            }
            textSize = 24f
            setPadding(0, 0, 16, 0)
        }

        val info = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val tvCat = TextView(requireContext()).apply {
            text = entry.category
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A1A1A"))
        }
        val tvDesc = TextView(requireContext()).apply {
            text = if (entry.notes.isNotEmpty()) entry.notes else entry.cowName
            textSize = 11f
            setTextColor(Color.parseColor("#888888"))
        }
        info.addView(tvCat)
        info.addView(tvDesc)

        val right = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
        }
        val tvAmt = TextView(requireContext()).apply {
            text = "₹ ${String.format("%.2f", entry.amount)}"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#E53935"))
        }
        val btnDel = ImageButton(requireContext()).apply {
            setImageResource(android.R.drawable.ic_menu_delete)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener {
                lifecycleScope.launch { repository.deleteExpenseEntry(entry) }
            }
        }
        right.addView(tvAmt)
        right.addView(btnDel)

        row.addView(tvIcon)
        row.addView(info)
        row.addView(right)
        card.addView(row)
        binding.expenseListContainer.addView(card)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}