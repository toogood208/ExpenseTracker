package com.example.expensetracker.feature.allocation.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LocalGroceryStore
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Train
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.expensetracker.domain.model.Allocation
import java.text.NumberFormat
import java.util.Locale

fun allocationIconFor(iconKey: String): ImageVector = when (iconKey) {
    "food" -> Icons.Outlined.Fastfood
    "transport" -> Icons.Outlined.Train
    "health" -> Icons.Outlined.FavoriteBorder
    "shopping" -> Icons.Outlined.ShoppingBag
    "utilities" -> Icons.Outlined.Apartment
    "groceries" -> Icons.Outlined.LocalGroceryStore
    "entertainment" -> Icons.Outlined.AccountBalanceWallet
    else -> Icons.Outlined.GridView
}

fun allocationProgressColor(allocation: Allocation): Color {
    val remainingRatio = if (allocation.budgetAmount <= 0.0) {
        0.0
    } else {
        allocation.remainingAmount / allocation.budgetAmount
    }
    return if (remainingRatio <= 0.2) Color(0xFFD0302F) else Color(0xFF0C3C88)
}

fun allocationProgress(allocation: Allocation): Float {
    if (allocation.budgetAmount <= 0.0) return 0f
    val spentRatio = (allocation.spentAmount / allocation.budgetAmount).toFloat()
    return spentRatio.coerceIn(0.18f, 1f)
}

fun formatAllocationMoney(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }
    return formatter.format(amount)
}
