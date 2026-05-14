package com.dairy.ksheera.ui.cows

import android.app.AlertDialog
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
import com.dairy.ksheera.data.model.Cow
import com.dairy.ksheera.databinding.DialogAddCowBinding
import com.dairy.ksheera.databinding.FragmentCowsBinding
import kotlinx.coroutines.launch

class CowsFragment : Fragment() {

    private var _binding: FragmentCowsBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: com.dairy.ksheera.data.repository.AppRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCowsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = (requireActivity().application as KsheeraApp).repository

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        binding.btnAddCow.setOnClickListener { showAddCowDialog() }
        binding.bottomNav.navHome.setOnClickListener {
            findNavController().navigate(R.id.action_cows_to_home)
        }
        binding.bottomNav.navCows.setOnClickListener { }
        binding.bottomNav.navIncome.setOnClickListener {
            findNavController().navigate(R.id.action_cows_to_income)
        }
        binding.bottomNav.navExpense.setOnClickListener {
            findNavController().navigate(R.id.action_cows_to_expense)
        }
        binding.bottomNav.navReport.setOnClickListener {
            findNavController().navigate(R.id.action_cows_to_report)
        }

        observeCows()
    }

    private fun observeCows() {
        repository.getAllCows().observe(viewLifecycleOwner) { cows ->
            binding.tvCowCount.text = "${cows.size} cow${if (cows.size != 1) "s" else ""} registered"
            binding.cowListContainer.removeAllViews()

            if (cows.isEmpty()) {
                binding.emptyState.visibility = View.VISIBLE
            } else {
                binding.emptyState.visibility = View.GONE
                cows.forEach { cow -> addCowCard(cow) }
            }
        }
    }

    private fun addCowCard(cow: Cow) {
        val card = androidx.cardview.widget.CardView(requireContext()).apply {
            radius = 12f
            cardElevation = 4f
            isClickable = true
            isFocusable = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 12) }
            setOnClickListener { showCowAnalysis(cow) }
        }

        val inner = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(16, 16, 16, 16)
            gravity = Gravity.CENTER_VERTICAL
        }

        // Emoji
        val tvEmoji = TextView(requireContext()).apply {
            text = "🐄"
            textSize = 28f
            setPadding(0, 0, 16, 0)
        }

        // Info
        val infoLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val tvName = TextView(requireContext()).apply {
            text = cow.name
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A1A1A"))
        }

        val tvMeta = TextView(requireContext()).apply {
            text = "${cow.breed.ifEmpty { "Unknown breed" }} · ${cow.age} years"
            textSize = 12f
            setTextColor(Color.parseColor("#888888"))
        }

        val tvStatus = TextView(requireContext()).apply {
            text = cow.status
            textSize = 11f
            setPadding(12, 4, 12, 4)
            setTypeface(null, Typeface.BOLD)
            when (cow.status) {
                "Active" -> {
                    setTextColor(Color.parseColor("#2E7D32"))
                    setBackgroundColor(Color.parseColor("#E8F5E9"))
                }
                "Dry" -> {
                    setTextColor(Color.parseColor("#E65100"))
                    setBackgroundColor(Color.parseColor("#FFF3E0"))
                }
                else -> {
                    setTextColor(Color.parseColor("#757575"))
                    setBackgroundColor(Color.parseColor("#F5F5F5"))
                }
            }
        }

        infoLayout.addView(tvName)
        infoLayout.addView(tvMeta)
        infoLayout.addView(tvStatus)

        // Delete button
        val btnDelete = ImageButton(requireContext()).apply {
            setImageResource(android.R.drawable.ic_menu_delete)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Delete Cow")
                    .setMessage("Remove ${cow.name} from your farm?")
                    .setPositiveButton("Delete") { _, _ ->
                        lifecycleScope.launch {
                            repository.deleteCow(cow)
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }

        inner.addView(tvEmoji)
        inner.addView(infoLayout)
        inner.addView(btnDelete)
        card.addView(inner)
        binding.cowListContainer.addView(card)
    }

    private fun showAddCowDialog() {
        val dialogView = DialogAddCowBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView.root)
            .create()

        dialogView.btnCancel.setOnClickListener { dialog.dismiss() }

        dialogView.btnSaveCow.setOnClickListener {
            val name = dialogView.etCowName.text.toString().trim()
            if (name.isEmpty()) {
                dialogView.etCowName.error = "Please enter cow name"
                return@setOnClickListener
            }

            val status = when (dialogView.rgStatus.checkedRadioButtonId) {
                R.id.rbDry -> "Dry"
                R.id.rbSold -> "Sold"
                else -> "Active"
            }

            val cow = Cow(
                name = name,
                breed = dialogView.etBreed.text.toString().trim(),
                age = dialogView.etAge.text.toString().toIntOrNull() ?: 0,
                status = status
            )

            lifecycleScope.launch {
                repository.insertCow(cow)
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun showCowAnalysis(cow: Cow) {
        val currentMonth = (requireActivity().application as KsheeraApp)
            .preferences.selectedMonth

        val dialog = android.app.AlertDialog.Builder(requireContext())
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 40, 48, 40)
        }

        // Header
        val tvTitle = TextView(requireContext()).apply {
            text = "🐄 ${cow.name}"
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(android.graphics.Color.parseColor("#1A1A1A"))
            setPadding(0, 0, 0, 4)
        }
        val tvMeta = TextView(requireContext()).apply {
            text = "${cow.breed.ifEmpty { "Unknown breed" }} · ${cow.age} years · ${cow.status}"
            textSize = 13f
            setTextColor(android.graphics.Color.parseColor("#888888"))
            setPadding(0, 0, 0, 20)
        }
        layout.addView(tvTitle)
        layout.addView(tvMeta)

        // Observe milk entries for this cow
        repository.getMilkEntriesByCowAndMonth(cow.id, currentMonth)
            .observe(viewLifecycleOwner) { milkEntries ->
                repository.getExpenseEntriesByCowAndMonth(cow.id, currentMonth)
                    .observe(viewLifecycleOwner) { expenseEntries ->

                        layout.removeViews(2, layout.childCount - 2)

                        val totalMilk = milkEntries.sumOf { it.liters }
                        val totalIncome = milkEntries.sumOf { it.totalAmount }
                        val totalExpense = expenseEntries.sumOf { it.amount }
                        val profit = totalIncome - totalExpense

                        // Stats grid
                        val statsGrid = GridLayout(requireContext()).apply {
                            columnCount = 2
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                                bottomMargin = 16
                            }
                        }

                        addStatBox(statsGrid, "Total Milk", "${String.format("%.1f", totalMilk)} L")
                        addStatBox(statsGrid, "Avg/Day",
                            "${String.format("%.1f", if (totalMilk > 0) totalMilk / 30 else 0.0)} L")
                        addStatBox(statsGrid, "Total Income",
                            "₹ ${String.format("%.2f", totalIncome)}")
                        addStatBox(statsGrid, "Total Expense",
                            "₹ ${String.format("%.2f", totalExpense)}")
                        layout.addView(statsGrid)

                        // Profit card
                        val profitCard = LinearLayout(requireContext()).apply {
                            orientation = LinearLayout.VERTICAL
                            setBackgroundColor(
                                if (profit >= 0) android.graphics.Color.parseColor("#E8F5E9")
                                else android.graphics.Color.parseColor("#FFEBEE"))
                            setPadding(24, 20, 24, 20)
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                                bottomMargin = 16
                            }
                        }
                        val tvProfitLabel = TextView(requireContext()).apply {
                            text = "Profit"
                            textSize = 12f
                            setTypeface(null, android.graphics.Typeface.BOLD)
                            setTextColor(
                                if (profit >= 0) android.graphics.Color.parseColor("#2E7D32")
                                else android.graphics.Color.parseColor("#E53935"))
                        }
                        val tvProfit = TextView(requireContext()).apply {
                            text = "₹ ${String.format("%.2f", profit)}"
                            textSize = 22f
                            setTypeface(null, android.graphics.Typeface.BOLD)
                            setTextColor(
                                if (profit >= 0) android.graphics.Color.parseColor("#2E7D32")
                                else android.graphics.Color.parseColor("#E53935"))
                        }
                        val tvAlert = TextView(requireContext()).apply {
                            text = if (profit < 0)
                                "⚠ This cow is not profitable this month"
                            else "✓ This cow is profitable"
                            textSize = 12f
                            setTextColor(android.graphics.Color.parseColor("#888888"))
                        }
                        profitCard.addView(tvProfitLabel)
                        profitCard.addView(tvProfit)
                        profitCard.addView(tvAlert)
                        layout.addView(profitCard)
                    }
            }

        val scrollView = android.widget.ScrollView(requireContext())
        scrollView.addView(layout)

        dialog.setView(scrollView)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun addStatBox(grid: GridLayout, label: String, value: String) {
        val box = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#F5F7FA"))
            setPadding(20, 16, 20, 16)
            val params = GridLayout.LayoutParams().apply {
                width = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(4, 4, 4, 4)
            }
            layoutParams = params
        }
        val tvLabel = TextView(requireContext()).apply {
            text = label
            textSize = 11f
            setTextColor(android.graphics.Color.parseColor("#888888"))
        }
        val tvValue = TextView(requireContext()).apply {
            text = value
            textSize = 15f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(android.graphics.Color.parseColor("#1A1A1A"))
        }
        box.addView(tvLabel)
        box.addView(tvValue)
        grid.addView(box)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}