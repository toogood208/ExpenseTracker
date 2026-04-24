package com.example.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.expensetracker.domain.model.VerificationStatus
import com.example.expensetracker.domain.model.VerificationType

@Entity(
    tableName = "verification_sessions",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId", "type"])]
)
data class VerificationSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val type: VerificationType,
    val provider: String? = null,
    val providerSessionId: String? = null,
    val status: VerificationStatus,
    val createdAt: Long,
    val completedAt: Long? = null
)
