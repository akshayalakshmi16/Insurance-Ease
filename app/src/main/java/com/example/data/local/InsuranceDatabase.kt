package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Room Database abstract class for Insurance Ease application.
 * Manages persistent local SQLite storage for [InsurancePolicyEntity].
 *
 * Configured with:
 * - Entities: [InsurancePolicyEntity]
 * - Version: 1
 * - exportSchema: false
 */
@Database(
    entities = [InsurancePolicyEntity::class],
    version = 1,
    exportSchema = false
)
abstract class InsuranceDatabase : RoomDatabase() {

    /**
     * Abstract DAO getter to access policy database operations.
     */
    abstract fun policyDao(): InsurancePolicyDao

    companion object {
        @Volatile
        private var INSTANCE: InsuranceDatabase? = null

        /**
         * SQLite Database filename for local policy persistence.
         */
        const val DATABASE_NAME = "insurance_ease.db"

        /**
         * Constructs and returns the configured [RoomDatabase.Builder] for [InsuranceDatabase].
         *
         * Allows caller customization (e.g. migration strategies, callbacks, query executors)
         * prior to calling [RoomDatabase.Builder.build].
         *
         * Configuration applied:
         * - Target: [InsuranceDatabase::class.java] with database file [DATABASE_NAME]
         * - Application Context scoping to prevent memory leaks
         * - [RoomDatabase.Builder.fallbackToDestructiveMigration] to safely handle rapid schema iteration
         * - [RoomDatabase.Callback] attached for pre-populating starter policies upon first DB creation
         */
        fun builder(context: Context): RoomDatabase.Builder<InsuranceDatabase> {
            val appContext = context.applicationContext
            return Room.databaseBuilder(
                appContext,
                InsuranceDatabase::class.java,
                DATABASE_NAME
            )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback { getInstance(appContext) })
        }

        /**
         * Returns the thread-safe singleton instance of [InsuranceDatabase] using double-checked locking.
         * Initializes the database via [builder] if not already created.
         */
        fun getInstance(context: Context): InsuranceDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: builder(context).build().also { INSTANCE = it }
            }
        }

        /**
         * Explicitly initializes and pre-warms the local policy database in the application.
         * Runs an initial lightweight query on the IO dispatcher so SQLite tables and indexes
         * are prepared immediately at application startup.
         */
        fun initialize(context: Context): InsuranceDatabase {
            val db = getInstance(context)
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    // Trigger database initialization and initial callback
                    db.policyDao().getPolicyCount()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            return db
        }

        /**
         * Creates an in-memory [InsuranceDatabase] instance for hermetic local testing.
         * Enables main thread queries for isolated unit test fixtures.
         */
        fun createInMemoryDatabase(context: Context): InsuranceDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                InsuranceDatabase::class.java
            )
                .allowMainThreadQueries()
                .build()
        }

        /**
         * Room callback to populate initial seed policy data upon database creation.
         */
        private class DatabaseCallback(
            private val databaseProvider: () -> InsuranceDatabase
        ) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val database = databaseProvider()
                        populateInitialData(database.policyDao())
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }

        /**
         * Pre-populates default demo policies for the Insurance Ease policyholder.
         */
        private suspend fun populateInitialData(dao: InsurancePolicyDao) {
            val initialPolicies = listOf(
                InsurancePolicyEntity(
                    id = 101L,
                    policyNumber = "POL-HLTH-2024-01",
                    name = "Insurance Ease Health Comprehensive",
                    type = "HEALTH",
                    coverageAmount = 500000.0,
                    expirationDate = "2025-01-01",
                    premium = 280.0,
                    startDate = "2024-01-01",
                    status = "ACTIVE",
                    deductible = 500.0,
                    description = "Full in-network inpatient & outpatient coverage with prescription drug protection."
                ),
                InsurancePolicyEntity(
                    id = 102L,
                    policyNumber = "POL-AUTO-2023-88",
                    name = "Insurance Ease Auto DriveGuard",
                    type = "AUTO",
                    coverageAmount = 100000.0,
                    expirationDate = "2024-08-15",
                    premium = 145.0,
                    startDate = "2023-08-15",
                    status = "ACTIVE",
                    deductible = 750.0,
                    description = "Collision, comprehensive, roadside assistance, and uninsured motorist safeguard."
                ),
                InsurancePolicyEntity(
                    id = 103L,
                    policyNumber = "POL-HOME-2022-44",
                    name = "Insurance Ease Haven Home Protection",
                    type = "HOME",
                    coverageAmount = 450000.0,
                    expirationDate = "2025-04-10",
                    premium = 95.0,
                    startDate = "2022-04-10",
                    status = "ACTIVE",
                    deductible = 1000.0,
                    description = "Structure, personal liability, and contents protection against storm and fire."
                ),
                InsurancePolicyEntity(
                    id = 104L,
                    policyNumber = "POL-LIFE-2021-09",
                    name = "Insurance Ease Term Life Secure",
                    type = "LIFE",
                    coverageAmount = 1000000.0,
                    expirationDate = "2041-09-01",
                    premium = 75.0,
                    startDate = "2021-09-01",
                    status = "ACTIVE",
                    deductible = 0.0,
                    description = "20-year level term life coverage for designated family beneficiaries."
                )
            )
            dao.insertPolicies(initialPolicies)
        }
    }
}
