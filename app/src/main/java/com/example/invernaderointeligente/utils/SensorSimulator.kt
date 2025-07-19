package com.example.invernaderointeligente.utils

import com.example.invernaderointeligente.model.SensorData
import kotlin.random.Random

class SensorSimulator {
    fun generate(): SensorData {
        val luz = Random.nextInt(200, 1200)
        val temperatura = Random.nextInt(15,40)
        return SensorData(luz,temperatura)
    }
}