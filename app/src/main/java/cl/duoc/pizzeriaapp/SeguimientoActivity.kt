package cl.duoc.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

import cl.duoc.pizzeriaapp.ui.components.IndicadorProgreso
import cl.duoc.pizzeriaapp.ui.screens.ListadoPedidosScreen
import cl.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme

import android.Manifest
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.wifi.WifiManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import cl.duoc.pizzeriaapp.data.PedidoResumen
import cl.duoc.pizzeriaapp.receivers.WifiEstadoReceiver
import cl.duoc.pizzeriaapp.services.NotificacionPedidoService
import cl.duoc.pizzeriaapp.auth.SesionPizzeria
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.dp
import cl.duoc.pizzeriaapp.providers.PedidosContentProvider
import android.content.ClipData
import android.content.ContentUris

@OptIn(ExperimentalMaterial3Api::class)
class SeguimientoActivity : ComponentActivity() {

    /**
     * Redirige a MainActivity cuando
     * no existe una sesión autenticada.
     */
    private fun regresarAlLogin() {
        val intentLogin = Intent(
            this,
            MainActivity::class.java
        ).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
        }
        startActivity(intentLogin)
        finish()
    }

    override fun onResume() {
        super.onResume()
        // Verificar nuevamente al regresar
        // desde segundo plano.
        if (!SesionPizzeria.autenticada) {
            regresarAlLogin()
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!SesionPizzeria.autenticada) {
            regresarAlLogin()
            return
        }

        val pedidoEnlaceId = intent.getIntExtra(
            "pedido_enlace_id",
            -1
        )

        setContent {
            PizzeriaAppTheme {

                val registroViewModel: RegistroViewModel = viewModel(
                    factory = RegistroViewModel.Factory
                )

                val pedidos by registroViewModel.pedidos.observeAsState(
                    emptyList()
                )

                val cargando by registroViewModel.cargando.observeAsState(
                    false
                )

                val mensajeCarga by registroViewModel.mensajeCarga.observeAsState(
                    "Procesando..."
                )

                val error by registroViewModel.error.observeAsState()

                val avisoPedido by registroViewModel.avisoPedido.observeAsState()

                // Iniciar el Service únicamente después
                // de confirmar el nuevo estado del pedido.
                val iniciarAviso: (PedidoResumen) -> Unit = { pedido ->

                    val intent = Intent(
                        this@SeguimientoActivity,
                        NotificacionPedidoService::class.java
                    ).apply {
                        putExtra(
                            NotificacionPedidoService.EXTRA_ID_PEDIDO,
                            pedido.idPedido
                        )

                        putExtra(
                            NotificacionPedidoService.EXTRA_CANTIDAD,
                            pedido.cantidad
                        )

                        putExtra(
                            NotificacionPedidoService.EXTRA_ESTADO,
                            pedido.estado.name
                        )
                    }

                    try {
                        ContextCompat.startForegroundService(
                            this@SeguimientoActivity,
                            intent
                        )
                    } catch (e: RuntimeException) {
                        Toast.makeText(
                            this@SeguimientoActivity,
                            "No se pudo iniciar la notificación.",
                            Toast.LENGTH_LONG
                        ).show()
                    } finally {
                        registroViewModel.consumirAvisoPedido()
                    }
                }

                // Solicitar permiso únicamente cuando
                // exista una notificación pendiente.
                val permisoLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { concedido ->

                    val pendiente =
                        registroViewModel.avisoPedido.value

                    if (pendiente != null) {
                        if (concedido) {
                            iniciarAviso(pendiente)
                        } else {
                            Toast.makeText(
                                this@SeguimientoActivity,
                                "Activa las notificaciones para recibir avisos.",
                                Toast.LENGTH_LONG
                            ).show()

                            registroViewModel.consumirAvisoPedido()
                        }
                    }
                }

                LaunchedEffect(Unit) {
                    registroViewModel.cargarPedidos()
                }


                var mensajeWifi by remember {
                    mutableStateOf("Wi-Fi: esperando cambios de estado.")
                }

                var resultadoProvider by remember {
                    mutableStateOf("ContentProvider: sin consultar.")
                }

                val wifiReceiver = remember {
                    WifiEstadoReceiver { mensaje ->
                        mensajeWifi = mensaje
                    }
                }

                DisposableEffect(wifiReceiver) {

                    val filtro = IntentFilter(
                        WifiManager.WIFI_STATE_CHANGED_ACTION
                    )

                    ContextCompat.registerReceiver(
                        this@SeguimientoActivity,
                        wifiReceiver,
                        filtro,
                        ContextCompat.RECEIVER_EXPORTED
                    )

                    onDispose {
                        unregisterReceiver(wifiReceiver)
                    }
                }

                // Observar los eventos del ViewModel.
                LaunchedEffect(avisoPedido) {

                    val pendiente =
                        avisoPedido ?: return@LaunchedEffect

                    val permisoConcedido =
                        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                                ContextCompat.checkSelfPermission(
                                    this@SeguimientoActivity,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED

                    if (permisoConcedido) {
                        iniciarAviso(pendiente)
                    } else {
                        permisoLauncher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    }
                }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text("PizzeriaApp")
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { finish() }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowBack,
                                        contentDescription = "Volver"
                                    )
                                }
                            }
                        )
                    }

                ) { innerPadding ->

                    Column(
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        Text(
                            text = mensajeWifi,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )


                        if (pedidoEnlaceId > 0) {

                            val pedidoEncontrado = pedidos.firstOrNull {
                                it.idPedido == pedidoEnlaceId
                            }

                            Text(
                                text = if (pedidoEncontrado != null) {
                                    "Enlace externo: Pedido #$pedidoEnlaceId\n" +
                                            "Estado: ${pedidoEncontrado.estado.descripcion}"
                                } else {
                                    "Pedido #$pedidoEnlaceId no disponible " +
                                            "en esta sesión."
                                },
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        Button(
                            onClick = {
                                resultadoProvider = try {

                                    val cursor = contentResolver.query(
                                        PedidosContentProvider.CONTENT_URI,
                                        arrayOf("_id", "cliente", "estado"),
                                        null,
                                        null,
                                        null
                                    )

                                    if (cursor == null) {
                                        "Error: el ContentProvider no devolvió datos."
                                    } else {
                                        cursor.use {
                                            val total = it.count

                                            if (it.moveToFirst()) {

                                                val id = it.getInt(
                                                    it.getColumnIndexOrThrow("_id")
                                                )

                                                val cliente = it.getString(
                                                    it.getColumnIndexOrThrow("cliente")
                                                )

                                                val estado = it.getString(
                                                    it.getColumnIndexOrThrow("estado")
                                                )

                                                "ContentProvider OK: $total pedido(s).\n" +
                                                        "Pedido #$id - $cliente - $estado"

                                            } else {
                                                "ContentProvider OK: 0 pedidos registrados."
                                            }
                                        }
                                    }

                                } catch (e: Exception) {
                                    "Error ContentProvider: ${e.message}"
                                }
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text("Verificar ContentProvider")
                        }

                        Text(
                            text = resultadoProvider,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )

                        ListadoPedidosScreen(
                            pedidos = pedidos,
                            cargando = cargando,
                            error = error,
                            onActualizar =
                                registroViewModel::avanzarEstadoPedido,
                            onCancelar =
                                registroViewModel::cancelarPedido,
                            onAsignarRepartidor =
                                registroViewModel::asignarRepartidor,
                            onCompartir = { pedido ->
                                val mensaje = """
                                    PizzeriaApp - Resumen del pedido
                            
                                    Pedido #${pedido.idPedido}
                                    Cliente: ${pedido.nombreCliente}
                                    Estado: ${pedido.estado.descripcion}
                                    Cantidad: ${pedido.cantidad}
                                    Total: ${pedido.total}
                                """.trimIndent()

                                // URI específica del pedido seleccionado.
                                val uriPedido = ContentUris.withAppendedId(
                                    PedidosContentProvider.CONTENT_URI,
                                    pedido.idPedido.toLong()
                                )

                                val intentCompartir = Intent(
                                    Intent.ACTION_SEND
                                ).apply {

                                    type = "text/plain"

                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        mensaje
                                    )

                                    // Adjuntar la URI del ContentProvider.
                                    clipData = ClipData.newUri(
                                        contentResolver,
                                        "Pedido #${pedido.idPedido}",
                                        uriPedido
                                    )

                                    // Conceder acceso temporal de solo lectura.
                                    addFlags(
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    )
                                }

                                startActivity(
                                    Intent.createChooser(
                                        intentCompartir,
                                        "Compartir pedido con"
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )

                    }
                }

                if (cargando) {
                    IndicadorProgreso(
                        mensaje = mensajeCarga
                    )
                }
            }
        }
    }
}
