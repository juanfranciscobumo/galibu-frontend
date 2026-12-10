package com.galibu.client.ui.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.galibu.core.data.model.*
import com.galibu.core.ui.viewmodels.SharedViewModel
import retrofit2.HttpException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClientViewModel(application: Application) : SharedViewModel(application) {

    /** Push del sistema ante aceptar/iniciar/finalizar/calificar (abre el detalle). */
    override fun dispatchEventPush(notif: com.galibu.core.data.model.AppNotification) {
        // Push de ofertas eliminadas; se ignora.
    }

    fun createJobRequest(category: String, title: String, description: String, budget: Double, address: String, department: String = "Bogotá D.C.", municipality: String = "Bogotá", suggestedPrice: Double? = null,
        photos: List<String>? = null) {
        viewModelScope.launch {
            try {
                showLoading("Publicando solicitud de servicio en Bues App...")
                kotlinx.coroutines.delay(1200)
                repository.createJobRequest(category, title, description, budget, address, department, municipality, suggestedPrice, photos = photos, context = getApplication<Application>())
            } catch (e: Exception) {
                val user = currentUser.value
                val warning = AppNotification(
                    userId = user?.id ?: "",
                    title = "Trabajo Creado Localmente 🛠️",
                    body = "Tu solicitud se guardó en el dispositivo, pero no se sincronizó a Firebase debido a: ${e.localizedMessage}"
                )
                database.appNotificationDao().insertNotification(warning)
            } finally {
                hideLoading()
            }
        }
    }

    fun createJobRequest(
        category: String,
        title: String,
        description: String,
        budget: Double,
        address: String,
        department: String = "Bogotá D.C.",
        municipality: String = "Bogotá",
        suggestedPrice: Double? = null,
        professionalId: String? = null,
        professionalName: String? = null,
        source: String = "PUBLISH",
        photos: List<String>? = null,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                showLoading("Publicando solicitud...")
                kotlinx.coroutines.delay(1000)
                repository.createJobRequest(category, title, description, budget, address, department, municipality, suggestedPrice, professionalId, professionalName, source, photos = photos, context = getApplication<Application>())
                hideLoading()
                onSuccess()
            } catch (e: Exception) {
                hideLoading()
                val message = e.localizedMessage ?: ""
                val isConflict = message.contains("409") || message.contains("Conflict", ignoreCase = true) ||
                    message.contains("activa con esta ubicaci", ignoreCase = true)
                onError(
                    if (isConflict) "Ya tienes una solicitud activa con esta ubicación y categoría. Revísala en Mis solicitudes."
                    else "No se pudo publicar la solicitud. Verifica tu conexión."
                )
                Log.e("ClientViewModel", "Error creando solicitud: ${e.localizedMessage}")
            } finally {
                hideLoading()
            }
        }
    }

    fun startChatWithProfessional(
        proId: String,
        proName: String,
        proSpecialty: String,
        jobId: String? = null,
        direct: Boolean = false,
        onStarted: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                if (direct && jobId.isNullOrBlank()) {
                    // Reutiliza una consulta directa ya abierta; si no existe,
                    // abre un borrador local. Nada se crea en el backend hasta
                    // que el cliente envía el primer mensaje.
                    val existing = repository.findLocalDirectChat(proId)
                    if (existing != null) {
                        // Trae el estado real más reciente antes de abrir el chat.
                        repository.refreshJobDetails(existing.id)
                        onStarted(existing.id)
                        return@launch
                    }
                    val draftId = prepareDirectChatDraft(proId, proName, proSpecialty)
                    if (draftId != null) {
                        onStarted(draftId)
                    } else {
                        showSnackbar("No se pudo abrir el chat. Inténtalo de nuevo.")
                    }
                    return@launch
                }
                showLoading("Iniciando chat...")
                val resolved = repository.resolveChatJobId(proId, proName, proSpecialty, jobId, direct)
                hideLoading()
                if (resolved != null) {
                    onStarted(resolved)
                } else {
                    showSnackbar("No se pudo iniciar el chat. Inténtalo de nuevo.")
                }
            } catch (e: retrofit2.HttpException) {
                hideLoading()
                Log.e("ClientViewModel", "Chat rechazado (${e.code()}): ${e.localizedMessage}")
                showSnackbar(
                    repository.backendErrorMessage(e) ?: "No se pudo iniciar el chat. Inténtalo de nuevo."
                )
            } catch (e: java.io.IOException) {
                hideLoading()
                Log.e("ClientViewModel", "Chat sin conexión: ${e.localizedMessage}")
                showSnackbar("Sin conexión: no se pudo iniciar el chat. Revisa tu internet.")
            } catch (e: Exception) {
                hideLoading()
                Log.e("ClientViewModel", "Error iniciando chat: ${e.localizedMessage}")
                showSnackbar("No se pudo iniciar el chat. Inténtalo de nuevo.")
            } finally {
                hideLoading()
            }
        }
    }

    fun hireProfessional(proId: String, proName: String, proSpecialty: String, hourlyRate: Double?, proBaseHourlyRate: Double? = null, onResult: (String) -> Unit) {
        viewModelScope.launch {
            try {
                showLoading("Enviando solicitud de contratación...")
                val jobId = repository.hireProfessional(proId, proName, proSpecialty, hourlyRate, proBaseHourlyRate)
                hideLoading()
                if (jobId != null) {
                    onResult(jobId)
                } else {
                    showSnackbar("No se pudo enviar la solicitud de contratación. Inténtalo de nuevo.")
                }
            } catch (e: retrofit2.HttpException) {
                hideLoading()
                Log.e("ClientViewModel", "Contratación rechazada (${e.code()}): ${e.localizedMessage}")
                showError(
                    repository.backendErrorMessage(e)
                        ?: "No se pudo enviar la solicitud de contratación. Inténtalo de nuevo."
                )
            } catch (e: java.io.IOException) {
                hideLoading()
                Log.e("ClientViewModel", "Contratación sin conexión: ${e.localizedMessage}")
                showError("Sin conexión: no se pudo enviar la solicitud de contratación.")
            } catch (e: Exception) {
                hideLoading()
                Log.e("ClientViewModel", "Error al contratar profesional: ${e.localizedMessage}")
                showError("No se pudo enviar la solicitud de contratación. Inténtalo de nuevo.")
            } finally {
                hideLoading()
            }
        }
    }

    override fun clientAcceptJob(jobId: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                showLoading("Aceptando al profesional...")
                repository.clientAcceptJob(jobId)
                repository.refreshJobDetails(jobId)
                hideLoading()
                showSnackbar("Profesional aceptado. Pueden iniciar el servicio.")
                onComplete()
            } catch (e: Exception) {
                hideLoading()
                Log.e("ClientViewModel", "Error al aceptar profesional: ${e.localizedMessage}")
                showError("No se pudo aceptar al profesional. Inténtalo de nuevo.")
            } finally {
                hideLoading()
            }
        }
    }

    override fun cancelJob(jobId: String, reason: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                showLoading("Cancelando solicitud...")
                repository.cancelJob(jobId, reason)
                onComplete()
            } catch (e: retrofit2.HttpException) {
                Log.e("ClientViewModel", "Falla cancelar solicitud: ${e.code()} ${e.localizedMessage}")
                showError(
                    repository.backendErrorMessage(e)
                        ?: "No se pudo cancelar la solicitud. Inténtalo de nuevo."
                )
            } catch (e: java.io.IOException) {
                Log.e("ClientViewModel", "Falla cancelar solicitud (red): ${e.localizedMessage}")
                showError("Sin conexión: no se pudo cancelar la solicitud. Revisa tu internet.")
            } catch (e: Exception) {
                Log.e("ClientViewModel", "Falla cancelar solicitud: ${e.localizedMessage}")
                showError("No se pudo cancelar la solicitud. Inténtalo de nuevo.")
            } finally {
                hideLoading()
            }
        }
    }

    /** El cliente también puede finalizar el servicio y calificar al profesional. */
    fun finishService(jobId: String, stars: Int, comment: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                showLoading("Finalizando servicio...")
                kotlinx.coroutines.delay(800)
                repository.finishService(jobId, stars, comment)
                repository.refreshJobDetails(jobId)
                hideLoading()
                onComplete()
            } catch (e: retrofit2.HttpException) {
                hideLoading()
                Log.e("ClientViewModel", "Falla finalizar servicio: ${e.code()} ${e.localizedMessage}")
                val serverMsg = repository.backendErrorMessage(e)
                showAlert("Aviso", serverMsg ?: "No se pudo finalizar el servicio. Inténtalo de nuevo.", true)
            } catch (e: java.io.IOException) {
                hideLoading()
                Log.e("ClientViewModel", "Falla finalizar servicio (red): ${e.localizedMessage}")
                showAlert("Aviso", "Sin conexión: no se pudo finalizar el servicio. Verifica tu internet.", true)
            } catch (e: Exception) {
                hideLoading()
                Log.e("ClientViewModel", "Falla finalizar servicio: ${e.localizedMessage}")
                showAlert("Aviso", "No se pudo finalizar el servicio. Inténtalo de nuevo.", true)
            } finally {
                hideLoading()
            }
        }
    }

    /**
     * Finaliza el servicio sin calificar. La calificación es opcional: si el
     * cliente cierra la hoja de estrellas, el trabajo se cierra igual y puede
     * calificar más tarde desde el historial.
     */
    fun finishServiceWithoutRating(jobId: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                showLoading("Finalizando servicio...")
                repository.finishService(jobId)
                repository.refreshJobDetails(jobId)
                hideLoading()
                onComplete()
            } catch (e: retrofit2.HttpException) {
                hideLoading()
                Log.e("ClientViewModel", "Falla finalizar servicio: ${e.code()} ${e.localizedMessage}")
                val serverMsg = repository.backendErrorMessage(e)
                showAlert("Aviso", serverMsg ?: "No se pudo finalizar el servicio. Inténtalo de nuevo.", true)
            } catch (e: java.io.IOException) {
                hideLoading()
                Log.e("ClientViewModel", "Falla finalizar servicio (red): ${e.localizedMessage}")
                showAlert("Aviso", "Sin conexión: no se pudo finalizar el servicio. Verifica tu internet.", true)
            } catch (e: Exception) {
                hideLoading()
                Log.e("ClientViewModel", "Falla finalizar servicio: ${e.localizedMessage}")
                showAlert("Aviso", "No se pudo finalizar el servicio. Inténtalo de nuevo.", true)
            } finally {
                hideLoading()
            }
        }
    }
}

