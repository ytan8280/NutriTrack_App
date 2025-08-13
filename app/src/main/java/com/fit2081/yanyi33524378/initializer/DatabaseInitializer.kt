package com.fit2081.yanyi33524378.initializer

import android.content.Context
import com.fit2081.yanyi33524378.data.patients.PatientViewModel
import com.fit2081.yanyi33524378.parsePatientCsv


/**
 * Helper class responsible for initializing the patient database on the app's first launch.
 *
 * It uses a SharedPreferences flag to ensure the database is initialized only once.
 * The database is initialized by parsing patient data from a CSV file and populating the ViewModel.
 *
 * @param context the Android context used to access SharedPreferences and app assets
 */
class DatabaseInitializer(private val context: Context) {
    private val sharedPref = context.getSharedPreferences("db_initialization_prefs", Context.MODE_PRIVATE)

    /**
     * Initializes the patient database on the first launch of the app.
     *
     * This method checks whether the database has already been initialized using a SharedPreferences flag.
     * If not initialized, it parses patient data from the "a1.csv" asset file and populates the database via the provided PatientViewModel.
     * After initialization, the flag is updated to prevent repeated initialization on subsequent launches.
     *
     * @param viewModel the PatientViewModel responsible for managing patient data in the app
     */
    fun initializeFirstLaunch(viewModel: PatientViewModel) {
        if (!isInitialized()) {
            val patients = parsePatientCsv(context, "a1.csv")
            viewModel.initializeDatabase(patients)
            markAsInitialized()
        }
    }

    /**
     * Checks whether the patient database has already been initialized.
     *
     * @return true if the database has been initialized; false otherwise
     */
    private fun isInitialized(): Boolean =
        sharedPref.getBoolean("db_initialized", false)

    /**
     * Marks the patient database as initialized in SharedPreferences.
     * This prevents the database from being initialized again on subsequent app launches.
     */
    private fun markAsInitialized() {
        sharedPref.edit().putBoolean("db_initialized", true).apply()
    }
}