package cl.duoc.pizzeriaapp.services

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper

import cl.duoc.pizzeriaapp.SeguimientoActivity
import cl.duoc.pizzeriaapp.data.models.EstadoPedido

class NotificacionPedidoService : Service() {

    companion object {
        const val EXTRA_ID_PEDIDO = "id_pedido"
        const val EXTRA_ESTADO = "estado_pedido"

        private const val CANAL_SERVICIO = "servicio_pedidos"
        private const val CANAL_AVISOS = "avisos_pedidos"

        const val EXTRA_CANTIDAD = "cantidad_pizzas"

        private const val CANAL_PROMOCIONES = "promociones_pizzeria"
        private const val ID_SERVICIO = 7000
    }

    private val handler = Handler(Looper.getMainLooper())

    private val notificaciones by lazy {
        getSystemService(NotificationManager::class.java)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            notificaciones.createNotificationChannel(
                NotificationChannel(
                    CANAL_SERVICIO,
                    "Procesamiento de pedidos",
                    NotificationManager.IMPORTANCE_LOW
                )
            )

            notificaciones.createNotificationChannel(
                NotificationChannel(
                    CANAL_AVISOS,
                    "Estados de pedidos",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )

            notificaciones.createNotificationChannel(
                NotificationChannel(
                    CANAL_PROMOCIONES,
                    "Promociones de PizzeriaApp",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        val idPedido = intent?.getIntExtra(
            EXTRA_ID_PEDIDO, -1
        ) ?: -1

        val estado = intent?.getStringExtra(EXTRA_ESTADO)

        val cantidad = intent?.getIntExtra(
            EXTRA_CANTIDAD, 0
        ) ?: 0

        val promocionAplicada =
            estado == EstadoPedido.EN_CAMINO.name &&
                    cantidad > 3

        val mensaje = when (estado) {
            EstadoPedido.EN_CAMINO.name ->
                "Tu pedido está en camino."

            EstadoPedido.ENTREGADO.name ->
                "Tu pedido ha sido entregado."

            else -> null
        }

        if (idPedido <= 0 || mensaje == null) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        // Mantener el servicio activo durante la operación.
        startForeground(
            ID_SERVICIO,
            crearNotificacion(
                CANAL_SERVICIO,
                "PizzeriaApp",
                "Preparando aviso del pedido #$idPedido",
                idPedido,
                true
            )
        )

        // Simulación breve de procesamiento en segundo plano.
        handler.postDelayed({

            val permisoConcedido =
                Build.VERSION.SDK_INT < 33 ||
                        checkSelfPermission(
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED


            if (permisoConcedido) {

                // Notificación automática del estado del pedido.
                notificaciones.notify(
                    10000 + idPedido,
                    crearNotificacion(
                        CANAL_AVISOS,
                        "Pedido #$idPedido",
                        mensaje,
                        idPedido,
                        false
                    )
                )

                // EFT: notificación promocional automática.
                if (promocionAplicada) {

                    notificaciones.notify(
                        20000 + idPedido,
                        crearNotificacion(
                            CANAL_PROMOCIONES,
                            "Promoción - Pedido #$idPedido",
                            "¡10 % de descuento aplicado " +
                                    "por comprar más de 3 pizzas!",
                            idPedido,
                            false
                        )
                    )
                }
            }

            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf(startId)

        }, 5000L)

        return START_NOT_STICKY
    }

    private fun crearNotificacion(
        canal: String,
        titulo: String,
        mensaje: String,
        idPedido: Int,
        permanente: Boolean
    ): Notification {

        val abrirSeguimiento = Intent(
            this,
            SeguimientoActivity::class.java
        )

        val pendingIntent = PendingIntent.getActivity(
            this,
            idPedido,
            abrirSeguimiento,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val builder =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(this, canal)
            } else {
                @Suppress("DEPRECATION")
                Notification.Builder(this)
            }

        return builder
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setContentIntent(pendingIntent)
            .setOngoing(permanente)
            .setAutoCancel(!permanente)
            .build()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
