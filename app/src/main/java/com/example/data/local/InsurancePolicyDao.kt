package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for [InsurancePolicyEntity].
 * Provides CRUD queries and reactive Flow streams for Room persistence.
 */
@Dao
interface InsurancePolicyDao {

    /**
     * Observes all insurance policies ordered by id descending.
     */
    @Query("SELECT * FROM insurance_policies ORDER BY id DESC")
    fun getAllPolicies(): Flow<List<InsurancePolicyEntity>>

    /**
     * Observes active insurance policies.
     */
    @Query("SELECT * FROM insurance_policies WHERE status = 'ACTIVE' ORDER BY expiration_date ASC")
    fun getActivePolicies(): Flow<List<InsurancePolicyEntity>>

    /**
     * Observes policies filtered by insurance type (e.g., HEALTH, AUTO, HOME, LIFE).
     */
    @Query("SELECT * FROM insurance_policies WHERE type = :type ORDER BY id DESC")
    fun getPoliciesByType(type: String): Flow<List<InsurancePolicyEntity>>

    /**
     * Gets a single policy by its primary key ID.
     */
    @Query("SELECT * FROM insurance_policies WHERE id = :id LIMIT 1")
    suspend fun getPolicyById(id: Long): InsurancePolicyEntity?

    /**
     * Gets a single policy by its unique policy number.
     */
    @Query("SELECT * FROM insurance_policies WHERE policy_number = :policyNumber LIMIT 1")
    suspend fun getPolicyByNumber(policyNumber: String): InsurancePolicyEntity?

    /**
     * Inserts a single insurance policy into the database.
     * Replaces existing entry if there is a conflict on unique constraints.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPolicy(policy: InsurancePolicyEntity): Long

    /**
     * Inserts a list of insurance policies.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPolicies(policies: List<InsurancePolicyEntity>)

    /**
     * Updates an existing insurance policy.
     */
    @Update
    suspend fun updatePolicy(policy: InsurancePolicyEntity)

    /**
     * Deletes an insurance policy.
     */
    @Delete
    suspend fun deletePolicy(policy: InsurancePolicyEntity)

    /**
     * Deletes an insurance policy by its primary key ID.
     */
    @Query("DELETE FROM insurance_policies WHERE id = :id")
    suspend fun deletePolicyById(id: Long): Int

    /**
     * Returns total count of policies stored in the database.
     */
    @Query("SELECT COUNT(*) FROM insurance_policies")
    suspend fun getPolicyCount(): Int

    /**
     * Clears all records from insurance_policies table.
     */
    @Query("DELETE FROM insurance_policies")
    suspend fun clearAll()
}
