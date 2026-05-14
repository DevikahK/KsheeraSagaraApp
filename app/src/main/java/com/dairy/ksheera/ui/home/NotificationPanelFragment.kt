package com.dairy.ksheera.ui.home

import android.os.Bundle
import android.view.*
import android.widget.*
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class NotificationPanelFragment : BottomSheetDialogFragment() {
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        val ll = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        val title = TextView(requireContext()).apply {
            text = "Notifications 🔔"
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 24)
        }
        val notifications = listOf(
            "✅ Monthly report is ready",
            "🐄 Check cow productivity",
            "💡 New AI tip available",
            "📋 Add today's milk entry"
        )
        ll.addView(title)
        notifications.forEach { msg ->
            val tv = TextView(requireContext()).apply {
                text = msg
                textSize = 14f
                setPadding(0, 16, 0, 16)
            }
            ll.addView(tv)
        }
        return ll
    }
}