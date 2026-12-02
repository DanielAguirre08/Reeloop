# ReLoop · Plan AWS para intercambio, QR único e imágenes

Este documento define el contrato que debe desplegarse en AWS para que la
aplicación Android implemente únicamente **Donación** e **Intercambio**, use un
QR personal estático y único sin códigos numéricos, permita elegir un objeto ofrecido,
guarde teléfono/distrito de coordinación y suba fotografías a S3.

## 1. Flujo funcional

### Donación

1. El propietario publica un objeto con fotografía, teléfono y distrito.
2. Otro usuario crea una solicitud sin ofrecer un objeto.
3. El propietario acepta o rechaza.
4. Si acepta, ambos coordinan la entrega.
5. El propietario muestra su QR único desde Perfil.
6. El solicitante selecciona el acuerdo y escanea el QR.
7. AWS valida el token y marca el acuerdo y el objeto como completados.

### Intercambio

1. El propietario publica un objeto en modalidad Intercambio.
2. El solicitante debe elegir uno de sus objetos disponibles.
3. AWS crea un acuerdo que enlaza el objeto solicitado y el ofrecido.
4. El propietario ve el objeto ofrecido y acepta o rechaza.
5. Al aceptar, ambos objetos quedan reservados en una transacción atómica.
6. El propietario muestra su QR único y el solicitante lo escanea.
7. AWS completa el acuerdo y marca ambos objetos como entregados.

## 2. Arquitectura

```text
Android
  ├─ Retrofit ── API Gateway ── Lambda ── DynamoDB
  ├─ Photo Picker
  └─ PUT con URL prefirmada ────────────── S3 privado
```

Recursos:

- API Gateway HTTP API `reloop-api`.
- Lambda `reloop_auth`.
- Lambda `reloop_objetos`.
- Lambda `reloop_acuerdos`.
- Lambda `reloop_imagenes`.
- DynamoDB `reloop_usuarios`.
- DynamoDB `reloop_objetos`.
- DynamoDB `reloop_acuerdos`.
- S3 privado `reloop-imagenes`.

En `reloop_usuarios` se agrega `qrToken` (String UUID). Se genera una sola vez
al registrar al usuario o en la primera consulta del QR. Debe existir un GSI
`qrToken-index` para encontrar al propietario durante la confirmación.

## 3. Tabla `reloop_objetos`

Clave de partición: `id` (String).

Campos nuevos:

| Campo | Tipo | Regla |
|---|---|---|
| `telefonoContacto` | String | nueve dígitos y empieza con 9 |
| `distrito` | String | valor del catálogo cerrado de Lima |
| `imagenKey` | String | ruta privada del archivo en S3 |
| `imagenUrl` | String | URL temporal de lectura; no se persiste si expira |

`modalidad` solo acepta `Donación` o `Intercambio`. Los registros antiguos de
Préstamo pueden leerse para compatibilidad, pero no se permiten publicaciones
nuevas.

El teléfono no debe devolverse en listados públicos. Solo se entrega al
propietario y a los dos participantes cuando el acuerdo está Aceptado.

Validaciones:

```text
telefonoContacto: ^9\d{8}$
distrito: pertenece a DISTRITOS_LIMA
imagenKey: empieza con objetos/<propietarioId>/
```

## 4. Tabla `reloop_acuerdos`

Clave de partición: `id` (String UUID).

```json
{
  "id": "uuid",
  "tipo": "Donación | Intercambio",
  "objetoSolicitadoId": "uuid",
  "objetoSolicitadoNombre": "Mochila",
  "objetoOfrecidoId": "uuid o vacío",
  "objetoOfrecidoNombre": "Cuaderno o vacío",
  "propietarioId": "uuid",
  "propietarioNombre": "Carlos Mendoza",
  "solicitanteId": "uuid",
  "solicitanteNombre": "Ana Torres",
  "telefonoContacto": "987654321",
  "distrito": "Los Olivos",
  "estado": "Pendiente | Aceptado | Rechazado | Completado",
  "fechaCreado": 0,
  "fechaAceptado": 0,
  "fechaCompletado": 0
}
```

Índices recomendados:

- GSI `propietarioId-fechaCreado-index`.
- GSI `solicitanteId-fechaCreado-index`.

Reglas:

- Donación exige `objetoOfrecidoId` vacío.
- Intercambio exige un objeto ofrecido diferente al solicitado.
- El objeto ofrecido debe pertenecer al solicitante y estar Disponible.
- Solo el propietario del objeto solicitado acepta o rechaza.
- Aceptar Intercambio usa `TransactWriteItems` para reservar ambos objetos.
- Rechazar libera ambos objetos.
- Confirmar solo funciona en estado Aceptado.

## 5. QR personal estático y único

No se usan códigos numéricos. Cada usuario tiene un UUID aleatorio, permanente
y diferente al ID de inicio de sesión. Android solo representa ese valor como QR.

Formato:

```text
reloop:user:<qrToken>
```

`qrToken` se genera con UUID v4 y se guarda en `reloop_usuarios`. No es una
contraseña ni autoriza por sí solo ninguna operación.

Comportamiento:

- el token se crea una sola vez y no expira;
- Android lo solicita una vez al abrir Perfil;
- el propietario/donante muestra su QR;
- el solicitante selecciona un acuerdo Aceptado y escanea;
- Lambda comprueba que el token pertenece al propietario del acuerdo;
- también comprueba que quien confirma es el solicitante y que el acuerdo está Aceptado;
- la transición atómica a Completado impide confirmar dos veces el mismo acuerdo.

Aunque alguien guarde una captura del QR, no puede confirmar un acuerdo ajeno:
AWS vuelve a comprobar los participantes y el estado. El QR nunca se usa como
credencial de inicio de sesión.

Rutas:

```text
GET  /usuarios/{id}/qr
POST /acuerdos/{id}/confirmar
```

Ejemplo de confirmación:

```json
{
  "usuarioId": "id-del-solicitante",
  "qrToken": "reloop:user:..."
}
```

Se elimina del contrato nuevo `codigoEntrega` y la confirmación manual de seis
dígitos.

## 6. Imágenes con S3

El bucket permanece privado y con Block Public Access activado. Android nunca
recibe claves AWS.

Ruta:

```text
POST /imagenes/presign
```

Solicitud:

```json
{
  "usuarioId": "uuid",
  "nombreArchivo": "foto.jpg",
  "contentType": "image/jpeg",
  "tamanoBytes": 1250000
}
```

Respuesta:

```json
{
  "uploadUrl": "https://s3...firma...",
  "imagenKey": "objetos/usuario/uuid.jpg",
  "imagenUrl": "https://s3...lectura-temporal..."
}
```

Flujo:

1. Android usa Photo Picker.
2. Valida JPG, PNG o WebP y máximo 5 MB.
3. Solicita URL prefirmada válida cinco minutos.
4. Sube con `PUT` directamente a S3.
5. Publica el objeto enviando `imagenKey`.
6. Lambda devuelve una URL temporal de lectura en cada consulta.

Permisos mínimos de Lambda:

- `s3:PutObject` sobre `arn:aws:s3:::reloop-imagenes/objetos/*`.
- `s3:GetObject` para generar enlaces de lectura.
- Sin acceso público al bucket.

## 7. Rutas del contrato nuevo

```text
POST   /auth/registro
POST   /auth/login

GET    /objetos?usuarioId=
GET    /objetos/{id}?usuarioId=
POST   /objetos
DELETE /objetos/{id}?usuarioId=

GET    /acuerdos?usuarioId=
POST   /acuerdos
POST   /acuerdos/{id}/aceptar
POST   /acuerdos/{id}/rechazar
POST   /acuerdos/{id}/confirmar

GET    /usuarios/{id}/qr
POST   /imagenes/presign
```

Contratos que ya consume Android:

```json
POST /acuerdos
{
  "tipo": "Intercambio",
  "objetoSolicitadoId": "objeto-destino",
  "objetoOfrecidoId": "objeto-del-solicitante",
  "solicitanteId": "usuario",
  "solicitanteNombre": "Ana Torres"
}

POST /acuerdos/{id}/aceptar
{ "usuarioId": "propietario" }

POST /acuerdos/{id}/rechazar
{ "usuarioId": "propietario" }

POST /acuerdos/{id}/confirmar
{ "usuarioId": "solicitante", "qrToken": "reloop:user:..." }

GET /usuarios/{id}/qr
{ "success": true, "data": { "textoQr": "reloop:user:<qrToken>" } }
```

En una donación, `objetoOfrecidoId` se envía como `null`. Las respuestas de
acuerdos deben incluir los nombres de ambos objetos para que la pantalla no
tenga que realizar consultas adicionales.

## 8. Respuestas y seguridad

Todas las rutas conservan la envoltura:

```json
{
  "success": true,
  "data": {},
  "message": null,
  "timestamp": "ISO-8601"
}
```

Además:

- validar permisos nuevamente en Lambda; no confiar en botones ocultos;
- ocultar teléfono a usuarios ajenos;
- limitar tamaño y MIME antes de firmar una subida;
- usar operaciones condicionales para impedir dos solicitudes simultáneas;
- registrar errores en CloudWatch sin imprimir tokens ni teléfonos;
- mantener las tablas, Lambda y S3 en `us-east-1`;
- usar `LabRole` en AWS Academy con permisos mínimos disponibles.

## 9. Orden de despliegue

1. Crear `reloop_acuerdos` y sus índices.
2. Crear el bucket privado y permisos.
3. Actualizar `reloop_objetos` y validaciones.
4. Desplegar Lambda de imágenes y probar la subida.
5. Desplegar Lambda de acuerdos.
6. Agregar `qrToken` a usuarios y desplegar la validación del QR.
7. Crear rutas en API Gateway.
8. Probar con Postman: Donación completa e Intercambio completo.
9. Recién después probar desde Android.
