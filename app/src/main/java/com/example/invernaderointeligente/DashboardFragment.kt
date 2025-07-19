package com.example.invernaderointeligente

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.example.invernaderointeligente.databinding.FragmentDashboardBinding
import com.example.invernaderointeligente.viewmodel.MainViewModel


class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)

        viewModel.sensorData.observe(viewLifecycleOwner) { data ->
            binding.txtTemp.text = "${data.temperatura} °C"
            binding.txtLuz.text = "${data.luz} lx"

            if (data.luz > 900) {
                binding.alertText.text = "¡Exceso de luz!"
                binding.alertText.setTextColor(resources.getColor(R.color.red))
            } else {
                binding.alertText.text = "Condiciones normales"
                binding.alertText.setTextColor(resources.getColor(R.color.green_dark))
            }
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}