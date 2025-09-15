package com.claseappsmoviles.ejercicioemergencia

import android.Manifest
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private val REQUEST_CALL = 1
    private var numeroPendiente: String? = null

    private val contactos = listOf(
        "Ambulancia" to "3011111111",
        "Policía" to "3022222222",
        "Bomberos" to "3033333333",
        "Hospital" to "3044444444",
        "Salud Mental" to "3055555555",
        "Defensa Civil" to "3066666666",
        "Cruz Roja" to "3077777777",
        "Adulto Mayor" to "3088888888",
        "Emergencia Gas" to "3099999999",
        "Accidente en la vía" to "3100000000",
        "Joseph" to "3111111111",
        "Hijo" to "3122222222"
    )

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("registro_llamadas", MODE_PRIVATE)

        val buttonIds = listOf(
            R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8,
            R.id.btn9, R.id.btn10, R.id.btn11, R.id.btn12
        )

        // Configurar los botones con sus contactos
        buttonIds.forEachIndexed { index, id ->
            findViewById<ImageButton>(id).setOnClickListener {
                val (nombre, numero) = contactos[index]
                guardarEnRegistro("$nombre - $numero")
                llamar(numero)
            }
        }

        // Botón para mostrar el registro
        findViewById<Button>(R.id.btnRegistroLlamadas).setOnClickListener {
            mostrarRegistro()
        }
    }

    private fun guardarEnRegistro(contacto: String) {
        val registros = prefs.getStringSet("llamadas", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        registros.add(contacto)
        prefs.edit().putStringSet("llamadas", registros).apply()
    }

    private fun mostrarRegistro() {
        val registros = prefs.getStringSet("llamadas", mutableSetOf()) ?: mutableSetOf()
        val mensaje = if (registros.isEmpty()) {
            "No hay llamadas registradas"
        } else {
            registros.joinToString("\n")
        }

        AlertDialog.Builder(this)
            .setTitle("Registro de llamadas")
            .setMessage(mensaje)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun llamar(numero: String) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            != PackageManager.PERMISSION_GRANTED
        ) {

            numeroPendiente = numero
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CALL_PHONE), REQUEST_CALL)
        } else {

            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$numero"))
            startActivity(intent)
        }
    }

    // Manejo del resultado del permiso
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CALL && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            numeroPendiente?.let { llamar(it) }
        }
    }
}
