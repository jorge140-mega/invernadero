package com.example.invernaderointeligente.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class TextToSpeechHelper(context: Context) {
    private  var tts: TextToSpeech? = null
    init {
        tts = TextToSpeech(context){
            if ( it == TextToSpeech.SUCCESS) {
                tts?.language = Locale("es", "MX")
            }
        }
    }
    fun speak (text: String){
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }
    fun shutdown(){
        tts?.shutdown()
    }
}