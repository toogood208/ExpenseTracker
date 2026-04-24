package com.example.expensetracker.feature.dashboard.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.model.Allocation
import com.example.expensetracker.domain.model.ExpenseTransaction
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.model.User
import com.example.expensetracker.domain.repository.AllocationRepository
import com.example.expensetracker.domain.repository.AuthRepository
import com.example.expensetracker.domain.repository.BiometricSettingsRepository
import com.example.expensetracker.domain.repository.SessionRepository
import com.example.expensetracker.domain.repository.TransactionRepository
import com.example.expensetracker.feature.allocation.ui.allocationProgress
import com.example.expensetracker.feature.allocation.ui.formatAllocationMoney
import com.example.expensetracker.feature.dashboard.data.DashboardAllocationBreakdownUiState
import com.example.expensetracker.feature.dashboard.data.DashboardAllocationItem
import com.example.expensetracker.feature.dashboard.data.DashboardBreakdownItemUiState
import com.example.expensetracker.feature.dashboard.data.DashboardBreakdownSegmentUiState
import com.example.expensetracker.feature.dashboard.data.DashboardBudgetAllocationItem
import com.example.expensetracker.feature.dashboard.data.DashboardDetectorUiState
import com.example.expensetracker.feature.dashboard.data.DashboardInsightPeriodUiState
import com.example.expensetracker.feature.dashboard.data.DashboardSuggestionUiState
import com.example.expensetracker.feature.dashboard.data.DashboardTransactionItem
import com.example.expensetracker.feature.dashboard.data.DashboardUiState
import com.example.expensetracker.feature.dashboard.data.DashboardVelocityBarUiState
import com.example.expensetracker.feature.dashboard.data.DashboardVelocityUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    sessionRepository: SessionRepository,
    authRepository: AuthRepository,
    biometricSettingsRepository: BiometricSettingsRepository,
    allocationRepository: AllocationRepository,
    transactionRepository: TransactionRepository
) : ViewModel() {
    val uiState = sessionRepository.observeSession()
        .map { it.currentUserId }
        .flatMapLatest { userId ->
            if (userId == null) {
                flowOf(DashboardUiState())
            } else {
                combine(
                    authRepository.observeUsers().map { users ->
                        users.firstOrNull { it.id == userId }
                    },
                    biometricSettingsRepository.observeBiometricEnabled(),
                    allocationRepository.observeAllocations(userId),
                    transactionRepository.observeTransactions(userId),
                    transactionRepository.observeRecentTransactions(userId)
                ) { user, biometricEnabled, allocations, allTransactions, transactions ->
                    val spendingTransactions = allTransactions.filter { it.type == TransactionType.WITHDRAW }
                    val totalBudget = allocations.sumOf { it.budgetAmount }
                    val totalSpent = allocations.sumOf { it.spentAmount }
                    val totalBalance = (totalBudget - totalSpent).coerceAtLeast(0.0)
                    val budgetUsageProgress = if (totalBudget <= 0.0) {
                        0f
                    } else {
                        (totalSpent / totalBudget).toFloat().coerceIn(0f, 1f)
                    }

                    val monthlyAnalytics = buildMonthlyAnalytics(allocations, spendingTransactions, totalBudget)
                    val trend = spendingTransactions.toOverviewWeeklyTrend()
                    val budgetVelocity = spendingTransactions.toDailyVelocity(totalBudget, monthlyAnalytics.remainingBudget)
                    val insightPeriods = listOf(
                        DashboardInsightPeriodUiState(
                            key = "daily",
                            label = "Daily",
                            velocity = budgetVelocity
                        ),
                        DashboardInsightPeriodUiState(
                            key = "weekly",
                            label = "Weekly",
                            velocity = spendingTransactions.toWeeklyVelocity(totalBudget, monthlyAnalytics.remainingBudget)
                        ),
                        DashboardInsightPeriodUiState(
                            key = "monthly",
                            label = "Monthly",
                            velocity = spendingTransactions.toMonthlyVelocity(totalBudget, monthlyAnalytics.remainingBudget)
                        )
                    )

                    DashboardUiState(
                        userDisplayName = user.displayName(),
                        userInitials = user.initials(),
                        biometricEnabled = biometricEnabled,
                        totalBalanceLabel = formatAllocationMoney(totalBalance),
                        totalSpentLabel = "${formatAllocationMoney(totalSpent)} spent",
                        totalBudgetLabel = "${formatAllocationMoney(totalBudget)} budgeted",
                        budgetRemainingLabel = "${formatAllocationMoney(totalBalance)} left",
                        budgetUsageProgress = budgetUsageProgress,
                        currentMonthSpentLabel = formatAllocationMoney(monthlyAnalytics.monthSpent),
                        currentMonthBudgetLabel = "of ${formatAllocationMoney(totalBudget)} total budget",
                        currentMonthUsageLabel = monthlyAnalytics.monthUsageLabel,
                        currentMonthOverviewTitle = monthlyAnalytics.title,
                        currentMonthOverviewBody = monthlyAnalytics.overview,
                        spendingTrendRangeLabel = trend.rangeLabel,
                        spendingTrendPoints = trend.points,
                        spendingTrendXAxisLabels = trend.xAxisLabels,
                        budgetVelocity = budgetVelocity,
                        insightPeriods = insightPeriods,
                        allocationBreakdown = buildAllocationBreakdown(
                            allocations = allocations,
                            transactions = spendingTransactions,
                            monthSpent = monthlyAnalytics.monthSpent
                        ),
                        smartSuggestions = buildSuggestions(
                            allocations = allocations,
                            transactions = spendingTransactions,
                            totalBudget = totalBudget,
                            analytics = monthlyAnalytics
                        ),
                        smartDetector = buildDetector(
                            allocations = allocations,
                            transactions = spendingTransactions,
                            totalBudget = totalBudget,
                            analytics = monthlyAnalytics
                        ),
                        allocations = allocations.take(3).map { allocation ->
                            DashboardAllocationItem(
                                title = allocation.name,
                                amountLabel = formatAllocationMoney(allocation.budgetAmount),
                                remainingLabel = "${formatAllocationMoney(allocation.remainingAmount)} LEFT",
                                iconKey = allocation.iconKey,
                                progress = allocationProgress(allocation),
                                progressColorArgb = allocationColorArgb(allocation)
                            )
                        },
                        budgetAllocations = allocations.map { allocation ->
                            DashboardBudgetAllocationItem(
                                id = allocation.id,
                                title = allocation.name,
                                amountLabel = formatAllocationMoney(allocation.budgetAmount),
                                remainingLabel = "${formatAllocationMoney(allocation.remainingAmount)} LEFT",
                                iconKey = allocation.iconKey,
                                progress = allocationProgress(allocation),
                                progressColorArgb = allocationColorArgb(allocation)
                            )
                        },
                        recentTransactions = transactions.map { transaction ->
                            DashboardTransactionItem(
                                title = transaction.title,
                                allocationName = transaction.allocationName.uppercase(Locale.getDefault()),
                                amountLabel = transaction.toLedgerAmount(),
                                transactionDateLabel = transaction.transactionDate.toLedgerDate(),
                                transactionTimeLabel = transaction.transactionDate.toLedgerTime(),
                                iconKey = transaction.allocationIconKey,
                                isPositive = transaction.type == TransactionType.DEPOSIT
                            )
                        }
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())
}

private fun User?.displayName(): String =
    this?.fullName
        ?.trim()
        ?.split(Regex("\\s+"))
        ?.take(2)
        ?.joinToString(" ")
        ?.takeIf { it.isNotBlank() }
        ?: "Sovereign Ledger"

private fun User?.initials(): String {
    val parts = this?.fullName
        ?.trim()
        ?.split(Regex("\\s+"))
        ?.filter { it.isNotBlank() }
        .orEmpty()
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase(Locale.getDefault())
        parts.size == 1 -> parts[0].take(2).uppercase(Locale.getDefault())
        else -> "SL"
    }
}

private fun allocationColorArgb(allocation: Allocation): Long = if (
    allocation.remainingAmount <= allocation.budgetAmount * 0.2
) {
    0xFFD0302FL
} else {
    0xFF0C3C88L
}

private data class MonthlyAnalytics(
    val title: String,
    val overview: String,
    val monthSpent: Double,
    val remainingBudget: Double,
    val projectedMonthSpend: Double,
    val monthUsageLabel: String
)

private fun buildMonthlyAnalytics(
    allocations: List<Allocation>,
    transactions: List<ExpenseTransaction>,
    totalBudget: Double
): MonthlyAnalytics {
    val zoneId = ZoneId.systemDefault()
    val currentMonth = YearMonth.now(zoneId)
    val monthTransactions = transactions.filter { transaction ->
        YearMonth.from(Instant.ofEpochMilli(transaction.transactionDate).atZone(zoneId)) == currentMonth
    }
    val monthSpent = monthTransactions.sumOf { it.amount }
    val remainingBudget = (totalBudget - monthSpent).coerceAtLeast(0.0)
    val today = LocalDate.now(zoneId)
    val dayOfMonth = today.dayOfMonth.coerceAtLeast(1)
    val daysInMonth = currentMonth.lengthOfMonth().coerceAtLeast(1)
    val projectedMonthSpend = if (monthSpent <= 0.0) {
        0.0
    } else {
        (monthSpent / dayOfMonth) * daysInMonth
    }
    val usage = if (totalBudget <= 0.0) {
        0
    } else {
        ((monthSpent / totalBudget) * 100).roundToInt().coerceIn(0, 999)
    }
    val trajectory = when {
        totalBudget <= 0.0 -> "Add allocations to start tracking monthly pace."
        projectedMonthSpend > totalBudget -> {
            "At the current pace, spending projects ${formatAllocationMoney(projectedMonthSpend - totalBudget)} above budget by month-end."
        }
        projectedMonthSpend == 0.0 -> {
            "No transactions have landed this month yet."
        }
        else -> {
            "At the current pace, you are tracking ${formatAllocationMoney((totalBudget - projectedMonthSpend).coerceAtLeast(0.0))} under budget by month-end."
        }
    }
    val title = currentMonth.format(DateTimeFormatter.ofPattern("MMMM 'Budgets'", Locale.US))
    val overview = if (totalBudget <= 0.0) {
        "No active allocation budget is available for this month."
    } else {
        "You've used $usage% of your total monthly allocation. $trajectory"
    }
    return MonthlyAnalytics(
        title = title,
        overview = overview,
        monthSpent = monthSpent,
        remainingBudget = remainingBudget,
        projectedMonthSpend = projectedMonthSpend,
        monthUsageLabel = "$usage% used"
    )
}

private fun buildAllocationBreakdown(
    allocations: List<Allocation>,
    transactions: List<ExpenseTransaction>,
    monthSpent: Double
): DashboardAllocationBreakdownUiState {
    val palette = listOf(
        0xFF0051D5L,
        0xFF2EC5B6L,
        0xFF6E83F7L,
        0xFFFFB648L,
        0xFFFB6F92L
    )
    val zoneId = ZoneId.systemDefault()
    val currentMonth = YearMonth.now(zoneId)
    val spendByAllocation = transactions
        .filter { transaction ->
            YearMonth.from(Instant.ofEpochMilli(transaction.transactionDate).atZone(zoneId)) == currentMonth
        }
        .groupBy { it.allocationId }
        .mapValues { (_, items) -> items.sumOf { it.amount } }

    val hasSpend = spendByAllocation.values.any { it > 0.0 }
    val sourceValues = if (hasSpend) {
        allocations.mapNotNull { allocation ->
            val spent = spendByAllocation[allocation.id] ?: 0.0
            if (spent > 0.0) allocation to spent else null
        }
    } else {
        allocations.filter { it.budgetAmount > 0.0 }.map { it to it.budgetAmount }
    }

    if (sourceValues.isEmpty()) {
        return DashboardAllocationBreakdownUiState()
    }

    val total = sourceValues.sumOf { it.second }.coerceAtLeast(0.0)
    if (total <= 0.0) {
        return DashboardAllocationBreakdownUiState()
    }

    val sorted = sourceValues.sortedByDescending { it.second }.take(5)
    val segments = sorted.mapIndexed { index, (_, value) ->
        DashboardBreakdownSegmentUiState(
            fraction = (value / total).toFloat(),
            colorArgb = palette[index % palette.size]
        )
    }
    val items = sorted.mapIndexed { index, (allocation, value) ->
        DashboardBreakdownItemUiState(
            title = allocation.name,
            shareLabel = "${((value / total) * 100).roundToInt()}%",
            amountLabel = formatAllocationMoney(value),
            iconKey = allocation.iconKey,
            colorArgb = palette[index % palette.size]
        )
    }

    return DashboardAllocationBreakdownUiState(
        centerLabel = formatAllocationMoney(if (hasSpend) monthSpent else total),
        caption = if (hasSpend) "Current month spend mix" else "Active budget mix",
        segments = segments,
        items = items,
        empty = false
    )
}

private fun buildSuggestions(
    allocations: List<Allocation>,
    transactions: List<ExpenseTransaction>,
    totalBudget: Double,
    analytics: MonthlyAnalytics
): List<DashboardSuggestionUiState> {
    val suggestions = mutableListOf<DashboardSuggestionUiState>()
    val topSpentAllocation = topSpentAllocationThisMonth(allocations, transactions)
    val nearLimitAllocation = allocations
        .filter { it.budgetAmount > 0.0 }
        .minByOrNull { it.remainingAmount / it.budgetAmount }

    if (totalBudget > 0.0 && analytics.projectedMonthSpend > totalBudget) {
        val headline = topSpentAllocation?.first?.name ?: "current spending mix"
        suggestions += DashboardSuggestionUiState(
            title = "Slow down $headline",
            description = "Projected month-end spend is ${formatAllocationMoney(analytics.projectedMonthSpend)} against a ${formatAllocationMoney(totalBudget)} budget.",
            badge = "RISK",
            actionLabel = "Adjust Budget"
        )
    }

    if (topSpentAllocation != null) {
        val share = if (analytics.monthSpent <= 0.0) {
            0
        } else {
            ((topSpentAllocation.second / analytics.monthSpent) * 100).roundToInt()
        }
        suggestions += DashboardSuggestionUiState(
            title = "Review ${topSpentAllocation.first.name}",
            description = "${formatAllocationMoney(topSpentAllocation.second)} has gone to this category this month, representing $share% of tracked spend.",
            badge = "FOCUS",
            actionLabel = "View Category"
        )
    }

    if (nearLimitAllocation != null && nearLimitAllocation.remainingAmount <= nearLimitAllocation.budgetAmount * 0.2) {
        suggestions += DashboardSuggestionUiState(
            title = "Protect ${nearLimitAllocation.name}",
            description = "Only ${formatAllocationMoney(nearLimitAllocation.remainingAmount)} remains in this allocation before it is fully consumed.",
            badge = "ALERT",
            actionLabel = "Review Limit"
        )
    }

    if (suggestions.isEmpty()) {
        suggestions += DashboardSuggestionUiState(
            title = "Build your monthly signal",
            description = "Add more transactions across allocations to unlock clearer pacing and concentration insights.",
            badge = "START",
            actionLabel = "Add Expense"
        )
    }

    return suggestions.take(2)
}

private fun buildDetector(
    allocations: List<Allocation>,
    transactions: List<ExpenseTransaction>,
    totalBudget: Double,
    analytics: MonthlyAnalytics
): DashboardDetectorUiState {
    if (totalBudget <= 0.0 || allocations.isEmpty()) {
        return DashboardDetectorUiState(
            description = "Create allocations and transactions to generate a budget control score."
        )
    }

    val topShare = topSpentAllocationThisMonth(allocations, transactions)?.let { (_, amount) ->
        if (analytics.monthSpent <= 0.0) 0.0 else amount / analytics.monthSpent
    } ?: 0.0
    val atRiskCount = allocations.count {
        it.budgetAmount > 0.0 && it.remainingAmount <= it.budgetAmount * 0.2
    }
    val projectionPenalty = if (analytics.projectedMonthSpend <= 0.0) {
        0.0
    } else {
        (abs(analytics.projectedMonthSpend - totalBudget) / totalBudget) * 45.0
    }
    val concentrationPenalty = topShare * 30.0
    val riskPenalty = if (allocations.isEmpty()) 0.0 else (atRiskCount.toDouble() / allocations.size) * 25.0
    val score = (100.0 - projectionPenalty - concentrationPenalty - riskPenalty)
        .roundToInt()
        .coerceIn(0, 100)

    val description = when {
        analytics.projectedMonthSpend > totalBudget -> {
            "Budget pressure is rising. Rebalancing high-spend allocations now will reduce the projected overrun."
        }
        topShare >= 0.45 -> {
            "Spending is highly concentrated in one allocation. Diversifying the remaining budget will improve control."
        }
        atRiskCount > 0 -> {
            "$atRiskCount allocation${if (atRiskCount == 1) " is" else "s are"} close to depletion. A rebalance would improve resilience."
        }
        else -> {
            "Current spending pace is balanced across allocations and remains within the month-end target."
        }
    }

    return DashboardDetectorUiState(
        scoreLabel = "$score%",
        description = description,
        actionLabel = "Allocate Now"
    )
}

private fun topSpentAllocationThisMonth(
    allocations: List<Allocation>,
    transactions: List<ExpenseTransaction>
): Pair<Allocation, Double>? {
    val zoneId = ZoneId.systemDefault()
    val currentMonth = YearMonth.now(zoneId)
    val spendByAllocation = transactions
        .filter { transaction ->
            YearMonth.from(Instant.ofEpochMilli(transaction.transactionDate).atZone(zoneId)) == currentMonth
        }
        .groupBy { it.allocationId }
        .mapValues { (_, items) -> items.sumOf { it.amount } }

    val allocationMap = allocations.associateBy { it.id }
    return spendByAllocation.maxByOrNull { it.value }?.let { (allocationId, amount) ->
        allocationMap[allocationId]?.let { allocation -> allocation to amount }
    }
}

private fun List<ExpenseTransaction>.toDailyVelocity(
    totalBudget: Double,
    remainingBudget: Double
): DashboardVelocityUiState {
    val zoneId = ZoneId.systemDefault()
    val currentWeekStart = LocalDate.now(zoneId).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val currentDays = (0..6).map { currentWeekStart.plusDays(it.toLong()) }
    val previousWeekStart = currentWeekStart.minusWeeks(1)
    val previousDays = (0..6).map { previousWeekStart.plusDays(it.toLong()) }

    val currentSeries = currentDays.map { day ->
        val total = filterByDate(day, day, zoneId).sumOf { it.amount }
        DashboardVelocityBarUiState(
            label = day.dayOfWeek.name.take(3),
            amount = total,
            normalizedHeight = 0f
        )
    }
    val previousTotal = previousDays.sumOf { day ->
        filterByDate(day, day, zoneId).sumOf { it.amount }
    }
    return buildVelocityState(
        series = currentSeries,
        previousTotal = previousTotal,
        baselineLabel = "Trend relative to previous week",
        totalBudget = totalBudget,
        remainingBudget = remainingBudget
    )
}

private fun List<ExpenseTransaction>.toWeeklyVelocity(
    totalBudget: Double,
    remainingBudget: Double
): DashboardVelocityUiState {
    val zoneId = ZoneId.systemDefault()
    val currentWeekStart = LocalDate.now(zoneId).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val weekStarts = (5 downTo 0).map { currentWeekStart.minusWeeks(it.toLong()) }
    val series = weekStarts.map { weekStart ->
        val weekEnd = weekStart.plusDays(6)
        val total = filterByDate(weekStart, weekEnd, zoneId).sumOf { it.amount }
        DashboardVelocityBarUiState(
            label = weekStart.format(DateTimeFormatter.ofPattern("MMM d", Locale.US)),
            amount = total,
            normalizedHeight = 0f
        )
    }
    val previousWeekStart = currentWeekStart.minusWeeks(1)
    val previousTotal = filterByDate(previousWeekStart, previousWeekStart.plusDays(6), zoneId).sumOf { it.amount }
    return buildVelocityState(
        series = series,
        previousTotal = previousTotal,
        baselineLabel = "Trend relative to previous week",
        totalBudget = totalBudget,
        remainingBudget = remainingBudget
    )
}

private fun List<ExpenseTransaction>.toMonthlyVelocity(
    totalBudget: Double,
    remainingBudget: Double
): DashboardVelocityUiState {
    val zoneId = ZoneId.systemDefault()
    val currentMonth = YearMonth.now(zoneId)
    val months = (5 downTo 0).map { currentMonth.minusMonths(it.toLong()) }
    val series = months.map { month ->
        val total = filterByMonth(month, zoneId).sumOf { it.amount }
        DashboardVelocityBarUiState(
            label = month.format(DateTimeFormatter.ofPattern("MMM", Locale.US)),
            amount = total,
            normalizedHeight = 0f
        )
    }
    val previousTotal = filterByMonth(currentMonth.minusMonths(1), zoneId).sumOf { it.amount }
    return buildVelocityState(
        series = series,
        previousTotal = previousTotal,
        baselineLabel = "Trend relative to previous month",
        totalBudget = totalBudget,
        remainingBudget = remainingBudget
    )
}

private fun List<ExpenseTransaction>.buildVelocityState(
    series: List<DashboardVelocityBarUiState>,
    previousTotal: Double,
    baselineLabel: String,
    totalBudget: Double,
    remainingBudget: Double
): DashboardVelocityUiState {
    val max = series.maxOfOrNull { it.amount } ?: 0.0
    val normalizedSeries = series.map { point ->
        point.copy(
            normalizedHeight = when {
                point.amount <= 0.0 && max <= 0.0 -> 0.18f
                max <= 0.0 -> 0.18f
                else -> (point.amount / max).toFloat().coerceIn(0.18f, 1f)
            }
        )
    }
    val currentTotal = series.sumOf { it.amount }
    val change = percentChange(currentTotal, previousTotal)
    val changeLabel = buildString {
        if (change > 0) append("+")
        append(change.roundToInt())
        append("%")
    }
    return DashboardVelocityUiState(
        baselineLabel = baselineLabel,
        changeLabel = changeLabel,
        changePositive = change >= 0,
        bars = normalizedSeries,
        footerLabel = if (totalBudget > 0.0) "Budget Remaining" else "Tracked Spend",
        footerValueLabel = if (totalBudget > 0.0) {
            formatAllocationMoney(remainingBudget)
        } else {
            formatAllocationMoney(currentTotal)
        },
        empty = currentTotal <= 0.0 && previousTotal <= 0.0
    )
}

private fun percentChange(current: Double, previous: Double): Double = when {
    previous <= 0.0 && current <= 0.0 -> 0.0
    previous <= 0.0 -> 100.0
    else -> ((current - previous) / previous) * 100.0
}

private fun List<ExpenseTransaction>.filterByDate(
    start: LocalDate,
    end: LocalDate,
    zoneId: ZoneId
): List<ExpenseTransaction> = filter { transaction ->
    val date = Instant.ofEpochMilli(transaction.transactionDate).atZone(zoneId).toLocalDate()
    !date.isBefore(start) && !date.isAfter(end)
}

private fun List<ExpenseTransaction>.filterByMonth(
    month: YearMonth,
    zoneId: ZoneId
): List<ExpenseTransaction> = filter { transaction ->
    YearMonth.from(Instant.ofEpochMilli(transaction.transactionDate).atZone(zoneId)) == month
}

private fun ExpenseTransaction.toLedgerAmount(): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    val prefix = if (type == TransactionType.DEPOSIT) "+" else "-"
    return "$prefix${formatter.format(amount)}"
}

private fun Long.toLedgerDate(): String =
    SimpleDateFormat("MMM dd", Locale.US).format(Date(this)).uppercase(Locale.US)

private fun Long.toLedgerTime(): String =
    SimpleDateFormat("h:mm a", Locale.US).format(Date(this))

private data class WeeklyTrend(
    val rangeLabel: String,
    val points: List<Float>,
    val xAxisLabels: List<String>
)

private fun List<ExpenseTransaction>.toOverviewWeeklyTrend(): WeeklyTrend {
    val zoneId = ZoneId.systemDefault()
    val today = LocalDate.now(zoneId)
    val currentWeekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val weekStarts = (3 downTo 0).map { currentWeekStart.minusWeeks(it.toLong()) }

    val totalsByWeek = weekStarts.associateWith { weekStart ->
        val weekEnd = weekStart.plusDays(6)
        this.filter { transaction ->
            val date = Instant.ofEpochMilli(transaction.transactionDate).atZone(zoneId).toLocalDate()
            !date.isBefore(weekStart) && !date.isAfter(weekEnd)
        }.sumOf { it.amount }
    }

    val maxValue = totalsByWeek.values.maxOrNull()?.takeIf { it > 0.0 } ?: 1.0
    val normalizedPoints = weekStarts.map { weekStart ->
        ((totalsByWeek[weekStart] ?: 0.0) / maxValue).toFloat().coerceIn(0.18f, 1f)
    }

    val formatter = DateTimeFormatter.ofPattern("MMM d", Locale.US)
    val rangeLabel = "${weekStarts.first().format(formatter)} - ${weekStarts.last().plusDays(6).format(formatter)}"
    val xAxisLabels = weekStarts.mapIndexed { index, _ -> "W${index + 1}" }

    return WeeklyTrend(
        rangeLabel = rangeLabel,
        points = normalizedPoints,
        xAxisLabels = xAxisLabels
    )
}
