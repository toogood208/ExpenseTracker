package com.example.expensetracker.feature.dashboard.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.example.expensetracker.feature.allocation.ui.allocationIconFor
import com.example.expensetracker.feature.dashboard.data.DashboardAllocationBreakdownUiState
import com.example.expensetracker.feature.dashboard.data.DashboardAllocationItem
import com.example.expensetracker.feature.dashboard.data.DashboardBreakdownItemUiState
import com.example.expensetracker.feature.dashboard.data.DashboardBudgetAllocationItem
import com.example.expensetracker.feature.dashboard.data.DashboardInsightPeriodUiState
import com.example.expensetracker.feature.dashboard.data.DashboardSuggestionUiState
import com.example.expensetracker.feature.dashboard.data.DashboardTransactionItem
import com.example.expensetracker.feature.dashboard.data.DashboardUiState
import com.example.expensetracker.feature.dashboard.data.DashboardVelocityUiState
import com.example.expensetracker.ui.theme.AccentBlue
import com.example.expensetracker.ui.theme.AppBackground
import com.example.expensetracker.ui.theme.BrandBlue
import com.example.expensetracker.ui.theme.BrandBlueDark
import com.example.expensetracker.ui.theme.InterFontFamily
import com.example.expensetracker.ui.theme.Ink
import com.example.expensetracker.ui.theme.ManropeFontFamily
import com.example.expensetracker.ui.theme.MutedText
import com.example.expensetracker.ui.theme.White

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onViewAllAllocations: () -> Unit,
    onAddAllocation: () -> Unit,
    onAddTransaction: () -> Unit,
    onViewAllTransactions: () -> Unit,
    onBiometricSettingChange: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onDeposit: () -> Unit,
    onWithdraw: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var isFabExpanded by remember { mutableStateOf(false) }
    var selectedBudgetAllocationId by remember(uiState.budgetAllocations) {
        mutableLongStateOf(uiState.budgetAllocations.firstOrNull()?.id ?: -1L)
    }
    var selectedInsightKey by remember(uiState.insightPeriods) {
        mutableStateOf(uiState.insightPeriods.lastOrNull()?.key ?: "monthly")
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = AppBackground
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 124.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item { DashboardHeader(uiState = uiState) }

                when (selectedTab) {
                    1 -> budgetTab(
                        uiState = uiState,
                        selectedAllocationId = selectedBudgetAllocationId,
                        onAllocationSelected = { selectedBudgetAllocationId = it },
                        onViewAllAllocations = onViewAllAllocations,
                        onAddAllocation = onAddAllocation
                    )

                    2 -> insightsTab(
                        uiState = uiState,
                        selectedInsightKey = selectedInsightKey,
                        onInsightSelected = { selectedInsightKey = it },
                        onViewAllAllocations = onViewAllAllocations,
                        onAddAllocation = onAddAllocation,
                        onAddTransaction = onAddTransaction
                    )

                    3 -> settingsTab(
                        uiState = uiState,
                        onSignOut = onSignOut,
                        onBiometricSettingChange = onBiometricSettingChange
                    )

                    else -> overviewTab(
                        uiState = uiState,
                        onViewAllAllocations = onViewAllAllocations,
                        onAddAllocation = onAddAllocation,
                        onAddTransaction = onAddTransaction,
                        onViewAllTransactions = onViewAllTransactions,
                        onDeposit = onDeposit,
                        onWithdraw = onWithdraw
                    )
                }
            }

            QuickActionMenu(
                expanded = isFabExpanded,
                onToggle = { isFabExpanded = !isFabExpanded },
                onAddCategoryClick = {
                    isFabExpanded = false
                    onAddAllocation()
                },
                onScanClick = {
                    isFabExpanded = false
                    onAddTransaction()
                },
                onDraftClick = {
                    isFabExpanded = false
                    onAddTransaction()
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 20.dp, bottom = 112.dp)
            )

            BottomNavigationBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )
        }
    }
}

private fun LazyListScope.settingsTab(
    uiState: DashboardUiState,
    onSignOut: () -> Unit,
    onBiometricSettingChange: (Boolean) -> Unit
) {
    item {
        SettingsProfileCard(
            name = uiState.userDisplayName,
            initials = uiState.userInitials
        )
    }
    item { SettingsFeatureCards() }
    item { SettingsSectionLabel("SECURITY & ACCESS") }
    item {
        SettingsToggleRow(
            icon = Icons.Outlined.Fingerprint,
            title = "Biometrics",
            subtitle = if (uiState.biometricEnabled) {
                "FaceID or TouchID Enabled"
            } else {
                "FaceID or TouchID Disabled"
            },
            checked = uiState.biometricEnabled,
            onCheckedChange = onBiometricSettingChange
        )
    }
    item {
        SettingsNavRow(
            icon = Icons.Outlined.Lock,
            title = "User Password",
            subtitle = "Last updated 5 days ago"
        )
    }
    item { SettingsSectionLabel("PREFERENCES") }
    item {
        SettingsNavRow(
            icon = Icons.Outlined.CreditCard,
            title = "Currency",
            subtitle = "USD ($)"
        )
    }
    item {
        SettingsNavRow(
            icon = Icons.Outlined.Language,
            title = "Language",
            subtitle = "English (US)"
        )
    }
    item {
        SettingsNavRow(
            icon = Icons.Outlined.HelpOutline,
            title = "Help Center",
            subtitle = "FAQs and direct support"
        )
    }
    item { SignOutCard(onClick = onSignOut) }
    item {
        Text(
            text = "SOVEREIGN LEDGER V.2.4.0",
            style = MaterialTheme.typography.labelSmall,
            color = MutedText,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

private fun LazyListScope.overviewTab(
    uiState: DashboardUiState,
    onViewAllAllocations: () -> Unit,
    onAddAllocation: () -> Unit,
    onAddTransaction: () -> Unit,
    onViewAllTransactions: () -> Unit,
    onDeposit: () -> Unit,
    onWithdraw: () -> Unit
) {
    item { PortfolioCard(uiState = uiState, onDeposit = onDeposit, onWithdraw = onWithdraw) }
    item {
        SectionHeader(
            title = "Allocations",
            action = "View All",
            onActionClick = onViewAllAllocations
        )
    }
    item {
        if (uiState.allocations.isEmpty()) {
            EmptyAllocationCard(onAddAllocation = onAddAllocation)
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(uiState.allocations) { item ->
                    AllocationCard(item)
                }
            }
        }
    }
    item { SectionHeader(title = "Spending Trend", action = "") }
    item { SpendingTrendCard(uiState = uiState) }
    item {
        SectionHeader(
            title = "Recent Ledger",
            action = "VIEW ALL",
            onActionClick = onViewAllTransactions
        )
    }
    if (uiState.recentTransactions.isEmpty()) {
        item { EmptyTransactionCard(onAddTransaction = onAddTransaction) }
    } else {
        items(uiState.recentTransactions) { item ->
            LedgerRow(item)
        }
    }
}

private fun LazyListScope.budgetTab(
    uiState: DashboardUiState,
    selectedAllocationId: Long,
    onAllocationSelected: (Long) -> Unit,
    onViewAllAllocations: () -> Unit,
    onAddAllocation: () -> Unit
) {
    item { BudgetSummaryCard(uiState = uiState) }
    item {
        VelocityAnalyticsCard(
            title = "Spending Velocity",
            velocity = uiState.budgetVelocity
        )
    }
    item {
        BudgetCategorySection(
            allocations = uiState.budgetAllocations,
            selectedAllocationId = selectedAllocationId,
            onAllocationSelected = onAllocationSelected,
            onAddAllocation = onAddAllocation
        )
    }
    item {
        SectionHeader(
            title = "Categories",
            action = "VIEW ALL",
            onActionClick = onViewAllAllocations
        )
    }
    if (uiState.budgetAllocations.isEmpty()) {
        item { EmptyAllocationCard(onAddAllocation = onAddAllocation) }
    } else {
        items(uiState.budgetAllocations) { allocation ->
            BudgetAllocationListCard(allocation)
        }
    }
}

private fun LazyListScope.insightsTab(
    uiState: DashboardUiState,
    selectedInsightKey: String,
    onInsightSelected: (String) -> Unit,
    onViewAllAllocations: () -> Unit,
    onAddAllocation: () -> Unit,
    onAddTransaction: () -> Unit
) {
    val selectedVelocity = uiState.insightPeriods.firstOrNull { it.key == selectedInsightKey }?.velocity
        ?: uiState.budgetVelocity

    item {
        InsightsHeaderCard(
            periods = uiState.insightPeriods,
            selectedKey = selectedInsightKey,
            onPeriodSelected = onInsightSelected
        )
    }
    item {
        VelocityAnalyticsCard(
            title = "Spending Velocity",
            velocity = selectedVelocity
        )
    }
    item { MonthlyOverviewCard(uiState = uiState) }
    item {
        AllocationBreakdownCard(
            data = uiState.allocationBreakdown,
            onViewAll = onViewAllAllocations
        )
    }
    item {
        SectionHeader(
            title = "Smart Suggestions",
            action = "View All",
            onActionClick = onAddTransaction
        )
    }
    if (uiState.smartSuggestions.isEmpty()) {
        item { EmptyTransactionCard(onAddTransaction = onAddTransaction) }
    } else {
        items(uiState.smartSuggestions) { suggestion ->
            SuggestionCard(item = suggestion, onAction = onAddTransaction)
        }
    }
    item {
        DetectorCard(
            scoreLabel = uiState.smartDetector.scoreLabel,
            headline = uiState.smartDetector.headline,
            description = uiState.smartDetector.description,
            actionLabel = uiState.smartDetector.actionLabel,
            onAction = onAddAllocation
        )
    }
}

@Composable
private fun BottomNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = White
    ) {
        val items = listOf(
            BottomNavItem("OVERVIEW", Icons.Outlined.Home),
            BottomNavItem("BUDGETS", Icons.Outlined.AccountBalanceWallet),
            BottomNavItem("INSIGHTS", Icons.Outlined.Insights),
            BottomNavItem("SETTINGS", Icons.Outlined.Settings)
        )
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BrandBlue,
                    selectedTextColor = BrandBlue,
                    indicatorColor = AccentBlue,
                    unselectedIconColor = MutedText,
                    unselectedTextColor = MutedText
                )
            )
        }
    }
}

@Composable
private fun InsightsHeaderCard(
    periods: List<DashboardInsightPeriodUiState>,
    selectedKey: String,
    onPeriodSelected: (String) -> Unit
) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = White)) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("PERFORMANCE ANALYTICS", style = MaterialTheme.typography.labelSmall, color = MutedText)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Financial Insights",
                style = MaterialTheme.typography.titleMedium,
                color = BrandBlue,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppBackground)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                periods.forEach { period ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selectedKey == period.key) White else Color.Transparent)
                            .clickable { onPeriodSelected(period.key) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = period.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selectedKey == period.key) Ink else MutedText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetSummaryCard(uiState: DashboardUiState) {
    val status = when {
        uiState.currentMonthOverviewBody.contains("above budget", ignoreCase = true) -> "AT RISK"
        uiState.currentMonthSpentLabel == "$0" -> "NO SPEND"
        else -> "ON TRACK"
    }
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(BrandBlueDark, BrandBlue)), RoundedCornerShape(24.dp))
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("MONTHLY BURN", style = MaterialTheme.typography.labelSmall, color = White.copy(alpha = 0.72f), fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(status, style = MaterialTheme.typography.labelSmall, color = White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.currentMonthSpentLabel,
                style = TextStyle(fontFamily = ManropeFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 36.sp),
                color = White
            )
            Spacer(modifier = Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.22f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(uiState.budgetUsageProgress.coerceIn(0f, 1f))
                        .background(Color.White, RoundedCornerShape(999.dp))
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(uiState.currentMonthUsageLabel, style = MaterialTheme.typography.labelSmall, color = White.copy(alpha = 0.72f))
                Text(uiState.currentMonthBudgetLabel.replace("total budget", "budget"), style = MaterialTheme.typography.labelSmall, color = White.copy(alpha = 0.9f))
            }
        }
    }
}

@Composable
private fun VelocityAnalyticsCard(
    title: String,
    velocity: DashboardVelocityUiState
) {
    val changeBackground = if (velocity.changePositive) Color(0xFFEAF7F1) else Color(0xFFFFF0ED)
    val changeColor = if (velocity.changePositive) Color(0xFF2C8D63) else Color(0xFFD94B3D)

    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = White)) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = Ink, fontWeight = FontWeight.Bold)
                    Text(velocity.baselineLabel, style = MaterialTheme.typography.bodySmall, color = MutedText)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(changeBackground)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(velocity.changeLabel, style = MaterialTheme.typography.labelSmall, color = changeColor, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            VelocityBars(velocity = velocity)
            Spacer(modifier = Modifier.height(16.dp))
            Surface(shape = RoundedCornerShape(16.dp), color = AppBackground) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE7F5ED)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Tune, contentDescription = null, tint = Color(0xFF2C8D63), modifier = Modifier.size(14.dp))
                        }
                        Text(velocity.footerLabel, style = MaterialTheme.typography.labelMedium, color = Ink)
                    }
                    Text(velocity.footerValueLabel, style = MaterialTheme.typography.labelLarge, color = Color(0xFF2C8D63), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun VelocityBars(velocity: DashboardVelocityUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val highest = velocity.bars.maxOfOrNull { it.amount } ?: 0.0
        velocity.bars.forEachIndexed { index, bar ->
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(94.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    val active = bar.amount > 0.0 && (bar.amount == highest || index == velocity.bars.lastIndex)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((94 * bar.normalizedHeight.coerceIn(0.12f, 1f)).dp)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(if (active) BrandBlue else Color(0xFFDCE5F4))
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(bar.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MutedText, maxLines = 1)
            }
        }
    }
}

@Composable
private fun SettingsProfileCard(
    name: String,
    initials: String
) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = White)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(AccentBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = BrandBlue,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.labelLarge, color = Ink, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("PRO MEMBER", style = MaterialTheme.typography.labelSmall, color = BrandBlue)
            }
            Icon(Icons.Outlined.ArrowForwardIos, contentDescription = null, tint = MutedText, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun SettingsFeatureCards() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Icon(Icons.Outlined.CreditCard, contentDescription = null, tint = BrandBlue)
                Spacer(modifier = Modifier.height(18.dp))
                Text("Default Ledger", style = MaterialTheme.typography.labelSmall, color = MutedText)
                Text("Main Savings", style = MaterialTheme.typography.labelLarge, color = Ink, fontWeight = FontWeight.Bold)
            }
        }
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = BrandBlueDark)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("✦", color = White, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(18.dp))
                Text("Upgrade to Sovereign", style = MaterialTheme.typography.labelSmall, color = White.copy(alpha = 0.8f))
                Text("Executive", style = MaterialTheme.typography.labelLarge, color = White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SettingsSectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MutedText,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var promptMessage by remember { mutableStateOf<String?>(null) }
    val biometricAvailable = remember(context) { context.isBiometricAvailable() }

    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = White)) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsIcon(icon = icon)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.labelLarge, color = Ink, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (biometricAvailable) subtitle else "Biometric authentication unavailable on this device",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedText
                    )
                }
                Switch(
                    checked = checked,
                    onCheckedChange = { enabled ->
                        if (!biometricAvailable) {
                            promptMessage = "Set up Touch ID, Face ID, or fingerprint in your device settings first."
                            return@Switch
                        }
                        if (!enabled) {
                            onCheckedChange(false)
                            return@Switch
                        }
                        context.promptForBiometricEnrollment(
                            onSuccess = { onCheckedChange(true) },
                            onError = { message -> promptMessage = message }
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = White,
                        checkedTrackColor = Color(0xFF57D9B0)
                    ),
                    enabled = biometricAvailable
                )
            }
            if (promptMessage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 60.dp, end = 14.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = promptMessage!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD94B3D),
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { promptMessage = null }) {
                        Text("Dismiss")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = White)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsIcon(icon = icon)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = Ink, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MutedText)
            }
            Icon(Icons.Outlined.ArrowForwardIos, contentDescription = null, tint = MutedText, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun SettingsIcon(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(AccentBlue),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(18.dp))
    }
}

private fun android.content.Context.isBiometricAvailable(): Boolean {
    val biometricManager = BiometricManager.from(this)
    val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK
    return biometricManager.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
}

private fun android.content.Context.promptForBiometricEnrollment(
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val activity = this.findFragmentActivity()
    if (activity == null) {
        onError("Unable to launch biometric prompt from this screen.")
        return
    }

    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                    errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                    errorCode != BiometricPrompt.ERROR_CANCELED
                ) {
                    onError(errString.toString())
                }
            }

            override fun onAuthenticationFailed() {
                onError("Biometric not recognized. Try again.")
            }
        }
    )

    val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Enable biometrics")
        .setSubtitle("Use Touch ID / fingerprint to protect access")
        .setNegativeButtonText("Cancel")
        .build()

    prompt.authenticate(promptInfo)
}

private fun android.content.Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is android.content.ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

@Composable
private fun SignOutCard(onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD9D4)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Sign Out", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD94B3D), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MonthlyOverviewCard(uiState: DashboardUiState) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = White)) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("MONTHLY OVERVIEW", style = MaterialTheme.typography.labelSmall, color = MutedText)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = uiState.currentMonthOverviewTitle,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 26.sp, lineHeight = 32.sp),
                color = Ink
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(uiState.currentMonthOverviewBody, style = MaterialTheme.typography.bodyMedium, color = MutedText)
            Spacer(modifier = Modifier.height(16.dp))
            Surface(shape = RoundedCornerShape(18.dp), color = AppBackground) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total Spent", style = MaterialTheme.typography.labelMedium, color = MutedText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.currentMonthSpentLabel,
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 28.sp),
                        color = BrandBlue
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFFD6DDE8))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(uiState.budgetUsageProgress.coerceIn(0f, 1f))
                                .height(6.dp)
                                .background(BrandBlue, RoundedCornerShape(999.dp))
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(uiState.currentMonthBudgetLabel, style = MaterialTheme.typography.labelSmall, color = MutedText)
                }
            }
        }
    }
}

@Composable
private fun AllocationBreakdownCard(
    data: DashboardAllocationBreakdownUiState,
    onViewAll: () -> Unit
) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = White)) {
        Column(modifier = Modifier.padding(18.dp)) {
            SectionHeader(title = "Allocation", action = "View All", onActionClick = onViewAll)
            Spacer(modifier = Modifier.height(14.dp))
            if (data.empty) {
                Text("No allocation activity yet.", style = MaterialTheme.typography.bodyMedium, color = MutedText)
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AllocationDonutChart(data = data, modifier = Modifier.size(120.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        data.items.forEach { item ->
                            BreakdownLegendRow(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AllocationDonutChart(
    data: DashboardAllocationBreakdownUiState,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            var startAngle = -90f
            data.segments.forEach { segment ->
                val sweepAngle = 360f * segment.fraction.coerceIn(0f, 1f)
                drawArc(
                    color = Color(segment.colorArgb),
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round),
                    size = Size(size.width, size.height)
                )
                startAngle += sweepAngle
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(data.centerLabel, style = MaterialTheme.typography.labelLarge, color = BrandBlue, fontWeight = FontWeight.Bold)
            Text(data.caption, style = MaterialTheme.typography.labelSmall, color = MutedText, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun BreakdownLegendRow(item: DashboardBreakdownItemUiState) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Color(item.colorArgb))
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.labelMedium, color = Ink, fontWeight = FontWeight.SemiBold)
            Text(item.amountLabel, style = MaterialTheme.typography.labelSmall, color = MutedText)
        }
        Text(item.shareLabel, style = MaterialTheme.typography.labelSmall, color = Ink, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SuggestionCard(
    item: DashboardSuggestionUiState,
    onAction: () -> Unit
) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = White)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.title, style = MaterialTheme.typography.labelLarge, color = Ink, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(AccentBlue)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(item.badge, style = MaterialTheme.typography.labelSmall, color = BrandBlue)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(item.description, style = MaterialTheme.typography.bodyMedium, color = MutedText)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = item.actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = BrandBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onAction)
            )
        }
    }
}

@Composable
private fun DetectorCard(
    scoreLabel: String,
    headline: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(BrandBlueDark, BrandBlue)), RoundedCornerShape(24.dp))
                .padding(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(6.dp, Color(0xFF57D9B0), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(scoreLabel, style = MaterialTheme.typography.titleMedium, color = White, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(headline, style = MaterialTheme.typography.titleMedium, color = White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(description, style = MaterialTheme.typography.bodyMedium, color = White.copy(alpha = 0.82f))
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(White)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(actionLabel, style = MaterialTheme.typography.labelLarge, color = BrandBlue, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BudgetCategorySection(
    allocations: List<DashboardBudgetAllocationItem>,
    selectedAllocationId: Long,
    onAllocationSelected: (Long) -> Unit,
    onAddAllocation: () -> Unit
) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = White)) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("CATEGORY", style = MaterialTheme.typography.labelSmall, color = MutedText, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(14.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(allocations) { allocation ->
                    BudgetCategoryChip(
                        item = allocation,
                        selected = allocation.id == selectedAllocationId,
                        onClick = { onAllocationSelected(allocation.id) }
                    )
                }
                item {
                    NewBudgetCategoryChip(onClick = onAddAllocation)
                }
            }
        }
    }
}

@Composable
private fun BudgetCategoryChip(
    item: DashboardBudgetAllocationItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) AccentBlue else AppBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(White),
            contentAlignment = Alignment.Center
        ) {
            Icon(allocationIconFor(item.iconKey), contentDescription = item.title, tint = BrandBlue, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(item.title, style = MaterialTheme.typography.labelSmall, color = Ink, maxLines = 1)
    }
}

@Composable
private fun NewBudgetCategoryChip(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(AccentBlue)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(White),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "New allocation", tint = BrandBlue, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text("New", style = MaterialTheme.typography.labelSmall, color = Ink)
    }
}

@Composable
private fun BudgetAllocationListCard(item: DashboardBudgetAllocationItem) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = White)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFF0F3F8), RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(allocationIconFor(item.iconKey), contentDescription = null, tint = BrandBlue, modifier = Modifier.size(18.dp))
                }
                Text(item.title, style = MaterialTheme.typography.labelLarge, color = Ink, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFFDDE2EA))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.progress)
                        .height(6.dp)
                        .background(Color(item.progressColorArgb), RoundedCornerShape(999.dp))
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.amountLabel, style = MaterialTheme.typography.titleMedium, color = BrandBlue, fontWeight = FontWeight.Bold)
                Text(
                    item.remainingLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.progressColorArgb == 0xFFD0302FL) Color(0xFFD0302F) else MutedText
                )
            }
        }
    }
}

@Composable
private fun QuickActionMenu(
    expanded: Boolean,
    onToggle: () -> Unit,
    onAddCategoryClick: () -> Unit,
    onScanClick: () -> Unit,
    onDraftClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (expanded) {
            QuickActionIconButton(Icons.Outlined.Draw, "Add category", onAddCategoryClick)
            QuickActionIconButton(Icons.Outlined.DocumentScanner, "Scan document", onScanClick)
            QuickActionIconButton(Icons.Outlined.Description, "Create draft", onDraftClick)
        }
        FloatingActionButton(
            onClick = onToggle,
            containerColor = BrandBlue,
            contentColor = White,
            shape = RoundedCornerShape(24.dp)
        ) {
            Icon(if (expanded) Icons.Outlined.Close else Icons.Outlined.Add, contentDescription = null)
        }
    }
}

@Composable
private fun QuickActionIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(shape = RoundedCornerShape(20.dp), color = White, shadowElevation = 10.dp) {
        Box(
            modifier = Modifier
                .clickable(onClick = onClick)
                .size(56.dp)
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = contentDescription, tint = BrandBlue, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun DashboardHeader(uiState: DashboardUiState) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF2F3D56), Color(0xFF0F1520)))),
            contentAlignment = Alignment.Center
        ) {
            Text(uiState.userInitials, color = White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(uiState.userDisplayName, style = MaterialTheme.typography.labelLarge, color = Ink, fontWeight = FontWeight.Bold)
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(White),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.NotificationsNone, contentDescription = null, tint = Ink)
            }
        }
    }
}

@Composable
private fun PortfolioCard(
    uiState: DashboardUiState,
    onDeposit: () -> Unit,
    onWithdraw: () -> Unit
) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(BrandBlueDark, BrandBlue)), RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "LIQUID WEALTH PORTFOLIO",
                        style = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, lineHeight = 12.sp),
                        color = White.copy(alpha = 0.7f)
                    )
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0xFF57D9B0))
                                .padding(horizontal = 18.dp, vertical = 6.dp)
                        ) {
                            Text(uiState.budgetVelocity.changeLabel, style = MaterialTheme.typography.labelSmall, color = White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = uiState.totalBalanceLabel,
                    style = TextStyle(fontFamily = ManropeFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 40.sp),
                    color = White
                )
                Text(
                    text = uiState.totalBudgetLabel,
                    style = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Normal, fontStyle = FontStyle.Italic, fontSize = 14.sp, lineHeight = 18.sp),
                    color = White.copy(alpha = 0.60f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionChip("DEPOSIT", Modifier.weight(1f), onClick = onDeposit)
                    ActionChip("WITHDRAW", Modifier.weight(1f), onClick = onWithdraw)
                }
            }
        }
    }
}

@Composable
private fun ActionChip(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SectionHeader(title: String, action: String, onActionClick: (() -> Unit)? = null) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = title,
            style = TextStyle(fontFamily = ManropeFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
            color = Color(0xFF19191E)
        )
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            if (action.isNotBlank()) {
                Text(
                    text = action,
                    style = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 16.sp),
                    color = Color(0xFF00327D),
                    modifier = if (onActionClick != null) Modifier.clickable(onClick = onActionClick) else Modifier
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Dot(true)
                    Dot(false)
                }
            }
        }
    }
}

@Composable
private fun Dot(active: Boolean) {
    Box(
        modifier = Modifier
            .size(if (active) 6.dp else 4.dp)
            .clip(CircleShape)
            .background(if (active) BrandBlue else AccentBlue)
    )
}

@Composable
private fun EmptyAllocationCard(onAddAllocation: () -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onAddAllocation)
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("No categories yet", style = MaterialTheme.typography.titleMedium, color = Ink, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Create your first allocation to populate this section.", style = MaterialTheme.typography.bodyMedium, color = MutedText)
        }
    }
}

@Composable
private fun EmptyTransactionCard(onAddTransaction: () -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onAddTransaction)
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("No transactions yet", style = MaterialTheme.typography.titleMedium, color = Ink, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Add your first transaction to populate the recent ledger.", style = MaterialTheme.typography.bodyMedium, color = MutedText, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun AllocationCard(item: DashboardAllocationItem) {
    Card(modifier = Modifier.width(138.dp), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = White)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(AccentBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(allocationIconFor(item.iconKey), contentDescription = null, tint = BrandBlue, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(item.title, style = MaterialTheme.typography.labelMedium, color = Ink, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(item.amountLabel, style = MaterialTheme.typography.titleMedium, color = BrandBlue, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)).background(Color(0xFFD8DDE5))) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.progress)
                        .height(6.dp)
                        .background(Color(item.progressColorArgb), RoundedCornerShape(999.dp))
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(item.remainingLabel, style = MaterialTheme.typography.labelSmall, color = MutedText)
        }
    }
}

@Composable
private fun SpendingTrendCard(uiState: DashboardUiState) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = White)) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(uiState.spendingTrendRangeLabel.ifBlank { "No spending data yet" }, style = MaterialTheme.typography.labelSmall, color = MutedText)
            Spacer(modifier = Modifier.height(14.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                val points = uiState.spendingTrendPoints.ifEmpty { listOf(0.2f, 0.35f, 0.5f, 0.4f) }
                val spacing = if (points.size > 1) size.width / (points.size - 1) else size.width
                val coordinates = points.mapIndexed { index, value ->
                    val x = spacing * index
                    val y = size.height - (size.height * value.coerceIn(0f, 1f))
                    x to y
                }
                val path = Path().apply {
                    if (coordinates.isNotEmpty()) {
                        moveTo(coordinates.first().first, coordinates.first().second)
                        for (index in 1 until coordinates.size) {
                            val previous = coordinates[index - 1]
                            val current = coordinates[index]
                            val controlX = (previous.first + current.first) / 2f
                            cubicTo(controlX, previous.second, controlX, current.second, current.first, current.second)
                        }
                    }
                }
                drawPath(path = path, color = BrandBlue, style = Stroke(width = 8f, cap = StrokeCap.Round))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                uiState.spendingTrendXAxisLabels.forEach { label ->
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MutedText)
                }
            }
        }
    }
}

@Composable
private fun LedgerRow(item: DashboardTransactionItem) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = White)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(AccentBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(allocationIconFor(item.iconKey), contentDescription = null, tint = BrandBlue, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.labelLarge, color = Ink, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(2.dp))
                Text("${item.allocationName} - ${item.transactionTimeLabel}", style = MaterialTheme.typography.labelSmall, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.widthIn(min = 92.dp), horizontalAlignment = Alignment.End) {
                Text(
                    item.amountLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (item.isPositive) Color(0xFF2C8D63) else Color(0xFFD94B3D),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(item.transactionDateLabel, style = MaterialTheme.typography.labelSmall, color = MutedText)
            }
        }
    }
}

private data class BottomNavItem(
    val label: String,
    val icon: ImageVector
)
