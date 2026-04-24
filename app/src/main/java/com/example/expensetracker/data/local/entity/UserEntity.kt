package com.example.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.expensetracker.domain.model.VerificationStatus

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val verificationStatus: VerificationStatus,
    val livenessVendor: String? = null,
    val livenessReferenceId: String? = null,
    val facialImagePath: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)
