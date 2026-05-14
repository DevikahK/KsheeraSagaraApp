package com.dairy.ksheera.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.dairy.ksheera.KsheeraApp
import com.dairy.ksheera.R
import com.dairy.ksheera.databinding.FragmentHomeBinding
import com.dairy.ksheera.utils.AppPreferences
import com.dairy.ksheera.utils.DateUtils
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.PercentFormatter

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: AppPreferences
    private lateinit var repository: com.dairy.ksheera.data.repository.AppRepository
    private var currentMonth = DateUtils.getCurrentMonth()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as KsheeraApp
        prefs = app.preferences
        repository = app.repository

        // Set farmer name
        val name = prefs.farmerName
        val initials = name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("")
        binding.tvRkBadge.text = initials.ifEmpty { "Unknown" }
        binding.tvHello.text = "Hello, ${name.split(" ").firstOrNull() ?: "Farmer"}! 👋"

        // Set month
        updateMonthDisplay()

        // Observe data
        observeData()

        setupPieChart()

        // Click listeners
        binding.tvMonthSelector.setOnClickListener { showMonthPicker() }
        binding.tvRkBadge.setOnClickListener { showProfilePanel() }
        binding.ivBell.setOnClickListener { }
        binding.fabAdd.setOnClickListener { showAddBottomSheet() }

        // Bottom nav
        binding.navCows.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_cows)
        }
        binding.navIncome.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_income)
        }
        binding.navExpense.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_expense)
        }
        binding.navReport.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_report)
        }


    }

    private fun observeData() {
        repository.getTotalIncomeByMonth(currentMonth).observe(viewLifecycleOwner) { income ->
            val incomeVal = income ?: 0.0
            binding.tvTotalIncome.text = "₹ ${String.format("%.2f", incomeVal)}"
            updateProfitCard()
        }

        repository.getTotalExpenseByMonth(currentMonth).observe(viewLifecycleOwner) { expense ->
            val expenseVal = expense ?: 0.0
            binding.tvTotalExpense.text = "₹ ${String.format("%.2f", expenseVal)}"
            updateProfitCard()
        }

        repository.getTotalLitersByMonth(currentMonth).observe(viewLifecycleOwner) { liters ->
            val litersVal = liters ?: 0.0
            binding.tvMilkSold.text = "${String.format("%.1f", litersVal)} L"
        }
    }

    private fun updateProfitCard() {
        val income = try {
            binding.tvTotalIncome.text.toString()
                .replace("₹ ", "").trim().toDouble()
        } catch (e: Exception) { 0.0 }

        val expense = try {
            binding.tvTotalExpense.text.toString()
                .replace("₹ ", "").trim().toDouble()
        } catch (e: Exception) { 0.0 }

        val profit = income - expense
        val liters = try {
            binding.tvMilkSold.text.toString()
                .replace(" L", "").trim().toDouble()
        } catch (e: Exception) { 0.0 }

        binding.tvNetProfit.text = "₹ ${String.format("%.2f", profit)}"

        // Only show status message if data exists
        if (income == 0.0 && expense == 0.0) {
            binding.tvProfitStatus.text = "No data entered yet for this month"
            binding.tvProfitStatus.setTextColor(
                resources.getColor(R.color.text_secondary, null))
            binding.tvNetProfit.setTextColor(
                resources.getColor(R.color.text_secondary, null))
        } else if (profit >= 0) {
            binding.tvProfitStatus.text = "Good job! Your farm is in profit ✓"
            binding.tvProfitStatus.setTextColor(
                resources.getColor(R.color.green_primary, null))
            binding.tvNetProfit.setTextColor(
                resources.getColor(R.color.green_primary, null))
        } else {
            binding.tvProfitStatus.text = "⚠ Your farm is at a loss this month"
            binding.tvProfitStatus.setTextColor(
                resources.getColor(R.color.red_primary, null))
            binding.tvNetProfit.setTextColor(
                resources.getColor(R.color.red_primary, null))
        }

        if (liters > 0 && income > 0) {
            binding.tvProfitPerLiter.text =
                "₹ ${String.format("%.2f", profit / liters)}"
        } else {
            binding.tvProfitPerLiter.text = "₹ 0.00"
        }

        binding.tvStatusMonth.text =
            DateUtils.formatMonthForDisplay(currentMonth)
    }

    private fun updateMonthDisplay() {
        binding.tvMonthSelector.text = DateUtils.formatMonthForDisplay(currentMonth)
        binding.tvStatusMonth.text = DateUtils.formatMonthForDisplay(currentMonth)
    }

    private fun showMonthPicker() {
        val dialog = com.dairy.ksheera.utils.MonthPickerDialog(requireContext(), currentMonth) { month ->
            currentMonth = month
            prefs.selectedMonth = month
            updateMonthDisplay()
            observeData()
        }
        dialog.show()
    }

    private fun showProfilePanel() {
        val panel = com.dairy.ksheera.ui.home.ProfilePanelFragment()
        panel.show(parentFragmentManager, "profile")
    }

    private fun showNotificationPanel() {
        val panel = com.dairy.ksheera.ui.home.NotificationPanelFragment()
        panel.show(parentFragmentManager, "notifications")
    }

    private fun setupPieChart() {
        val fodder = repository.getTotalByCategory("Fodder", currentMonth)
        val medical = repository.getTotalByCategory("Medical", currentMonth)
        val labor = repository.getTotalByCategory("Labor", currentMonth)
        val electricity = repository.getTotalByCategory("Electricity", currentMonth)
        val other = repository.getTotalByCategory("Other", currentMonth)

        // Observe all categories
        androidx.lifecycle.MediatorLiveData<Unit>().apply {
            addSource(fodder) { value = Unit }
            addSource(medical) { value = Unit }
            addSource(labor) { value = Unit }
            addSource(electricity) { value = Unit }
            addSource(other) { value = Unit }
        }.observe(viewLifecycleOwner) {
            val f = fodder.value ?: 0.0
            val m = medical.value ?: 0.0
            val l = labor.value ?: 0.0
            val e = electricity.value ?: 0.0
            val o = other.value ?: 0.0
            val total = f + m + l + e + o

            if (total > 0) {
                binding.pieChart.visibility = android.view.View.VISIBLE
                val entries = mutableListOf<PieEntry>()
                if (f > 0) entries.add(PieEntry(f.toFloat(), "Fodder"))
                if (m > 0) entries.add(PieEntry(m.toFloat(), "Medical"))
                if (l > 0) entries.add(PieEntry(l.toFloat(), "Labor"))
                if (e > 0) entries.add(PieEntry(e.toFloat(), "Electric"))
                if (o > 0) entries.add(PieEntry(o.toFloat(), "Other"))

                val colors = listOf(
                    android.graphics.Color.parseColor("#2E7D32"),
                    android.graphics.Color.parseColor("#E53935"),
                    android.graphics.Color.parseColor("#1565C0"),
                    android.graphics.Color.parseColor("#F57C00"),
                    android.graphics.Color.parseColor("#757575")
                )

                val dataSet = PieDataSet(entries, "").apply {
                    this.colors = colors
                    valueTextSize = 12f
                    valueTextColor = android.graphics.Color.WHITE
                    sliceSpace = 3f
                    setDrawValues(true)
                    // Remove labels on slices
                    setDrawIcons(false)
                }

                binding.pieChart.apply {
                    data = PieData(dataSet).apply {
                        setValueFormatter(PercentFormatter(binding.pieChart))
                    }
                    isDrawHoleEnabled = true
                    holeRadius = 55f
                    transparentCircleRadius = 60f
                    setHoleColor(android.graphics.Color.WHITE)
                    description.isEnabled = false
                    legend.isEnabled = true
                    legend.textSize = 12f
                    legend.formSize = 12f
                    setUsePercentValues(true)
                    // THIS IS THE KEY — disable slice labels
                    setDrawEntryLabels(false)
                    centerText = "Expenses"
                    setCenterTextSize(14f)
                    setCenterTextColor(android.graphics.Color.parseColor("#2E7D32"))
                    animateY(800)
                    invalidate()
                }
            } else {
                binding.pieChart.visibility = android.view.View.GONE
            }
        }
    }

    private fun showAddBottomSheet() {
        val sheet = com.dairy.ksheera.ui.home.AddEntryBottomSheet()
        sheet.show(parentFragmentManager, "add_entry")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}