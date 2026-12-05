package com.galibu.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galibu.core.ui.theme.PolishBlue
import com.galibu.core.ui.theme.PolishGrayText

/**
 * Categoría y tipo de solicitud para las tarjetas de la lista de chats.
 *
 * `isDirect` se refiere al origen de la solicitud: consulta/contratación
 * directa ("Directa") o solicitud publicada al banco de profesionales
 * ("Publicada").
 */
@Composable
fun ChatRequestMetaRow(
    category: String?,
    isDirect: Boolean,
    modifier: Modifier = Modifier
) {
    val categoryLabel = category?.trim()?.takeIf { it.isNotBlank() }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (categoryLabel != null) {
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(6.dp))
                    .background(PolishBlue.copy(alpha = 0.10f))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = categoryLabel,
                    color = PolishBlue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (isDirect) Color(0xFFEDE9FE) else Color(0xFFF1F5F9))
                .padding(horizontal = 7.dp, vertical = 2.dp)
        ) {
            Text(
                text = if (isDirect) "Directa" else "Publicada",
                color = if (isDirect) Color(0xFF7C3AED) else PolishGrayText,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}
