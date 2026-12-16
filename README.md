# PizzeriaApp 🍕

Aplicación móvil nativa para la gestión de una pizzería, desarrollada con **Kotlin**, **Jetpack Compose** y **Material Design 3** en Android Studio.

**Asignatura:** Desarrollo de Aplicaciones Móviles I (PMY2201) — Duoc UC  
**Evaluación:** Evaluación Final Transversal (EFT), Semana 9  
**Repositorio:** https://github.com/jotarredondo/PizzeriaApp  
**Rama de entrega:** `eft-semana9`

## 1. Objetivo del proyecto

PizzeriaApp permite registrar clientes, gestionar pedidos personalizados de pizzas, coordinar repartidores y realizar seguimiento de las entregas. Incorpora acceso administrativo, historial de eventos, notificaciones locales y una consulta de solo lectura para clientes.

La solución se implementó con el alcance de un **proyecto académico**: los datos de clientes y pedidos se mantienen en memoria durante la ejecución de la aplicación, sin servicios externos ni base de datos.

## 2. Funcionalidades implementadas

### Autenticación del administrador

- Creación de una **cuenta administrativa inicial** al abrir una instalación sin cuenta previa.
- Inicio de sesión con correo electrónico y contraseña.
- Validación de credenciales y mensajes de error ante intentos incorrectos.
- Recuperación de contraseña mediante un código de recuperación.
- Cierre de sesión y protección del acceso a las pantallas administrativas.
- Conservación local de las credenciales verificables mediante `SharedPreferences`, utilizando derivación PBKDF2 con sal; no se almacena la contraseña en texto plano.

### Gestión de clientes (CRUD)

- Registrar clientes con nombre, teléfono, dirección y correo.
- Consultar el listado de clientes.
- Editar datos de clientes existentes.
- Eliminar clientes sin pedidos asociados.
- Buscar por nombre, teléfono o correo.
- Validar campos obligatorios y evitar teléfonos duplicados.

### Gestión de pedidos (CRUD)

- Crear pedidos con pizza **Pepperoni, Margarita o Vegetariana**.
- Seleccionar ingredientes, tamaño (**Individual, Mediana o Familiar**), cantidad y preferencias de entrega.
- Calcular subtotal, descuentos e impuesto según las reglas del modelo.
- Consultar pedidos y buscar por ID, cliente o tipo de pizza.
- Editar y eliminar pedidos mientras permanecen en estado **Pendiente**.
- Mantener identificadores únicos para los nuevos pedidos.
- Aplicar un descuento por cantidad cuando el pedido supera las tres pizzas.

### Seguimiento y repartidores

- Flujo de estados: **Pendiente → En preparación → Listo → En camino → Entregado**.
- Cancelación de pedidos activos; los pedidos finalizados no admiten nuevas transiciones.
- Asignación o cambio de repartidor en pedidos no finalizados.
- Historial de eventos con **descripción, fecha y hora**: creación, edición, asignación de repartidor y cambios de estado.
- Búsqueda por ID, cliente, tipo de pizza o repartidor.
- Filtrado por estado y orden ascendente o descendente por ID.
- Visualización expandible del historial con animación.

### Notificaciones automáticas locales

La aplicación utiliza `NotificacionPedidoService` para emitir avisos en el dispositivo donde se ejecuta:

- **En camino:** aviso de que el pedido está en camino.
- **Entregado:** confirmación de entrega.
- **Promoción:** al pasar a *En camino*, un pedido de **más de tres pizzas** también genera un aviso del **10 % de descuento por cantidad**.

Las notificaciones se procesan con una breve demora de demostración. En Android 13 o superior se solicita el permiso correspondiente. **No son notificaciones push enviadas a otros dispositivos.**

### Consulta de pedidos para clientes

- Acceso desde **«Consultar mi pedido»**, sin iniciar sesión como administrador.
- Búsqueda mediante el **número de pedido y teléfono asociado**.
- Visualización de estado, detalles del pedido, repartidor e historial de eventos.
- Mensaje genérico cuando los datos ingresados no coinciden.
- Interfaz de **solo lectura**, sin permisos para modificar pedidos ni clientes.

Esta consulta opera únicamente sobre los pedidos disponibles en **la misma instalación** de la aplicación; no constituye autenticación de clientes ni seguimiento remoto entre dispositivos.

### Interfaz y manejo de errores

- Interfaz en Jetpack Compose con componentes de Material Design 3.
- Pantallas de **Inicio, Clientes, Pedidos y Seguimiento**, además de autenticación y consulta del cliente.
- Transiciones visuales `fadeIn`/`fadeOut` y presentación animada del historial.
- Formularios con validaciones, confirmaciones para eliminación y mensajes de error.
- Listados dinámicos utilizando `LazyColumn`.

## 3. Arquitectura y tecnologías

Se utiliza una organización basada en **MVVM** para separar interfaz, estado y reglas de negocio:

- **Vista:** pantallas y componentes con Jetpack Compose.
- **ViewModel:** `AuthViewModel`, `RegistroViewModel`, `MainViewModel` y `ConsultaViewModel`.
- **Datos:** interfaces `PizzeriaRepository` y `ProductoRepository`, implementaciones y modelos Kotlin.
- **Inyección simple de dependencias:** `PizzeriaContainer` suministra instancias de repositorios.
- **Programación reactiva:** `LiveData`, corrutinas y estados de Compose.
- **Estructuras de datos:** listas y mapas para productos, clientes, pedidos e historial.

**Tecnologías principales:**

- Kotlin, Android Studio y Gradle Kotlin DSL.
- Jetpack Compose y Material Design 3.
- ViewModel, LiveData y Kotlin Coroutines.
- JUnit 4 para pruebas unitarias.
- Android SDK: `minSdk 24`, `compileSdk 37`, `targetSdk 37`.
- Compatibilidad Java 11 y *core library desugaring* para APIs de fecha/hora.

### Componentes Android complementarios

Se conservan funcionalidades desarrolladas previamente en el proyecto:

| Componente | Uso |
| --- | --- |
| `MainActivity` | Acceso, autenticación y navegación principal. |
| `SeguimientoActivity` | Seguimiento y coordinación de pedidos. |
| `NotificacionPedidoService` | Servicio de duración breve para notificaciones locales. |
| `PedidosContentProvider` | Consulta protegida de información de pedidos. |
| `WifiEstadoReceiver` | Detección de cambios del estado del Wi-Fi mientras el receptor está registrado. |
| Intents | Navegación entre actividades y opción de compartir pedidos. |

El catálogo de productos y la demostración de pedidos de etapas anteriores permanecen en el código, pero la opción **Productos** se retiró del menú principal para concentrar la interfaz de la EFT en los flujos evaluados.

## 4. Estructura del repositorio

```text
PizzeriaApp/
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/cl/duoc/pizzeriaapp/
│           ├── MainActivity.kt
│           ├── SeguimientoActivity.kt
│           ├── AuthViewModel.kt
│           ├── RegistroViewModel.kt
│           ├── MainViewModel.kt
│           ├── ConsultaViewModel.kt
│           ├── PizzeriaContainer.kt
│           ├── auth/
│           ├── services/
│           ├── providers/
│           ├── receivers/
│           └── ui/
│               ├── screens/
│               ├── components/
│               └── theme/
├── data/
│   └── src/
│       ├── main/             # Modelos, repositorios y reglas de negocio
│       └── test/             # Pruebas unitarias de lógica de datos
├── utils/                    # Validaciones reutilizables
├── gradle/                   # Wrapper y catálogo de dependencias
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

## 5. Instalación y ejecución

1. Abrir **Android Studio** con un JDK y SDK compatibles con el proyecto.
2. Clonar directamente la rama de la EFT:

   ```bash
   git clone --branch eft-semana9 https://github.com/jotarredondo/PizzeriaApp.git
   ```

3. Abrir la carpeta `PizzeriaApp` y sincronizar Gradle.
4. Ejecutar la configuración **app** en un emulador o dispositivo con **Android 7.0 (API 24)** o superior.
5. En la primera ejecución sin una cuenta previa, registrar un administrador, guardar el código de recuperación e iniciar sesión.
6. Para probar las notificaciones en Android 13 o superior, conceder el permiso solicitado por la aplicación.

### Compilación y pruebas desde Windows

Desde la raíz del proyecto:

```powershell
.\gradlew.bat :data:test :app:assembleDebug --console=plain
```

Para ejecutar también las pruebas unitarias del módulo `app`:

```powershell
.\gradlew.bat :app:testDebugUnitTest :data:testDebugUnitTest --console=plain
```

La APK de depuración se genera normalmente en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

El archivo APK debe instalarse y comprobarse en el emulador o dispositivo antes de entregarlo.

## 6. Pruebas y validaciones

El archivo `data/src/test/java/cl/duoc/pizzeriaapp/data/RegistroPizzeriaTest.kt` incluye **24 pruebas unitarias**, que cubren, entre otros escenarios:

- Registro y actualización de clientes, detección de duplicados y restricciones de eliminación.
- Creación y modificación de pedidos personalizados.
- Eliminación de pedidos pendientes y conservación de IDs únicos.
- Transiciones de estado válidas e inválidas.
- Cancelación de pedidos y bloqueo de operaciones sobre pedidos finalizados.
- Asignación de repartidores y rechazo de entradas inválidas.
- Registro de eventos en el historial.
- Consulta de pedidos por ID y teléfono, incluyendo el rechazo de un teléfono incorrecto.

### Pruebas manuales recomendadas para la EFT

| Prueba | Resultado esperado |
| --- | --- |
| Registrar administrador e iniciar sesión | Acceso al panel administrativo. |
| Ingresar credenciales incorrectas | Mensaje de error y acceso denegado. |
| Recuperar contraseña | Cambio de contraseña mediante el código correspondiente. |
| Registrar, editar, buscar y eliminar un cliente sin pedidos | Operaciones CRUD y actualización del listado. |
| Crear un pedido personalizado, editarlo y consultar su resumen | Datos y total actualizados. |
| Asignar repartidor y avanzar estados | Estado e historial actualizados. |
| Buscar, ordenar y filtrar pedidos | Se muestran únicamente los resultados correspondientes. |
| Avanzar un pedido de cuatro pizzas a **En camino** | Aviso de estado y promoción local. |
| Avanzar un pedido a **Entregado** | Aviso de entrega. |
| Cerrar sesión y consultar con ID y teléfono correctos | El cliente ve el estado y el historial de su pedido. |
| Consultar con teléfono incorrecto | No se muestran datos del pedido. |
| Intentar una acción no permitida | La aplicación informa el error sin cerrar inesperadamente. |

## 7. Limitaciones y alcance académico

- **Persistencia:** los clientes, pedidos e historiales se almacenan en memoria; no sobreviven al cierre del proceso de Android. La cuenta administrativa, en cambio, sí conserva sus datos de autenticación localmente.
- **Acceso:** se admite una cuenta administrativa por instalación. La consulta del cliente usa ID de pedido y teléfono y está pensada como demostración local de solo lectura; no equivale a un sistema de identidad de producción.
- **Notificaciones:** se muestran en el mismo dispositivo, no en teléfonos remotos de los clientes.
- **Seguimiento:** las actualizaciones se reflejan en la interfaz de la instalación actual; no hay sincronización entre dispositivos ni seguimiento GPS.
- **Recuperación:** la compilación Debug utiliza un código fijo de demostración; las compilaciones no depurables generan un código aleatorio que debe guardarse. No se implementa recuperación por correo electrónico.
- **Datos:** para las pruebas y el video se deben usar datos ficticios, evitando incluir información personal real.

Estas decisiones delimitan el alcance de la EFT y permiten demostrar los flujos solicitados sin incorporar servicios externos no tratados en la asignatura.

## 8. Evidencia y entrega de la EFT

Según las instrucciones de la evaluación, la entrega incluye:

1. **Presentación grabada con Kaltura**, de **5 a 10 minutos**, demostrando autenticación, CRUD, seguimiento e historial, notificaciones, interfaz, animaciones y manejo de errores.
2. **Código fuente** del proyecto Android.
3. **APK funcional** de la aplicación.
4. **Archivo ZIP o RAR** con el código fuente y la APK.

Antes de empaquetar el proyecto, verificar que el código corresponde a la rama `eft-semana9`, que las pruebas se ejecutan correctamente y que la APK incluida es la misma versión presentada en el video.

---

**Proyecto:** PizzeriaApp  
**Asignatura:** Desarrollo de Aplicaciones Móviles I — PMY2201  
**Institución:** Duoc UC  
**Evaluación:** EFT — Semana 9
