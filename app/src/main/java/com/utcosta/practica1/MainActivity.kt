package com.utcosta.practica1

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.utcosta.practica1.databinding.ActivityMainBinding
import com.utcosta.practica1.domain.CalculadoraIncidencias
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var fotoUri: Uri? = null
    private var permisoPendiente: String? = null
    private var camaraDenegada = false
    private var ubicacionDenegada = false

    private val tomarFoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        if (exito) {
            fotoUri?.let { uri ->
                mostrarImagen(uri)
                binding.txtEstadoCamara.text = getString(R.string.camara_foto_ok)
            }
        } else {
            binding.txtEstadoCamara.text = getString(R.string.camara_cancelada)
        }
    }

    private val elegirFoto =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                mostrarImagen(uri)
                binding.txtEstadoCamara.text = getString(R.string.galeria_ok)
            } else {
                binding.txtEstadoCamara.text = getString(R.string.galeria_cancelada)
            }
        }

    private val pedirPermiso =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            val permiso = permisoPendiente
            permisoPendiente = null
            when (permiso) {
                Manifest.permission.CAMERA -> {
                    if (concedido) {
                        camaraDenegada = false
                        lanzarCamara()
                    } else {
                        camaraDenegada = true
                        mostrarRechazo(
                            nombreFuncion = getString(R.string.nombre_funcion_camara),
                            botonId = R.id.btnCamara,
                            estado = binding.txtEstadoCamara,
                            mensajeEstado = R.string.camara_denegada
                        )
                    }
                }

                Manifest.permission.ACCESS_FINE_LOCATION -> {
                    if (concedido) {
                        ubicacionDenegada = false
                        obtenerUbicacion()
                    } else {
                        ubicacionDenegada = true
                        mostrarRechazo(
                            nombreFuncion = getString(R.string.nombre_funcion_ubicacion),
                            botonId = R.id.btnUbicacion,
                            estado = binding.txtEstadoUbicacion,
                            mensajeEstado = R.string.ubicacion_denegada
                        )
                    }
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnCalcular.setOnClickListener { calcular() }
        binding.btnCamara.setOnClickListener { solicitarCamara() }
        binding.btnGaleria.setOnClickListener {
            elegirFoto.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        binding.btnUbicacion.setOnClickListener { solicitarUbicacion() }
        binding.btnAjustes.setOnClickListener { abrirAjustes() }
    }

    override fun onResume() {
        super.onResume()
        actualizarEstadoPermisos()
    }

    private fun calcular() {
        val nombre = binding.editNombre.text?.toString().orEmpty()
        val cantidad =
            CalculadoraIncidencias.parseCantidad(binding.editCantidad.text?.toString().orEmpty())
        val precio =
            CalculadoraIncidencias.parsePrecio(binding.editPrecio.text?.toString().orEmpty())

        binding.layoutNombre.error = null
        binding.layoutCantidad.error = null
        binding.layoutPrecio.error = null

        when {
            !CalculadoraIncidencias.validarNombreEquipo(nombre) -> {
                binding.layoutNombre.error = getString(R.string.error_nombre)
                binding.editNombre.requestFocus()
            }

            cantidad == null -> {
                binding.layoutCantidad.error = getString(R.string.error_cantidad)
                binding.editCantidad.requestFocus()
            }

            precio == null -> {
                binding.layoutPrecio.error = getString(R.string.error_precio)
                binding.editPrecio.requestFocus()
            }

            else -> {
                val totales = CalculadoraIncidencias.calcularTotal(cantidad, precio)
                binding.txtResultado.text = getString(
                    R.string.resultado_formato,
                    totales.subtotal,
                    totales.iva,
                    totales.total
                )
                ocultarTeclado()
            }
        }
    }

    private fun solicitarCamara() {
        if (tienePermiso(Manifest.permission.CAMERA)) {
            lanzarCamara()
        } else {
            permisoPendiente = Manifest.permission.CAMERA
            pedirPermiso.launch(Manifest.permission.CAMERA)
        }
    }

    private fun lanzarCamara() {
        try {
            val archivo = crearArchivoFoto()
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", archivo)
            fotoUri = uri
            tomarFoto.launch(uri)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                getString(R.string.error_camara, e.message ?: ""),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun crearArchivoFoto(): File {
        val directorio = File(getExternalFilesDir(null), "Pictures").apply { mkdirs() }
        val nombre = "incidencia_" +
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) + ".jpg"
        return File(directorio, nombre)
    }

    private fun solicitarUbicacion() {
        val concedido = tienePermiso(Manifest.permission.ACCESS_FINE_LOCATION) ||
            tienePermiso(Manifest.permission.ACCESS_COARSE_LOCATION)
        if (concedido) {
            obtenerUbicacion()
        } else {
            permisoPendiente = Manifest.permission.ACCESS_FINE_LOCATION
            pedirPermiso.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun obtenerUbicacion() {
        binding.txtUbicacion.visibility = View.VISIBLE
        binding.txtUbicacion.text = getString(R.string.ubicacion_buscando)
        try {
            val cliente = LocationServices.getFusedLocationProviderClient(this)
            cliente.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { ubicacion: Location? -> mostrarUbicacion(ubicacion) }
                .addOnFailureListener { error ->
                    binding.txtUbicacion.text =
                        getString(R.string.ubicacion_error, error.message ?: "")
                }
        } catch (e: SecurityException) {
            ubicacionDenegada = true
            mostrarRechazo(
                nombreFuncion = getString(R.string.nombre_funcion_ubicacion),
                botonId = R.id.btnUbicacion,
                estado = binding.txtEstadoUbicacion,
                mensajeEstado = R.string.ubicacion_denegada
            )
        }
    }

    private fun mostrarUbicacion(ubicacion: Location?) {
        binding.txtUbicacion.visibility = View.VISIBLE
        binding.txtUbicacion.text = if (ubicacion != null) {
            getString(R.string.ubicacion_ok, ubicacion.latitude, ubicacion.longitude)
        } else {
            getString(R.string.ubicacion_no_disponible)
        }
    }

    private fun mostrarImagen(uri: Uri) {
        binding.imagePreview.setImageURI(uri)
        binding.imagePreview.visibility = View.VISIBLE
        binding.txtSinImagen.visibility = View.GONE
    }

    private fun mostrarRechazo(
        nombreFuncion: String,
        botonId: Int,
        estado: TextView,
        mensajeEstado: Int
    ) {
        findViewById<View>(botonId).isEnabled = false
        estado.text = getString(mensajeEstado)
        AlertDialog.Builder(this)
            .setTitle(R.string.permiso_denegado_titulo)
            .setMessage(getString(R.string.permiso_denegado_msg, nombreFuncion))
            .setPositiveButton(R.string.ir_ajustes) { _, _ -> abrirAjustes() }
            .setNegativeButton(R.string.ahora_no, null)
            .show()
    }

    private fun actualizarEstadoPermisos() {
        val camaraOk = tienePermiso(Manifest.permission.CAMERA)
        if (camaraOk) camaraDenegada = false
        binding.btnCamara.isEnabled = camaraOk || !camaraDenegada
        binding.txtEstadoCamara.text = when {
            camaraOk -> getString(R.string.camara_lista)
            camaraDenegada -> getString(R.string.camara_denegada)
            else -> getString(R.string.camara_lista)
        }

        val ubicacionOk = tienePermiso(Manifest.permission.ACCESS_FINE_LOCATION) ||
            tienePermiso(Manifest.permission.ACCESS_COARSE_LOCATION)
        if (ubicacionOk) ubicacionDenegada = false
        binding.btnUbicacion.isEnabled = ubicacionOk || !ubicacionDenegada
        binding.txtEstadoUbicacion.text = when {
            ubicacionOk -> getString(R.string.ubicacion_lista)
            ubicacionDenegada -> getString(R.string.ubicacion_denegada)
            else -> getString(R.string.ubicacion_lista)
        }
    }

    private fun tienePermiso(permiso: String): Boolean =
        ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED

    private fun abrirAjustes() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null)
        )
        startActivity(intent)
    }

    private fun ocultarTeclado() {
        val servicio = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        servicio.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }
}
