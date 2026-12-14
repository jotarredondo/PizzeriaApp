# PizzeriaApp 🍕

Aplicación móvil de gestión de clientes y pedidos de una pizzería, desarrollada en **Kotlin** con **Jetpack Compose** y **Material Design 3**.

Proyecto académico de **Desarrollo de Aplicaciones Móviles I (PMY2201) — Duoc UC**, actualizado para la **Sumativa 3, Semana 8: Aplicando Android UI**.

## Funcionalidades

- **Inicio:** logotipo, resumen de clientes y pedidos, y accesos a Clientes, Pedidos y Repartidores / Seguimiento.
- **Clientes:** registro de clientes con nombre y teléfono obligatorios; dirección y correo opcionales.
- **Pedidos:** registro de pedidos de pizza con cantidad entre 1 y 100 y validaciones visuales en tiempo real.
- **Productos:** consulta del catálogo y visualización de un pedido de demostración.
- **Seguimiento:** listado dinámico con `LazyColumn`, identificación del cliente, cantidad, total y estado; permite avanzar, cancelar y compartir pedidos.
- **Notificaciones locales:** avisos al cambiar el pedido a **En camino** o **Entregado**.

El flujo de estados implementado es:

`Pendiente → En preparación → Listo → En camino → Entregado`

Los pedidos también pueden pasar a **Cancelado**, según las reglas del repositorio. Los estados finales no permiten avanzar nuevamente.

## Componentes Android de la Semana 8

| Componente | Implementación |
| --- | --- |
| **Activity** | `MainActivity` para la navegación principal y `SeguimientoActivity` para la gestión de estados. |
| **Service** | `NotificacionPedidoService`: foreground service de duración breve (`shortService`) para emitir notificaciones locales. |
| **ContentProvider** | `PedidosContentProvider`: consultas de pedidos mediante `ContentResolver`, con acceso protegido. |
| **BroadcastReceiver** | `WifiEstadoReceiver`: escucha cambios de estado de Wi-Fi mediante registro dinámico e `IntentFilter`. |
| **Intent explícito** | Navegación de Inicio hacia `SeguimientoActivity`. |
| **Intent implícito** | `ACTION_SEND` para compartir los datos de un pedido con otras aplicaciones. |
| **Intent Filter externo** | Recepción de enlaces con el esquema `pizzeriaapp://pedido/{id}`. |

### ContentProvider y permisos

El proveedor expone una interfaz de **solo lectura**:

- Todos los pedidos: `content://cl.duoc.pizzeriaapp.pedidos/pedidos`
- Un pedido: `content://cl.duoc.pizzeriaapp.pedidos/pedidos/1001`
- Columnas disponibles: `_id`, `cliente`, `estado`, `cantidad`, `total`.

El acceso está protegido por el permiso `cl.duoc.pizzeriaapp.permission.READ_PEDIDOS`, declarado con nivel `signature`. Al compartir un pedido se adjunta su URI mediante `ClipData` y se solicita un permiso temporal de lectura con `FLAG_GRANT_READ_URI_PERMISSION`.

**Validación realizada:** consulta interna correcta y rechazo (`SecurityException` / `Permission Denial`) para una consulta externa sin autorización. **Pendiente de comprobación adicional:** lectura de la URI desde una segunda aplicación que reciba el permiso temporal.

### Notificaciones y eventos del sistema

- El Service publica notificaciones **en el mismo dispositivo** donde se ejecuta PizzeriaApp, al alcanzar los estados `EN_CAMINO` y `ENTREGADO`.
- En Android 13 o superior se solicita el permiso `POST_NOTIFICATIONS` cuando corresponde.
- El BroadcastReceiver informa en Seguimiento cuando Wi-Fi se activa o desactiva.
- El receptor Wi-Fi funciona mientras está registrado en la Activity; no constituye una sincronización de pedidos con un servidor.

## Tecnologías

- Kotlin y Java 11 como compatibilidad de compilación del módulo.
- Android SDK: `minSdk 24`, `compileSdk 37`, `targetSdk 37`.
- Jetpack Compose y Material Design 3.
- Arquitectura **MVVM**, `ViewModel`, `LiveData` y corrutinas.
- Gradle Kotlin DSL y catálogo de versiones (`libs.versions.toml`).
- Pruebas unitarias con **JUnit 4**, reglas para `LiveData` y herramientas de prueba de corrutinas.

## Organización del proyecto

```text
PizzeriaApp/
├── app/                          # Aplicación Android e interfaz Compose
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/cl/duoc/pizzeriaapp/
│       │   ├── MainActivity.kt
│       │   ├── SeguimientoActivity.kt
│       │   ├── RegistroViewModel.kt
│       │   ├── MainViewModel.kt
│       │   ├── ConsultaViewModel.kt
│       │   ├── PizzeriaContainer.kt
│       │   ├── services/
│       │   ├── providers/
│       │   ├── receivers/
│       │   └── ui/
│       │       ├── screens/
│       │       ├── components/
│       │       └── theme/
│       └── res/drawable/logo_pizzeria.xml
├── data/                         # Modelos, repositorios y reglas de pedidos
├── utils/                        # Validaciones reutilizables
├── gradle/                       # Wrapper y catálogo de versiones
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

Los ViewModels consumen las interfaces del módulo `data`; `PizzeriaContainer` proporciona las instancias de repositorio utilizadas por las Activities.

## Requisitos y ejecución

1. Instalar **Android Studio** con el SDK de Android requerido y un JDK compatible con el Gradle/Android Gradle Plugin configurado.
2. Clonar el repositorio:

   ```bash
   git clone https://github.com/jotarredondo/PizzeriaApp.git
   ```

3. Abrir la carpeta `PizzeriaApp` en Android Studio y esperar la sincronización de Gradle.
4. Iniciar un emulador o conectar un dispositivo con **Android 7.0 (API 24)** o posterior.
5. Seleccionar la configuración **app** y ejecutar **Run**.
6. Para comprobar notificaciones en Android 13 o posterior, conceder el permiso cuando la aplicación lo solicite.

### Compilación desde terminal

En Windows, desde la raíz del proyecto:

```powershell
.\gradlew.bat :app:assembleDebug --console=plain
```

## Pruebas

Ejecutar las pruebas unitarias de los módulos `app` y `data`:

```powershell
.\gradlew.bat :app:testDebugUnitTest :data:testDebugUnitTest --console=plain
```

Las pruebas incluidas cubren, entre otros casos:

- Registro y deduplicación de clientes.
- Registro de pedidos y actualización del resumen.
- Validación de cantidades incorrectas.
- Listado, avance de estados y cancelación de pedidos.
- Bloqueo de transiciones cuando un pedido está cancelado o entregado.
- Integración de ViewModels con los repositorios y consulta de productos.

Informes generados por Gradle:

- `app/build/reports/tests/testDebugUnitTest/index.html`
- `data/build/reports/tests/testDebugUnitTest/index.html`

### Pruebas manuales relevantes

| Prueba | Resultado esperado |
| --- | --- |
| Registrar un cliente o pedido válido | Se actualiza el resumen y, en pedidos, el listado de Seguimiento. |
| Dejar nombre o teléfono vacío, o ingresar cantidad fuera de 1–100 | Se indica el error durante la edición y se deshabilita Registrar. |
| Avanzar pedido a En camino o Entregado | Se genera una notificación local; puede observarse tras enviar la app a segundo plano. |
| Activar/desactivar Wi-Fi | Cambia el mensaje mostrado por el BroadcastReceiver. |
| Pulsar Verificar ContentProvider | Se muestran datos consultados mediante `ContentResolver`. |
| Compartir pedido | Android abre el selector de aplicaciones con el texto del pedido. |
| Abrir un enlace externo de pedido | Se inicia Seguimiento y se muestra el pedido o un aviso si no está disponible. |
| Probar en diferentes tamaños de emulador | La interfaz debe conservar legibilidad, navegación y acceso a sus controles. |

### Prueba del Intent Filter mediante ADB

Con el emulador ejecutándose y la aplicación instalada:

```bash
adb shell am start -W -a android.intent.action.VIEW -d "pizzeriaapp://pedido/1001" -p cl.duoc.pizzeriaapp
```

Para probar un pedido inexistente, sustituir `1001` por `9990`. Si el proceso de la aplicación se reinició, puede ser necesario volver a registrar un pedido antes de probar un ID existente.

### Prueba de acceso restringido al ContentProvider

```bash
adb shell content query --uri "content://cl.duoc.pizzeriaapp.pedidos/pedidos/1001"
```

Una respuesta `Permission Denial` desde ADB sin autorización es **esperada**, ya que las consultas externas están protegidas.

## Limitaciones conocidas

- Los clientes y pedidos se guardan **en memoria** mediante los repositorios actuales: no persisten después de que Android finaliza el proceso de la aplicación.
- El Service genera **notificaciones locales de demostración**; no envía mensajes push a dispositivos de clientes reales.
- El acceso **Repartidores / Seguimiento** lleva al seguimiento de pedidos, no a un módulo independiente de administración de repartidores.
- La lectura externa autorizada del ContentProvider mediante otra aplicación no forma parte de las pruebas realizadas hasta ahora.

## Evidencias y entrega académica

Para la Sumativa 3 se preparan capturas de las pantallas principales, formularios y validaciones, Seguimiento, notificaciones del Service, cambios Wi-Fi recibidos por BroadcastReceiver, consultas del ContentProvider, Intents, resultados de pruebas y adaptación de interfaz a distintos tamaños.

Las imágenes pueden entregarse en una carpeta `Evidencias/` junto al proyecto comprimido para DUOC UC. No es necesario incorporar capturas personales ni datos reales de clientes al repositorio público.

---

**Repositorio:** https://github.com/jotarredondo/PizzeriaApp  
**Asignatura:** Desarrollo de Aplicaciones Móviles I (PMY2201)  
**Entrega:** Sumativa 3 — Semana 8
