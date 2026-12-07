package com.galibu.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.galibu.core.ui.theme.PolishGrayText
import com.galibu.core.ui.theme.PolishGreen
import com.galibu.core.ui.viewmodels.SharedViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/** Punto verde/gris + palabra Conectado/Desconectado. */
@Composable
fun PresenceBadge(
    online: Boolean,
    modifier: Modifier = Modifier,
    testTag: String = "user_presence"
) {
    val accent = if (online) PolishGreen else Color.Gray
    val textColor = if (online) PolishGreen else PolishGrayText
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(accent)
                .testTag("user_presence_dot")
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = if (online) "Conectado" else "Desconectado",
            color = textColor,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

/** Consulta presencia de [userId] periódicamente mientras está visible. */
@Composable
fun UserPresenceBadge(
    userId: String?,
    viewModel: SharedViewModel,
    modifier: Modifier = Modifier,
    testTag: String = "user_presence",
    pollMs: Long = 5_000L
) {
    var online by remember(userId) { mutableStateOf(false) }
    LaunchedEffect(userId) {
        val otherUserId = userId
        if (otherUserId.isNullOrBlank()) {
            online = false
            return@LaunchedEffect
        }
        while (isActive) {
            online = viewModel.repository.isUserOnline(otherUserId)
            delay(pollMs)
        }
    }
    PresenceBadge(online = online, modifier = modifier, testTag = testTag)
}
