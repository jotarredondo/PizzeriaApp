package cl.duoc.pizzeriaapp.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.wifi.WifiManager

class WifiEstadoReceiver(
    private val onCambio: (String) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        if (
            intent.action !=
            WifiManager.WIFI_STATE_CHANGED_ACTION
        ) return

        val estado = intent.getIntExtra(
            WifiManager.EXTRA_WIFI_STATE,
            WifiManager.WIFI_STATE_UNKNOWN
        )

        when (estado) {
            WifiManager.WIFI_STATE_ENABLED -> {
                onCambio(
                    "Wi-Fi activado. Puedes verificar la conexión."
                )
            }

            WifiManager.WIFI_STATE_DISABLED -> {
                onCambio(
                    "Wi-Fi desactivado."
                )
            }
        }
    }
}
