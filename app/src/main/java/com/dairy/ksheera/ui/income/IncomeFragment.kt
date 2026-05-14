package com.dairy.ksheera.ui.income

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
import com.dairy.ksheera.databinding.FragmentIncomeBinding
import com.dairy.ksheera.utils.DateUtils
import com.dairy.ksheera.utils.MonthPickerDialog
import kotlinx.coroutines.launch

class IncomeFragment : Fragment() {

    private var _binding: FragmentIncomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: com.dairy.ksheera.data.repository.AppRepository
    private var currentMonth = DateUtils.getCurrentMonth()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIncomeBinding.inflate(inflater, container, false)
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
            findNavController().navigate(R.id.action_income_to_home)
        }
        binding.bottomNav.navCows.setOnClickListener {
            findNavController().navigate(R.id.action_income_to_cows)
        }
        binding.bottomNav.navIncome.setOnClickListener { }
        binding.bottomNav.navExpense.setOnClickListener {
            findNavController().navigate(R.id.action_income_to_expense)
        }
        binding.bottomNav.navReport.setOnClickListener {
            findNavController().navigate(R.id.action_income_to_report)
        }

        loadHistory()
    }

    private fun loadHistory() {
        repository.getMilkEntriesByMonth(currentMonth)
            .observe(viewLifecycleOwner) { entries ->
                binding.incomeListContainer.removeAllViews()
                var totalMilk = 0.0
                var totalIncome = 0.0

                if (entries.isEmpty()) {
                    val tv = TextView(requireContext()).apply {
                        text = "No income entries for this month.\nTap + to add income."
                        textSize = 14f
                        setTextColor(Color.parseColor("#888888"))
                        gravity = android.view.Gravity.CENTER
                        setPadding(0, 100, 0, 0)
                    }
                    binding.incomeListContainer.addView(tv)
                } else {
                    entries.forEach { entry ->
                        totalMilk += entry.liters
                        totalIncome += entry.totalAmount
                        addHistoryRow(entry)
                    }
                }

                binding.tvTotalMilk.text = "${String.format("%.1f", totalMilk)} L"
                binding.tvTotalIncomeHistory.text =
                    "₹ ${String.format("%.2f", totalIncome)}"
            }
    }

    private fun addHistoryRow(entry: com.dairy.ksheera.data.model.MilkEntry) {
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

        // Date badge
        val dateParts = entry.date.split("-")
        val dateBadge = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            setPadding(0, 0, 16, 0)
        }
        val tvDay = TextView(requireContext()).apply {
            text = dateParts.getOrNull(2) ?: ""
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#2E7D32"))
            gravity = android.view.Gravity.CENTER
        }
        val tvMon = TextView(requireContext()).apply {
            text = when (dateParts.getOrNull(1)) {
                "01" -> "Jan"; "02" -> "Feb"; "03" -> "Mar"
                "04" -> "Apr"; "05" -> "May"; "06" -> "Jun"
                "07" -> "Jul"; "08" -> "Aug"; "09" -> "Sep"
                "10" -> "Oct"; "11" -> "Nov"; "12" -> "Dec"
                else -> ""
            }
            textSize = 11f
            setTextColor(Color.parseColor("#888888"))
            gravity = android.view.Gravity.CENTER
        }
        dateBadge.addView(tvDay)
        dateBadge.addView(tvMon)

        // Info
        val info = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val tvCow = TextView(requireContext()).apply {
            text = entry.cowName
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A1A1A"))
        }
        val tvDetails = TextView(requireContext()).apply {
            text = "${entry.liters} L · Fat ${entry.fatPercent}%"
            textSize = 11f
            setTextColor(Color.parseColor("#888888"))
        }
        info.addView(tvCow)
        info.addView(tvDetails)

        // Amount + delete
        val right = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
        }
        val tvAmt = TextView(requireContext()).apply {
            text = "₹ ${String.format("%.2f", entry.totalAmount)}"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#2E7D32"))
        }
        val btnDel = ImageButton(requireContext()).apply {
            setImageResource(android.R.drawable.ic_menu_delete)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener {
                lifecycleScope.launch {
                    repository.deleteMilkEntry(entry)
                }
            }
        }
        right.addView(tvAmt)
        right.addView(btnDel)

        row.addView(dateBadge)
        row.addView(info)
        row.addView(right)
        card.addView(row)
        binding.incomeListContainer.addView(card)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}