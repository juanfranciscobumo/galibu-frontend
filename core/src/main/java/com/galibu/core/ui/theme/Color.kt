package com.galibu.core.ui.theme
import com.galibu.core.ui.theme.*

import androidx.compose.ui.graphics.Color

// Professional Premium Light Palette - matching high-fidelity screenshots
val PolishBlue = Color(0xFF0066FF)       // Brand blue (primary CTA)
val PolishIce = Color(0xFFE0E7FF)       // Secondary light background (indigo-100)
val PolishNavy = Color(0xFF0F172A)      // Sleek slate near-black
val PolishDark = Color(0xFF0F172A)      // Primary text color
val PolishGrayText = Color(0xFF64748B)  // Muted gray secondary text
val PolishBg = Color(0xFFF8FAFC)        // Ultra-clean page background
val PolishCard = Color(0xFFFFFFFF)      // Crisp white cards
val PolishBorder = Color(0xFFE2E8F0)    // Light gray borders
val PolishGreen = Color(0xFF16A34A)     // Active/verified emerald green

// Semantic status colors (homologación): usar estos tokens en lugar de
// literales Color(0xFF...) para errores, advertencias y estados.
val ErrorRed = Color(0xFFDC2626)        // Error / destructivo
val WarningAmber = Color(0xFFF59E0B)    // Advertencia

// Superficies y grises homologados (evitar literales Color(0xFF...)).
val SurfaceMuted = Color(0xFFF1F5F9)    // slate-100: fondos suaves
val SurfaceBlueTint = Color(0xFFEFF6FF) // blue-50: fondos con tinte azul
val SurfaceAmberTint = Color(0xFFFFFBEB)// amber-50: fondos con tinte ámbar
val SurfaceGreenTint = Color(0xFFDCFCE7)// green-100: fondos con tinte verde
val SurfaceRedTint = Color(0xFFFEE2E2)  // red-100: fondos con tinte rojo

val PrimaryGreen = PolishBlue
val SecondaryLime = PolishGreen
val DarkGrayBg = PolishBg
val CardSurface = PolishCard
val OffWhite = PolishDark
val LightGray = PolishGrayText

val PrimaryLight = PolishBlue
val SecondaryLight = PolishIce
val BackgroundLight = PolishBg
val SurfaceLight = PolishCard
val TextDark = PolishDark
val TextMuted = PolishGrayText
val BorderLight = PolishBorder

val StatusOpen = PolishBlue
val StatusNegotiating = Color(0xFFEAB308) // Amber/yellow for negotiating
val StatusAccepted = PolishGreen
val StatusCompleted = Color(0xFF702080)
val StatusCancelled = Color(0xFFBA1A1A)


// Semantic status colors (homologated aliases)
val StatusSuccess = PolishGreen
val StatusWarning = Color(0xFFF59E0B)
val StatusError = Color(0xFFDC2626)
val StatusInfo = PolishBlue
val StatusSuccessSoft = SurfaceGreenTint
