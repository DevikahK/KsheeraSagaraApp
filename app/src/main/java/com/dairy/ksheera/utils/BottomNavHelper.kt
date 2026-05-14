package com.dairy.ksheera.utils

import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

object BottomNavHelper {

    fun setupBottomNav(
        fragment: Fragment,
        homeActionId: Int,
        cowsActionId: Int,
        incomeActionId: Int,
        expenseActionId: Int,
        reportActionId: Int,
        activeTab: String,
        navHomeView: android.view.View,
        navCowsView: android.view.View,
        navIncomeView: android.view.View,
        navExpenseView: android.view.View,
        navReportView: android.view.View
    ) {
        navHomeView.setOnClickListener {
            if (activeTab != "home")
                fragment.findNavController().navigate(homeActionId)
        }
        navCowsView.setOnClickListener {
            if (activeTab != "cows")
                fragment.findNavController().navigate(cowsActionId)
        }
        navIncomeView.setOnClickListener {
            if (activeTab != "income")
                fragment.findNavController().navigate(incomeActionId)
        }
        navExpenseView.setOnClickListener {
            if (activeTab != "expense")
                fragment.findNavController().navigate(expenseActionId)
        }
        navReportView.setOnClickListener {
            if (activeTab != "report")
                fragment.findNavController().navigate(reportActionId)
        }
    }
}