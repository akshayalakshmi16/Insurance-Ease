package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.Policy
import com.example.data.PolicyStatus
import com.example.data.PolicyType

/**
 * Room Database Entity representing an Insurance Policy in the Insurance Ease application.
 *
 * Mapped to the `insurance_policies` SQLite table.
 * Includes fields for:
 *  - [policyNumber]: Unique identification code of the insurance policy (e.g., "POL-HLTH-2024-01")
 *  - [type]: Category / line of insurance coverage (e.g., "HEALTH", "AUTO", "LIFE", "HOME")
 *  - [coverageAmount]: Total financial protection / sum insured (e.g., ₹500,000.00)
 *  - [expirationDate]: Date until which the coverage remains valid (e.g., "2025-01-01")
 *
 * Along with supporting fields for identifier, policy name, premium, start date, status,
 * deductible, and coverage description.
 */
@Entity(
    tableName = "insurance_policies",
    indices = [Index(value = ["policy_number"], unique = true)]
)
data class InsurancePolicyEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "policy_number")
    val policyNumber: String,

    @ColumnInfo(name = "policy_name")
    val name: String,

    @ColumnInfo(name = "type")
    val type: String,

    @ColumnInfo(name = "coverage_amount")
    val coverageAmount: Double,

    @ColumnInfo(name = "expiration_date")
    val expirationDate: String,

    @ColumnInfo(name = "premium")
    val premium: Double = 0.0,

    @ColumnInfo(name = "start_date")
    val startDate: String = "",

    @ColumnInfo(name = "status")
    val status: String = "ACTIVE",

    @ColumnInfo(name = "deductible")
    val deductible: Double = 500.0,

    @ColumnInfo(name = "description")
    val description: String = ""
) {
    /**
     * Helper property converting string type to enum [PolicyType] safely.
     */
    val policyTypeEnum: PolicyType
        get() = try {
            PolicyType.valueOf(type.uppercase().trim())
        } catch (_: Exception) {
            PolicyType.HEALTH
        }

    /**
     * Helper property converting string status to enum [PolicyStatus] safely.
     */
    val policyStatusEnum: PolicyStatus
        get() = try {
            PolicyStatus.valueOf(status.uppercase().trim())
        } catch (_: Exception) {
            PolicyStatus.ACTIVE
        }
}

/**
 * Convenience type alias so the entity can be referenced as either
 * [InsurancePolicyEntity] or [PolicyEntity].
 */
typealias PolicyEntity = InsurancePolicyEntity

/**
 * Extension mapper from [InsurancePolicyEntity] to domain [Policy] model.
 */
fun InsurancePolicyEntity.toDomainModel(): Policy {
    return Policy(
        id = id,
        policyNumber = policyNumber,
        name = name,
        type = policyTypeEnum,
        premium = premium,
        coverageAmount = coverageAmount,
        startDate = startDate,
        expiryDate = expirationDate,
        status = policyStatusEnum,
        deductible = deductible,
        description = description
    )
}

/**
 * Extension mapper from domain [Policy] to Room [InsurancePolicyEntity].
 */
fun Policy.toEntity(): InsurancePolicyEntity {
    return InsurancePolicyEntity(
        id = id,
        policyNumber = policyNumber,
        name = name,
        type = type.name,
        coverageAmount = coverageAmount,
        expirationDate = expiryDate,
        premium = premium,
        startDate = startDate,
        status = status.name,
        deductible = deductible,
        description = description
    )
}
