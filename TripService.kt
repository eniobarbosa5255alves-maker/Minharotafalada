package br.com.minharotafalada

import android.app.*
import android.content.Context
import android.content.Intent
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import java.util.Locale

class TripService : Service(), LocationListener, TextToSpeech.OnInitListener {
    private lateinit var locationManager: LocationManager
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var lastCity: String? = null
    private var lastLookup = 0L

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(77, buildNotification("Aguardando localização GPS"))
        tts = TextToSpeech(this, this)
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        try {
            if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
                checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 15000L, 500f, this)
                locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)?.let { onLocationChanged(it) }
            } else stopSelf()
        } catch (_: Exception) { stopSelf() }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onLocationChanged(location: Location) {
        val now = System.currentTimeMillis()
        if (now - lastLookup < 45000L) return
        lastLookup = now
        Thread {
            try {
                @Suppress("DEPRECATION")
                val addresses = Geocoder(this, Locale("pt", "BR")).getFromLocation(location.latitude, location.longitude, 1)
                val address = addresses?.firstOrNull() ?: return@Thread
                val city = address.subAdminArea ?: address.locality ?: address.adminArea ?: return@Thread
                val state = address.adminArea ?: ""
                if (city != lastCity) {
                    lastCity = city
                    val prefs = getSharedPreferences("settings", MODE_PRIVATE)
                    val detail = prefs.getInt("detail", 0)
                    val story = CityStories.get(city, state, detail)
                    val announcement = "Você está em $city, $state. $story"
                    if (ttsReady) tts?.speak(announcement, TextToSpeech.QUEUE_ADD, null, "city_$city")
                    updateNotification("Cidade identificada: $city")
                }
            } catch (_: Exception) { updateNotification("GPS ativo. Aguardando identificação da cidade") }
        }.start()
    }

    private fun updateNotification(message: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(77, buildNotification(message))
    }

    private fun buildNotification(message: String): Notification = NotificationCompat.Builder(this, "trip_channel")
        .setContentTitle("Minha Rota Falada")
        .setContentText(message)
        .setSmallIcon(android.R.drawable.ic_menu_mylocation)
        .setOngoing(true)
        .setCategory(NotificationCompat.CATEGORY_SERVICE)
        .build()

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("trip_channel", "Acompanhamento da viagem", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            tts?.language = Locale("pt", "BR")
            val voiceChoice = getSharedPreferences("settings", MODE_PRIVATE).getInt("voice", 0)
            val voices = tts?.voices?.filter { it.locale.language == "pt" }.orEmpty()
            val chosen = voices.firstOrNull { v ->
                val name = v.name.lowercase(Locale.ROOT)
                if (voiceChoice == 0) name.contains("female") || name.contains("femin") || name.contains("brasil") else name.contains("male") || name.contains("masc")
            }
            if (chosen != null) tts?.voice = chosen
        }
    }

    override fun onDestroy() {
        try { locationManager.removeUpdates(this) } catch (_: Exception) {}
        tts?.stop(); tts?.shutdown()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
    @Deprecated("Deprecated by Android") override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    override fun onProviderEnabled(provider: String) {}
    override fun onProviderDisabled(provider: String) {}
}
