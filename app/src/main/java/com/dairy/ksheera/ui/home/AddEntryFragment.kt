package com.dairy.ksheera.ui.home

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.dairy.ksheera.KsheeraApp
import com.dairy.ksheera.R
import com.dairy.ksheera.data.model.*
import com.dairy.ksheera.utils.DateUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AddEntryFragment : Fragment() {

    private lateinit var repository: com.dairy.ksheera.data.repository.AppRepository
    private var cowList = listOf<Cow>()
    private var selectedDate = DateUtils.getCurrentDate()
    private var selectedCategory = "Fodder"

    // Income views
    private lateinit var spinnerCowIncome: Spinner
    private lateinit var tvDateIncome: TextView
    private lateinit var etLiters: EditText
    private lateinit var etFat: EditText
    private lateinit var etRate: EditText
    private lateinit var tvTotalIncome: TextView

    // Expense views
    private lateinit var spinnerCowExpense: Spinner
    private lateinit var tvDateExpense: TextView
    private lateinit var etAmount: EditText
    private lateinit var etNotes: EditText
    private lateinit var catButtons: Map<TextView, String>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        repository = (requireActivity().application as KsheeraApp).repository

        val initialTab = arguments?.getString("tab") ?: "income"

        val root = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT)
            setBackgroundColor(Color.parseColor("#F5F7FA"))
        }

        // Topbar
        val topbar = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(16, 16, 16, 16)
            setBackgroundColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 160)
        }
        val btnBack = ImageButton(requireContext()).apply {
            setImageResource(android.R.drawable.ic_media_previous)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { findNavController().popBackStack() }
        }
        val tvTitle = TextView(requireContext()).apply {
            text = "Add Entry"
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(16, 0, 0, 0)
        }
        topbar.addView(btnBack)
        topbar.addView(tvTitle)
        root.addView(topbar)

        // Toggle buttons
        val toggleContainer = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 16, 24, 16)
            setBackgroundColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        val toggleBg = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#F0F0F0"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                120)
        }

        val tabCows = createTab("Cows")
        val tabIncome = createTab("Income")
        val tabExpense = createTab("Expenses")

        toggleBg.addView(tabCows)
        toggleBg.addView(tabIncome)
        toggleBg.addView(tabExpense)
        toggleContainer.addView(toggleBg)
        root.addView(toggleContainer)

        // Content scroll
        val scrollView = android.widget.ScrollView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT)
        }

        val contentContainer = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 16, 24, 24)
        }
        scrollView.addView(contentContainer)
        root.addView(scrollView)

        // Build all 3 forms
        val cowsForm = buildCowsForm()
        val incomeForm = buildIncomeForm()
        val expenseForm = buildExpenseForm()

        contentContainer.addView(cowsForm)
        contentContainer.addView(incomeForm)
        contentContainer.addView(expenseForm)

        // Tab switching logic
        fun selectTab(tab: String) {
            cowsForm.visibility = if (tab == "cows") View.VISIBLE else View.GONE
            incomeForm.visibility = if (tab == "income") View.VISIBLE else View.GONE
            expenseForm.visibility = if (tab == "expense") View.VISIBLE else View.GONE

            listOf(tabCows to "cows", tabIncome to "income", tabExpense to "expense")
                .forEach { (tv, t) ->
                    if (t == tab) {
                        tv.setBackgroundColor(Color.parseColor("#2E7D32"))
                        tv.setTextColor(Color.WHITE)
                    } else {
                        tv.setBackgroundColor(Color.TRANSPARENT)
                        tv.setTextColor(Color.parseColor("#888888"))
                    }
                }
        }

        tabCows.setOnClickListener { selectTab("cows") }
        tabIncome.setOnClickListener { selectTab("income") }
        tabExpense.setOnClickListener { selectTab("expense") }

        // Load cows into spinners
        repository.getAllCows().observe(viewLifecycleOwner) { cows ->
            cowList = cows
            val names = mutableListOf("Select a cow")
            names.addAll(cows.map { it.name })
            val adapter = ArrayAdapter(requireContext(),
                android.R.layout.simple_spinner_item, names)
            adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item)
            spinnerCowIncome.adapter = adapter
            spinnerCowExpense.adapter = ArrayAdapter(requireContext(),
                android.R.layout.simple_spinner_item, names).also {
                it.setDropDownViewResource(
                    android.R.layout.simple_spinner_dropdown_item)
            }
        }

        // Set initial tab
        selectTab(initialTab)

        return root
    }

    private fun createTab(text: String): TextView {
        return TextView(requireContext()).apply {
            this.text = text
            textSize = 13f
            gravity = android.view.Gravity.CENTER
            setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
        }
    }

    private fun buildCowsForm(): LinearLayout {
        val form = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
        }
        val card = buildCard()
        val inner = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }

        val etName = buildLabeledInput(inner, "COW NAME", "e.g. Gauri")
        val etBreed = buildLabeledInput(inner, "BREED / TYPE (OPTIONAL)", "e.g. HF Cow")
        val etAge = buildLabeledInput(inner, "AGE (YEARS)", "e.g. 4",
            android.text.InputType.TYPE_CLASS_NUMBER)

        inner.addView(buildLabel("STATUS"))
        val statusGroup = RadioGroup(requireContext()).apply {
            orientation = RadioGroup.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = 24
            }
        }
        val rbActive = RadioButton(requireContext()).apply {
            text = "Active"; isChecked = true
            layoutParams = LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val rbDry = RadioButton(requireContext()).apply {
            text = "Dry"
            layoutParams = LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val rbSold = RadioButton(requireContext()).apply {
            text = "Sold"
            layoutParams = LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        statusGroup.addView(rbActive)
        statusGroup.addView(rbDry)
        statusGroup.addView(rbSold)
        inner.addView(statusGroup)

        val btnSave = buildSaveButton("SAVE COW")
        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            if (name.isEmpty()) {
                etName.error = "Enter cow name"
                return@setOnClickListener
            }
            val status = when (statusGroup.checkedRadioButtonId) {
                rbDry.id -> "Dry"
                rbSold.id -> "Sold"
                else -> "Active"
            }
            lifecycleScope.launch {
                repository.insertCow(Cow(
                    name = name,
                    breed = etBreed.text.toString().trim(),
                    age = etAge.text.toString().toIntOrNull() ?: 0,
                    status = status
                ))
                Toast.makeText(requireContext(),
                    "Cow saved!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
        inner.addView(btnSave)
        card.addView(inner)
        form.addView(card)
        return form
    }

    private fun buildIncomeForm(): LinearLayout {
        val form = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
        }
        val card = buildCard()
        val inner = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }

        tvDateIncome = buildDateField(inner)
        inner.addView(buildLabel("SELECT COW"))
        spinnerCowIncome = Spinner(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 120).apply {
                bottomMargin = 32
            }
        }
        inner.addView(spinnerCowIncome)

        etLiters = buildLabeledInput(inner, "MILK (LITERS)", "0.0",
            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
                    android.text.InputType.TYPE_CLASS_NUMBER)
        etFat = buildLabeledInput(inner, "FAT %", "0.0",
            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
                    android.text.InputType.TYPE_CLASS_NUMBER)
        etRate = buildLabeledInput(inner, "RATE PER LITER (₹)", "0.00",
            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
                    android.text.InputType.TYPE_CLASS_NUMBER)

        // Total box
        val totalBox = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#E8F5E9"))
            setPadding(24, 20, 24, 20)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = 24
            }
        }
        val tvTotalLabel = TextView(requireContext()).apply {
            text = "Total Income"
            textSize = 12f
            setTextColor(Color.parseColor("#2E7D32"))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        tvTotalIncome = TextView(requireContext()).apply {
            text = "₹ 0.00"
            textSize = 22f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.parseColor("#2E7D32"))
        }
        totalBox.addView(tvTotalLabel)
        totalBox.addView(tvTotalIncome)
        inner.addView(totalBox)

        // Auto calc
        val watcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val l = etLiters.text.toString().toDoubleOrNull() ?: 0.0
                val r = etRate.text.toString().toDoubleOrNull() ?: 0.0
                tvTotalIncome.text = "₹ ${String.format("%.2f", l * r)}"
            }
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
        }
        etLiters.addTextChangedListener(watcher)
        etRate.addTextChangedListener(watcher)

        val btnSave = buildSaveButton("SAVE INCOME")
        btnSave.setOnClickListener {
            val liters = etLiters.text.toString().toDoubleOrNull()
            val rate = etRate.text.toString().toDoubleOrNull()
            if (liters == null || liters <= 0) {
                etLiters.error = "Enter valid liters"; return@setOnClickListener
            }
            if (rate == null || rate <= 0) {
                etRate.error = "Enter valid rate"; return@setOnClickListener
            }
            val cowIndex = spinnerCowIncome.selectedItemPosition
            val cowId = if (cowIndex > 0) cowList[cowIndex - 1].id else -1
            val cowName = if (cowIndex > 0) cowList[cowIndex - 1].name else "General"
            lifecycleScope.launch {
                repository.insertMilkEntry(MilkEntry(
                    cowId = cowId, cowName = cowName,
                    date = selectedDate,
                    liters = liters,
                    fatPercent = etFat.text.toString().toDoubleOrNull() ?: 0.0,
                    ratePerLiter = rate,
                    totalAmount = liters * rate,
                    month = DateUtils.getMonthFromDate(selectedDate)
                ))
                Toast.makeText(requireContext(),
                    "Income saved!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
        inner.addView(btnSave)
        card.addView(inner)
        form.addView(card)
        return form
    }

    private fun buildExpenseForm(): LinearLayout {
        val form = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
        }
        val card = buildCard()
        val inner = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }

        tvDateExpense = buildDateField(inner)
        inner.addView(buildLabel("SELECT COW (OPTIONAL)"))
        spinnerCowExpense = Spinner(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 120).apply {
                bottomMargin = 32
            }
        }
        inner.addView(spinnerCowExpense)

        inner.addView(buildLabel("CATEGORY"))
        val catRow1 = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = 8
            }
        }
        val catRow2 = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = 24
            }
        }

        val catFodder = buildCatBtn("🌿 Fodder")
        val catMedical = buildCatBtn("💊 Medical")
        val catLabor = buildCatBtn("👷 Labor")
        val catElectric = buildCatBtn("⚡ Electric")
        val catOther = buildCatBtn("📦 Other")

        catRow1.addView(catFodder)
        catRow1.addView(catMedical)
        catRow1.addView(catLabor)
        catRow2.addView(catElectric)
        catRow2.addView(catOther)
        inner.addView(catRow1)
        inner.addView(catRow2)

        catButtons = mapOf(
            catFodder to "Fodder", catMedical to "Medical",
            catLabor to "Labor", catElectric to "Electricity",
            catOther to "Other"
        )

        catButtons.forEach { (btn, cat) ->
            btn.setOnClickListener {
                selectedCategory = cat
                catButtons.keys.forEach { b ->
                    b.setBackgroundColor(Color.parseColor("#F5F7FA"))
                    b.setTextColor(Color.parseColor("#555555"))
                }
                btn.setBackgroundColor(Color.parseColor("#2E7D32"))
                btn.setTextColor(Color.WHITE)
            }
        }
        // Default select Fodder
        catFodder.setBackgroundColor(Color.parseColor("#2E7D32"))
        catFodder.setTextColor(Color.WHITE)

        etAmount = buildLabeledInput(inner, "AMOUNT (₹)", "0.00",
            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
                    android.text.InputType.TYPE_CLASS_NUMBER)
        etNotes = buildLabeledInput(inner, "NOTES (OPTIONAL)",
            "e.g. Bought cattle feed")

        val btnSave = buildSaveButton("SAVE EXPENSE")
        btnSave.setOnClickListener {
            val amount = etAmount.text.toString().toDoubleOrNull()
            if (amount == null || amount <= 0) {
                etAmount.error = "Enter valid amount"; return@setOnClickListener
            }
            val cowIndex = spinnerCowExpense.selectedItemPosition
            val cowId = if (cowIndex > 0) cowList[cowIndex - 1].id else -1
            val cowName = if (cowIndex > 0) cowList[cowIndex - 1].name else "General"
            lifecycleScope.launch {
                repository.insertExpenseEntry(ExpenseEntry(
                    cowId = cowId, cowName = cowName,
                    date = selectedDate,
                    category = selectedCategory,
                    amount = amount,
                    notes = etNotes.text.toString().trim(),
                    month = DateUtils.getMonthFromDate(selectedDate)
                ))
                Toast.makeText(requireContext(),
                    "Expense saved!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
        inner.addView(btnSave)
        card.addView(inner)
        form.addView(card)
        return form
    }

    private fun buildCard(): androidx.cardview.widget.CardView {
        return androidx.cardview.widget.CardView(requireContext()).apply {
            radius = 24f
            cardElevation = 8f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 8
            }
        }
    }

    private fun buildLabel(text: String): TextView {
        return TextView(requireContext()).apply {
            this.text = text
            textSize = 11f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.parseColor("#888888"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = 8
            }
        }
    }

    private fun buildLabeledInput(
        parent: LinearLayout, label: String,
        hint: String, inputType: Int = android.text.InputType.TYPE_CLASS_TEXT
    ): EditText {
        parent.addView(buildLabel(label))
        val et = EditText(requireContext()).apply {
            this.hint = hint
            this.inputType = inputType
            setBackgroundColor(Color.parseColor("#F5F7FA"))
            setPadding(24, 20, 24, 20)
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                120).apply { bottomMargin = 32 }
        }
        parent.addView(et)
        return et
    }

    private fun buildDateField(parent: LinearLayout): TextView {
        parent.addView(buildLabel("DATE"))
        val tv = TextView(requireContext()).apply {
            text = DateUtils.formatDateForDisplay(selectedDate)
            textSize = 14f
            setBackgroundColor(Color.parseColor("#F5F7FA"))
            setPadding(24, 20, 24, 20)
            setTextColor(Color.parseColor("#1A1A1A"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                120).apply { bottomMargin = 32 }
            setOnClickListener {
                val cal = Calendar.getInstance()
                android.app.DatePickerDialog(requireContext(), { _, y, m, d ->
                    cal.set(y, m, d)
                    selectedDate = SimpleDateFormat("yyyy-MM-dd",
                        Locale.getDefault()).format(cal.time)
                    text = DateUtils.formatDateForDisplay(selectedDate)
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)).show()
            }
        }
        parent.addView(tv)
        return tv
    }

    private fun buildCatBtn(text: String): TextView {
        return TextView(requireContext()).apply {
            this.text = text
            textSize = 12f
            gravity = android.view.Gravity.CENTER
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.parseColor("#555555"))
            setBackgroundColor(Color.parseColor("#F5F7FA"))
            setPadding(8, 12, 8, 12)
            layoutParams = LinearLayout.LayoutParams(
                0, 110, 1f).apply {
                marginEnd = 8
            }
        }
    }

    private fun buildSaveButton(text: String): Button {
        return Button(requireContext()).apply {
            this.text = text
            textSize = 14f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#2E7D32"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 140)
        }
    }
}