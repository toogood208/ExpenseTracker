package com.example.expensetracker.data.mapper

import com.example.expensetracker.data.local.entity.AllocationEntity
import com.example.expensetracker.data.local.entity.UserEntity
import com.example.expensetracker.data.local.entity.VerificationSessionEntity
import com.example.expensetracker.domain.model.Allocation
import com.example.expensetracker.domain.model.User
import com.example.expensetracker.domain.model.VerificationSession

fun UserEntity.toDomain(): User = User(
    id = id,
    fullName = fullName,
    email = email,
    passwordHash = passwordHash,
    verificationStatus = verificationStatus,
    livenessVendor = livenessVendor,
    livenessReferenceId = livenessReferenceId,
    facialImagePath = facialImagePath,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun VerificationSessionEntity.toDomain(): VerificationSession = VerificationSession(
    id = id,
    userId = userId,
    type = type,
    provider = provider,
    providerSessionId = providerSessionId,
    status = status,
    createdAt = createdAt,
    completedAt = completedAt
)

fun AllocationEntity.toDomain(): Allocation = Allocation(
    id = id,
    userId = userId,
    name = name,
    notes = notes,
    budgetAmount = budgetAmount,
    spentAmount = spentAmount,
    iconKey = iconKey,
    createdAt = createdAt,
    updatedAt = updatedAt
)
