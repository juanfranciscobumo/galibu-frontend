package com.galibu.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galibu.core.ui.theme.PolishBlue
import com.galibu.core.ui.theme.PolishDark
import com.galibu.core.ui.theme.Radius
import com.galibu.core.ui.theme.SurfaceBlueTint
import com.galibu.core.ui.theme.SurfaceMuted
import com.galibu.core.ui.utils.ScreenshotPolicy

/** Interruptor de perfil que habilita o bloquea las capturas de pantalla. */
@Composable
fun ScreenshotToggleCard() {
    val context = LocalContext.current
    var allowed by remember { mutableStateOf(ScreenshotPolicy.isAllowed(context)) }

    DisposableEffect(allowed) {
        ScreenshotPolicy.apply(context, allowed)
        onDispose { }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(Radius.Xl),
        border = BorderStroke(1.dp, SurfaceMuted),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(SurfaceBlueTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = null,
                        tint = PolishBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "Permitir capturas de pantalla",
                    color = PolishDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Switch(
                checked = allowed,
                onCheckedChange = { newValue ->
                    allowed = newValue
                    ScreenshotPolicy.setAllowed(context, newValue)
                },
                colors = SwitchDefaults.colors(checkedThumbColor = PolishBlue)
            )
        }
    }
}
