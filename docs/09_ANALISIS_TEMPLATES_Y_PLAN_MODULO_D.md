# ReLoop · Análisis de los templates y solución propuesta para Joel

## 1. Alcance de este análisis

Se revisaron como referencias técnicas:

- `proyecto_final_ejemplo(1).zip`
- `proyecto_final_ejemplo_18112026.rar`
- el Hito 0 actual de ReLoop;
- `docs/01_PLAN_Y_RUTA.md`;
- `docs/02_CONTEXTO_COMUN.md`;
- `docs/06_MODULO_D_Solicitudes_QR_Pasaporte.md`;
- `docs/07_CONTRATO_API_AWS.md`;
- las cuatro pantallas del módulo D dentro de `referencia_v1/screens/`.

Los archivos comprimidos se trataron únicamente como ejemplos de arquitectura y funcionamiento. No se ejecutó código proveniente de ellos y no se copiaron sus carpetas `.gradle`, `build`, `.idea`, APK ni archivos generados.

Este documento plantea la solución. Todavía no implementa las pantallas D1–D4.

---

## 2. Conclusión principal

La solución correcta no es copiar el proyecto del profesor completo. La solución es reproducir su patrón arquitectónico dentro del contrato que ya dejó preparado el Hito 0 de ReLoop:

```text
Screen de Compose
    ↓ llama funciones y observa StateFlow
ViewModel propio de la pantalla
    ↓ ejecuta
Caso de uso
    ↓ depende de
Interfaz Repository del dominio
    ↓ Hilt selecciona
FakeRepository o RepositoryImpl remoto
    ↓ cuando se active la nube
Retrofit → API Gateway → Lambda → DynamoDB
```

Para Joel esto significa:

- cuatro carpetas independientes;
- un `UiState` y un `ViewModel` por pantalla;
- ninguna consulta directa desde Compose;
- ninguna llamada directa a Retrofit;
- ningún acceso directo al repositorio desde la pantalla;
- navegación mediante callbacks y rutas ya creadas;
- errores y éxitos mediante `UiEventBus` y Snackbar;
- datos primero desde Fake y luego desde AWS sin cambiar las pantallas.

---

## 3. Qué contiene cada template

### 3.1. ZIP: versión arquitectónica básica

El ZIP contiene 39 archivos Kotlin y muestra el patrón mínimo:

- `data/remote/api`;
- `data/remote/dto`;
- `data/repository`;
- `domain/model`;
- `domain/repository`;
- `domain/usecase`;
- `di/NetworkModule`;
- `presentation/common`;
- `presentation/event`;
- `presentation/navigation`;
- carpetas independientes por pantalla.

Sus pantallas más completas son Inicio y Detalle. La parte de formulario todavía es sencilla.

### 3.2. RAR: versión más completa

El RAR contiene 50 archivos Kotlin. Amplía al ZIP con:

- API de géneros;
- DTO de género;
- repositorio de género;
- caso de uso para obtener géneros;
- DTO para insertar libros;
- caso de uso para insertar;
- `FormUiState`;
- `FormViewModel`;
- formulario conectado al dominio;
- dos instancias Retrofit diferenciadas con qualifiers.

El RAR es la mejor referencia para entender una pantalla completa desde la interfaz hasta la API.

### 3.3. Diferencia relevante

El RAR agrega alrededor de 340 líneas y convierte el formulario en el mismo patrón que Inicio y Detalle:

```text
FormularioScreen
  → FormViewModel
  → InsertarLibroUseCase / GetGenerosUseCase
  → Repository
  → API
```

Este es el patrón que debe seguir Joel, reemplazando “libros” por solicitudes, objetos y entregas.

---

## 4. Elementos del template que sí se deben adoptar

### 4.1. Aplicación configurada con Hilt

El template usa:

- una clase `Application` con `@HiltAndroidApp`;
- `MainActivity` con `@AndroidEntryPoint`;
- ViewModels con `@HiltViewModel`;
- dependencias por constructor con `@Inject`.

ReLoop ya posee esta infraestructura en el Hito 0. Joel no debe recrearla.

### 4.2. Una carpeta por pantalla

El template agrupa los archivos según la funcionalidad, no según el tipo global de archivo.

Ejemplo:

```text
presentation/screens/detalle/
    DetalleScreen.kt
    DetalleUiState.kt
    DetalleViewModel.kt
```

Para Joel será:

```text
presentation/screens/solicitudes/
presentation/screens/pasaporte/
presentation/screens/codigoqr/
presentation/screens/escanearqr/
```

### 4.3. Estado inmutable con StateFlow

Cada ViewModel mantiene un `MutableStateFlow` privado y expone un `StateFlow` de solo lectura.

```text
private val _uiState = MutableStateFlow(XxxUiState())
val uiState = _uiState.asStateFlow()
```

La pantalla observa el estado y Compose se redibuja automáticamente.

### 4.4. Estados de carga

Antes de una operación:

```text
estaCargando = true
```

Al terminar, tanto en éxito como en error:

```text
estaCargando = false
```

En Solicitudes también se necesita `idEnProceso` para deshabilitar únicamente la tarjeta sobre la que se está actuando.

### 4.5. Result para éxito y error

Los casos de uso devuelven `Result<T>`. El ViewModel resuelve:

```text
onSuccess → actualizar UiState
onFailure → limpiar carga y lanzar Snackbar ERROR
```

La Screen no usa `try/catch` ni conoce excepciones de red.

### 4.6. SavedStateHandle

Detalle en el template obtiene el ID desde `SavedStateHandle`. Joel debe usar el mismo método en:

- Pasaporte;
- Código QR;
- Escanear QR, donde el ID es opcional.

### 4.7. UiEventBus global

El template centraliza Snackbar en `AppScaffold`. Los ViewModels publican eventos mediante `UiEventBus`.

Joel debe usar:

- SUCCESS para aceptar, rechazar y entregar correctamente;
- ERROR para errores del caso de uso;
- no crear un Snackbar independiente dentro de cada pantalla.

### 4.8. Navegación fuera del ViewModel

La pantalla recibe callbacks como:

- `onVerQr(id)`;
- `onConfirmarEntrega(id)`;
- `onEntregado(id)`.

El ViewModel no debe recibir `NavController`.

---

## 5. Elementos del template que no se deben copiar

### 5.1. Versiones de Gradle

Los templates declaran AGP `9.3.3` y Gradle `9.5.0`. Esa combinación no es compatible con Android Studio Panda 4 instalado en este equipo.

ReLoop debe conservar:

- AGP `9.2.1`;
- Gradle `9.4.1`.

Joel no debe tocar archivos Gradle.

### 5.2. URLs del proyecto de libros

Las URLs de API Gateway del ejemplo pertenecen al proyecto del profesor. No deben copiarse a ReLoop.

La URL final de ReLoop la proporciona Daniel y debe terminar en `/`.

### 5.3. Paquetes y nombres de libros

No se copian:

- `com.example.proyecto_final_ejemplo`;
- `Libro`;
- `Genero`;
- `LibroRepository`;
- rutas `/libros`.

ReLoop conserva el paquete `com.reeloop.app` y sus modelos de objeto, usuario y solicitudes.

### 5.4. Colores escritos dentro de las pantallas

El Detalle del template declara colores directamente dentro del Composable. ReLoop debe seguir usando `ui/theme` y `presentation/common`.

### 5.5. Errores concretos del template

No se deben reproducir estos detalles:

- menú desplegable con `expanded = true` permanente;
- pantallas que no muestran un estado vacío o error;
- botones visuales sin función;
- callback de navegación enviado directamente al método del ViewModel;
- respuestas API con `data` obligatoria aun cuando `success` puede ser falso;
- log HTTP BODY como configuración definitiva de producción;
- archivos de más de 200 líneas sin separar componentes;
- carpetas `build`, `.gradle`, `.idea` y código generado por Hilt/KSP.

### 5.6. Dos Retrofit si no son necesarios

El RAR usa dos Retrofit porque libros y géneros tienen URLs diferentes. ReLoop tiene una sola API con rutas de autenticación y objetos, por lo que una instancia Retrofit es suficiente.

---

## 6. Estado actual del Hito 0 de ReLoop

### 6.1. Lo que ya está correctamente preparado

El Hito 0 ya contiene:

- `ReeloopApplication` con Hilt;
- `MainActivity` con `@AndroidEntryPoint`;
- `AppScaffold` con barra superior, barra inferior y Snackbar global;
- rutas completas para D1–D4;
- modelo de dominio `Objeto` sin Room;
- repositorio de dominio;
- implementación Fake;
- implementación Retrofit;
- casos de uso necesarios;
- utilidades `CodigoQr` y `Fechas`;
- ZXing para generar QR;
- Google Code Scanner para leer QR;
- datos Fake de Ana y Carlos;
- reglas de permisos iguales a la API AWS;
- pantallas pendientes con las firmas de navegación definitivas.

### 6.2. Casos de uso disponibles para Joel

```text
GetObjetosUseCase
GetObjetoUseCase
AceptarSolicitudUseCase
RechazarSolicitudUseCase
ConfirmarEntregaUseCase
```

No hace falta crear casos de uso nuevos para cumplir el nivel obligatorio.

### 6.3. Reglas ya implementadas en Fake

El Fake ya garantiza:

- solo el propietario acepta o rechaza;
- solo el solicitante confirma la entrega;
- el estado debe ser correcto;
- aceptar genera seis dígitos;
- rechazar devuelve el objeto a Disponible;
- entregar exige el código correcto;
- el código solo es visible para el propietario;
- los mensajes coinciden con el contrato AWS.

Joel no debe duplicar estas reglas dentro de las pantallas.

---

## 7. Bloqueos que Daniel debe revisar antes de D1

Estos puntos están fuera de las carpetas de Joel.

### Bloqueo 1 · BASE_URL vacía

`NetworkModule` declara actualmente:

```text
BASE_URL = ""
```

Aunque `USAR_NUBE` sea falso, el proveedor actual recibe simultáneamente el repositorio remoto y el Fake. Hilt puede intentar construir Retrofit antes de seleccionar el Fake. Una URL vacía puede provocar un cierre en tiempo de ejecución cuando D1 inyecte `GetObjetosUseCase`.

Solución a cargo de Daniel:

- mientras se usa Fake, dejar una URL sintácticamente válida de desarrollo; o
- evitar que Hilt construya el repositorio remoto cuando `USAR_NUBE` es falso;
- luego colocar la URL real de AWS antes de activar la nube.

### Bloqueo 2 · lectura de StateFlow dentro de composición

`AppNavigation` lee `sesion.usuario.value` directamente para elegir la ruta inicial. Lint informa que ese valor no se observa de forma reactiva.

Solución a cargo de Daniel:

- observar la sesión como estado de Compose antes de construir `NavHost`; o
- resolver la pantalla inicial fuera de la composición siguiendo el mecanismo acordado por el equipo.

No bloquea la compilación, pero debe corregirse antes del cierre.

### Bloqueo 3 · decisión de modalidades

Los requisitos anteriores del producto dejaron solo Donación e Intercambio. Sin embargo, el contrato actual del Hito 0 volvió a incluir Préstamo.

Joel no debe editar `Opciones`, `DatosFake`, impacto ni la API. Para desarrollar el módulo D se recomienda seguir el contrato actual y mostrar la modalidad que reciba el objeto. Daniel debe confirmar con el equipo si Préstamo permanece o se elimina globalmente.

### Bloqueo 4 · sede y teléfono

Una versión anterior pedía sede UPN y número de contacto. El modelo, DTO, Fake, API y módulo D actuales ya no contienen esos campos.

Para no romper el contrato, la solución de Joel no incluirá coordinación de sede/teléfono. Si el equipo decide recuperarla, Daniel debe ampliar primero modelo, DTO, repositorios, API y navegación; no puede resolverse solo dentro de las pantallas de Joel.

---

## 8. Solución propuesta para D1 · Solicitudes

### 8.1. Archivos

```text
presentation/screens/solicitudes/
    SolicitudesUiState.kt
    SolicitudesViewModel.kt
    SolicitudesScreen.kt
    SolicitudesComponentes.kt
```

Se recomienda `SolicitudesComponentes.kt` porque la versión visual anterior ya tiene 183 líneas y las nuevas pestañas harán crecer la pantalla.

### 8.2. UiState

```text
recibidas: List<Objeto>
enviadas: List<Objeto>
pestana: "Recibidas" o "Enviadas"
estaCargando: Boolean
idEnProceso: String
```

### 8.3. Dependencias del ViewModel

```text
GetObjetosUseCase
AceptarSolicitudUseCase
RechazarSolicitudUseCase
SesionRepository
UiEventBus
```

### 8.4. Carga inicial

1. Obtener el usuario activo desde `SesionRepository`.
2. Ejecutar `GetObjetosUseCase`.
3. Separar la lista:
   - Recibidas: `propietarioId == usuario.id` y estado Solicitado/Aceptado.
   - Enviadas: `solicitanteId == usuario.id` y estado Solicitado/Aceptado.
4. Ordenar por `fechaSolicitado` descendente.
5. Guardar ambas listas en el estado.

### 8.5. Aceptar

```text
tocar Aceptar
→ idEnProceso = id
→ AceptarSolicitudUseCase(id)
→ éxito: Snackbar SUCCESS
→ volver a ejecutar cargarSolicitudes()
→ la tarjeta cambia a Aceptada y aparece Ver QR
→ error: Snackbar ERROR
→ idEnProceso = ""
```

No se debe modificar la tarjeta manualmente con `copy`. Se vuelve a consultar para que Fake y nube se comporten igual.

### 8.6. Rechazar

El flujo es equivalente a Aceptar. Al recargar, el objeto ya no cumple el filtro Solicitado/Aceptado y desaparece de Solicitudes. El catálogo podrá volver a mostrarlo como Disponible.

### 8.7. Screen

La pantalla debe:

- obtener el ViewModel con `hiltViewModel()`;
- observar `uiState`;
- conservar el diseño de `referencia_v1`;
- quitar el encabezado interno porque existe `AppTopBar` global;
- mostrar chips Recibidas/Enviadas;
- mostrar estados vacíos diferentes para cada pestaña;
- deshabilitar botones de la tarjeta cuyo ID está en proceso;
- llamar `onVerQr(id)` y `onConfirmarEntrega(id)`;
- no contener reglas de permisos.

### 8.8. Criterio de terminado

- Ana ve Mochila y Regla T en Recibidas.
- Carlos ve sus objetos en Enviadas.
- Aceptar genera QR y cambia la tarjeta tras recargar.
- Rechazar elimina la tarjeta y devuelve el objeto al catálogo.
- Un error conserva la lista y muestra Snackbar.

---

## 9. Solución propuesta para D2 · Pasaporte

### 9.1. Archivos

```text
presentation/screens/pasaporte/
    PasaporteUiState.kt
    PasaporteViewModel.kt
    PasaporteScreen.kt
    PasaporteComponentes.kt   (opcional)
```

### 9.2. UiState

```text
objeto: Objeto?
estaCargando: Boolean
```

El error técnico se comunica con Snackbar. Si el objeto queda nulo al terminar la carga, la pantalla muestra un estado vacío controlado.

### 9.3. ViewModel

Dependencias:

```text
SavedStateHandle
GetObjetoUseCase
UiEventBus
```

Flujo:

1. Leer `id` desde `SavedStateHandle`.
2. Iniciar carga en `init`.
3. Ejecutar `GetObjetoUseCase(id)`.
4. Guardar el objeto o mostrar error.

### 9.4. Línea de tiempo

Etapas:

1. PUBLICADO: completa si `fechaPublicado > 0`.
2. SOLICITADO: completa si `fechaSolicitado > 0`.
3. ENTREGADO: completa si `fechaEntregado > 0`.

Cada etapa usa `Fechas.formatear`. No debe mencionar Room.

### 9.5. Criterio de terminado

- Libro muestra solo Publicado.
- Regla T muestra Publicado y Solicitado.
- Calculadora muestra las tres etapas.
- funciona al entrar desde Detalle y después de confirmar una entrega.

---

## 10. Solución propuesta para D3 · Código QR

### 10.1. Archivos

```text
presentation/screens/codigoqr/
    CodigoQrUiState.kt
    CodigoQrViewModel.kt
    CodigoQrScreen.kt
    QrBitmap.kt
```

### 10.2. UiState

```text
objeto: Objeto?
textoQr: String
estaCargando: Boolean
```

### 10.3. ViewModel

Dependencias:

```text
SavedStateHandle
GetObjetoUseCase
UiEventBus
```

Al cargar:

- obtiene el objeto;
- si `codigoEntrega` no está vacío, construye el texto con `CodigoQr.crear`;
- si está vacío, deja `textoQr` vacío.

`actualizarEstado()` repite la consulta.

### 10.4. Generación del QR

`QrBitmap.kt` usa exclusivamente ZXing ya incluido.

Reglas:

- nunca llamar al generador con texto vacío;
- usar `remember(textoQr)` para no reconstruir el bitmap en cada recomposición;
- codificar exactamente `reloop:<id>:<codigo>`;
- mostrar también los seis dígitos separados visualmente en dos grupos;
- no guardar el bitmap en el dominio ni en el ViewModel.

### 10.5. Estados visuales

- Cargando.
- QR activo.
- Sin código activo.
- Entrega confirmada si el objeto está Entregado.
- Objeto inexistente.

### 10.6. Criterio de terminado

- Ana ve el QR real de Regla T.
- El código visible es `482 913`.
- Un lector externo obtiene `reloop:o-regla:482913`.
- Carlos no puede ver el código como solicitante.

---

## 11. Solución propuesta para D4 · Escanear y confirmar

### 11.1. Archivos

```text
presentation/screens/escanearqr/
    EscanearQrUiState.kt
    EscanearQrViewModel.kt
    EscanearQrScreen.kt
    EscanearQrComponentes.kt   (si supera 200 líneas)
```

### 11.2. UiState

```text
pendientes: List<Objeto>
idSeleccionado: String
codigo: String
error: String
estaCargando: Boolean
idEntregado: String
```

### 11.3. ViewModel

Dependencias:

```text
SavedStateHandle
GetObjetosUseCase
ConfirmarEntregaUseCase
SesionRepository
UiEventBus
```

Carga:

1. Leer el ID opcional de la ruta.
2. Obtener el usuario activo.
3. Ejecutar `GetObjetosUseCase`.
4. Filtrar `solicitanteId == usuario.id` y estado Aceptado.
5. Mantener el ID de ruta si pertenece a la lista; en caso contrario, elegir de forma controlada o dejar vacío.

### 11.4. Código escrito: obligatorio

- aceptar solo dígitos;
- limitar a seis caracteres;
- exigir objeto seleccionado;
- llamar `ConfirmarEntregaUseCase(id, codigo)`;
- mostrar errores en el estado y Snackbar;
- en éxito, asignar `idEntregado`.

La Screen observa `idEntregado` con `LaunchedEffect` y llama `onEntregado(id)`. La navegación ya abre el Pasaporte y retira Escanear de la pila.

### 11.5. Escáner: nivel 2

La Screen abre Google Code Scanner. No se agrega CameraX ni permiso CAMERA.

Al leer:

```text
texto leído
→ ViewModel.onQrLeido(texto)
→ CodigoQr.leer(texto)
→ null: Snackbar "Ese QR no es de ReLoop"
→ válido: confirmar(id, codigo)
```

Si el usuario cancela el escáner, no debe mostrarse como error grave. Una falla real sí muestra Snackbar.

### 11.6. Criterio de terminado

- Ana ve Audífonos como entrega pendiente.
- `000000` devuelve Código incorrecto.
- `731550` confirma la entrega.
- se abre el Pasaporte con tres etapas.
- el objeto entregado desaparece de la lista de pendientes.

---

## 12. División correcta de responsabilidades

| Elemento | Responsabilidad |
|---|---|
| Screen | Dibujar, recoger clics, abrir escáner y lanzar callbacks de navegación |
| UiState | Representar todos los datos visibles de la pantalla |
| ViewModel | Coordinar cargas, acciones, filtros de usuario y estado visual |
| UseCase | Validación y operación de negocio reutilizable |
| Repository | Contrato de acceso a datos |
| FakeRepository | Simular nube con las mismas reglas |
| RepositoryImpl | Traducir respuestas Retrofit a dominio |
| API/Lambda | Autoridad final de permisos, estados y código de entrega |
| AppNavigation | Cambiar de pantalla y transportar IDs |
| UiEventBus | Mostrar mensajes globales |

---

## 13. Orden de implementación y Pull Requests

### Preparación

1. Daniel corrige los bloqueos compartidos.
2. Joel actualiza `main`.
3. Joel crea `modulo-d-entregas`.
4. Joel confirma que el APK abre en modo Fake.

### Pull Requests

1. **D1 Solicitudes**.
2. **D2 Pasaporte**.
3. **D3 Código QR**.
4. **D4 Código escrito**.
5. **D4 Escáner Google**, solo después de terminar el nivel obligatorio.

Cada PR debe modificar solamente su carpeta de pantalla.

---

## 14. Estrategia de verificación

### Verificación técnica por PR

```text
gradlew.bat testDebugUnitTest
gradlew.bat assembleDebug
```

Lint también debe ejecutarse, pero actualmente existe un error compartido en `AppNavigation` que Daniel debe resolver.

### Verificación funcional

Usar siempre las dos cuentas:

```text
ana@correo.com / 123456
carlos@correo.com / 123456
```

Probar:

- carga;
- lista vacía;
- acción exitosa;
- acción rechazada;
- navegación hacia adelante;
- regreso;
- rotación o recomposición sin repetir acciones;
- código incorrecto;
- código correcto;
- usuario sin permiso;
- objeto inexistente.

### Verificación de integración

Cuando Daniel active AWS:

1. repetir el flujo completo con dos sesiones;
2. comprobar que el propietario recibe `codigoEntrega`;
3. comprobar que el solicitante recibe el código vacío;
4. confirmar que entregar actualiza Pasaporte e Impacto;
5. revisar mensajes de error idénticos al Fake.

---

## 15. Riesgos y prevención

| Riesgo | Prevención |
|---|---|
| Hilt intenta crear Retrofit con URL vacía | Daniel corrige `NetworkModule` antes de D1 |
| La misma acción se ejecuta dos veces | `idEnProceso`, botones deshabilitados y carga controlada |
| Navegación repetida tras entregar | evento consumible o salida inmediata de la pantalla |
| QR vacío provoca excepción ZXing | generar bitmap solo si `textoQr.isNotBlank()` |
| Solicitante ve el código | respetar el objeto devuelto por repository; no buscarlo en otra fuente |
| Screen supera 200 líneas | extraer componentes de tarjetas y línea de tiempo |
| Joel modifica un archivo compartido | comunicar el cambio a Daniel y esperar ajuste en main |
| Cámara falla en emulador | mantener siempre el ingreso manual de seis dígitos |
| Fake y AWS se comportan distinto | recargar después de acciones y respetar mensajes del contrato |
| Se copian errores del template | usar el template como patrón, no como fuente literal |

---

## 16. Decisión final recomendada

La implementación de Joel debe seguir fielmente la arquitectura del RAR, pero utilizando exclusivamente los contratos, modelos, casos de uso, navegación, tema y componentes que ya existen en ReLoop.

La prioridad es completar un flujo confiable:

```text
Solicitud recibida
→ aceptar
→ mostrar QR real
→ solicitante escribe o escanea
→ servidor/Fake valida
→ objeto Entregado
→ Pasaporte completo
```

No se deben agregar Room, Firebase, CameraX, Coil ni nuevas dependencias. No se deben copiar las versiones Gradle ni las URLs del ejemplo. No se deben recuperar sede/teléfono ni eliminar Préstamo desde el módulo D sin una decisión y modificación central de Daniel.

Con este enfoque, el módulo de Joel quedará alineado simultáneamente con:

- la jerarquía del proyecto del profesor;
- la infraestructura Hilt/Retrofit;
- los requisitos del Hito 0;
- el modo Fake;
- el contrato de AWS;
- la separación de carpetas del equipo;
- el flujo final de la demostración.
