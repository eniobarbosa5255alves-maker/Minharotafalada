package br.com.minharotafalada

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import android.graphics.Typeface
import android.graphics.Color
import android.view.ViewGroup

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("settings", MODE_PRIVATE) }
    private lateinit var status: TextView
    private lateinit var startButton: Button
    private val requestCode = 410

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 42, 28, 24)
            setBackgroundColor(Color.rgb(247, 249, 248))
        }
        val title = TextView(this).apply {
            text = "Minha Rota Falada"
            textSize = 27f
            setTextColor(Color.rgb(25, 48, 43))
            typeface = Typeface.DEFAULT_BOLD
        }
        val subtitle = TextView(this).apply {
            text = "Seu guia de áudio por cidades."
            textSize = 16f
            setTextColor(Color.DKGRAY)
            setPadding(0, 8, 0, 28)
        }
        status = TextView(this).apply {
            text = "Viagem não iniciada"
            textSize = 15f
            setTextColor(Color.rgb(60, 80, 74))
            setPadding(0, 10, 0, 18)
        }
        startButton = Button(this).apply {
            text = "INICIAR VIAGEM"
            textSize = 17f
            isAllCaps = false
            setOnClickListener { requestAndStart() }
        }
        val stop = Button(this).apply {
            text = "Encerrar viagem"
            isAllCaps = false
            setOnClickListener {
                stopService(Intent(this@MainActivity, TripService::class.java))
                status.text = "Viagem encerrada"
                startButton.isEnabled = true
            }
        }
        val settingsTitle = TextView(this).apply {
            text = "Configurações"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(25, 48, 43))
            setPadding(0, 30, 0, 12)
        }
        val voiceLabel = TextView(this).apply { text = "Voz da narração"; textSize = 15f }
        val voice = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Feminina", "Masculina"))
            setSelection(prefs.getInt("voice", 0))
            onItemSelectedListener = SimpleSelection { position -> prefs.edit().putInt("voice", position).apply() }
        }
        val detailLabel = TextView(this).apply {
            text = "Tipo de conteúdo"
            textSize = 15f
            setPadding(0, 18, 0, 0)
        }
        val detail = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Curiosidade rápida", "História completa"))
            setSelection(prefs.getInt("detail", 0))
            onItemSelectedListener = SimpleSelection { position -> prefs.edit().putInt("detail", position).apply() }
        }
        val mapInfo = TextView(this).apply {
            text = "Mapa de apoio: será integrado em uma próxima etapa. O Waze ou Google Maps continua responsável pela navegação."
            textSize = 13f
            setTextColor(Color.GRAY)
            setPadding(0, 26, 0, 0)
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        root.addView(startButton, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 60))
        root.addView(stop, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 52))
        root.addView(settingsTitle)
        root.addView(voiceLabel)
        root.addView(voice)
        root.addView(detailLabel)
        root.addView(detail)
        root.addView(mapInfo)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun requestAndStart() {
        val permissions = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (Build.VERSION.SDK_INT >= 33) permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        val missing = permissions.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) {
            requestPermissions(missing.toTypedArray(), requestCode)
        } else startTrip()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == this.requestCode && grantResults.isNotEmpty() && grantResults.any { it == PackageManager.PERMISSION_GRANTED }) {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) startTrip()
            else status.text = "Permissão de localização não concedida."
        } else status.text = "Permissão necessária para acompanhar a viagem."
    }

    private fun startTrip() {
        val intent = Intent(this, TripService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
        status.text = "Acompanhamento ativo. Você pode bloquear a tela."
        startButton.isEnabled = false
    }
}

private class SimpleSelection(val selected: (Int) -> Unit) : android.widget.AdapterView.OnItemSelectedListener {
    override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) = selected(position)
    override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
}
