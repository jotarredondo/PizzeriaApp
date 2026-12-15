package cl.duoc.pizzeriaapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

import cl.duoc.pizzeriaapp.auth.LocalAuthRepository
import cl.duoc.pizzeriaapp.auth.SesionPizzeria
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Estado de la autenticación.
 */
data class AuthUiState(
    val cuentaCreada: Boolean = false,
    val autenticado: Boolean = false,
    val cargando: Boolean = false,
    val error: String? = null,
    val codigoRecuperacion: String? = null
)

/**
 * Gestiona la autenticación sin incluir
 * lógica de negocio en las pantallas Compose.
 */
class AuthViewModel(
    private val repository: LocalAuthRepository
) : ViewModel() {

    private val _estado = MutableLiveData(
        AuthUiState(
            cuentaCreada = repository.existeCuenta()
        )
    )

    val estado: LiveData<AuthUiState> = _estado

    private fun actualizar(
        cambio: (AuthUiState) -> AuthUiState
    ) {
        val actual = _estado.value ?: AuthUiState()
        _estado.value = cambio(actual)
    }

    /**
     * Registrar la cuenta inicial del administrador.
     */
    fun registrarAdministrador(
        correo: String,
        contrasena: String
    ) {
        if (_estado.value?.cargando == true) return

        actualizar {
            it.copy(
                cargando = true,
                error = null,
                codigoRecuperacion = null
            )
        }

        viewModelScope.launch {
            try {
                val codigo = withContext(Dispatchers.IO) {
                    repository.registrarAdministrador(
                        correo,
                        contrasena
                    )
                }

                actualizar {
                    it.copy(
                        cuentaCreada = true,
                        autenticado = false,
                        cargando = false,
                        error = null,
                        codigoRecuperacion = codigo
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: IllegalArgumentException) {
                actualizar {
                    it.copy(
                        cargando = false,
                        error = e.message
                    )
                }

            } catch (e: IllegalStateException) {
                actualizar {
                    it.copy(
                        cargando = false,
                        error = e.message
                    )
                }

            } catch (e: Exception) {
                actualizar {
                    it.copy(
                        cargando = false,
                        error = "No se pudo crear la cuenta."
                    )
                }
            }
        }
    }

    /**
     * Validar las credenciales del usuario.
     */
    fun iniciarSesion(
        correo: String,
        contrasena: String
    ) {
        if (_estado.value?.cargando == true) return

        actualizar {
            it.copy(
                cargando = true,
                error = null
            )
        }

        viewModelScope.launch {
            try {
                val valido = withContext(Dispatchers.IO) {
                    repository.iniciarSesion(
                        correo,
                        contrasena
                    )
                }

                if (valido) {
                    SesionPizzeria.iniciar()
                } else {
                    SesionPizzeria.cerrar()
                }

                actualizar {
                    it.copy(
                        autenticado = valido,
                        cargando = false,
                        error = if (valido) {
                            null
                        } else {
                            "Correo o contraseña incorrectos."
                        }
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                actualizar {
                    it.copy(
                        autenticado = false,
                        cargando = false,
                        error = "No se pudo iniciar sesión."
                    )
                }
            }
        }
    }

    /**
     * Restablecer la contraseña utilizando
     * el código de recuperación.
     */
    fun recuperarContrasena(
        correo: String,
        codigo: String,
        nuevaContrasena: String
    ) {
        if (_estado.value?.cargando == true) return

        actualizar {
            it.copy(
                cargando = true,
                error = null,
                codigoRecuperacion = null
            )
        }

        viewModelScope.launch {
            try {
                val nuevoCodigo = withContext(Dispatchers.IO) {
                    repository.restablecerConCodigo(
                        correo,
                        codigo,
                        nuevaContrasena
                    )
                }

                actualizar {
                    it.copy(
                        autenticado = false,
                        cargando = false,
                        codigoRecuperacion = nuevoCodigo,
                        error = if (nuevoCodigo == null) {
                            "No se pudo recuperar la cuenta. " +
                                    "Verifica los datos ingresados."
                        } else {
                            null
                        }
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                actualizar {
                    it.copy(
                        cargando = false,
                        error = "Ocurrió un error al recuperar la cuenta."
                    )
                }
            }
        }
    }

    /**
     * Limpiar el código después de que el
     * usuario confirme haberlo guardado.
     */
    fun consumirCodigoRecuperacion() {
        actualizar {
            it.copy(codigoRecuperacion = null)
        }
    }

    fun limpiarError() {
        actualizar {
            it.copy(error = null)
        }
    }


    fun cerrarSesion() {
        SesionPizzeria.cerrar()
        actualizar {
            it.copy(
                autenticado = false,
                error = null,
                codigoRecuperacion = null
            )
        }
    }

    companion object {

        val Factory: ViewModelProvider.Factory =
            viewModelFactory {

                initializer {

                    val application = this[
                        ViewModelProvider.AndroidViewModelFactory
                            .APPLICATION_KEY
                    ] ?: error(
                        "No se encontró el contexto de la aplicación."
                    )

                    AuthViewModel(
                        LocalAuthRepository(application)
                    )
                }
            }
    }
}
