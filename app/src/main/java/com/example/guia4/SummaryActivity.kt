package com.example.guia4

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SummaryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_summary)

        // Recepcion de datos
        val nombre = intent.getStringExtra(EXTRA_NOMBRE)
        val correo = intent.getStringExtra(EXTRA_CORREO)
        val telefono = intent.getStringExtra(EXTRA_TELEFONO)
        val fechaNacimiento = intent.getStringExtra(EXTRA_FECHA_NACIMIENTO)
        val direccion = intent.getStringExtra(EXTRA_DIRECCION)
        val uriImagenTexto = intent.getStringExtra(EXTRA_URI_IMAGEN)

        asignarTexto(R.id.txtSummaryName, nombre)
        asignarTexto(R.id.txtSummaryEmail, correo)
        asignarTexto(R.id.txtSummaryPhone, telefono)
        asignarTexto(R.id.txtSummaryBirthDate, fechaNacimiento)
        asignarTexto(R.id.txtSummaryAddress, direccion)

        val imagenPerfil = findViewById<ImageView>(R.id.imgSummaryProfile)
        uriImagenTexto?.let {
            imagenPerfil.setImageURI(Uri.parse(it))
            imagenPerfil.setPadding(0, 0, 0, 0)
        }

        val botonInicio = findViewById<TextView>(R.id.btnHome)
        val botonNuevoPerfil = findViewById<TextView>(R.id.btnNewProfile)

        botonInicio.setOnClickListener {
            val intento = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intento)
            finish()
        }

        botonNuevoPerfil.setOnClickListener {
            val intento = Intent(this, RegisterActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivity(intento)
            finish()
        }
    }

    private fun asignarTexto(idVista: Int, valor: String?) {
        val vista = findViewById<TextView>(idVista)
        vista.text = valor ?: ""
    }

    companion object {
        const val EXTRA_NOMBRE = "extra_nombre"
        const val EXTRA_CORREO = "extra_correo"
        const val EXTRA_TELEFONO = "extra_telefono"
        const val EXTRA_FECHA_NACIMIENTO = "extra_fecha_nacimiento"
        const val EXTRA_DIRECCION = "extra_direccion"
        const val EXTRA_URI_IMAGEN = "extra_uri_imagen"
    }
}
