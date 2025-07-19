package com.example.invernaderointeligente

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.ui.text.intl.Locale
import com.example.invernaderointeligente.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment(), TextToSpeech.OnInitListener {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var tts: TextToSpeech

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)

        tts = TextToSpeech(requireContext(), this)

        binding.btnTestVoice.setOnClickListener {
            tts.speak("Esto es una prueba de voz del invernadero inteligente",
                TextToSpeech.QUEUE_FLUSH, null, null)
        }

        return binding.root
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = java.util.Locale("es", "MX")
        } else {
            Toast.makeText(context, "Error iniciando TTS", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        tts.shutdown()
    }
}