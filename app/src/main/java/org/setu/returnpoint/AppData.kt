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

        returnPoints = ReturnPointStore(file)

        if (returnPoints.findAll().isEmpty()) {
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
                returnMethod = ReturnMethod.UNKNOWN,
                notes = "Demo record",
                isDemo = true
            )
        )
    }
}
