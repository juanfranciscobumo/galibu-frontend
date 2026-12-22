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
| 04 | `04-cliente-chat-acordar-y-contratar.svg` | Chat con el profesional: acuerdan el precio y el cliente contrata. |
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
| 14 | `14-profesional-detalle-solicitud.svg` | Detalle de solicitud: precio ofertado por el cliente y acuerdo por chat. |
| 15 | `15-profesional-chat-borrador-postulacion.svg` | Chat en borrador: el primer mensaje envía la postulación. |
| 16 | `16-profesional-postulacion-enviada.svg` | Postulación enviada a la espera de que el cliente elija. |
| 17 | `17-profesional-consulta-directa-recibida.svg` | Consulta directa recibida; aceptar o rechazar desde el chat. |
| 18 | `18-profesional-rechazar-solicitud-dialogo.svg` | Diálogo para rechazar una solicitud directa. |
| 19 | `19-profesional-servicio-aceptado.svg` | Servicio aceptado; acción Iniciar servicio. |
| 20 | `20-profesional-introducir-codigo.svg` | Diálogo para ingresar el código del cliente. |
| 21 | `21-profesional-servicio-en-curso.svg` | Servicio en curso; acción Finalizar servicio. |
| 22 | `22-profesional-finalizar-servicio.svg` | Diálogo de confirmación para finalizar. |
| 23 | `23-profesional-calificar-cliente.svg` | Hoja de calificación del cliente. |

## Reglas reflejadas en los mockups

- **Tarjeta de persona:** misma jerarquía en ambos roles (foto/avatar con borde
  azul, nombre en dos renglones, calificación y número de reseñas, ubicación y
  flecha de reseñas). Implementada en `PersonSummaryCard` / `PersonRatingsSheet`.
- **Precio acordado por chat:** no hay flujo de oferta/contraoferta ni precio
  propuesto. El monto publicado es solo referencia; el profesional y el cliente
  acuerdan el precio y los detalles en el chat, y el cliente contrata/acepta al
  profesional desde la conversación. La postulación del profesional se envía
  con su primer mensaje en el chat.
- **Código de verificación:** solo aparece en el cliente cuando hay profesional
  asignado y contratación aceptada; nunca se muestra en `OPEN`, en negociación
  ni en el lado del profesional. Se consume al iniciar el servicio.
- **Estados separados:** solicitud publicada/abierta, negociación, aceptada,
  en progreso, finalizada y calificación pendiente se representan con píldoras
  y mensajes distintos.

## Nota sobre precios y campos residuales

No existe flujo de oferta/contraoferta ni precio propuesto: el acuerdo es por
chat y el backend no persiste el precio pactado. Los campos residuales
(`counterOffer*`, `finalPrice`) y la tabla `bids` eliminada en `V25` no forman
parte del flujo; quedan como deuda técnica a limpiar cuando se decida.
