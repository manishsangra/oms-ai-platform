
package com.samreetcafe.app.utils

import android.net.Uri
import com.samreetcafe.app.BuildConfig
import com.samreetcafe.app.model.DeliveryLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

object OpenRouteService {

    // SamreetCafe: Tonsa Sewa Kendra,
    // directly in front of the café.
    private const val CAFE_LATITUDE = 31.0035556
    private const val CAFE_LONGITUDE = 76.4395833

    private const val DIRECTIONS_ENDPOINT =
        "https://api.mapbox.com/directions/v5/mapbox/driving"

    private const val CONNECT_TIMEOUT = 15000
    private const val READ_TIMEOUT = 20000

    suspend fun getDrivingDistanceMeters(
        destination: DeliveryLocation
    ): Int = withContext(Dispatchers.IO) {

        val accessToken = BuildConfig.MAPBOX_PUBLIC_TOKEN

        if (accessToken.isBlank()) {
            throw IllegalStateException(
                "Mapbox public access token is missing. Please configure it."
            )
        }

        if (!accessToken.startsWith("pk.")) {
            throw IllegalStateException(
                "Please configure a Mapbox public token beginning with pk."
            )
        }

        require(destination.isValid()) {
            "Please select a valid delivery location on the map."
        }

        // Mapbox expects longitude,latitude.
        // Coordinate order: café origin; customer destination.
        val coordinates = buildString {
            append(CAFE_LONGITUDE)
            append(",")
            append(CAFE_LATITUDE)
            append(";")
            append(destination.longitude)
            append(",")
            append(destination.latitude)
        }

        val requestUrl =
            "$DIRECTIONS_ENDPOINT/$coordinates" +
                    "?alternatives=false" +
                    "&overview=false" +
                    "&steps=false" +
                    "&access_token=${Uri.encode(accessToken)}"

        val response = executeGet(requestUrl)

        val responseCode = response.optString("code")

        if (responseCode != "Ok") {
            val message = response.optString("message")

            throw IOException(
                message.ifBlank {
                    "No drivable route was found for this location."
                }
            )
        }

        val routes = response.optJSONArray("routes")
            ?: throw IOException(
                "No driving route was found for this delivery location."
            )

        if (routes.length() == 0) {
            throw IOException(
                "No driving route was found for this delivery location."
            )
        }

        val distance = routes
            .getJSONObject(0)
            .optDouble("distance", Double.NaN)

        if (!distance.isFinite() || distance < 0) {
            throw IOException(
                "Invalid driving distance received from Mapbox."
            )
        }

        distance.roundToInt()
    }

    private fun executeGet(
        requestUrl: String
    ): JSONObject {

        val connection =
            URL(requestUrl).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = CONNECT_TIMEOUT
            connection.readTimeout = READ_TIMEOUT
            connection.doInput = true

            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            val status = connection.responseCode

            val stream = if (status in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val body = stream
                ?.bufferedReader()
                ?.use { it.readText() }
                .orEmpty()

            if (body.isBlank()) {
                throw IOException(
                    if (status in 200..299) {
                        "Empty response from Mapbox."
                    } else {
                        "Mapbox routing service returned HTTP $status."
                    }
                )
            }

            val response = try {
                JSONObject(body)
            } catch (e: Exception) {
                throw IOException(
                    "Could not read Mapbox routing response.",
                    e
                )
            }

            if (status !in 200..299) {
                val message = response.optString("message")

                throw IOException(
                    "Mapbox routing error ($status): " +
                            message.ifBlank {
                                "Unable to calculate driving distance."
                            }
                )
            }

            return response

        } finally {
            connection.disconnect()
        }
    }
}
