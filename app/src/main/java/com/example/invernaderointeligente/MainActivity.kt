package com.example.invernaderointeligente


import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.animation.AnimationUtils
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import com.example.invernaderointeligente.databinding.ActivityMainBinding
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tts: TextToSpeech
    private lateinit var toggle: ActionBarDrawerToggle

    private val handler = Handler(Looper.getMainLooper())
    private val updateInterval: Long = 5000
    private var xValue = 0f

    private val entriesTemp = ArrayList<Entry>()
    private val entriesHumidity = ArrayList<Entry>()

    private var tempValue = 26f
    private var humidityValue = 60f
    private var luxValue = 850
    private var isVoiceEnabled = true

    private val updateRunnable = object : Runnable {
        override fun run() {
            simulateSensorData()
            handler.postDelayed(this, updateInterval)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        val sharedPref = getSharedPreferences("userData", MODE_PRIVATE)
        val name = sharedPref.getString("name", "Usuario")
        binding.tvTitle.text = "Hola, $name 👋"

        setupCharts()
        setupTextToSpeech()
        // Switch para activar/desactivar el audio
        binding.switchVoice.isChecked = isVoiceEnabled
        binding.switchVoice.setOnCheckedChangeListener { _, isChecked ->
            isVoiceEnabled = isChecked
        }


        binding.btnSimulateRiego.setOnClickListener {
            val anim = AnimationUtils.loadAnimation(this, R.anim.drop_fall)
            binding.humidityDropIcon.startAnimation(anim)
            if (isVoiceEnabled) {
                tts.speak("Simulando riego", TextToSpeech.QUEUE_FLUSH, null, null)
            }
        }

        binding.sliderTemp.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seek: android.widget.SeekBar?, value: Int, fromUser: Boolean) {
                tempValue = value.toFloat()
                updateUI()
            }

            override fun onStartTrackingTouch(seek: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(seek: android.widget.SeekBar?) {}
        })

        binding.sliderHumidity.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seek: android.widget.SeekBar?, value: Int, fromUser: Boolean) {
                humidityValue = value.toFloat()
                updateUI()
            }

            override fun onStartTrackingTouch(seek: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(seek: android.widget.SeekBar?) {}
        })

        handler.post(updateRunnable)

        binding.navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.menu_logout -> {
                    logout()
                    true
                }

                R.id.menu_profile -> {
                    val intent = Intent(this, ProfileActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.menu_about -> {
                    val intent = Intent(this, VideoActivity::class.java)
                    startActivity(intent)
                    true
                }

                else -> false
            }.also {
                binding.drawerLayout.closeDrawers()
            }
        }
    }

    private fun simulateSensorData() {
        tempValue = (20..35).random().toFloat()
        humidityValue = (45..80).random().toFloat()
        luxValue = (300..1000).random()
        updateUI()
    }

    private fun updateUI() {
        binding.tvTemp.text = String.format("%.1f°C", tempValue)
        binding.tvHumidity.text = "${humidityValue.toInt()}%"
        binding.tvLight.text = "$luxValue lux"

        // Evaluar temperatura
        val tempStatus = when {
            tempValue < 22f -> "Baja"
            tempValue > 30f -> "Alta"
            else -> "Óptima"
        }
        binding.tvTempStatus.text = tempStatus
        binding.tvTempStatus.setTextColor(if (tempStatus == "Óptima") Color.GREEN else Color.RED)

        // Evaluar humedad
        val humidityStatus = if (humidityValue >= 50f) "Estable" else "Baja"
        binding.tvHumidityStatus.text = humidityStatus
        binding.tvHumidityStatus.setTextColor(if (humidityStatus == "Estable") Color.GREEN else Color.RED)

        // Mensaje general y audio
        if (tempValue > 32 || humidityValue < 45 || luxValue < 400) {
            binding.tvAlert.text = "❗ ¡Humedad baja! (${humidityValue.toInt()}%) - Regar zona norte"
            binding.tvAlert.setBackgroundResource(R.drawable.bg_alert_warning)
            if (isVoiceEnabled) {
                tts.speak(
                    "Alerta. Humedad baja. Se recomienda riego en la zona norte",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    null
                )
            }
        } else {
            binding.tvAlert.text = "✅ Todo en condiciones óptimas"
            binding.tvAlert.setBackgroundResource(R.drawable.bg_alert_ok)
            if (isVoiceEnabled) {
            tts.speak("Condiciones óptimas. Humedad estable", TextToSpeech.QUEUE_FLUSH, null, null)
        }}

        // Audio adicional para temperatura y luz
        speakAmbientStatus()

        binding.progressLight.progress = luxValue
        addChartEntry()
    }

    private fun speakAmbientStatus() {
        val tempDesc = when {
            tempValue < 22f -> "Temperatura baja"
            tempValue > 30f -> "Temperatura alta"
            else -> "Temperatura óptima"
        }

        val lightDesc = when {
            luxValue < 400 -> "Luz insuficiente"
            luxValue > 900 -> "Demasiada luz"
            else -> "Luz adecuada"
        }

        val message = "$tempDesc. $lightDesc."
        if (isVoiceEnabled) {
        tts.speak(message, TextToSpeech.QUEUE_ADD, null, null)
    }}

    private fun addChartEntry() {
        entriesTemp.add(Entry(xValue, tempValue))
        entriesHumidity.add(Entry(xValue, humidityValue))
        xValue += 1f

        val dataSetTemp = LineDataSet(entriesTemp, "°C").apply {
            color = Color.parseColor("#FF9800")
            setDrawCircles(false)
            lineWidth = 2f
            valueTextColor = Color.TRANSPARENT
        }

        val dataSetHumidity = LineDataSet(entriesHumidity, "%").apply {
            color = Color.parseColor("#29B6F6")
            setDrawCircles(false)
            lineWidth = 2f
            valueTextColor = Color.TRANSPARENT
        }

        binding.lineChartTemp.data = LineData(dataSetTemp)
        binding.lineChartHumidity.data = LineData(dataSetHumidity)

        binding.lineChartTemp.invalidate()
        binding.lineChartHumidity.invalidate()
    }

    private fun setupCharts() {
        val charts = listOf(binding.lineChartTemp, binding.lineChartHumidity)
        for (chart in charts) {
            chart.apply {
                description.isEnabled = false
                setTouchEnabled(true)
                isDragEnabled = true
                setScaleEnabled(true)
                setPinchZoom(true)
                axisRight.isEnabled = false
                axisLeft.axisMinimum = 0f
                axisLeft.textColor = Color.DKGRAY
                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.textColor = Color.DKGRAY
            }
        }
    }

    private fun setupTextToSpeech() {
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts.language = Locale("es", "ES")
            }
        }
    }


    private fun logout() {
        val sharedPref = getSharedPreferences("userData", MODE_PRIVATE)
        sharedPref.edit().remove("isLoggedIn").apply()

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        handler.removeCallbacks(updateRunnable)
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}
