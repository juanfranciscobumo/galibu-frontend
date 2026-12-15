package com.galibu.core.ui.screens.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galibu.core.ui.components.PasswordField
import com.galibu.core.ui.viewmodels.SharedViewModel
import com.galibu.core.ui.theme.*
import com.galibu.core.ui.theme.Radius
import com.galibu.core.ui.theme.PolishBlue
import com.galibu.core.ui.theme.ErrorRed
import com.galibu.core.ui.theme.PolishDark
import com.galibu.core.ui.theme.PolishGrayText
import com.galibu.core.ui.theme.WarningAmber

private val RecoveryBrandBlue = PolishBlue
private val RecoveryTextMain = PolishDark
private val RecoveryTextSec = PolishGrayText
private val RecoveryError = ErrorRed

/**
 * Pantalla de recuperación de contraseña en 2 pasos:
 * 1) correo -> el backend envía un código de 6 dígitos.
 * 2) código + nueva contraseña -> restablece la contraseña.
 *
 * El backend avisa con error claro si la cuenta es de Google (para no fingir
 * un envío que nunca ocurrirá); si el correo no existe o es local, responde
 * igual que antes (no revela el registro). El código vence en 15 minutos.
 */
@Composable
fun ForgotPasswordRecoveryScreen(
    viewModel: SharedViewModel,
    email: String,
    onEmailChange: (String) -> Unit,
    code: String,
    onCodeChange: (String) -> Unit,
    newPassword: String,
    onNewPasswordChange: (String) -> Unit,
    confirmNewPassword: String,
    onConfirmNewPasswordChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onPasswordUpdated: () -> Unit
) {
    var step by rememberSaveable { mutableIntStateOf(1) }
    var step1Email by rememberSaveable { mutableStateOf(email) }
    var showNewPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var confirmedEmail by rememberSaveable { mutableStateOf("") }

    val back = {
        when {
            step == 2 -> {
                step = 1
                localError = null
            }
            else -> onDismiss()
        }
    }
    BackHandler { back() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = back,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(Radius.Md))
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = RecoveryTextMain,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = if (step == 3) "Contraseña actualizada" else "Recuperar contraseña",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = RecoveryTextMain,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            if (step != 3) {
                Spacer(modifier = Modifier.height(14.dp))
            }

            when (step) {
                1 -> {
                    Text(
                        text = "Ingresa tu correo electrónico y te enviaremos un código de 6 dígitos para restablecer tu contraseña.",
                        style = MaterialTheme.typography.titleSmall,
                        color = RecoveryTextSec,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                    )

                    Spacer(modifier = Modifier.height(36.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { onEmailChange(it); localError = null },
                        placeholder = { Text("Correo electrónico", color = RecoveryTextSec) },
                        singleLine = true,
                        shape = RoundedCornerShape(Radius.Md),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = RecoveryBrandBlue,
                            unfocusedBorderColor = PolishBorder,
                            focusedTextColor = RecoveryTextMain,
                            unfocusedTextColor = RecoveryTextMain
                        ),
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    )

                    if (localError != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = localError!!,
                            color = RecoveryError,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = {
                            val targetEmail = email.trim().lowercase()
                            if (targetEmail.isEmpty()) {
                                localError = "Por favor, ingresa tu correo electrónico."
                                return@Button
                            }
                            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(targetEmail).matches()) {
                                localError = "Por favor, ingresa un correo electrónico válido."
                                return@Button
                            }
                            localError = null
                            viewModel.sendPasswordResetEmail(targetEmail) { error ->
                                if (error == null) {
                                    confirmedEmail = targetEmail
                                    onCodeChange("")
                                    onNewPasswordChange("")
                                    onConfirmNewPasswordChange("")
                                    step = 2
                                } else {
                                    localError = error
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RecoveryBrandBlue),
                        shape = RoundedCornerShape(Radius.Lg),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text(
                            text = "Enviar código",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Si tu cuenta fue creada con Google, inicia sesión con el botón de Google: esas cuentas no reciben código por correo. La recuperación por correo aplica para cuentas con contraseña.",
                        style = MaterialTheme.typography.bodySmall,
                        color = RecoveryTextSec,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                    )
                }

                2 -> {
                    Text(
                        text = "Enviamos un código de 6 dígitos a $confirmedEmail. Vence en 15 minutos. Ingrésalo y escribe tu nueva contraseña.",
                        style = MaterialTheme.typography.titleSmall,
                        color = RecoveryTextSec,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    OutlinedTextField(
                        value = code,
                        onValueChange = { input -> onCodeChange(input.filter { it.isDigit() }.take(6)); localError = null },
                        placeholder = { Text("Código de 6 dígitos", color = RecoveryTextSec) },
                        singleLine = true,
                        shape = RoundedCornerShape(Radius.Md),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = RecoveryBrandBlue,
                            unfocusedBorderColor = PolishBorder,
                            focusedTextColor = RecoveryTextMain,
                            unfocusedTextColor = RecoveryTextMain
                        ),
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    PasswordField(
                        value = newPassword,
                        onValueChange = { onNewPasswordChange(it); localError = null },
                        label = "Nueva contraseña (mínimo 8 caracteres)",
                        visible = showNewPassword,
                        onToggleVisibility = { showNewPassword = !showNewPassword },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    PasswordField(
                        value = confirmNewPassword,
                        onValueChange = { onConfirmNewPasswordChange(it); localError = null },
                        label = "Confirmar nueva contraseña",
                        visible = showConfirmPassword,
                        onToggleVisibility = { showConfirmPassword = !showConfirmPassword },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (localError != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = localError!!,
                            color = RecoveryError,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = {
                            when {
                                code.length != 6 -> {
                                    localError = "Ingresa el código de 6 dígitos enviado a tu correo."
                                }
                                newPassword.length < 8 -> {
                                    localError = "La nueva contraseña debe tener al menos 8 caracteres."
                                }
                                newPassword != confirmNewPassword -> {
                                    localError = "Las contraseñas no coinciden."
                                }
                                else -> {
                                    localError = null
                                    viewModel.resetPassword(confirmedEmail, code, newPassword) { error ->
                                        if (error == null) {
                                            step = 3
                                        } else {
                                            localError = error
                                        }
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RecoveryBrandBlue),
                        shape = RoundedCornerShape(Radius.Lg),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text(
                            text = "Restablecer contraseña",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(
                        onClick = {
                            localError = null
                            viewModel.sendPasswordResetEmail(confirmedEmail) { error ->
                                if (error == null) {
                                    onCodeChange("")
                                    onNewPasswordChange("")
                                    onConfirmNewPasswordChange("")
                                    viewModel.showAlert("Aviso", "Te enviamos un código nuevo a $confirmedEmail.")
                                } else {
                                    localError = error
                                }
                            }
                        }
                    ) {
                        Text("Reenviar código", color = RecoveryBrandBlue)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "¿No te llegó el código? Revisa tu carpeta de spam. Si tu cuenta es de Google, inicia sesión con Google: esas cuentas no reciben código por correo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = RecoveryTextSec,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                    )
                }

                else -> {
                    Text(
                        text = "Tu contraseña se actualizó correctamente. Ya puedes iniciar sesión con tu nueva contraseña.",
                        style = MaterialTheme.typography.titleSmall,
                        color = RecoveryTextSec,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = RecoveryBrandBlue),
                        shape = RoundedCornerShape(Radius.Lg),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text(
                            text = "Volver a iniciar sesión",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }

        if (step != 3) {
            Text(
                text = "Volver a iniciar sesión",
                color = RecoveryBrandBlue,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp, top = 24.dp)
                    .clickable { onDismiss() }
            )
        }
    }
}
