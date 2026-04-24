package com.example.expensetracker.feature.allocation.list.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.domain.model.Allocation
import com.example.expensetracker.feature.allocation.list.data.AllocationListUiState
import com.example.expensetracker.feature.allocation.ui.allocationIconFor
import com.example.expensetracker.feature.allocation.ui.allocationProgress
import com.example.expensetracker.feature.allocation.ui.allocationProgressColor
import com.example.expensetracker.feature.allocation.ui.formatAllocationMoney
import com.example.expensetracker.ui.theme.AppBackground
import com.example.expensetracker.ui.theme.BrandBlue
import com.example.expensetracker.ui.theme.InterFontFamily
import com.example.expensetracker.ui.theme.Ink
import com.example.expensetracker.ui.theme.ManropeFontFamily
import com.example.expensetracker.ui.theme.MutedText
import com.example.expensetracker.ui.theme.White

@Composable
fun AllocationListScreen(
    uiState: AllocationListUiState,
    onBackClick: () -> Unit,
    onAddAllocationClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AppBackground
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(White, CircleShape)
                            .clickable(onClick = onBackClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = null,
                            tint = BrandBlue
                        )
                    }
                    Spacer(modifier = Modifier.size(12.dp))
                    Text(
                        text = "Categories",
                        style = TextStyle(
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = Ink
                    )
                }
            }

            items(uiState.allocations) { allocation ->
                AllocationListCard(allocation)
            }

            item {
                AddAllocationCard(onClick = onAddAllocationClick)
            }
        }
    }
}

@Composable
private fun AllocationListCard(allocation: Allocation) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(Color(0xFFF4F7FC), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = allocationIconFor(allocation.iconKey),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = BrandBlue
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = allocation.name,
                style = MaterialTheme.typography.labelLarge,
                color = Ink,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(Color(0xFFDDE2EA), RoundedCornerShape(999.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(allocationProgress(allocation))
                        .height(6.dp)
                        .background(allocationProgressColor(allocation), RoundedCornerShape(999.dp))
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatAllocationMoney(allocation.budgetAmount),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = BrandBlue
                )
                Text(
                    text = "${formatAllocationMoney(allocation.remainingAmount)} LEFT",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (allocation.remainingAmount <= allocation.budgetAmount * 0.2) {
                        Color(0xFFD0302F)
                    } else {
                        MutedText
                    }
                )
            }
        }
    }
}

@Composable
private fun AddAllocationCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = Color(0xFFD8E4FA),
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFE8F0FF), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddCircleOutline,
                    contentDescription = null,
                    tint = BrandBlue
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Create New Category",
                style = MaterialTheme.typography.labelLarge,
                color = Ink,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
