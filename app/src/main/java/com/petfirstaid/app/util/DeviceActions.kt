package com.petfirstaid.app.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume

object DeviceActions {

    fun openPhoneDialer(context: Context, rawPhone: String, preferDirectCall: Boolean = false) {
        val cleaned = rawPhone.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
        if (cleaned.isBlank()) {
            Toast.makeText(context, "No valid phone number available.", Toast.LENGTH_SHORT).show()
            return
        }

        val hasCallPermission = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED

        val intent = if (preferDirectCall && hasCallPermission) {
            Intent(Intent.ACTION_CALL, Uri.parse("tel:$cleaned"))
        } else {
            Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "Could not open phone dialer on this device.", Toast.LENGTH_LONG).show()
        }
    }

    fun openGoogleMapsNavigation(
        context: Context,
        label: String,
        latitude: Double? = null,
        longitude: Double? = null,
        address: String? = null
    ) {
        val encodedLabel = Uri.encode(label)
        val intents = buildList {
            if (latitude != null && longitude != null) {
                add(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("google.navigation:q=$latitude,$longitude")
                    ).apply { setPackage("com.google.android.apps.maps") }
                )
                add(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
                    )
                )
                add(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude")
                    )
                )
            } else if (!address.isNullOrBlank()) {
                val query = Uri.encode("$label, $address")
                add(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("google.navigation:q=$query")
                    ).apply { setPackage("com.google.android.apps.maps") }
                )
                add(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$query")))
                add(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
                    )
                )
            }
        }

        for (intent in intents) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val started = runCatching { context.startActivity(intent) }.isSuccess
            if (started) return
        }

        Toast.makeText(context, "No maps app available to open navigation.", Toast.LENGTH_LONG).show()
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        runCatching { context.startActivity(intent) }
    }

    fun formatDistance(distanceKm: Double): String {
        return if (distanceKm < 1.0) {
            "${(distanceKm * 1000).toInt()} m away"
        } else {
            String.format(Locale.getDefault(), "%.1f km away", distanceKm)
        }
    }

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): Location? {
        if (!hasLocationPermission(context)) return null

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val freshLocation = suspendCancellableCoroutine<Location?> { cont ->
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                .addOnSuccessListener { location -> cont.resume(location) }
                .addOnFailureListener { cont.resume(null) }
        }
        if (freshLocation != null) return freshLocation

        val lastKnown = suspendCancellableCoroutine<Location?> { cont ->
            fusedClient.lastLocation
                .addOnSuccessListener { location -> cont.resume(location) }
                .addOnFailureListener { cont.resume(null) }
        }
        if (lastKnown != null) return lastKnown

        // Fallback to platform LocationManager for devices without Google Play Services
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        return runCatching {
            val gps = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val net = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            listOfNotNull(gps, net).maxByOrNull { it.time }
        }.getOrNull()
    }
}
