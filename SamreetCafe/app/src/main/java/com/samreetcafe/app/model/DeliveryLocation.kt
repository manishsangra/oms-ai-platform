
package com.samreetcafe.app.model

data class DeliveryLocation(
    val latitude: Double,
    val longitude: Double
) {
    fun isValid(): Boolean {
        return latitude.isFinite() &&
                longitude.isFinite() &&
                latitude in -90.0..90.0 &&
                longitude in -180.0..180.0
    }

    fun formattedCoordinates(): String {
        return String.format(
            java.util.Locale.ENGLISH,
            "%.6f, %.6f",
            latitude,
            longitude
        )
    }
}
