package com.dairy.ksheera.ui.report

import android.content.Intent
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
import com.dairy.ksheera.databinding.FragmentReportBinding
import com.dairy.ksheera.utils.DateUtils
import com.dairy.ksheera.utils.MonthPickerDialog
import kotlinx.coroutines.launch
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class ReportFragment : Fragment() {

    private var _binding: FragmentReportBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: com.dairy.ksheera.data.repository.AppRepository
    private var currentMonth = DateUtils.getCurrentMonth()
    private var totalIncome = 0.0
    private var totalExpense = 0.0
    private var totalLiters = 0.0
    private var farmerName = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as KsheeraApp
        repository = app.repository
        farmerName = app.preferences.farmerName

        binding.tvMonthSelector.text = DateUtils.formatMonthForDisplay(currentMonth)
        binding.btnBack.setOnClickListener { findNavController().popBackStack() }

        binding.tvMonthSelector.setOnClickListener {
            MonthPickerDialog(requireContext(), currentMonth) { month ->
                currentMonth = month
                binding.tvMonthSelector.text = DateUtils.formatMonthForDisplay(month)
                loadData()
            }.show()
        }

        binding.btnGenerateReport.setOnClickListener {
            binding.tvAiInsights.text = "Getting AI insights..."
            getAiInsights()
        }

        binding.btnShareReport.setOnClickListener { shareReport() }

        binding.bottomNav.navHome.setOnClickListener {
            findNavController().navigate(R.id.action_report_to_home)
        }
        binding.bottomNav.navCows.setOnClickListener {
            findNavController().navigate(R.id.action_report_to_cows)
        }
        binding.bottomNav.navIncome.setOnClickListener {
            findNavController().navigate(R.id.action_report_to_income)
        }
        binding.bottomNav.navExpense.setOnClickListener {
            findNavController().navigate(R.id.action_report_to_expense)
        }
        binding.bottomNav.navReport.setOnClickListener { }

        binding.btnDownloadPdf.setOnClickListener { downloadPdf() }

        loadData()


    }

    private fun loadData() {
        // Income
        repository.getTotalIncomeByMonth(currentMonth)
            .observe(viewLifecycleOwner) { income ->
                totalIncome = income ?: 0.0
                binding.tvTotalIncome.text = "₹ ${String.format("%.2f", totalIncome)}"
                updateProfit()
            }

        // Expense
        repository.getTotalExpenseByMonth(currentMonth)
            .observe(viewLifecycleOwner) { expense ->
                totalExpense = expense ?: 0.0
                binding.tvTotalExpense.text = "₹ ${String.format("%.2f", totalExpense)}"
                updateProfit()
            }

        // Liters
        repository.getTotalLitersByMonth(currentMonth)
            .observe(viewLifecycleOwner) { liters ->
                totalLiters = liters ?: 0.0
                binding.tvYield.text = "${String.format("%.1f", totalLiters)} L"
                updateProfit()
            }

        // Category breakdown
        loadCategoryBreakdown()
    }

    private fun updateProfit() {
        val profit = totalIncome - totalExpense
        binding.tvNetProfit.text = "₹ ${String.format("%.2f", profit)}"
        binding.tvNetProfit.setTextColor(
            if (profit >= 0) Color.WHITE else Color.parseColor("#FF8A80")
        )
        if (totalLiters > 0) {
            binding.tvPerLiter.text = "₹ ${String.format("%.2f", profit / totalLiters)}"
        }
    }

    private fun loadCategoryBreakdown() {
        binding.categoryBreakdown.removeAllViews()
        val categories = listOf("Fodder", "Medical", "Labor", "Electricity", "Other")
        val icons = listOf("🌿", "💊", "👷", "⚡", "📦")

        categories.forEachIndexed { index, category ->
            repository.getTotalByCategory(category, currentMonth)
                .observe(viewLifecycleOwner) { amount ->
                    // Remove existing row for this category if any
                    val row = LinearLayout(requireContext()).apply {
                        orientation = LinearLayout.HORIZONTAL
                        setPadding(0, 6, 0, 6)
                        gravity = Gravity.CENTER_VERTICAL
                        tag = category
                    }

                    val tvIcon = TextView(requireContext()).apply {
                        text = icons[index]
                        textSize = 16f
                        setPadding(0, 0, 12, 0)
                    }

                    val tvCat = TextView(requireContext()).apply {
                        text = category
                        textSize = 13f
                        layoutParams = LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        setTextColor(Color.parseColor("#555555"))
                    }

                    val tvAmt = TextView(requireContext()).apply {
                        text = "₹ ${String.format("%.2f", amount ?: 0.0)}"
                        textSize = 13f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor("#E53935"))
                    }

                    row.addView(tvIcon)
                    row.addView(tvCat)
                    row.addView(tvAmt)

                    // Remove old row with same tag
                    val existing = binding.categoryBreakdown.findViewWithTag<View>(category)
                    if (existing != null) {
                        binding.categoryBreakdown.removeView(existing)
                    }
                    binding.categoryBreakdown.addView(row)
                }
        }
    }

    private fun getAiInsights() {
        val apiKey = com.dairy.ksheera.BuildConfig.GEMINI_API_KEY

        val prompt = """
            I am a dairy farmer. My monthly financial data:
            - Total Milk Income: ₹${String.format("%.2f", totalIncome)}
            - Total Expenses: ₹${String.format("%.2f", totalExpense)}
            - Net Profit: ₹${String.format("%.2f", totalIncome - totalExpense)}
            - Milk Produced: ${String.format("%.1f", totalLiters)} liters
            Give me exactly 2 short practical tips to improve profit. Keep each tip under 2 sentences.
        """.trimIndent()

        val json = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", prompt) })
                    })
                })
            })
        }

        val client = OkHttpClient()
        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=$apiKey")
            .post(json.toString().toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                activity?.runOnUiThread {
                    binding.tvAiInsights.text = "Could not get AI tips. Check internet connection."
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                activity?.runOnUiThread {
                    try {
                        val result = JSONObject(body ?: "")
                        val text = result
                            .getJSONArray("candidates")
                            .getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text")
                        binding.tvAiInsights.text = text
                    } catch (e: Exception) {
                        binding.tvAiInsights.text =
                            "Tip 1: Try to reduce fodder costs by growing green fodder locally.\n\nTip 2: Track each cow's productivity monthly to identify low performers."
                    }
                }
            }
        })
    }

    private fun shareReport() {
        val profit = totalIncome - totalExpense
        val reportText = """
            📊 KSHEERA-SAGARA MONTHLY REPORT
            Farmer: $farmerName
            Month: ${DateUtils.formatMonthForDisplay(currentMonth)}
            
            💰 Total Income: ₹${String.format("%.2f", totalIncome)}
            📋 Total Expenses: ₹${String.format("%.2f", totalExpense)}
            📈 Net Profit: ₹${String.format("%.2f", profit)}
            🥛 Milk Produced: ${String.format("%.1f", totalLiters)} L
            💧 Profit per Liter: ₹${
            if (totalLiters > 0) String.format("%.2f", profit / totalLiters) else "0.00"
        }
            
            AI Insights:
            ${binding.tvAiInsights.text}
            
            Generated by Ksheera-Sagara App
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, reportText)
            putExtra(Intent.EXTRA_SUBJECT, "Monthly Dairy Report - ${
                DateUtils.formatMonthForDisplay(currentMonth)}")
        }
        startActivity(Intent.createChooser(intent, "Share Report"))
    }

    private fun downloadPdf() {
        try {
            val profit = totalIncome - totalExpense
            val fileName = "KsheeraSagara_Report_${currentMonth}.pdf"

            val pdfDocument = android.graphics.pdf.PdfDocument()
            val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas
            val paint = android.graphics.Paint()

            // Header
            paint.color = android.graphics.Color.parseColor("#2E7D32")
            canvas.drawRect(0f, 0f, 595f, 80f, paint)

            paint.color = android.graphics.Color.WHITE
            paint.textSize = 22f
            paint.isFakeBoldText = true
            canvas.drawText("Ksheera-Sagara", 30f, 35f, paint)

            paint.textSize = 13f
            paint.isFakeBoldText = false
            canvas.drawText("Monthly Financial Report", 30f, 55f, paint)
            canvas.drawText(DateUtils.formatMonthForDisplay(currentMonth), 30f, 72f, paint)

            // Farmer name
            paint.color = android.graphics.Color.parseColor("#1A1A1A")
            paint.textSize = 13f
            canvas.drawText("Farmer: $farmerName", 30f, 110f, paint)

            // Divider
            paint.color = android.graphics.Color.parseColor("#E0E0E0")
            canvas.drawLine(30f, 120f, 565f, 120f, paint)

            // Financial data
            paint.color = android.graphics.Color.parseColor("#1A1A1A")
            paint.textSize = 14f
            paint.isFakeBoldText = true
            canvas.drawText("Financial Summary", 30f, 150f, paint)

            paint.isFakeBoldText = false
            paint.textSize = 13f
            canvas.drawText("Total Income:", 30f, 180f, paint)
            paint.color = android.graphics.Color.parseColor("#2E7D32")
            canvas.drawText("₹ ${String.format("%.2f", totalIncome)}", 300f, 180f, paint)

            paint.color = android.graphics.Color.parseColor("#1A1A1A")
            canvas.drawText("Total Expenses:", 30f, 205f, paint)
            paint.color = android.graphics.Color.parseColor("#E53935")
            canvas.drawText("₹ ${String.format("%.2f", totalExpense)}", 300f, 205f, paint)

            paint.color = android.graphics.Color.parseColor("#1A1A1A")
            paint.isFakeBoldText = true
            canvas.drawText("Net Profit:", 30f, 230f, paint)
            paint.color = if (profit >= 0)
                android.graphics.Color.parseColor("#2E7D32")
            else android.graphics.Color.parseColor("#E53935")
            canvas.drawText("₹ ${String.format("%.2f", profit)}", 300f, 230f, paint)

            paint.color = android.graphics.Color.parseColor("#1A1A1A")
            paint.isFakeBoldText = false
            canvas.drawText("Milk Produced:", 30f, 255f, paint)
            canvas.drawText("${String.format("%.1f", totalLiters)} L", 300f, 255f, paint)

            canvas.drawText("Profit per Liter:", 30f, 280f, paint)
            canvas.drawText(if (totalLiters > 0)
                "₹ ${String.format("%.2f", profit / totalLiters)}" else "₹ 0.00",
                300f, 280f, paint)

            // AI Tips
            paint.color = android.graphics.Color.parseColor("#E0E0E0")
            canvas.drawLine(30f, 300f, 565f, 300f, paint)

            paint.color = android.graphics.Color.parseColor("#2E7D32")
            paint.isFakeBoldText = true
            paint.textSize = 14f
            canvas.drawText("AI Insights", 30f, 325f, paint)

            paint.color = android.graphics.Color.parseColor("#555555")
            paint.isFakeBoldText = false
            paint.textSize = 11f
            val tips = binding.tvAiInsights.text.toString()
            var yPos = 345f
            tips.split("\n").forEach { line ->
                if (line.isNotBlank()) {
                    canvas.drawText(line.take(80), 30f, yPos, paint)
                    yPos += 18f
                }
            }

            // Footer
            paint.color = android.graphics.Color.parseColor("#2E7D32")
            canvas.drawRect(0f, 800f, 595f, 842f, paint)
            paint.color = android.graphics.Color.WHITE
            paint.textSize = 10f
            canvas.drawText("Generated by Ksheera-Sagara App", 30f, 825f, paint)

            pdfDocument.finishPage(page)

            // Save file
            val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_DOWNLOADS)
            val file = java.io.File(downloadsDir, fileName)
            pdfDocument.writeTo(java.io.FileOutputStream(file))
            pdfDocument.close()

            Toast.makeText(requireContext(),
                "PDF saved to Downloads/$fileName", Toast.LENGTH_LONG).show()

            // Open the PDF
            val uri = androidx.core.content.FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.provider",
                file)
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(android.content.Intent.createChooser(intent, "Open PDF"))

        } catch (e: Exception) {
            Toast.makeText(requireContext(),
                "Error creating PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}