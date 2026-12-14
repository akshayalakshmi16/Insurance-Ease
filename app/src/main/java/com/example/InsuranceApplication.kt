package com.example

import android.app.Application
import com.example.data.InsuranceRepository
import com.example.data.local.InsuranceDatabase

/**
 * Custom [Application] class for Insurance Ease.
 *
 * Responsibilities:
 * - Initializes the Room database [InsuranceDatabase] and local policy storage upon application launch.
 * - Provides access to the persistent [InsuranceRepository] backed by [InsuranceDatabase.policyDao].
 */
class InsuranceApplication : Application() {

    /**
     * Singleton instance of the Room Database.
     */
    val database: InsuranceDatabase by lazy {
        InsuranceDatabase.getInstance(this)
    }

    /**
     * Central repository instance wired to Room local storage.
     */
    val repository: InsuranceRepository by lazy {
        InsuranceRepository(database.policyDao())
    }

    override fun onCreate() {
        super.onCreate()
        // Initialize and pre-warm local policy storage in the application
        InsuranceDatabase.initialize(this)
    }
}
