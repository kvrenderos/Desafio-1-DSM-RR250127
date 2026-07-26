package com.example.guia4

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.text.TextUtils
import android.util.Patterns
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

class RegisterActivity : AppCompatActivity() {

    private lateinit var campoNombre: EditText
    private lateinit var campoCorreo: EditText
    private lateinit var campoTelefono: EditText
    private lateinit var campoFechaNacimiento: EditText
    private lateinit var campoDireccion: EditText
    private lateinit var textoEstadoCamara: TextView
    private lateinit var imagenPerfil: ImageView
    private var uriImagenSeleccionada: Uri? = null

    private val lanzadorCamara = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == RESULT_OK && resultado.data != null) {
            val extras = resultado.data?.extras
            val mapaBitsImagen = extras?.get("data") as? Bitmap
            mapaBitsImagen?.let {
                imagenPerfil.setImageBitmap(it)
                textoEstadoCamara.text = getString(R.string.photo_selected)
                textoEstadoCamara.setBackgroundResource(R.drawable.status_success)
            }
        }
    }

    private val lanzadorGaleria = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            uriImagenSeleccionada = it
            imagenPerfil.setImageURI(it)
            textoEstadoCamara.text = getString(R.string.photo_selected)
            textoEstadoCamara.setBackgroundResource(R.drawable.status_success)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        campoNombre = findViewById(R.id.edtFullName)
        campoCorreo = findViewById(R.id.edtEmail)
        campoTelefono = findViewById(R.id.edtPhone)
        campoFechaNacimiento = findViewById(R.id.edtBirthDate)
        campoDireccion = findViewById(R.id.edtAddress)
        textoEstadoCamara = findViewById(R.id.txtCameraStatus)
        imagenPerfil = findViewById(R.id.imgProfile)
        val botonTomarFoto = findViewById<TextView>(R.id.btnTakePhoto)
        val botonGuardar = findViewById<TextView>(R.id.btnSave)

        botonTomarFoto.setOnClickListener { mostrarOpcionesFoto() }
        botonGuardar.setOnClickListener { guardarPerfil() }
    }

    private fun mostrarOpcionesFoto() {
        val opciones = arrayOf(getString(R.string.option_camera), getString(R.string.option_gallery))
        AlertDialog.Builder(this)
            .setTitle(R.string.select_photo_title)
            .setItems(opciones) { _, cual ->
                if (cual == 0) {
                    verificarPermisoCamara()
                } else {
                    lanzadorGaleria.launch("image/*")
                }
            }
            .show()
    }

    private fun verificarPermisoCamara() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            actualizarEstadoCamara(true)
            abrirCamara()
        } else {
            solicitarPermisoCamara()
        }
    }

    private fun abrirCamara() {
        val intentoCamara = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intentoCamara.resolveActivity(packageManager) != null) {
            lanzadorCamara.launch(intentoCamara)
        }
    }

    private fun solicitarPermisoCamara() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA)) {
            AlertDialog.Builder(this)
                .setTitle(R.string.camera_permission_title)
                .setMessage(R.string.camera_permission_reason)
                .setPositiveButton(R.string.accept) { _, _ -> lanzarSolicitudPermiso() }
                .setNegativeButton(R.string.cancel, null)
                .show()
        } else {
            lanzarSolicitudPermiso()
        }
    }

    private fun lanzarSolicitudPermiso() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA),
            CODIGO_PERMISO_CAMARA
        )
    }

    private fun actualizarEstadoCamara(concedido: Boolean) {
        if (concedido) {
            textoEstadoCamara.text = getString(R.string.camera_permission_granted)
            textoEstadoCamara.setBackgroundResource(R.drawable.status_success)
            textoEstadoCamara.setTextColor(ContextCompat.getColor(this, R.color.profile_primary))
        } else {
            textoEstadoCamara.text = getString(R.string.camera_permission_denied)
            textoEstadoCamara.setBackgroundResource(R.drawable.status_error)
            textoEstadoCamara.setTextColor(ContextCompat.getColor(this, android.R.color.white))
        }
    }

    private fun guardarPerfil() {
        val nombre = campoNombre.text.toString().trim()
        val correo = campoCorreo.text.toString().trim()
        val telefono = campoTelefono.text.toString().trim()
        val fechaNacimiento = campoFechaNacimiento.text.toString().trim()
        val direccion = campoDireccion.text.toString().trim()

        var valido = true
        if (TextUtils.isEmpty(nombre)) {
            campoNombre.error = getString(R.string.required_field)
            valido = false
        }
        if (TextUtils.isEmpty(correo) || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            campoCorreo.error = getString(R.string.invalid_email)
            valido = false
        }
        if (!telefono.matches("^[0-9]{8,15}$".toRegex())) {
            campoTelefono.error = getString(R.string.invalid_phone)
            valido = false
        }
        if (!esFechaValida(fechaNacimiento)) {
            campoFechaNacimiento.error = getString(R.string.invalid_date)
            valido = false
        }
        if (TextUtils.isEmpty(direccion)) {
            campoDireccion.error = getString(R.string.required_field)
            valido = false
        }

        if (!valido) {
            Toast.makeText(this, R.string.correct_form_errors, Toast.LENGTH_SHORT).show()
            return
        }

        val intento = Intent(this, SummaryActivity::class.java).apply {
            putExtra(SummaryActivity.EXTRA_NOMBRE, nombre)
            putExtra(SummaryActivity.EXTRA_CORREO, correo)
            putExtra(SummaryActivity.EXTRA_TELEFONO, telefono)
            putExtra(SummaryActivity.EXTRA_FECHA_NACIMIENTO, fechaNacimiento)
            putExtra(SummaryActivity.EXTRA_DIRECCION, direccion)
            uriImagenSeleccionada?.let {
                putExtra(SummaryActivity.EXTRA_URI_IMAGEN, it.toString())
            }
        }
        startActivity(intento)
    }

    private fun esFechaValida(valor: String): Boolean {
        if (!valor.matches("^\\d{2}/\\d{2}/\\d{4}$".toRegex())) {
            return false
        }

        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        formato.isLenient = false
        return try {
            formato.parse(valor)
            true
        } catch (e: ParseException) {
            false
        }
    }

    override fun onRequestPermissionsResult(
        codigoSolicitud: Int,
        permisos: Array<String>,
        resultados: IntArray
    ) {
        super.onRequestPermissionsResult(codigoSolicitud, permisos, resultados)
        if (codigoSolicitud == CODIGO_PERMISO_CAMARA) {
            if (resultados.isNotEmpty() && resultados[0] == PackageManager.PERMISSION_GRANTED) {
                actualizarEstadoCamara(true)
                abrirCamara()
            } else {
                actualizarEstadoCamara(false)
            }
        }
    }

    companion object {
        private const val CODIGO_PERMISO_CAMARA = 201
    }
}
