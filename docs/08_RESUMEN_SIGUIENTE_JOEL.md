# ReLoop · Resumen de lo que sigue para Joel

Responsable: **Joel**
Módulo: **D · Solicitudes, QR y Pasaporte**
Rama de trabajo: **`modulo-d-entregas`**

## 1. Estado actual

- El **Hito 0 ya está terminado**.
- `main` contiene el armazón con Hilt, Retrofit, modo Fake, navegación y las 13 pantallas pendientes.
- El commit actual está marcado con la etiqueta `hito-0`.
- Las librerías de QR ya están declaradas:
  - ZXing dibuja el código QR.
  - Google Code Scanner lee el QR.
- Los casos de uso, repositorios Fake y datos de prueba ya existen.
- Joel no debe volver a construir la arquitectura ni modificar los contratos comunes.

## 2. Preparar la rama

Antes de empezar, guardar o descartar de forma consciente cualquier cambio local de Android Studio. Después:

```bash
git switch main
git pull origin main
git switch -c modulo-d-entregas
```

En este equipo `main` ya está sincronizada con `origin/main`, por lo que el `pull` actualmente no tiene cambios pendientes. El comando se conserva como rutina para cada mañana.

## 3. Documentos que Joel debe leer

En este orden:

1. `docs/01_PLAN_Y_RUTA.md`: plan general, hitos y calendario.
2. `docs/02_CONTEXTO_COMUN.md`: contrato que todos deben respetar.
3. `docs/06_MODULO_D_Solicitudes_QR_Pasaporte.md`: instrucciones exactas del módulo de Joel.
4. Las pantallas originales en `referencia_v1/screens/` para conservar el diseño.

No es necesario estudiar completo `docs/07_CONTRATO_API_AWS.md`, porque la API es responsabilidad de Daniel. Joel trabaja primero contra los repositorios Fake.

## 4. Carpetas que Joel puede modificar

Joel trabaja solamente dentro de:

```text
app/src/main/java/com/reeloop/app/presentation/screens/solicitudes/
app/src/main/java/com/reeloop/app/presentation/screens/codigoqr/
app/src/main/java/com/reeloop/app/presentation/screens/escanearqr/
app/src/main/java/com/reeloop/app/presentation/screens/pasaporte/
```

Cada pantalla debe separarse, como mínimo, en:

```text
XxxUiState.kt
XxxViewModel.kt
XxxScreen.kt
```

Si una pantalla supera aproximadamente 200 líneas, mover sus tarjetas o bloques visuales a `XxxComponentes.kt` dentro de la misma carpeta.

## 5. Archivos que Joel no debe modificar

- `domain/`
- `data/`
- `di/`
- `presentation/navigation/`
- `presentation/common/`
- `ui/theme/`
- archivos Gradle
- `MainActivity.kt`
- `ReeloopApplication.kt`

Esos archivos son compartidos y su integración corresponde a Daniel. Si falta una función, ruta, caso de uso o componente común, Joel debe avisar a Daniel en vez de cambiarlo directamente.

## 6. Orden de trabajo del módulo D

### D1 · Solicitudes

Es la primera tarea y el primer Pull Request.

Debe incluir:

- pestaña **Recibidas**;
- pestaña **Enviadas**;
- contador de solicitudes en cada pestaña;
- aceptar una solicitud recibida;
- rechazar una solicitud recibida;
- abrir el QR cuando la solicitud fue aceptada;
- abrir Confirmar entrega para una solicitud enviada aceptada;
- estados de carga;
- bloqueo de botones mientras una acción está en proceso;
- Snackbar de éxito o error;
- recarga de la lista después de aceptar o rechazar.

Reglas principales:

- Recibidas son objetos donde Joel representa al propietario.
- Enviadas son objetos donde el usuario actual es el solicitante.
- Ya no se usan nombres simulados.
- Los identificadores son `String`, no `Int`.
- La pantalla no lleva `EncabezadoAtras`, porque ahora existe una barra superior global.

Entrega esperada:

```text
SolicitudesUiState.kt
SolicitudesViewModel.kt
SolicitudesScreen.kt
SolicitudesComponentes.kt  (solo si hace falta)
```

### D2 · Pasaporte Circular

Segundo Pull Request.

Debe mostrar la historia real del objeto:

1. **PUBLICADO**: usa `fechaPublicado`.
2. **SOLICITADO**: usa `fechaSolicitado`.
3. **ENTREGADO**: usa `fechaEntregado`.

Una etapa está completa cuando su fecha es mayor que cero. Las etapas completas usan color verde y fecha formateada; las pendientes usan gris y el texto "Pendiente".

También debe mostrar:

- propietario real;
- solicitante real;
- identificador `#RL-` con los primeros seis caracteres del ID;
- estado de carga;
- mensaje controlado si el objeto no existe.

Se debe quitar cualquier texto antiguo que mencione Room, porque la versión final usa Fake y luego AWS.

### D3 · Código QR

Tercer Pull Request.

Lo usa el **propietario** después de aceptar una solicitud.

Debe:

- cargar el objeto por ID;
- construir el texto `reloop:<idObjeto>:<codigo>` usando `CodigoQr.crear`;
- dibujar un QR real con ZXing;
- mostrar los seis dígitos en grande como alternativa;
- no intentar generar un bitmap si el texto está vacío;
- mostrar un mensaje si no existe un código activo;
- permitir actualizar el estado;
- cambiar a "Entrega confirmada" cuando el objeto llegue a Entregado.

El código de seis dígitos lo genera el repositorio/servidor cuando el propietario acepta. La app no debe inventarlo dentro de la pantalla.

### D4 · Escanear QR y confirmar entrega

Cuarto Pull Request.

Lo usa el **solicitante**.

Nivel obligatorio:

- mostrar las entregas aceptadas que corresponden al usuario;
- permitir seleccionar un objeto;
- permitir escribir manualmente los seis dígitos;
- validar el formato;
- llamar a `ConfirmarEntregaUseCase`;
- mostrar el error si el código no coincide;
- al confirmar, navegar al Pasaporte.

Nivel deseable:

- botón para abrir Google Code Scanner;
- interpretar el texto con `CodigoQr.leer`;
- rechazar códigos que no pertenezcan a ReLoop;
- confirmar automáticamente con el ID y código leídos.

El ingreso manual es obligatorio porque garantiza la demostración en emulador. La cámara es una mejora de nivel 2.

## 7. Flujo que debe quedar funcionando

```text
Ana, propietaria
  Solicitudes recibidas
  -> Aceptar
  -> el sistema genera 6 dígitos
  -> Ver código QR

Carlos, solicitante
  Solicitudes enviadas
  -> Confirmar entrega
  -> escanear QR o escribir los 6 dígitos
  -> confirmar
  -> objeto Entregado
  -> abrir Pasaporte
```

El propietario muestra el QR. El solicitante lo escanea o escribe el código. El código solo debe ser visible para el propietario.

## 8. Cuentas de prueba

```text
Ana:
correo: ana@correo.com
clave: 123456

Carlos:
correo: carlos@correo.com
clave: 123456
```

Estas cuentas funcionan en modo Fake. Cuando Daniel active AWS, se debe repetir todo el flujo contra la nube.

## 9. Pruebas mínimas antes de cada Pull Request

- Carlos ve sus solicitudes enviadas.
- Ana ve sus solicitudes recibidas.
- Ana acepta una solicitud y aparece el botón de QR.
- Ana rechaza otra solicitud y el objeto vuelve a estar disponible.
- Carlos ve la solicitud aceptada y puede confirmar la entrega.
- Un código incorrecto muestra error y no cambia el estado.
- El código correcto cambia el objeto a Entregado.
- Después de entregar se abre el Pasaporte.
- El Pasaporte representa correctamente objetos publicados, solicitados y entregados.
- Una cuenta que no es propietaria no puede ver el código de entrega.
- El proyecto sincroniza y compila antes de subir cambios.

Comandos de verificación:

```bash
gradlew.bat testDebugUnitTest
gradlew.bat lintDebug
gradlew.bat assembleDebug
```

También se puede ejecutar:

```bash
preparar_android_studio.bat --no-open
```

## 10. Forma recomendada de trabajar con Git

Un Pull Request por pantalla:

1. PR D1: Solicitudes.
2. PR D2: Pasaporte.
3. PR D3: Código QR.
4. PR D4: Escanear y confirmar entrega.

Ejemplo para D1:

```bash
git switch modulo-d-entregas
git pull origin main
git add app/src/main/java/com/reeloop/app/presentation/screens/solicitudes
git commit -m "Modulo D1: implementar solicitudes recibidas y enviadas"
git push -u origin modulo-d-entregas
```

Antes de cada commit revisar `git status` y confirmar que no se estén incluyendo archivos de `.idea`, `build/` ni carpetas de otros integrantes.

## 11. Prioridad si falta tiempo

Orden obligatorio:

1. D1 Solicitudes.
2. D2 Pasaporte.
3. D3 QR real y código visible.
4. D4 confirmación por código escrito.

Después, si queda tiempo:

5. Escáner de Google.
6. Actualización automática de la pantalla QR.
7. Compartir el Pasaporte.

No retrasar el nivel obligatorio por intentar perfeccionar la cámara.

## 12. Qué sigue después del módulo D

Cuando los cuatro Pull Requests de Joel estén aprobados:

1. Daniel mezcla los módulos en `main`.
2. Daniel termina y prueba la API de AWS.
3. Se activa `USAR_NUBE = true`.
4. Joel repite todas las pruebas usando Ana y Carlos en dos sesiones.
5. El equipo corrige problemas de integración.
6. Se prueba el escáner con dos celulares reales.
7. Se congela el código y se genera el APK final.
8. Joel participa en el video explicando Solicitudes, QR, confirmación y Pasaporte.

## 13. Resumen corto

El Hito 0 ya está listo. Joel debe crear `modulo-d-entregas` desde `main` y trabajar exclusivamente en cuatro carpetas. Primero implementa Solicitudes; después Pasaporte; luego el QR real; finalmente la confirmación de entrega por código y, si hay tiempo, por cámara. Cada pantalla se entrega en un Pull Request separado. Todo se desarrolla primero con las cuentas Fake y se vuelve a probar cuando Daniel active AWS.
