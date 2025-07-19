package com.example.invernaderointeligente.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.invernaderointeligente.model.SensorData
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    private val _sensorData = MutableLiveData<SensorData>()
    val sensorData: LiveData<SensorData> = _sensorData

    init {
        simulateSensorData()
    }
    private fun simulateSensorData() {
        viewModelScope.launch {
            while (true) {
                delay(3000) // cada 3 segundos actualiza los datos
                val luz = (200..1200).random() // en lux
                val temperatura = (15..40).random() // en °C
                _sensorData.postValue(SensorData(luz, temperatura))
            }
        }
    }
}