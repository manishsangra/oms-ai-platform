
package com.samreetcafe.app.model

data class DeliveryAddress(
    val houseNumber: String = "",
    val streetArea: String = "",
    val landmark: String = "",
    val city: String = "",
    val district: String = "",
    val state: String = "Punjab",
    val pinCode: String = ""
) {
    fun formattedAddress(): String = listOf(
        houseNumber.trim(),
        streetArea.trim(),
        landmark.trim(),
        city.trim(),
        district.trim(),
        state.trim(),
        pinCode.trim(),
        "India"
    ).filter { it.isNotBlank() }.joinToString(", ")

    // Exclude house number and informal landmark references from geocoding.
    fun geocodingAddress(): String = listOf(
        streetArea.trim(),
        city.trim(),
        district.trim(),
        state.trim(),
        pinCode.trim(),
        "India"
    ).filter { it.isNotBlank() }.joinToString(", ")

    fun isValid(): Boolean =
        streetArea.isNotBlank() &&
                city.isNotBlank() &&
                district.isNotBlank() &&
                state.isNotBlank() &&
                pinCode.trim().matches(Regex("\\d{6}"))
}
