# Bues App · Arquitectura y flujos homologados de solicitudes

Documento de referencia de la refactorización (fases de diagnóstico, diseño y
diagramas). Refleja el estado real del código tras los cambios de homologación
y deja explícitos los pendientes que requieren decisión de negocio.

## 1. Arquitectura

| Capa | Tecnología | Rol |
|---|---|---|
| Apps Android | Kotlin + Jetpack Compose (`:client-app`, `:professional-app`, `:core`) | UI cliente y profesional; componentes compartidos en `:core`. |
| Persistencia local | Room + `GalibuRepository` | Caché/offline y sincronización de solicitudes, chats, usuarios, calificaciones. |
| API | Spring Boot 3 + JPA + Flyway (`Galibu-BE`) | Fuente de verdad de solicitudes, usuarios, chat, pagos, suscripciones, notificaciones. |
| Base de datos | MySQL 8 en OCI (`galibu-db`) | Esquema versionado por migraciones Flyway `V1`–`V35`. |
| Despliegue | OCI VM + Podman + Caddy (HTTPS) | Contenedores `galibu-backend`, `galibu-db`, `galibu-caddy`; volúmenes `galibu_db_data`, `galibu_caddy_data`, `galibu_caddy_config`. Sin Render. |
| Firebase | FCM + Storage | Solo notificaciones push y almacenamiento de fotos/documentos. **No hay Firestore** para datos de negocio. |
| Otros servicios | Google Sign-In (verificación de `idToken`), Resend/SMTP (recuperación de contraseña), Bold (billetera/pagos) | Autenticación, correo transaccional y pagos. |

Regla de oro: **backend + Room son la fuente de verdad**; la app no escribe
datos de negocio en Firestore.

```
Cliente / Profesional (Android, Compose + Room)
        │  HTTPS/JSON (JWT)
        ▼
Caddy (TLS) ──► galibu-backend (Spring Boot)
                    │ JPA + Flyway
                    ▼
                 galibu-db (MySQL)
        │
        ├──► Firebase Storage (fotos) / FCM (push)
        └──► Resend/SMTP (correo de recuperación)
```

## 2. Reglas de negocio homologadas

### 2.1 Flujo de precio (aclarado por negocio)
- **No existe flujo de oferta/contraoferta** ni precio propuesto.
- El monto que el cliente ingresa al crear la solicitud (`budgetMin` /
  `suggestedPrice`) y la tarifa que cobra el profesional (`proHourlyRate`)
  son **opcionales**: son una base/referencia, **no el precio real**. Si no se
  ingresan, la UI muestra “Precio a convenir”.
- El profesional y el cliente **acuerdan precio y detalles por el chat**.
- La postulación del profesional se crea cuando envía su **primer mensaje**
  en el chat abierto con “Contactar”. No hay formulario de propuesta.
- El cliente acepta/contrata al profesional desde el chat (“Contratar
  profesional”).
- El backend no persiste el precio finalmente acordado. Los campos
  `counterOffer*` / `finalPrice` son residuales y no se escriben; `bids` se
  eliminó en `V25`. El frontend ya no muestra tarjeta de “Acordar precio”,
  hoja de presupuesto propuesto, diálogo de contraoferta ni montos fijos
  (`20000.0`); toda cifra visible se rotula como presupuesto de referencia o
  “Precio a convenir”.

### 2.2 Estados
Estados canónicos actuales (String en `Job.status`):

| Etapa | Estados | Significado |
|---|---|---|
| Solicitud | `OPEN` | Solicitud publicada, sin profesional asignado. |
| Solicitud | `ASSIGNED` | Solicitud publicada ya cubierta por un profesional elegido. |
| Contratación | `NEGOTIATING` | Consulta directa o postulación hija en conversación. |
| Contratación | `ACCEPTED` | Contratación/postulación aceptada; pendiente de iniciar. |
| Ejecución | `IN_PROGRESS` | Servicio iniciado con código de verificación. |
| Cierre | `COMPLETED` | Servicio finalizado; ventana de calificación. |
| Cierre | `CANCELLED` / `CLOSED` | Cancelada o cerrada. |

Estados legacy (`NEGOCIANDO`, `ACEPTADO`, `EN_PROGRESO`, `COMPLETADO`,
`CANCELADO`, `CERRADO`, `PENDIENTE_CALIFICACION`) siguen tolerándose en
algunas lecturas para compatibilidad con datos antiguos. La separación formal
en enums/máquina de estados explícita queda como deuda técnica.

### 2.3 Código de verificación
- Se genera de 6 dígitos al crear la solicitud.
- **Solo lo ve el cliente dueño** y solo cuando hay profesional asignado y la
  contratación está en `ACCEPTED` (hija) o `ASSIGNED` (padre).
- Nunca se expone al profesional ni en `OPEN`, `NEGOTIATING`, `IN_PROGRESS` o
  estados cerrados.
- **Un solo uso:** al iniciar el servicio se valida contra el job y se consume
  (`verificationCode = null`) en el hijo y en el padre.
- Con bloqueo pesimista por solicitud y límite de intentos (rate limit en
  memoria) para evitar doble uso o fuerza bruta.

### 2.4 Calificaciones
- Solo se califica con el servicio `IN_PROGRESS` o `COMPLETED`.
- Una calificación por participante y solicitud (`existsByJobIdAndRaterId`);
  cliente y profesional califican de forma recíproca e independiente.
- El promedio del calificado se recalcula **después** de bloquear la solicitud
  y al usuario calificado (evita *lost updates* concurrentes).
- `finishService` permite calificar opcionalmente al cerrar; un reintento con
  el servicio ya `COMPLETED` registra solo la calificación faltante sin repetir
  mensajes de sistema ni notificaciones.

## 3. Flujo indirecto (solicitud publicada con postulaciones)

```mermaid
sequenceDiagram
    actor C as Cliente
    actor P as Profesional
    participant API as Backend
    rect rgb(240,247,255)
    Note over C,API: 1. Publicar solicitud
    C->>API: POST /api/jobs (sin professionalId)
    API-->>C: Job OPEN + código (oculto en DTO)
    end
    rect rgb(240,255,245)
    Note over P,API: 2. Postularse desde el chat
    P->>API: POST /api/jobs/{parent}/apply (primer mensaje)
    API-->>P: Job hijo APP NEGOTIATING (copia datos del padre)
    P-->>C: Chat: acuerdan precio y detalles (sin oferta/contraoferta)
    end
    rect rgb(255,250,235)
    Note over C,API: 3. Aceptar postulación (desde el chat)
    C->>API: POST /api/jobs/{app}/client-accept
    API->>API: lock app → lock padre
    API->>API: app ACCEPTED; padre ASSIGNED + professionalId/Name
    API->>API: hermanas NEGOTIATING/ACCEPTED → CANCELLED
    end
    rect rgb(240,247,255)
    Note over P,API: 4. Iniciar y finalizar
    P->>API: POST /api/jobs/{app}/start (código)
    API->>API: lock app → lock padre; valida y consume código
    API-->>P: IN_PROGRESS
    P->>API: POST /api/jobs/{app}/finish
    API->>API: COMPLETED; padre CLOSED; contadores +1
    end
    rect rgb(255,250,235)
    Note over C,P: 5. Calificaciones recíprocas
    C->>API: POST /api/jobs/{job}/ratings (al profesional)
    P->>API: POST /api/jobs/{job}/ratings (al cliente)
    end
```

Reglas del padre: al aceptar una postulación, el padre pasa a `ASSIGNED` con
el `professionalId`/`professionalName` del elegido para que el detalle del
cliente muestre su tarjeta (foto, nombre, reseñas) igual que en contratación
directa. Al cancelar una postulación `ACCEPTED`, el padre vuelve a `OPEN` y se
limpia el profesional.

**Cancelación (regla confirmada):** cancelar la solicitud padre cancela
todas sus postulaciones hijas activas (`NEGOTIATING`, `ACCEPTED` e
`IN_PROGRESS`), deja en cada una `completionReview = "La solicitud fue
cancelada"`, publica mensaje de sistema en cada chat y notifica a cada
profesional. Los hijos se bloquean con `findByIdForUpdate` durante la
cancelación. Una consulta directa (sin `parentJobId`) no tiene hijas.

**¿Cuándo una solicitud tiene hijas?** Solo las solicitudes publicadas
(`OPEN`) que reciben postulaciones: cada profesional que envía su primer
mensaje crea un job hijo `app_*` con `parentJobId` apuntando al padre. Una
solicitud con 3 postulantes tiene 1 padre y 3 hijos, cada uno con su propio
chat. Al elegir a uno, el padre queda `ASSIGNED` y las demás hijas se cancelan
(la elegida pasa a `ACCEPTED`).

## 4. Flujo directo (consulta/contratación directa)

```mermaid
flowchart LR
    A[Cliente elige profesional<br/>POST /api/jobs con professionalId] --> B[Job NEGOTIATING<br/>código oculto]
    B --> C{Acuerdo por chat}
    C -->|Profesional acepta<br/>POST /professional-accept| D[ACCEPTED]
    C -->|Cliente cancela| X[CANCELLED]
    D --> E[Profesional inicia con código<br/>POST /start]
    E --> F[IN_PROGRESS<br/>código consumido]
    F --> G[Finaliza<br/>POST /finish]
    G --> H[COMPLETED]
    H --> I[Calificaciones recíprocas]
    B -.->|Inicio directo permitido si no es postulación<br/>con código + paywall| E
```

En contratación directa, `startService` acepta `NEGOTIATING` o `ACCEPTED`
cuando no es una postulación hija (si es hija exige `ACCEPTED`). El monto
publicado es referencial; el acuerdo es por chat.

## 5. Concurrencia y atomicidad

Todos los métodos mutadores de `JobService` son `@Transactional` y toman
bloqueo pesimista (`SELECT ... FOR UPDATE` vía `findByIdForUpdate`):

| Operación | Bloqueos |
|---|---|
| `apply` | padre |
| `clientAccept` | postulación → padre |
| `rejectApplication` | postulación |
| `professionalAccept` | solicitud |
| `cancel` | solicitud → hijos activos (si es padre) / padre (si es hija) |
| `startService` | solicitud → padre |
| `finishService` | solicitud → padre; usuarios en `incrementCompletedJobs` |
| `delete` | solicitud |
| `RatingService.rate` | solicitud → usuario calificado (antes de guardar/leer promedio) |

Convención general: solicitud/postulación → padre → usuario. PostgreSQL/MySQL
resuelven posibles deadlocks transaccionales con rollback; el objetivo es que
dos operaciones concurrentes no acepten dos profesionales, no dupliquen
postulaciones ni consuman dos veces el código.

## 6. Componentes de UI compartidos (`:core`)

- `PersonSummaryCard` y `PersonRatingsSheet` (en
  `core/src/main/java/com/galibu/core/ui/components/PersonSummaryCard.kt`):
  tarjeta y hoja de reseñas únicas para cliente y profesional.
- `splitPersonName`: nombre en dos renglones (test `PersonNameTest`).
- En el detalle del cliente hay **una sola** variable de visibilidad
  (`showProfessionalCard`) para tarjeta, carga de reseñas y hoja de
  calificaciones.
- Referencias visuales: `docs/mockups/index.html` (23 pantallas SVG).

## 7. Pruebas

- Backend: `./gradlew test --console=plain` (JUnit 5 + Mockito; 156+ tests).
  Cubre estados, paywall, código de verificación (visibilidad y consumo),
  propagación al padre, reapertura, locks usados por cada transición y orden
  de bloqueo en calificaciones.
- Frontend: `./gradlew :core:testDebugUnitTest :client-app:compileDebugKotlin
  :professional-app:compileDebugKotlin --console=plain`.

## 8. Pendientes y deuda técnica

Requieren decisión de negocio o trabajo posterior; no se cambiaron para no
inventar reglas:
1. **Estados legacy** y uso de String en `Job.status`: evaluar enum/migración y
   retirar alias antiguos.
2. **Precio pactado**: si negocio algún día quiere registrar el monto acordado
   (sin flujo de oferta/contraoferta), definir campo/migración; hoy no se
   persiste.
3. **Campos residuales** `counterOffer*`/`finalPrice` en modelo/BD y API:
   el frontend ya no los usa ni muestra flujos de oferta/contraoferta; limpiar
   en backend y migración cuando se apruebe.
4. **Rate limit en memoria** (`startServiceAttempts`, rate limit de solicitudes,
   monitor): se reinicia con el proceso y no se comparte entre instancias.
5. **Hilos `chat_*`**: omiten el control de duplicados de solicitudes porque no
   son solicitudes de servicio; validar que cualquier nuevo origen de solicitud
   directa use los prefijos/validaciones correctas.
6. **Validación en dispositivo físico** de los flujos de tarjeta, código de un
   solo uso, aceptación de postulación y chat.
7. **Operación**: cierre del puerto 8080 cuando HTTPS esté adoptado en todos
   los dispositivos; purga del dump en historial Git + rotación de secretos
   (requiere decisión y force-push).

## 9. Reglas confirmadas por negocio

- Precio: no hay oferta/contraoferta; montos de solicitud y tarifa del
  profesional son opcionales y solo referencia; el precio real se acuerda por
  chat y no se persiste.
- Cancelación: cancelar una solicitud padre **sí** cancela todas sus hijas
  activas, incluidas las que están `IN_PROGRESS` (cubierto por el test
  `cancelParentCancelsAllActiveChildApplicationsIncludingInProgress`).
