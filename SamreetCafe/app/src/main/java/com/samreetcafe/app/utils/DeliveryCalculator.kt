
package com.samreetcafe.app.utils

import kotlin.math.ceil
import java.util.Locale

object DeliveryCalculator {

    private const val FREE_DELIVERY_DISTANCE_METERS = 3_000
    private const val CHARGE_PER_EXTRA_KM = 5

    fun calculateDeliveryFee(distanceMeters: Int): Int {
        require(distanceMeters >= 0) {
            "Delivery distance cannot be negative."
        }

        if (distanceMeters <= FREE_DELIVERY_DISTANCE_METERS) {
            return 0
        }

        val extraDistanceMeters =
            distanceMeters - FREE_DELIVERY_DISTANCE_METERS

        val additionalKilometres =
            ceil(extraDistanceMeters / 1000.0).toInt()

        return additionalKilometres * CHARGE_PER_EXTRA_KM
    }

    fun formatDistance(distanceMeters: Int): String {
        require(distanceMeters >= 0) {
            "Delivery distance cannot be negative."
        }

        return String.format(
            Locale.ENGLISH,
            "%.1f km",
            distanceMeters / 1000.0
        )
    }
}
