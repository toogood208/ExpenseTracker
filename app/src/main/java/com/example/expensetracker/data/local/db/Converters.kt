package com.example.expensetracker.data.local.db

import androidx.room.TypeConverter
import com.example.expensetracker.domain.model.OtpPurpose
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.model.VerificationStatus
import com.example.expensetracker.domain.model.VerificationType

class Converters {
    @TypeConverter
    fun toOtpPurpose(value: String): OtpPurpose = OtpPurpose.valueOf(value)

    @TypeConverter
    fun fromOtpPurpose(value: OtpPurpose): String = value.name

    @TypeConverter
    fun toVerificationStatus(value: String): VerificationStatus = VerificationStatus.valueOf(value)

    @TypeConverter
    fun fromVerificationStatus(value: VerificationStatus): String = value.name

    @TypeConverter
    fun toVerificationType(value: String): VerificationType = VerificationType.valueOf(value)

    @TypeConverter
    fun fromVerificationType(value: VerificationType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name
}
