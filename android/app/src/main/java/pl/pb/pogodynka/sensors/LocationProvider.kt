package pl.pb.pogodynka.sensors

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Sensor GPS: jednorazowe pobranie aktualnej pozycji przez LocationManager. */
class LocationProvider(private val context: Context) {

    private val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    // Uprawnienia są sprawdzane w MainActivity przed wywołaniem.
    @SuppressLint("MissingPermission")
    suspend fun currentLocation(): Location = suspendCancellableCoroutine { cont ->
        val provider = when {
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> {
                cont.resumeWithException(IllegalStateException("Włącz lokalizację w ustawieniach telefonu."))
                return@suspendCancellableCoroutine
            }
        }

        // Świeża ostatnia pozycja (do 5 min) wystarcza – nie czekamy na nowy fix.
        val last = manager.getLastKnownLocation(provider)
        if (last != null && System.currentTimeMillis() - last.time < 5 * 60 * 1000) {
            cont.resume(last)
            return@suspendCancellableCoroutine
        }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                manager.removeUpdates(this)
                if (cont.isActive) cont.resume(location)
            }

            // Wymagane na starszych wersjach Androida (przed API 30 nie mają domyślnych implementacji).
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
        cont.invokeOnCancellation { manager.removeUpdates(listener) }
    }

    /** Zamienia współrzędne na nazwę miejscowości (geokodowanie odwrotne). */
    @Suppress("DEPRECATION")
    suspend fun placeName(location: Location): String = withContext(Dispatchers.IO) {
        try {
            Geocoder(context, Locale("pl", "PL"))
                .getFromLocation(location.latitude, location.longitude, 1)
                ?.firstOrNull()
                ?.locality
        } catch (e: Exception) {
            null
        } ?: "Moja lokalizacja"
    }
}
