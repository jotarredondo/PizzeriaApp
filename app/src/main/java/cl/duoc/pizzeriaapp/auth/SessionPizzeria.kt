package cl.duoc.pizzeriaapp.auth

/**
 * Sesión local para la demostración EFT.
 *
 * No persiste al cerrar el proceso de la aplicación.
 * El usuario debe autenticarse nuevamente.
 */
object SesionPizzeria {

    @Volatile
    var autenticada: Boolean = false
        private set

    fun iniciar() {
        autenticada = true
    }

    fun cerrar() {
        autenticada = false
    }
}
