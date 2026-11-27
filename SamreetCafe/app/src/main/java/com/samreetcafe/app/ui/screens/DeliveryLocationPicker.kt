
package com.samreetcafe.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.samreetcafe.app.BuildConfig
import com.samreetcafe.app.model.DeliveryLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

private const val CAFE_LATITUDE = 31.0035556
private const val CAFE_LONGITUDE = 76.4395833

private const val MAP_STYLE_URL =
    "https://tiles.openfreemap.org/styles/liberty"

private const val GEOCODING_ENDPOINT =
    "https://api.mapbox.com/search/geocode/v6/forward"

private const val GPS_TIMEOUT_MILLIS = 25_000L

@Composable
fun DeliveryLocationPickerDialog(
    address: String,
    onDismiss: () -> Unit,
    onConfirm: (DeliveryLocation) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var mapLibreMap by remember {
        mutableStateOf<MapLibreMap?>(null)
    }

    var selectedLocation by remember {
        mutableStateOf<DeliveryLocation?>(null)
    }

    var pendingCameraTarget by remember {
        mutableStateOf<DeliveryLocation?>(null)
    }

    var isMapReady by remember {
        mutableStateOf(false)
    }

    var isGeocoding by remember {
        mutableStateOf(false)
    }

    var isGettingLocation by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var informationMessage by remember {
        mutableStateOf(
            "Move the map to place the pin at your delivery location."
        )
    }

    // Only allow a pin to be selected after an address/GPS
    // camera move or an intentional manual map gesture.
    var allowMapSelection by remember {
        mutableStateOf(false)
    }

    val mapView = remember {
        MapView(context)
    }

    fun moveMapTo(
        location: DeliveryLocation,
        zoom: Double = 16.0
    ) {
        selectedLocation = null
        allowMapSelection = true
        pendingCameraTarget = location

        mapLibreMap?.animateCamera(
            CameraUpdateFactory.newLatLngZoom(
                LatLng(
                    location.latitude,
                    location.longitude
                ),
                zoom
            )
        )
    }

    // Look up the complete customer address once.
    LaunchedEffect(address) {

        selectedLocation = null
        allowMapSelection = false

        if (address.isBlank()) {
            errorMessage =
                "Please enter your delivery address first."
            return@LaunchedEffect
        }

        isGeocoding = true
        errorMessage = null
        informationMessage = "Finding your delivery address..."

        try {
            val result = geocodeAddress(address)

            if (result != null) {

                moveMapTo(result, 16.0)

                informationMessage =
                    "Address found. Adjust the map pin to your exact delivery location."

            } else {

                errorMessage =
                    "We couldn't find this address. Please move the map manually or use your current location."

                informationMessage =
                    "Move the map to your delivery location."
            }

        } catch (exception: Exception) {

            errorMessage =
                exception.message ?: "Unable to find this address."

            informationMessage =
                "You can still select your location manually."

        } finally {
            isGeocoding = false
        }
    }

    // Request location permission when required.
    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (granted) {

                isGettingLocation = true

                getCurrentDeviceLocation(
                    context = context,
                    onLocation = { location ->

                        isGettingLocation = false
                        errorMessage = null

                        moveMapTo(location, 17.0)

                        informationMessage =
                            "Current location found. Check the pin before confirming."
                    },
                    onError = { message ->

                        isGettingLocation = false
                        errorMessage = message
                    }
                )

            } else {

                isGettingLocation = false

                errorMessage =
                    "Location permission was denied. You can still select your location manually on the map."
            }
        }

    // Map lifecycle management.
    DisposableEffect(lifecycleOwner, mapView) {

        val observer = LifecycleEventObserver { _, event ->

            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        // Bring the MapView into the current lifecycle state.
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(
                Lifecycle.State.STARTED
            )
        ) {
            mapView.onStart()
        }

        if (lifecycleOwner.lifecycle.currentState.isAtLeast(
                Lifecycle.State.RESUMED
            )
        ) {
            mapView.onResume()
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text("Select Delivery Location")
        },

        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    text = "Your address:",
                    style = MaterialTheme.typography.labelMedium
                )

                Text(
                    text = address,
                    style = MaterialTheme.typography.bodySmall
                )

                // GPS button.
                OutlinedButton(
                    onClick = {

                        errorMessage = null
                        isGettingLocation = true

                        val finePermission =
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED

                        val coarsePermission =
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED

                        if (finePermission || coarsePermission) {

                            getCurrentDeviceLocation(
                                context = context,

                                onLocation = { location ->

                                    isGettingLocation = false
                                    errorMessage = null

                                    moveMapTo(location, 17.0)

                                    informationMessage =
                                        "Current location found. Check the pin before confirming."
                                },

                                onError = { message ->

                                    isGettingLocation = false
                                    errorMessage = message
                                }
                            )

                        } else {

                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },

                    modifier = Modifier.fillMaxWidth(),

                    enabled = !isGettingLocation
                ) {

                    if (isGettingLocation) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )

                    } else {

                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null
                        )
                    }

                    Text(
                        text = if (isGettingLocation) {
                            "Getting current location..."
                        } else {
                            "Use my current location"
                        },
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                // Map.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp),

                    contentAlignment = Alignment.Center
                ) {

                    AndroidView(
                        factory = {

                            mapView.apply {

                                onCreate(null)

                                getMapAsync { map ->

                                    mapLibreMap = map

                                    map.setStyle(MAP_STYLE_URL) {

                                        isMapReady = true

                                        // Manual map movement.
                                        map.addOnCameraMoveStartedListener { reason ->

                                            if (
                                                reason == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE
                                            ) {
                                                allowMapSelection = true
                                            }
                                        }

                                        // Update the selected pin after movement.
                                        map.addOnCameraIdleListener  {

                                            val target =
                                                map.cameraPosition.target

                                            if (
                                                target != null &&
                                                allowMapSelection
                                            ) {

                                                selectedLocation =
                                                    DeliveryLocation(
                                                        latitude = target.latitude,
                                                        longitude = target.longitude
                                                    )
                                            }
                                        }

                                        // Use the address result if available.
                                        // Otherwise show the café area as the
                                        // initial map view, not as a selected
                                        // customer delivery location.
                                        val target =
                                            pendingCameraTarget
                                                ?: DeliveryLocation(
                                                    CAFE_LATITUDE,
                                                    CAFE_LONGITUDE
                                                )

                                        map.moveCamera(
                                            CameraUpdateFactory.newLatLngZoom(
                                                LatLng(
                                                    target.latitude,
                                                    target.longitude
                                                ),
                                                16.0
                                            )
                                        )

                                        if (pendingCameraTarget != null) {
                                            allowMapSelection = true
                                        }
                                    }
                                }
                            }
                        },

                        modifier = Modifier.fillMaxWidth()
                    )

                    // Fixed centre pin.
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Selected delivery location",
                        modifier = Modifier
                            .size(42.dp)
                            .align(Alignment.Center)
                    )

                    if (!isMapReady) {

                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }

                Text(
                    text = informationMessage,
                    style = MaterialTheme.typography.bodySmall
                )

                selectedLocation?.let { location ->

                    Text(
                        text = "Selected: ${location.formattedCoordinates()}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (isGeocoding) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )

                        Text("Finding address...")
                    }
                }

                errorMessage?.let {

                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = "Map data © OpenStreetMap contributors · OpenMapTiles",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        },

        confirmButton = {

            Button(
                onClick = {
                    selectedLocation?.let(onConfirm)
                },

                enabled = selectedLocation != null &&
                        selectedLocation?.isValid() == true &&
                        !isGeocoding &&
                        !isGettingLocation
            ) {
                Text("Confirm Location")
            }
        },

        dismissButton = {

            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}




private val DELIVERY_POSTCODES = setOf("140001", "144521")

private suspend fun geocodeAddress(
    address: String
): DeliveryLocation? = withContext(Dispatchers.IO) {

    val accessToken = BuildConfig.MAPBOX_PUBLIC_TOKEN

    if (accessToken.isBlank() || !accessToken.startsWith("pk.")) {
        throw IllegalStateException(
            "Mapbox public access token is not configured correctly."
        )
    }

    // Extract the six-digit PIN code from the entered address.
    val postcode = Regex("\\b\\d{6}\\b")
        .find(address)
        ?.value
        ?: throw IllegalArgumentException(
            "Please enter a valid six-digit delivery PIN code."
        )

    // Only allow the configured delivery PIN codes.
    if (postcode !in DELIVERY_POSTCODES) {
        throw IllegalArgumentException(
            "Sorry, we currently deliver only to PIN codes 140001 and 144521."
        )
    }

    val requestUrl =
        "$GEOCODING_ENDPOINT" +
                "?q=${Uri.encode(postcode)}" +
                "&country=IN" +
                "&types=postcode" +
                "&autocomplete=false" +
                "&limit=1" +
                "&language=en" +
                "&worldview=in" +
                "&permanent=false" +
                "&access_token=${Uri.encode(accessToken)}"

    val connection =
        URL(requestUrl).openConnection() as HttpURLConnection

    try {

        connection.requestMethod = "GET"
        connection.connectTimeout = 15000
        connection.readTimeout = 20000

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

        val responseBody = stream
            ?.bufferedReader()
            ?.use { it.readText() }
            .orEmpty()

        if (status !in 200..299) {
            val message = try {
                JSONObject(responseBody).optString("message")
            } catch (_: Exception) {
                ""
            }

            throw IOException(
                message.ifBlank {
                    "Postcode search failed (HTTP $status)."
                }
            )
        }

        val response = JSONObject(responseBody)

        val features = response.optJSONArray("features")
            ?: return@withContext null

        if (features.length() == 0) {
            return@withContext null
        }

        val coordinates = features
            .getJSONObject(0)
            .getJSONObject("geometry")
            .getJSONArray("coordinates")

        // GeoJSON coordinate order: longitude, latitude.
        val longitude = coordinates.getDouble(0)
        val latitude = coordinates.getDouble(1)

        val location = DeliveryLocation(
            latitude = latitude,
            longitude = longitude
        )

        if (location.isValid()) location else null

    } finally {
        connection.disconnect()
    }
}




@Suppress("MissingPermission")
private fun getCurrentDeviceLocation(
    context: Context,
    onLocation: (DeliveryLocation) -> Unit,
    onError: (String) -> Unit
) {

    val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    val hasFinePermission =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    val hasCoarsePermission =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    if (!hasFinePermission && !hasCoarsePermission) {

        onError("Location permission is required.")
        return
    }

    val providers = mutableListOf<String>()

    if (
        hasFinePermission &&
        locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    ) {
        providers.add(LocationManager.GPS_PROVIDER)
    }

    if (
        locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    ) {
        providers.add(LocationManager.NETWORK_PROVIDER)
    }

    if (providers.isEmpty()) {

        onError(
            "Please enable GPS or device location services and try again."
        )

        return
    }

    val handler = Handler(Looper.getMainLooper())

    var locationReceived = false

    lateinit var listener: LocationListener

    fun finishWithLocation(location: Location) {

        if (locationReceived) return

        locationReceived = true

        handler.removeCallbacksAndMessages(null)

        try {
            locationManager.removeUpdates(listener)
        } catch (_: Exception) {
            // Ignore cleanup errors.
        }

        val result = DeliveryLocation(
            latitude = location.latitude,
            longitude = location.longitude
        )

        if (result.isValid()) {
            onLocation(result)
        } else {
            onError("The device returned an invalid location.")
        }
    }

    listener = object : LocationListener {

        override fun onLocationChanged(location: Location) {
            finishWithLocation(location)
        }

        @Deprecated("Deprecated by Android")
        override fun onStatusChanged(
            provider: String?,
            status: Int,
            extras: android.os.Bundle?
        ) = Unit

        override fun onProviderEnabled(provider: String) = Unit

        override fun onProviderDisabled(provider: String) = Unit
    }

    // Prevent the GPS spinner from running indefinitely.
    val timeoutRunnable = Runnable {

        if (!locationReceived) {

            locationReceived = true

            try {
                locationManager.removeUpdates(listener)
            } catch (_: Exception) {
                // Ignore cleanup errors.
            }

            onError(
                "Unable to get your current location. Please check GPS settings or move the pin manually."
            )
        }
    }

    try {

        handler.postDelayed(
            timeoutRunnable,
            GPS_TIMEOUT_MILLIS
        )

        providers.forEach { provider ->

            locationManager.requestSingleUpdate(
                provider,
                listener,
                Looper.getMainLooper()
            )
        }

    } catch (exception: Exception) {

        handler.removeCallbacksAndMessages(null)

        try {
            locationManager.removeUpdates(listener)
        } catch (_: Exception) {
            // Ignore cleanup errors.
        }

        onError(
            exception.message
                ?: "Unable to retrieve your current location."
        )
    }
}
