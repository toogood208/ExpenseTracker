package com.example.expensetracker.feature.dashboard.data

data class DashboardUiState(
    val userDisplayName: String = "Sovereign Ledger",
    val userInitials: String = "SL",
    val biometricEnabled: Boolean = false,
    val totalBalanceLabel: String = "$0",
    val totalSpentLabel: String = "$0 spent",
    val totalBudgetLabel: String = "$0 budgeted",
    val budgetRemainingLabel: String = "$0 left",
    val budgetUsageProgress: Float = 0f,
    val currentMonthSpentLabel: String = "$0",
    val currentMonthBudgetLabel: String = "$0 total budget",
    val currentMonthUsageLabel: String = "0% used",
    val currentMonthOverviewTitle: String = "",
    val currentMonthOverviewBody: String = "",
    val spendingTrendRangeLabel: String = "",
    val spendingTrendPoints: List<Float> = listOf(0.2f, 0.35f, 0.5f, 0.4f),
    val spendingTrendXAxisLabels: List<String> = listOf("W1", "W2", "W3", "W4"),
    val budgetVelocity: DashboardVelocityUiState = DashboardVelocityUiState(),
    val insightPeriods: List<DashboardInsightPeriodUiState> = emptyList(),
    val allocationBreakdown: DashboardAllocationBreakdownUiState = DashboardAllocationBreakdownUiState(),
    val smartSuggestions: List<DashboardSuggestionUiState> = emptyList(),
    val smartDetector: DashboardDetectorUiState = DashboardDetectorUiState(),
    val allocations: List<DashboardAllocationItem> = emptyList(),
    val budgetAllocations: List<DashboardBudgetAllocationItem> = emptyList(),
    val recentTransactions: List<DashboardTransactionItem> = emptyList()
)

data class DashboardAllocationItem(
    val title: String,
    val amountLabel: String,
    val remainingLabel: String,
    val iconKey: String,
    val progress: Float,
    val progressColorArgb: Long
)

data class DashboardBudgetAllocationItem(
    val id: Long,
    val title: String,
    val amountLabel: String,
    val remainingLabel: String,
    val iconKey: String,
    val progress: Float,
    val progressColorArgb: Long
)

data class DashboardTransactionItem(
    val title: String,
    val allocationName: String,
    val amountLabel: String,
    val transactionDateLabel: String,
    val transactionTimeLabel: String,
    val iconKey: String,
    val isPositive: Boolean
)

data class DashboardVelocityUiState(
    val baselineLabel: String = "Trend relative to previous period",
    val changeLabel: String = "0%",
    val changePositive: Boolean = true,
    val bars: List<DashboardVelocityBarUiState> = emptyList(),
    val footerLabel: String = "Budget Remaining",
    val footerValueLabel: String = "$0",
    val empty: Boolean = true
)

data class DashboardVelocityBarUiState(
    val label: String,
    val amount: Double,
    val normalizedHeight: Float
)

data class DashboardInsightPeriodUiState(
    val key: String,
    val label: String,
    val velocity: DashboardVelocityUiState
)

data class DashboardAllocationBreakdownUiState(
    val centerLabel: String = "$0",
    val caption: String = "No allocation activity yet",
    val segments: List<DashboardBreakdownSegmentUiState> = emptyList(),
    val items: List<DashboardBreakdownItemUiState> = emptyList(),
    val empty: Boolean = true
)

data class DashboardBreakdownSegmentUiState(
    val fraction: Float,
    val colorArgb: Long
)

data class DashboardBreakdownItemUiState(
    val title: String,
    val shareLabel: String,
    val amountLabel: String,
    val iconKey: String,
    val colorArgb: Long
)

data class DashboardSuggestionUiState(
    val title: String,
    val description: String,
    val badge: String,
    val actionLabel: String
)

data class DashboardDetectorUiState(
    val scoreLabel: String = "0%",
    val headline: String = "Smart Allocation Detector",
    val description: String = "No budget signal available yet.",
    val actionLabel: String = "Allocate Now"
)
