
package cl.duoc.pizzeriaapp.auth

import android.content.Context
import android.content.SharedPreferences
import android.content.pm.ApplicationInfo
import android.util.Log
import android.util.Base64
import android.util.Patterns
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Repositorio de autenticación local para la EFT.
 *
 * Almacena verificadores de contraseñas, nunca contraseñas
 * en texto plano.
 *
 * No sustituye un servicio de autenticación con servidor.
 */
class LocalAuthRepository(context: Context) {

    private val preferencias = context.applicationContext
        .getSharedPreferences(
            "pizzeria_auth_eft",
            Context.MODE_PRIVATE
        )

    private val generadorSeguro = SecureRandom()
    private val modoDemostracion = (context.applicationInfo.flags and
                ApplicationInfo.FLAG_DEBUGGABLE) != 0
    private val CODIGO_RECUPERACION_EFT = "PIZZERIA-EFT-2026"

    companion object {
        private const val KEY_CORREO = "correo_admin"
        private const val ITERACIONES = 180_000
        private const val LONGITUD_HASH = 256
    }

    fun existeCuenta(): Boolean {
        return preferencias.contains(KEY_CORREO)
    }

    /**
     * Registra la cuenta inicial de administrador.
     * Devuelve un código de recuperación que debe guardarse.
     */
    fun registrarAdministrador(
        correo: String,
        contrasena: String
    ): String {

        require(!existeCuenta()) {
            "Ya existe una cuenta de administrador."
        }

        val correoNormalizado = normalizarCorreo(correo)

        require(
            Patterns.EMAIL_ADDRESS.matcher(
                correoNormalizado
            ).matches()
        ) {
            "Ingresa un correo electrónico válido."
        }

        require(contrasena.length >= 8) {
            "La contraseña debe tener al menos 8 caracteres."
        }

        val codigoRecuperacion = generarCodigoRecuperacion()

        val credencial = prepararVerificador(contrasena)
        val recuperacion = prepararVerificador(
            codigoRecuperacion
        )

        val guardado = preferencias.edit()
            .putString(KEY_CORREO, correoNormalizado)
            .putString("clave_salt", credencial.first)
            .putString("clave_hash", credencial.second)
            .putString(
                "recuperacion_salt",
                recuperacion.first
            )
            .putString(
                "recuperacion_hash",
                recuperacion.second
            )
            .commit()

        check(guardado) {
            "No se pudo guardar la cuenta."
        }

        return codigoRecuperacion
    }

    /**
     * Valida las credenciales del administrador.
     */
    fun iniciarSesion(
        correo: String,
        contrasena: String
    ): Boolean {

        if (!existeCuenta()) return false

        val correoGuardado = preferencias.getString(
            KEY_CORREO,
            null
        ) ?: return false

        if (normalizarCorreo(correo) != correoGuardado) {
            return false
        }

        return verificar(
            contrasena,
            "clave"
        )
    }

    /**
     * Restablece la contraseña si el código coincide.
     *
     * Devuelve un nuevo código de recuperación
     * o null cuando los datos no son válidos.
     */
    fun restablecerConCodigo(
        correo: String,
        codigo: String,
        nuevaContrasena: String
    ): String? {

        val correoGuardado = preferencias.getString(
            KEY_CORREO,
            null
        ) ?: return null


        Log.d(
            "EFT_AUTH",
            "Correo coincide: ${normalizarCorreo(correo) == correoGuardado}"
        )

        Log.d(
            "EFT_AUTH",
            "Longitud contraseña válida: ${nuevaContrasena.length >= 8}"
        )

        if (normalizarCorreo(correo) != correoGuardado) {
            return null
        }

        if (nuevaContrasena.length < 8) {
            return null
        }

        val codigoValido = if (modoDemostracion) {

            // Validación simplificada para la EFT.
            codigo.trim() == CODIGO_RECUPERACION_EFT
        } else {
            // Validación del código almacenado.
            verificar(codigo.trim(), "recuperacion")
        }

        Log.d(
            "EFT_AUTH",
            "Modo demostración: $modoDemostracion"
        )

        Log.d(
            "EFT_AUTH",
            "Código aceptado por validación actual: $codigoValido"
        )

        if (!codigoValido) {
            return null
        }

        val nuevoCodigo = generarCodigoRecuperacion()

        val nuevaClave = prepararVerificador(
            nuevaContrasena
        )

        val nuevaRecuperacion = prepararVerificador(
            nuevoCodigo
        )

        val guardado = preferencias.edit()
            .putString("clave_salt", nuevaClave.first)
            .putString("clave_hash", nuevaClave.second)
            .putString(
                "recuperacion_salt",
                nuevaRecuperacion.first
            )
            .putString(
                "recuperacion_hash",
                nuevaRecuperacion.second
            )
            .commit()

        check(guardado) {
            "No se pudo actualizar la contraseña."
        }

        return nuevoCodigo
    }

    private fun normalizarCorreo(correo: String): String {
        return correo.trim().lowercase(Locale.ROOT)
    }

    private fun generarCodigoRecuperacion(): String {

        // Código fijo solo para pruebas de la EFT.
        if (modoDemostracion) {
            return CODIGO_RECUPERACION_EFT
        }

        // En versiones no Debug, generar un código aleatorio.
        val bytes = ByteArray(12)
        generadorSeguro.nextBytes(bytes)

        return Base64.encodeToString(
            bytes,
            Base64.URL_SAFE or
                    Base64.NO_WRAP or
                    Base64.NO_PADDING
        )
    }

    private fun prepararVerificador(
        valor: String
    ): Pair<String, String> {

        val salt = ByteArray(16)
        generadorSeguro.nextBytes(salt)

        val hash = derivarClave(valor, salt)

        return Pair(
            Base64.encodeToString(salt, Base64.NO_WRAP),
            Base64.encodeToString(hash, Base64.NO_WRAP)
        )
    }

    private fun verificar(
        valor: String,
        prefijo: String
    ): Boolean {

        val saltGuardado = preferencias.getString(
            "${prefijo}_salt",
            null
        ) ?: return false

        val hashGuardado = preferencias.getString(
            "${prefijo}_hash",
            null
        ) ?: return false

        return try {
            val salt = Base64.decode(
                saltGuardado,
                Base64.NO_WRAP
            )

            val hashEsperado = Base64.decode(
                hashGuardado,
                Base64.NO_WRAP
            )

            val hashIngresado = derivarClave(
                valor,
                salt
            )

            MessageDigest.isEqual(
                hashEsperado,
                hashIngresado
            )

        } catch (e: IllegalArgumentException) {
            false
        }
    }

    private fun derivarClave(
        valor: String,
        salt: ByteArray
    ): ByteArray {

        val especificacion = PBEKeySpec(
            valor.toCharArray(),
            salt,
            ITERACIONES,
            LONGITUD_HASH
        )

        return try {
            SecretKeyFactory.getInstance(
                "PBKDF2WithHmacSHA1"
            ).generateSecret(especificacion).encoded
        } finally {
            especificacion.clearPassword()
        }
    }
}
