package org.setu.returnpoint

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class ReturnMethod(val label: String) {
    RVM("Reverse vending machine"),
    MANUAL("Manual (at the counter)"),
    UNKNOWN("Unknown")
}

val irishCounties = listOf(
    "Antrim", "Armagh", "Carlow", "Cavan", "Clare", "Cork", "Derry", "Donegal",
    "Down", "Dublin", "Fermanagh", "Galway", "Kerry", "Kildare", "Kilkenny",
    "Laois", "Leitrim", "Limerick", "Longford", "Louth", "Mayo", "Meath",
    "Monaghan", "Offaly", "Roscommon", "Sligo", "Tipperary", "Tyrone",
    "Waterford", "Westmeath", "Wexford", "Wicklow"
)

data class ReturnPoint(
    val id: Long = 0L,
    val name: String = "",
    val address: String = "",
    val town: String = "",
    val county: String = "",
    val returnMethod: ReturnMethod = ReturnMethod.UNKNOWN,
    val notes: String = "",
    val isFavourite: Boolean = false,
    val isDemo: Boolean = false,
    val imageUri: String? = null,
    val lastVisited: Long? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

fun validate(point: ReturnPoint): Map<String, String> {
    val errors = mutableMapOf<String, String>()

    if (point.name.isBlank()) {
        errors["name"] = "Name is required"
    }
    if (point.address.isBlank()) {
        errors["address"] = "Address is required"
    }
    if (point.town.isBlank()) {
        errors["town"] = "Town is required"
    }
    if (point.county !in irishCounties) {
        errors["county"] = "Choose a county from the list"
    }

    // Location is optional, but if one coordinate is given both are needed.
    val lat = point.latitude
    val lng = point.longitude

    if (lat == null && lng != null) {
        errors["latitude"] = "Enter a latitude as well"
    }
    if (lng == null && lat != null) {
        errors["longitude"] = "Enter a longitude as well"
    }
    if (lat != null && !(lat.isFinite() && lat in -90.0..90.0)) {
        errors["latitude"] = "Latitude must be between -90 and 90"
    }
    if (lng != null && !(lng.isFinite() && lng in -180.0..180.0)) {
        errors["longitude"] = "Longitude must be between -180 and 180"
    }

    return errors
}

// MaterialDatePicker gives the selected day as milliseconds at midnight UTC,
// so the date is formatted in UTC to show the same day that was picked.
fun formatDate(millis: Long): String {
    val format = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
    format.timeZone = TimeZone.getTimeZone("UTC")
    return format.format(Date(millis))
}

fun mapsQuery(point: ReturnPoint): String {
    return "${point.name}, ${point.address}, ${point.town}, Co. ${point.county}, Ireland"
}

fun searchPoints(points: List<ReturnPoint>, query: String): List<ReturnPoint> {
    val text = query.trim()

    if (text.isEmpty()) {
        return points
    }

    return points.filter { p ->
        p.name.contains(text, ignoreCase = true) ||
            p.address.contains(text, ignoreCase = true) ||
            p.town.contains(text, ignoreCase = true)
    }
}

fun filterPoints(
    points: List<ReturnPoint>,
    county: String?,
    method: ReturnMethod?
): List<ReturnPoint> {
    return points.filter { p ->
        (county == null || p.county == county) &&
            (method == null || p.returnMethod == method)
    }
}
