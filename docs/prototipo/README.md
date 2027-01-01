# Bues App · Prototipo interactivo

Réplica local y sin backend del frontend actual de **Bues App** (Android/Compose).
Sirve para recorrer los flujos de clienta y profesional tal como existen hoy en la app:
mismos textos, estados, reglas de negocio, colores y componentes.

## Cómo abrir

1. Abre `docs/prototipo/index.html` en Chrome, Edge o Firefox (doble clic o arrastrar al navegador).
2. No requiere servidor, compilación ni conexión: todo es HTML/CSS/JS local.

A la izquierda está el **panel demo** (solo fuera del teléfono): cuentas demo, flujos sugeridos,
**Simular otro dispositivo** y **Reiniciar demo**. El teléfono simula la app real con status bar 9:41, sin controles demo dentro.

## Cuentas demo

| Rol | Nombre | Correo | Contraseña |
| --- | --- | --- | --- |
| Clienta | Laura Gómez | `laura@bues.app` | `123456` |
| Profesional | Andrés Ramírez | `andres@bues.app` | `123456` |

El panel demo también permite entrar con un clic. Las demás cuentas del seed (Carlos, Diana,
Mateo, Sofía, Marta, Jorge, Camila, Paola, Diego) se pueden usar desde el login con `123456`
o desde "Continuar con Google". Los usuarios registrados en la demo quedan guardados en el
navegador.

## Qué replica

- **Autenticación:** splash, login (correo/contraseña y Google simulado), registro en 4 pasos
  (foto, rol y datos, ubicación con GPS simulado, contraseña y términos) y recuperación de
  contraseña en 3 pasos. En la recuperación, el prototipo muestra el código demo enviado
  porque no hay correo real. Hay **sesión única por cuenta**: si la misma cuenta inicia sesión
  en otro dispositivo, la sesión anterior se invalida y vuelve al login con el aviso
  "Sesión cerrada" ("Tu sesión se cerró porque alguien inició sesión con tu cuenta en otro
  dispositivo o cambió el acceso a tu cuenta. Vuelve a iniciar sesión."). En el prototipo se
  reproduce con el botón **Simular otro dispositivo** del panel demo.
- **Clienta:** Inicio (solicitudes visibles según estado, directorio, postulación), publicar
  solicitud (categoría personalizada, foto, GPS, presupuesto opcional), detalle de solicitud,
  profesionales (filtros por categoría), detalle del profesional, calificaciones y reseñas,
  contactar profesional / solicitar servicio directo, mensajes, chat completo, historial,
  notificaciones, perfil, editar perfil, cambiar contraseña, ayuda y soporte (manual, chat de
  ayuda, sugerencias) y eliminación de cuenta.
- **Profesional:** Inicio (radar, banners por calificar, trabajos activos, solicitudes
  disponibles), detalle de solicitud, postulación desde el borrador del chat ("Sin solicitud"),
  aceptar/rechazar consulta directa, iniciar servicio con código de verificación de 6 dígitos,
  finalizar servicio, calificación recíproca, Mi Plan (Bues Pro mensual/anual simulado, cupo de
  3 servicios gratis, cancelar/reanudar renovación), perfil y cambio de modo.
- **Reglas de negocio:** sin flujo de contraoferta; monto de solicitud y tarifa son opcionales y
  de referencia ("Precio a convenir" si faltan); contratación desde el chat; cancelación del
  padre con hijas activas; código de verificación de un solo uso; calificaciones independientes
  por rol; notificaciones con los textos del backend. Un mismo cliente y profesional solo pueden
  tener un servicio **aceptado o en progreso** por categoría a la vez en ofertas indirectas (otra
  categoría sí puede convivir; `NEGOTIATING`/`OPEN` no bloquean y al finalizar o cancelar se
  libera). Las **ofertas/consultas directas** se bloquean si ya existe cualquier servicio activo
  del mismo par cliente-profesional, sin importar la categoría (la categoría de la directa la pone
  la app con la del profesional). El bloqueo aplica a solicitud directa, primer mensaje de
  consulta directa, postulación, contratación de postulación, aceptación de consulta e inicio
  directo, con el mensaje correspondiente del backend.

## Flujos sugeridos

**Clienta (Laura)**
1. Inicio → "Arreglo de fuga en la cocina" → abre la postulación de Carlos → Chat → "Contratar
   profesional" → la solicitud queda "Asignado" con código `482913` y aparecen los accesos de
   contacto. Desde el chat se puede cancelar la solicitud (también cancela postulaciones).
2. Inicio → "Profesionales" → abre un profesional → "Contactar profesional" (el hilo se crea al
   enviar el primer mensaje) o "Solicitar servicio" (crea una contratación directa).
3. Inicio → botón de publicar → completa categoría, descripción y ubicación; el presupuesto es
   opcional (mínimo `$5.417 COP` si se escribe).
4. Perfil → editar datos, cambiar contraseña, soporte, cambiar de modo, cerrar sesión o eliminar
   cuenta (bloqueada si hay solicitudes activas, como en el backend).

**Profesional (Andrés)**
1. Inicio → "Servicio de Plomería" (consulta directa de Laura) → en "Solicitud de servicio" pulsa
   "Aceptar" o "Rechazar" (las mismas acciones del chat, donde aparecen como "Aceptar solicitud" y
   "Rechazar solicitud") → tras aceptar, "Iniciar servicio" con el código `731204` → "Finalizar
   servicio" → calificar a la clienta.
2. Inicio → "Solicitudes" → elige una abierta (por ejemplo "Cambio de tubería en el baño") →
   "Chat con Marta Ríos" → envía el primer mensaje para crear la postulación.
3. Inicio → "Destape de sifón en el baño" (historial) → "Calificar al cliente" (pendiente).
4. Mi Plan → "Activar Bues Pro" → elige mensual o anual → "Activar con Bold" (pago simulado);
   también permite cancelar y reactivar la renovación.

## Datos y persistencia

- Los datos viven en memoria en `S.db` y se guardan en `localStorage` (`bues_proto_v1`):
  cambios de estado, chats, notificaciones, usuarios registrados, sesión y calificaciones.
- Al recargar, la app arranca en Inicio si hay sesión guardada. "Reiniciar demo" borra el
  almacenamiento y restaura el seed inicial.
- El pago de Bues Pro y los códigos/Google son simulaciones locales; no se envía nada a
  ningún servidor ni se procesa dinero real.
- **Simular otro dispositivo** del panel demo cierra la sesión local sin pasar por el logout
  normal y muestra el mismo aviso de sesión reemplazada que la app real al recibir
  `SESSION_REPLACED` del backend.

## Estructura

| Archivo | Contenido |
| --- | --- |
| `index.html` | Panel demo, teléfono y carga de scripts |
| `styles.css` | Sistema visual (paleta y componentes de Bues App) |
| `data.js` | Seed demo, catálogos y helpers de formato |
| `ui.js` | Iconos, helpers de UI, navegación, overlays y persistencia |
| `screens-auth.js` | Splash, login, registro y recuperación |
| `screens-client.js` | Inicio, profesionales, detalle y publicar solicitud |
| `screens-pro.js` | Inicio pro, Mi Plan y detalle de solicitud pro |
| `screens-shared.js` | Chat, mensajes, historial, notificaciones, soporte y perfil |
| `overlays.js` | Hojas, diálogos y alertas |
| `app.js` | Estado, router y todas las acciones/reglas de negocio |

## Notas

- El **dashboard monitor** muestra una copia de este prototipo en la pestaña **Prototipo**
  (archivos en `Galibu-BE/src/main/resources/monitor/prototipo/`). Si modificas el prototipo
  aquí, copia los archivos actualizados a esa carpeta del backend.
- En la app real, el interruptor de capturas de pantalla se controla solo desde el monitor
  (`Configuración ▸ feature.allowScreenshots`); en el perfil ya no aparece.
- Este prototipo no usa CDN ni librerías externas; el logo es local (`assets/logo.png`).
