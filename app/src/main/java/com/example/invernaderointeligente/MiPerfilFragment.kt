import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.invernaderointeligente.LoginActivity
import com.example.invernaderointeligente.R

class MiPerfilFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mi_perfil, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvNombre = view.findViewById<TextView>(R.id.tvNombre)
        val tvCorreo = view.findViewById<TextView>(R.id.tvCorreo)
        val btnCerrarSesion = view.findViewById<Button>(R.id.btnCerrarSesion)

        // Cargar datos desde SharedPreferences
        val prefs = requireActivity().getSharedPreferences("userData", Context.MODE_PRIVATE)
        val nombre = prefs.getString("name", "Usuario")
        val correo = prefs.getString("email", "correo@ejemplo.com")

        tvNombre.text = "Nombre: $nombre"
        tvCorreo.text = "Correo: $correo"

        btnCerrarSesion.setOnClickListener {
            // Limpiar sesión y regresar a LoginActivity
            prefs.edit().clear().apply()
            val intent = Intent(requireActivity(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }
    }
}
