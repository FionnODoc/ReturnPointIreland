package org.setu.returnpoint

import android.content.Context
import java.io.File

object AppData {

    lateinit var returnPoints: ReturnPointStore
        private set

    fun initialize(context: Context) {
        val file = File(
            context.filesDir,
            "return_points.json"
        )

        val isFirstRun = !file.exists()

        returnPoints = ReturnPointStore(file)

        if (isFirstRun) {
            addDemoRecords()
        }
    }

    private fun addDemoRecords() {
        returnPoints.create(
            ReturnPoint(
                name = "Example Supermarket",
                address = "1 Example Street",
                town = "Waterford",
                county = "Waterford",
                latitude = 52.2593,
                longitude = -7.1101,
                returnMethod = ReturnMethod.RVM,
                notes = "Demo record",
                isDemo = true
            )
        )
        returnPoints.create(
            ReturnPoint(
                name = "Example Corner Shop",
                address = "2 Sample Road",
                town = "Galway",
                county = "Galway",
                latitude = 53.2707,
                longitude = -9.0568,
                returnMethod = ReturnMethod.MANUAL,
                notes = "Demo record",
                isDemo = true
            )
        )
        returnPoints.create(
            ReturnPoint(
                name = "Example Petrol Station",
                address = "3 Placeholder Avenue",
                town = "Cork",
                county = "Cork",
                latitude = 51.8985,
                longitude = -8.4756,
                returnMethod = ReturnMethod.UNKNOWN,
                notes = "Demo record",
                isDemo = true
            )
        )
    }
}
