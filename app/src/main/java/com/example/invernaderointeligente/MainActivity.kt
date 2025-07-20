package com.example.invernaderointeligente

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.animation.AnimationUtils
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

    private val handler = Handler(Looper.getMainLooper())
    private val updateInterval: Long = 5000
    private var xValue = 0f

    private val entriesTemp = ArrayList<Entry>()
    private val entriesHumidity = ArrayList<Entry>()

    private var tempValue = 26f
    private var humidityValue = 60f
    private var luxValue = 850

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

        setupCharts()
        setupTextToSpeech()

        binding.btnSpeak.setOnClickListener { speakStatus() }

        binding.btnSimulateRiego.setOnClickListener {
            val anim = AnimationUtils.loadAnimation(this, R.anim.drop_fall)
            binding.humidityDropIcon.startAnimation(anim)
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
    }

    private fun simulateSensorData() {
        tempValue = (20..35).random().toFloat()
        humidityValue = (45..80).random().toFloat()
        luxValue = (300..1000).random()
        updateUI()
    }

    private fun updateUI() {
        // Texto
        binding.tvTemp.text = String.format("%.1f°C", tempValue)
        binding.tvHumidity.text = "${humidityValue.toInt()}%"
        binding.tvLight.text = "$luxValue lux"

        // Estados
        binding.tvTempStatus.text = if (tempValue in 22f..30f) "Óptima" else "Alta"
        binding.tvTempStatus.setTextColor(if (tempValue in 22f..30f) Color.GREEN else Color.RED)

        binding.tvHumidityStatus.text = if (humidityValue >= 50f) "Estable" else "Baja"
        binding.tvHumidityStatus.setTextColor(if (humidityValue >= 50f) Color.GREEN else Color.RED)

        // Alertas
        if (tempValue > 32 || humidityValue < 45 || luxValue < 400) {
            binding.tvAlert.text = "❗ ¡Humedad baja! (${humidityValue.toInt()}%) - Regar zona norte"
            binding.tvAlert.setBackgroundResource(R.drawable.bg_alert_warning)
        } else {
            binding.tvAlert.text = "✅ Todo en condiciones óptimas"
            binding.tvAlert.setBackgroundResource(R.drawable.bg_alert_ok)
        }

        // Barra de luz
        binding.progressLight.progress = luxValue

        // Gráficas
        addChartEntry()
    }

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

    private fun speakStatus() {
        val text = "Temperatura: ${binding.tvTemp.text}. Humedad: ${binding.tvHumidity.text}. Luz: ${binding.tvLight.text}."
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onDestroy() {
        handler.removeCallbacks(updateRunnable)
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}
