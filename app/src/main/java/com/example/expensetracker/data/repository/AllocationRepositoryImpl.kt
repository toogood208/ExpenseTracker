package com.example.expensetracker.data.repository

import com.example.expensetracker.data.local.dao.AllocationDao
import com.example.expensetracker.data.local.entity.AllocationEntity
import com.example.expensetracker.data.mapper.toDomain
import com.example.expensetracker.domain.model.Allocation
import com.example.expensetracker.domain.repository.BudgetRepository
import com.example.expensetracker.domain.repository.AllocationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale
import java.time.LocalDate
import java.time.ZoneId

class AllocationRepositoryImpl(
    private val allocationDao: AllocationDao,
    private val budgetRepository: BudgetRepository
) : AllocationRepository {
    override fun observeAllocations(userId: Long): Flow<List<Allocation>> {
        return allocationDao.observeByUserId(userId).map { allocations ->
            allocations.map(AllocationEntity::toDomain)
        }
    }

    override suspend fun getTotalBudgetForUser(userId: Long): Double =
        allocationDao.getTotalBudgetForUser(userId)

    override suspend fun createAllocation(
        userId: Long,
        name: String,
        notes: String,
        budgetAmount: Double,
        createdAt: Long
    ): Long {
        val normalizedName = name.trim()
        val allocationId = allocationDao.insert(
            AllocationEntity(
                userId = userId,
                name = normalizedName,
                notes = notes.trim(),
                budgetAmount = budgetAmount,
                spentAmount = 0.0,
                iconKey = inferIconKey(normalizedName),
                createdAt = createdAt,
                updatedAt = createdAt
            )
        )
        budgetRepository.syncMonthlyBudget(
            userId = userId,
            monthStart = currentMonthStart(createdAt),
            totalBudgetAmount = allocationDao.getTotalBudgetForUser(userId),
            updatedAt = createdAt
        )
        return allocationId
    }

    private fun inferIconKey(name: String): String {
        val normalized = name.lowercase(Locale.getDefault())
        return when {
            normalized.contains("food") ||
                normalized.contains("dining") ||
                normalized.contains("restaurant") ||
                normalized.contains("eat") -> "food"
            normalized.contains("transport") ||
                normalized.contains("travel") ||
                normalized.contains("car") ||
                normalized.contains("fuel") -> "transport"
            normalized.contains("health") ||
                normalized.contains("fitness") ||
                normalized.contains("medical") -> "health"
            normalized.contains("shop") ||
                normalized.contains("cloth") ||
                normalized.contains("fashion") -> "shopping"
            normalized.contains("utility") ||
                normalized.contains("bill") ||
                normalized.contains("electric") -> "utilities"
            normalized.contains("grocery") -> "groceries"
            normalized.contains("entertain") ||
                normalized.contains("movie") ||
                normalized.contains("game") -> "entertainment"
            else -> "general"
        }
    }

    private fun currentMonthStart(timestamp: Long): Long {
        return LocalDate.ofInstant(
            java.time.Instant.ofEpochMilli(timestamp),
            ZoneId.systemDefault()
        ).withDayOfMonth(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }
}
