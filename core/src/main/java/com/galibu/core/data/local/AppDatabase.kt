package com.galibu.core.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.galibu.core.data.model.*

@Database(
    entities = [
        UserProfile::class,
        JobRequest::class,
        ChatMessage::class,
        AppNotification::class
    ],
    version = 29,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun jobRequestDao(): JobRequestDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun appNotificationDao(): AppNotificationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /** v12 -> v13: solicitud relacionada en notificaciones (nullable, sin pérdida). */
        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_notifications ADD COLUMN jobId TEXT")
            }
        }

        /** v13 -> v14: origen de la solicitud (PUBLISH/DIRECTORY, nullable). */
        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE job_requests ADD COLUMN source TEXT")
            }
        }

        /** v14 -> v15: descripción del portafolio del profesional (nullable). */
        private val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profiles ADD COLUMN workDescription TEXT")
            }
        }

        /** v15 -> v16: fotos adjuntas a la solicitud (nullable). */
        private val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE job_requests ADD COLUMN photos TEXT")
            }
        }

        /** v16 -> v17: proveedor de autenticación para saber si la cuenta es Google. */
        private val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE user_profiles ADD COLUMN authProvider TEXT NOT NULL DEFAULT 'LOCAL'"
                )
            }
        }

        /** v17 -> v18: trabajos gratuitos de cortesía restantes para profesionales. */
        private val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profiles ADD COLUMN freeAcceptancesRemaining INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * v18 -> v19: suscripción Pro del profesional.
         *
         * La tabla se reconstruye (no basta con ALTER) porque la versión 18
         * conserva la columna legada `freeAcceptancesRemaining` y Room rechaza
         * cualquier columna que no esté declarada en el entity. Recrear la
         * tabla deja el esquema idéntico al que crea una instalación nueva.
         */
        private val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `user_profiles_new`")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_profiles_new` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `phone` TEXT NOT NULL,
                        `role` TEXT NOT NULL,
                        `isVerified` INTEGER NOT NULL,
                        `rating` REAL NOT NULL,
                        `completedJobs` INTEGER NOT NULL,
                        `balance` REAL NOT NULL,
                        `subscriptionPlan` TEXT NOT NULL,
                        `subscriptionStatus` TEXT NOT NULL,
                        `subscriptionExpiresAt` INTEGER,
                        `documentType` TEXT,
                        `documentPhotoSimulatedUrl` TEXT,
                        `workCategory` TEXT,
                        `verificationStatus` TEXT NOT NULL,
                        `password` TEXT NOT NULL,
                        `profilePhotoUrl` TEXT,
                        `department` TEXT,
                        `municipality` TEXT,
                        `address` TEXT,
                        `workPhotos` TEXT,
                        `workDescription` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        `hourlyRate` REAL,
                        `acceptedTerms` INTEGER NOT NULL,
                        `authProvider` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `user_profiles_new` (
                        `id`, `name`, `email`, `phone`, `role`, `isVerified`, `rating`,
                        `completedJobs`, `balance`, `subscriptionPlan`, `subscriptionStatus`,
                        `subscriptionExpiresAt`, `documentType`, `documentPhotoSimulatedUrl`,
                        `workCategory`, `verificationStatus`, `password`, `profilePhotoUrl`,
                        `department`, `municipality`, `address`, `workPhotos`, `workDescription`,
                        `createdAt`, `hourlyRate`, `acceptedTerms`, `authProvider`
                    )
                    SELECT
                        `id`, `name`, `email`, `phone`, `role`, `isVerified`, `rating`,
                        `completedJobs`, `balance`, 'FREE', 'NONE', NULL, `documentType`,
                        `documentPhotoSimulatedUrl`, `workCategory`, `verificationStatus`,
                        `password`, `profilePhotoUrl`, `department`, `municipality`, `address`,
                        `workPhotos`, `workDescription`, `createdAt`, `hourlyRate`,
                        `acceptedTerms`, `authProvider`
                    FROM `user_profiles`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `user_profiles`")
                db.execSQL("ALTER TABLE `user_profiles_new` RENAME TO `user_profiles`")
            }
        }

        /**
         * v19 -> v20: detalle de la cotizacion del profesional (Fase 2b).
         * Todos los campos tienen default, asi que la tabla existente se migra
         * sin perder ofertas ya guardadas.
         */
        private val MIGRATION_19_20 = object : Migration(19, 20) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bids ADD COLUMN quoteType TEXT NOT NULL DEFAULT 'ESTIMATED'")
                db.execSQL("ALTER TABLE bids ADD COLUMN visitRequired INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE bids ADD COLUMN visitFee REAL")
                db.execSQL("ALTER TABLE bids ADD COLUMN materialsIncluded INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE bids ADD COLUMN materialsCost REAL")
                db.execSQL("ALTER TABLE bids ADD COLUMN counterRound INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * v20 -> v21: fecha/hora agendada de la visita tecnica (nullable).
         */
        private val MIGRATION_20_21 = object : Migration(20, 21) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bids ADD COLUMN visitScheduledAt INTEGER")
            }
        }

        /**
         * v21 -> v22: solicitud padre de una postulación (nullable, sin pérdida).
         */
        private val MIGRATION_21_22 = object : Migration(21, 22) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE job_requests ADD COLUMN parentJobId TEXT")
            }
        }
        /**
         * v22 -> v23: elimina la tabla `bids` (muerta desde que las postulaciones
         * son `Job` hijos con parentJobId). Sin pérdida de datos útiles.
         */
        private val MIGRATION_22_23 = object : Migration(22, 23) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `bids`")
            }
        }


        /** v23 -> v24: código de verificación de 6 dígitos para iniciar el servicio. */
        private val MIGRATION_23_24 = object : Migration(23, 24) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE job_requests ADD COLUMN verificationCode TEXT")
            }
        }

        /**
         * v24 -> v25: limpia fotos gigantes ya guardadas.
         *
         * Las fotos base64 viven en `job_requests.photos`. Una fila que supera
         * el límite de CursorWindow (~2 MB) rompe `getAllJobsFlow` con
         * "Couldn't read row N, col 0 from CursorWindow". Las fotos completas
         * siguen en el backend; aquí solo se descarta la copia local que no
         * cabe. `length()` se evalúa dentro de SQLite, sin cargar el texto en
         * un CursorWindow.
         */
        private val MIGRATION_24_25 = object : Migration(24, 25) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "UPDATE job_requests SET photos = NULL " +
                        "WHERE photos IS NOT NULL AND length(photos) > 900000"
                )
            }
        }

        /**
         * v25 -> v26: rescata filas version25 + `photos` original/oversized.
         * Las condiciones `LIKE` sólo devuelven ids internamente; no cargan la
         * columna gigante en un `CursorWindow`.
         */
        private val MIGRATION_25_26 = object : Migration(25, 26) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "UPDATE job_requests SET photos = NULL WHERE photos IS NOT NULL AND (" +
                        "length(photos) > 900000 " +
                        "OR photos LIKE '%data:image%' " +
                        "OR photos LIKE '%base64%' " +
                        "OR photos LIKE '%content://%' " +
                        "OR photos LIKE '%file://%' " +
                        "OR photos LIKE '%http://%'" +
                        ")"
                )
            }
        }

        /** v26 -> v27: cola de envío de chat sin conexión (pendingSync). */
        private val MIGRATION_26_27 = object : Migration(26, 27) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE chat_messages ADD COLUMN pendingSync INTEGER NOT NULL DEFAULT 0")
            }
        }

        /** v27 -> v28: limpia la contraseña legada en texto plano (columna sin uso). */
        private val MIGRATION_27_28 = object : Migration(27, 28) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE user_profiles SET password = ''")
            }
        }

        /** v28 -> v29: guarda la última actualización del job (el backend ya la envía). */
        private val MIGRATION_28_29 = object : Migration(28, 29) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE job_requests ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ofreceya_database"
                )
                .addMigrations(
                    MIGRATION_12_13,
                    MIGRATION_13_14,
                    MIGRATION_14_15,
                    MIGRATION_15_16,
                    MIGRATION_16_17,
                    MIGRATION_17_18,
                    MIGRATION_18_19,
                    MIGRATION_19_20,
                    MIGRATION_20_21,
                    MIGRATION_21_22,
                    MIGRATION_22_23,
                    MIGRATION_23_24,
                    MIGRATION_24_25,
                    MIGRATION_25_26,
                    MIGRATION_26_27,
                    MIGRATION_27_28,
                    MIGRATION_28_29
                )
                // Sin fallback destructivo general: una ruta de migración faltante
                // debe fallar visible, no borrar en silencio la BD del usuario.
                // Solo se permite recrear en downgrade (versión mayor a menor).
                .fallbackToDestructiveMigrationOnDowngrade(true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

