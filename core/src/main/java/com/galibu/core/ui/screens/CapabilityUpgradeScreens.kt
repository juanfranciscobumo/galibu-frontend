package com.galibu.core.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import com.galibu.core.ui.components.CategoryMultiSelectField
import com.galibu.core.ui.components.PhotoSourceBottomSheet
import com.galibu.core.ui.components.rememberCameraCaptureLauncher
import com.galibu.core.ui.utils.ImageUtils
import com.galibu.core.ui.utils.PriceUtils
import com.galibu.core.ui.utils.capitalizeFirstLetter

import com.galibu.core.ui.theme.*
import com.galibu.core.ui.theme.PolishBg as ScreenBg
import com.galibu.core.ui.theme.PolishDark as TextMain
import com.galibu.core.ui.theme.PolishGrayText
import com.galibu.core.ui.theme.PolishGrayText as TextSec
import com.galibu.core.ui.theme.PolishBlue as BrandBlue
import com.galibu.core.ui.theme.StatusSuccessSoft as SuccessBg
import com.galibu.core.ui.theme.PolishGreen
import com.galibu.core.ui.theme.PolishGreen as SuccessFg
import com.galibu.core.ui.theme.PolishDark
import com.galibu.core.ui.theme.PolishBlue
import com.galibu.core.ui.theme.ErrorRed
import com.galibu.core.ui.theme.WarningAmber
import com.galibu.core.ui.theme.Radius
import com.galibu.core.ui.components.ZoomableImageUrl
import com.galibu.core.ui.theme.PolishBorder

private const val MAX_PORTFOLIO_PHOTOS = 6

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ActivateProfessionalScreen(
    viewModel: com.galibu.core.ui.viewmodels.SharedViewModel,
    suggestions: List<String>,
    onBack: () -> Unit,
    onActivated: () -> Unit
) {
    val context = LocalContext.current
    BackHandler { onBack() }
    val selectedCategories = remember { mutableStateListOf<String>() }
    var hourlyRateInput by remember { mutableStateOf("") }
    var workDescription by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    val photos = remember { mutableStateListOf<String>() }
    var showPhotoSource by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryInput by remember { mutableStateOf("") }

    val galleryScope = rememberCoroutineScope()
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        galleryScope.launch {
            val availableSlots = (MAX_PORTFOLIO_PHOTOS - photos.size).coerceAtLeast(0)
            if (availableSlots == 0) {
                viewModel.showSnackbar("Puedes agregar hasta $MAX_PORTFOLIO_PHOTOS fotos.")
                return@launch
            }
            uris.take(availableSlots).forEach { uri ->
                val base64 = ImageUtils.uriToBase64Io(context, uri, ImageUtils.WORK_PHOTO_MAX_DIM)
                if (base64 != null) {
                    photos.add(base64)
                } else {
                    viewModel.showSnackbar("No pudimos procesar una imagen. Intenta con otra foto.")
                }
            }
            if (uris.size > availableSlots) {
                viewModel.showSnackbar("Máximo $MAX_PORTFOLIO_PHOTOS fotos; ${uris.size - availableSlots} no se agregaron.")
            }
        }
    }
    val launchCamera = rememberCameraCaptureLauncher(
        maxDim = ImageUtils.WORK_PHOTO_MAX_DIM,
        onImageCaptured = { base64 -> if (photos.size < MAX_PORTFOLIO_PHOTOS) photos.add(base64) },
        onError = { viewModel.showSnackbar(it) }
    )

    Box(modifier = Modifier.fillMaxSize().background(ScreenBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(Radius.Md))
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = PolishDark,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ofrecer mis servicios",
                        color = TextMain,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.displaySmall
                    )
                    Text(
                        text = "Activa tu capacidad profesional",
                        color = TextSec,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                colors = CardDefaults.cardColors(containerColor = SuccessBg),
                shape = RoundedCornerShape(Radius.Xl),
                border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SuccessFg,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Al activarla recibirás 3 primeros trabajos de cortesía y podrás aparecer en la lista de profesionales.",
                        color = PolishGreen,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                // --- Categoría(s) ---
                CategoryMultiSelectField(
                    selected = selectedCategories,
                    options = suggestions,
                    label = "Categoría(s) de servicio *",
                    placeholder = "Seleccionar categorías",
                    accentColor = BrandBlue,
                    borderColor = PolishBorder,
                    customOptionLabel = "Otra categoría",
                    onAddCustom = { showAddCategoryDialog = true },
                    testTag = "category_multi_select"
                )

                Spacer(modifier = Modifier.height(20.dp))

                // --- Descripción de trabajo ---
                Text(
                    text = "Descripción *",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMain,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = workDescription,
                    onValueChange = { workDescription = it },
                    placeholder = { Text("Cuéntanos qué servicios ofreces...") },
                    shape = RoundedCornerShape(Radius.Md),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    minLines = 2
                )

                Spacer(modifier = Modifier.height(20.dp))

                // --- Tarifa ---
                Text(
                    text = "Tarifa aproximada por hora (opcional)",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMain,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = hourlyRateInput,
                    onValueChange = { input ->
                        val clean = input.filter { it.isDigit() }
                        if (clean.length <= 9) {
                            hourlyRateInput = PriceUtils.formatThousands(clean)
                        }
                    },
                    placeholder = { Text("Ej: 35000", color = PolishGrayText) },
                    prefix = { Text("$ ") },
                    suffix = { Text("/hora") },
                    singleLine = true,
                    shape = RoundedCornerShape(Radius.Md),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                // --- Fotos ---
                Text(
                    text = "Fotos de tus trabajos * (hasta $MAX_PORTFOLIO_PHOTOS)",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMain,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (photos.size < MAX_PORTFOLIO_PHOTOS) {
                        Card(
                            onClick = { showPhotoSource = true },
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, PolishBorder),
                            shape = RoundedCornerShape(Radius.Md),
                            modifier = Modifier.size(90.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Agregar foto",
                                    tint = TextSec,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Foto", color = TextSec, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    photos.forEachIndexed { index, photo ->
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(RoundedCornerShape(Radius.Md))
                        ) {
                            ZoomableImageUrl(
                                url = photo,
                                contentDescription = "Foto de trabajo",
                                modifier = Modifier.fillMaxSize(),
                                gallery = photos.toList(),
                                galleryIndex = index
                            )
                            Box(
                                modifier = Modifier
                                    .padding(6.dp)
                                    .align(Alignment.TopEnd)
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xCC0F172A))
                                    .clickable { photos.remove(photo) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Quitar foto",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = errorMessage!!,
                        color = ErrorRed,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        val category = selectedCategories.joinToString(", ").trim()
                        val rateVal = PriceUtils.cleanPrice(hourlyRateInput).toDoubleOrNull()
                        val rateError = rateVal != null && rateVal < 5417.0
                        when {
                            category.isBlank() -> {
                                errorMessage = "Selecciona al menos una categoría de servicio."
                            }
                            workDescription.isBlank() -> {
                                errorMessage = "Completa la descripción de tus servicios."
                            }
                            photos.isEmpty() -> {
                                errorMessage = "Agrega al menos una foto de tus trabajos."
                            }
                            rateError -> {
                                errorMessage = "Si vas a poner una tarifa por hora, debe ser de al menos $5.417 COP. Puedes dejarla vacía."
                            }
                            else -> {
                                isSubmitting = true
                                errorMessage = null
                                val rate = rateVal
                                val finalPhotos = photos.toList().ifEmpty { null }
                                viewModel.upgradeCapability(
                                    role = "PROFESSIONAL",
                                    workCategory = category,
                                    hourlyRate = rate,
                                    workPhotos = finalPhotos,
                                    workDescription = workDescription.trim().takeIf { it.isNotBlank() }
                                ) { error ->
                                    isSubmitting = false
                                    if (error == null) {
                                        onActivated()
                                    } else {
                                        errorMessage = error
                                    }
                                }
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(Radius.Lg),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = if (isSubmitting) "Activando..." else "Activar capacidad profesional",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    if (showAddCategoryDialog) {
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { showAddCategoryDialog = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Nueva categoría",
                    fontWeight = FontWeight.Bold,
                    color = TextMain,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Escribe el nombre de tu categoría",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSec
                )
                OutlinedTextField(
                    value = newCategoryInput,
                    onValueChange = { newCategoryInput = it },
                    placeholder = { Text("Ej: Domótica") },
                    singleLine = true,
                    shape = RoundedCornerShape(Radius.Md),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = { showAddCategoryDialog = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar", color = TextSec)
                    }
                    Button(
                        onClick = {
                            if (newCategoryInput.isNotBlank() && !selectedCategories.contains(newCategoryInput.trim())) {
                                selectedCategories.add(newCategoryInput.trim())
                            }
                            showAddCategoryDialog = false
                        },
                        enabled = newCategoryInput.isNotBlank() && !selectedCategories.contains(newCategoryInput.trim()),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Agregar",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showPhotoSource) {
        PhotoSourceBottomSheet(
            onDismiss = { showPhotoSource = false },
            onGallerySelected = {
                showPhotoSource = false
                galleryLauncher.launch("image/*")
            },
            onCameraSelected = {
                showPhotoSource = false
                launchCamera()
            },
            title = "Agregar fotos de trabajo",
            message = "Elige una o varias fotos, o toma una nueva:"
        )
    }
}

@Composable
fun ActivateClientScreen(
    viewModel: com.galibu.core.ui.viewmodels.SharedViewModel,
    onBack: () -> Unit,
    onActivated: () -> Unit
) {
    BackHandler { onBack() }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(ScreenBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(Radius.Md))
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = PolishDark,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Buscar un profesional",
                        color = TextMain,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.displaySmall
                    )
                    Text(
                        text = "Activa tu capacidad cliente",
                        color = TextSec,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(Radius.Xl),
                border = BorderStroke(1.dp, PolishBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Al activarla podrás:",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextMain
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val benefits = listOf(
                        "Publicar solicitudes de servicio",
                        "Recibir postulaciones y acordar el precio por chat",
                        "Contratar directo desde la lista de profesionales",
                        "Chatear, calificar y llevar historial de tus trabajos"
                    )
                    benefits.forEach { benefit ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = SuccessFg,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(benefit, color = TextMain, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = errorMessage!!,
                        color = ErrorRed,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }

                Button(
                    onClick = {
                        isSubmitting = true
                        errorMessage = null
                        viewModel.upgradeCapability("CLIENT") { error ->
                            isSubmitting = false
                            if (error == null) {
                                onActivated()
                            } else {
                                errorMessage = error
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(Radius.Lg),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = if (isSubmitting) "Activando..." else "Activar capacidad cliente",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
