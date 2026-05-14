package com.dairy.ksheera.ui.home

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.navigation.fragment.findNavController
import com.dairy.ksheera.KsheeraApp
import com.dairy.ksheera.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class ProfilePanelFragment : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val prefs = (requireActivity().application as KsheeraApp).preferences

        val ll = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 40, 48, 48)
        }

        val tvTitle = TextView(requireContext()).apply {
            text = "Farmer Profile"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A1A1A"))
            setPadding(0, 0, 0, 16)
        }

        // Avatar
        val initials = prefs.farmerName.split(" ")
            .mapNotNull { it.firstOrNull()?.toString() }
            .take(2).joinToString("")

        val avatar = TextView(requireContext()).apply {
            text = initials.ifEmpty { "🐄" }
            textSize = 26f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = android.view.Gravity.CENTER
            setBackgroundColor(Color.parseColor("#2E7D32"))
            layoutParams = LinearLayout.LayoutParams(110, 110).apply {
                bottomMargin = 12
            }
        }

        val tvName = TextView(requireContext()).apply {
            text = prefs.farmerName
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A1A1A"))
            setPadding(0, 0, 0, 4)
        }

        val tvPhone = TextView(requireContext()).apply {
            text = "📞  ${prefs.farmerPhone}"
            textSize = 13f
            setTextColor(Color.parseColor("#888888"))
            setPadding(0, 0, 0, 4)
        }

        val tvVillage = TextView(requireContext()).apply {
            text = "📍  ${prefs.farmerVillage.ifEmpty { "Village not set" }}"
            textSize = 13f
            setTextColor(Color.parseColor("#888888"))
            setPadding(0, 0, 0, 20)
        }

        val divider = View(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1).apply {
                bottomMargin = 16
            }
            setBackgroundColor(Color.parseColor("#E0E0E0"))
        }

        val btnLogout = Button(requireContext()).apply {
            text = "Logout"
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#E53935"))
            setBackgroundColor(Color.parseColor("#FFEBEE"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 8
            }
            setOnClickListener {
                prefs.clearAll()
                dismiss()
                findNavController().navigate(R.id.loginFragment)
            }
        }

        ll.addView(tvTitle)
        ll.addView(avatar)
        ll.addView(tvName)
        ll.addView(tvPhone)
        ll.addView(tvVillage)
        ll.addView(divider)
        ll.addView(btnLogout)

        return ll
    }
}