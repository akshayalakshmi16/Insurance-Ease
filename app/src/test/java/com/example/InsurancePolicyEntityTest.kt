package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.PolicyType
import com.example.data.local.InsuranceDatabase
import com.example.data.local.InsurancePolicyDao
import com.example.data.local.InsurancePolicyEntity
import com.example.data.local.toDomainModel
import com.example.data.local.toEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class InsurancePolicyEntityTest {

    private lateinit var database: InsuranceDatabase
    private lateinit var policyDao: InsurancePolicyDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = InsuranceDatabase.createInMemoryDatabase(context)
        policyDao = database.policyDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `verify insurance policy entity fields and room persistence`() = runBlocking {
        val policyEntity = InsurancePolicyEntity(
            id = 1L,
            policyNumber = "POL-AUTO-2026-99",
            name = "Comprehensive Auto Safeguard",
            type = "AUTO",
            coverageAmount = 250000.0,
            expirationDate = "2027-12-31",
            premium = 180.0,
            startDate = "2026-01-01",
            status = "ACTIVE",
            deductible = 500.0,
            description = "Complete vehicle collision and third-party protection."
        )

        // Verify entity fields directly
        assertEquals("POL-AUTO-2026-99", policyEntity.policyNumber)
        assertEquals("AUTO", policyEntity.type)
        assertEquals(250000.0, policyEntity.coverageAmount, 0.001)
        assertEquals("2027-12-31", policyEntity.expirationDate)

        // Insert into Room database
        policyDao.insertPolicy(policyEntity)

        // Retrieve from Room database
        val retrieved = policyDao.getPolicyById(1L)
        assertNotNull(retrieved)
        assertEquals("POL-AUTO-2026-99", retrieved?.policyNumber)
        assertEquals("AUTO", retrieved?.type)
        assertEquals(250000.0, retrieved?.coverageAmount ?: 0.0, 0.001)
        assertEquals("2027-12-31", retrieved?.expirationDate)

        // Query by policy number
        val byNumber = policyDao.getPolicyByNumber("POL-AUTO-2026-99")
        assertNotNull(byNumber)
        assertEquals(1L, byNumber?.id)

        // Test Flow stream
        val allPolicies = policyDao.getAllPolicies().first()
        assertEquals(1, allPolicies.size)
        assertEquals("POL-AUTO-2026-99", allPolicies.first().policyNumber)

        // Test domain model mapping
        val domainPolicy = policyEntity.toDomainModel()
        assertEquals(PolicyType.AUTO, domainPolicy.type)
        assertEquals(policyEntity.expirationDate, domainPolicy.expiryDate)
        assertEquals(policyEntity.coverageAmount, domainPolicy.coverageAmount, 0.001)

        val reMappedEntity = domainPolicy.toEntity()
        assertEquals(policyEntity.policyNumber, reMappedEntity.policyNumber)
        assertEquals(policyEntity.type, reMappedEntity.type)
    }

    @Test
    fun `verify update and delete operations in room`() = runBlocking {
        val policyEntity = InsurancePolicyEntity(
            id = 2L,
            policyNumber = "POL-HLTH-2026-05",
            name = "Health Supreme",
            type = "HEALTH",
            coverageAmount = 750000.0,
            expirationDate = "2028-06-30"
        )
        policyDao.insertPolicy(policyEntity)

        // Update coverage amount and expiration date
        val updated = policyEntity.copy(
            coverageAmount = 850000.0,
            expirationDate = "2029-06-30"
        )
        policyDao.updatePolicy(updated)

        val retrievedUpdated = policyDao.getPolicyById(2L)
        assertEquals(850000.0, retrievedUpdated?.coverageAmount ?: 0.0, 0.001)
        assertEquals("2029-06-30", retrievedUpdated?.expirationDate)

        // Delete policy
        policyDao.deletePolicyById(2L)
        val afterDelete = policyDao.getPolicyById(2L)
        assertTrue(afterDelete == null)
    }

    @Test
    fun `verify RoomDatabase builder configuration and singleton access`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // 1. Verify RoomDatabase.Builder construction
        val builder = InsuranceDatabase.builder(context)
        assertNotNull(builder)

        // 2. Verify Singleton instance initialization
        val instance1 = InsuranceDatabase.getInstance(context)
        val instance2 = InsuranceDatabase.getInstance(context)
        assertNotNull(instance1)
        assertNotNull(instance2)
        assertEquals(instance1, instance2)

        // 3. Verify DAO can be retrieved from abstract method
        val dao = instance1.policyDao()
        assertNotNull(dao)

        // 4. Verify initialize helper
        val initializedDb = InsuranceDatabase.initialize(context)
        assertEquals(instance1, initializedDb)
    }

    @Test
    fun `verify InsuranceRepository operates with Room policy DAO`() = runBlocking {
        val repo = com.example.data.InsuranceRepository(policyDao)
        val testPolicy = com.example.data.Policy(
            id = 501L,
            policyNumber = "POL-TEST-501",
            name = "Test Room Integration Policy",
            type = PolicyType.HEALTH,
            premium = 100.0,
            coverageAmount = 200000.0,
            startDate = "2026-01-01",
            expiryDate = "2027-01-01",
            status = com.example.data.PolicyStatus.ACTIVE,
            deductible = 500.0,
            description = "Testing room policy persistence."
        )

        // Add policy through repository and await background DB persistence
        val addJob = repo.addPolicy(testPolicy)
        addJob?.join()

        // Verify stored in Room DAO
        val entityFromDb = policyDao.getPolicyById(501L)
        assertNotNull(entityFromDb)
        assertEquals("POL-TEST-501", entityFromDb?.policyNumber)
        assertEquals(200000.0, entityFromDb?.coverageAmount ?: 0.0, 0.001)

        // Delete policy through repository and await background DB persistence
        val deleteJob = repo.deletePolicy(501L)
        deleteJob?.join()
        val deletedEntity = policyDao.getPolicyById(501L)
        assertTrue(deletedEntity == null)
    }
}
