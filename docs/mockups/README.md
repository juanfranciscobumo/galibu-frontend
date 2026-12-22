# Mockups de referencia · Bues App

23 pantallas individuales en SVG (sin collage) que documentan el flujo
homologado de solicitudes directas e indirectas en la app cliente y la app
profesional. Identidad visual: Material Design 3, fondo `#F8FAFC`, azul
principal `#0066FF`, tarjetas blancas con borde `#E2E8F0` y radio 16.

## Cómo regenerarlos

```bash
python docs/mockups/generate_mockups.py
```

Abrir `docs/mockups/index.html` en un navegador para ver la galería completa.

## Listado

### Cliente (01–12)

| # | Archivo | Escenario |
|---|---------|-----------|
| 01 | `01-cliente-indirecta-sin-postulaciones.svg` | Solicitud publicada abierta, sin postulaciones ni tarjeta de profesional. |
| 02 | `02-cliente-indirecta-una-postulacion.svg` | Una postulación; tarjeta homologada con badge “Postulado” y chat. |
| 03 | `03-cliente-indirecta-multiples-postulaciones.svg` | Varias postulaciones apiladas. |
| 04 | `04-cliente-detalle-propuesta-precio.svg` | Propuesta: presupuesto de referencia separado del precio propuesto. |
| 05 | `05-cliente-directa-enviada.svg` | Contratación directa enviada; sin código de verificación. |
| 06 | `06-cliente-directa-pendiente-aceptacion.svg` | Contratación directa esperando aceptación. |
| 07 | `07-cliente-profesional-aceptado.svg` | Profesional aceptado; contratación aceptada. |
| 08 | `08-cliente-codigo-disponible.svg` | Código de verificación visible solo para el cliente. |
| 09 | `09-cliente-servicio-en-curso.svg` | Servicio iniciado; código consumido y calificación bloqueada. |
| 10 | `10-cliente-servicio-terminado.svg` | Servicio finalizado; acción para calificar. |
| 11 | `11-cliente-calificar-profesional.svg` | Hoja de calificación del profesional. |
| 12 | `12-cliente-calificacion-enviada.svg` | Confirmación de calificación enviada. |

### Profesional (13–23)

| # | Archivo | Escenario |
|---|---------|-----------|
| 13 | `13-profesional-solicitudes-disponibles.svg` | Listado de solicitudes disponibles. |
| 14 | `14-profesional-detalle-solicitud.svg` | Detalle de solicitud con tarjeta de cliente homologada. |
| 15 | `15-profesional-enviar-propuesta.svg` | Formulario de propuesta: referencia + precio propuesto. |
| 16 | `16-profesional-propuesta-enviada.svg` | Confirmación de propuesta enviada. |
| 17 | `17-profesional-contratacion-directa-recibida.svg` | Contratación directa recibida. |
| 18 | `18-profesional-aceptar-rechazar-contratacion.svg` | Diálogo aceptar / rechazar contratación. |
| 19 | `19-profesional-servicio-aceptado.svg` | Servicio aceptado; acción Iniciar servicio. |
| 20 | `20-profesional-introducir-codigo.svg` | Diálogo para ingresar el código del cliente. |
| 21 | `21-profesional-servicio-en-curso.svg` | Servicio en curso; acción Finalizar servicio. |
| 22 | `22-profesional-finalizar-servicio.svg` | Diálogo de confirmación para finalizar. |
| 23 | `23-profesional-calificar-cliente.svg` | Hoja de calificación del cliente. |

## Reglas reflejadas en los mockups

- **Tarjeta de persona:** misma jerarquía en ambos roles (foto/avatar con borde
  azul, nombre en dos renglones, calificación y número de reseñas, ubicación y
  flecha de reseñas). Implementada en `PersonSummaryCard` / `PersonRatingsSheet`.
- **Presupuesto de referencia ≠ precio propuesto:** en la solicitud el monto
  publicado se rotula como “Presupuesto de referencia”; el precio de la
  propuesta se muestra aparte.
- **Código de verificación:** solo aparece en el cliente cuando hay profesional
  asignado y contratación aceptada; nunca se muestra en `OPEN`, en negociación
  ni en el lado del profesional. Se consume al iniciar el servicio.
- **Estados separados:** solicitud publicada/abierta, negociación, aceptada,
  en progreso, finalizada y calificación pendiente se representan con píldoras
  y mensajes distintos.

## Pendientes de negocio (no implementados en backend)

- El backend actual no persiste un **precio propuesto** ni un precio final
  (los campos `counterOffer*`/`finalPrice` existen pero no se escriben y el
  flujo de `bids` fue eliminado en la migración `V25`). Los mockups 04, 15 y 16
  muestran el diseño objetivo; para implementarlo se requiere decisión de
  negocio, columnas/migración Flyway y endpoints de propuesta.
