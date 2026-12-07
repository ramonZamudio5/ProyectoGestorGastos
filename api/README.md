# API de Gestor de Gastos

API REST de Spring Boot. Las rutas de autenticación son públicas; las demás requieren un token JWT en `Authorization: Bearer <token>`.

## Autenticación

| Método | Ruta | Descripción |
| --- | --- | --- |
| `POST` | `/api/auth/registro` | Crear cuenta. La contraseña requiere al menos 8 caracteres, una mayúscula, un número y un símbolo. |
| `POST` | `/api/auth/login` | Iniciar sesión; devuelve token y datos básicos de usuario. |

El registro responde `201`; el correo duplicado responde `409`.

## Perfil

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/usuarios/perfil` | Consultar el perfil autenticado. |
| `PUT` | `/api/usuarios/perfil` | Actualizar nombre, apellidos, nacimiento, género y URL de foto. |
| `PUT` | `/api/usuarios/password` | Cambiar contraseña enviando `actual` y `nueva`. |

## Archivos

Los archivos se aceptan como `multipart/form-data`, en la parte `archivo`. Solo JPEG de hasta 5 MB. El almacenamiento se configura con `APP_ALMACENAMIENTO_DIRECTORIO` y por defecto usa `./uploads`.

| Método | Ruta | Descripción |
| --- | --- | --- |
| `POST` | `/api/archivos/comprobantes/{gastoId}` | Guardar un comprobante y devolver su URL relativa. |
| `GET` | `/api/archivos/comprobantes/{gastoId}/{versionId}` | Descargar el comprobante del usuario autenticado. |
| `POST` | `/api/archivos/perfil` | Guardar la foto del usuario y actualizar su URL de perfil. |
| `GET` | `/api/archivos/perfil/{versionId}` | Descargar la foto del usuario autenticado. |
| `DELETE` | `/api/archivos/perfil` | Quitar la foto del perfil autenticado. |

Las rutas de descarga son privadas y cada usuario solo puede leer archivos de su propio espacio.

## Sincronización personal

| Método | Ruta | Descripción |
| --- | --- | --- |
| `POST` | `/api/sync` | Enviar gastos personales, tarjetas, límites y configuración. |
| `GET` | `/api/sync?desde={epochMillis}` | Obtener cambios personales del servidor desde el instante indicado. Sin `desde`, devuelve el estado disponible. |

La sincronización personal no incluye grupos; estos usan las rutas de grupo descritas abajo.

## Grupos

| Método | Ruta | Descripción y permiso |
| --- | --- | --- |
| `POST` | `/api/grupos` | Crear grupo; el usuario autenticado queda como creador. |
| `POST` | `/api/grupos/unirse` | Unirse con código de invitación. |
| `GET` | `/api/grupos` | Listar grupos del usuario autenticado. |
| `GET` | `/api/grupos/{grupoId}` | Obtener detalle, integrantes, gastos, deudas y liquidaciones; requiere membresía. |
| `PUT` | `/api/grupos/{grupoId}` | Actualizar grupo; solo el creador. |
| `DELETE` | `/api/grupos/{grupoId}` | Eliminar lógicamente el grupo; solo el creador. |
| `POST` | `/api/grupos/{grupoId}/miembros` | Agregar invitado sin cuenta; solo el creador. El cliente envía un ID estable. |
| `DELETE` | `/api/grupos/{grupoId}/miembros/{miembroId}` | Retirar a otro integrante como creador o salir del grupo. No permite retirar al creador ni a alguien con deudas pendientes. |
| `POST` | `/api/grupos/{grupoId}/gastos` | Registrar o actualizar un gasto grupal y sus deudas; valida que sus integrantes pertenezcan al grupo. |
| `POST` | `/api/grupos/{grupoId}/liquidaciones` | Registrar un abono propio (`EFECTIVO` o `SPEI`); no permite exceder el saldo pendiente. |

Los IDs de grupos, integrantes, gastos, deudas y liquidaciones son identificadores estables enviados o devueltos por la API. Los montos se manejan con dos decimales.

## Errores

Los errores controlados responden JSON con las claves `error` y `mensaje`. Códigos comunes: `400` datos inválidos o regla de negocio, `401` sesión inválida, `403` permiso insuficiente, `404` recurso inexistente y `409` correo ya registrado.

## Configuración local

La API guarda los archivos en la computadora donde se ejecuta. Define credenciales de base de datos, secreto JWT y `APP_ALMACENAMIENTO_DIRECTORIO` en variables de entorno; no publiques secretos en este archivo ni en el repositorio.
