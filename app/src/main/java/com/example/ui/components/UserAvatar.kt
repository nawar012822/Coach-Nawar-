package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.NeonLime
import com.example.ui.theme.NeonLimeContainer
import java.io.File

@Composable
fun UserAvatar(
    displayName: String,
    localAvatarPath: String?,
    photoUrl: String?,
    size: Dp = 44.dp,
    borderColor: Color = NeonLime.copy(alpha = 0.55f),
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val localFile = remember(localAvatarPath, context) {
        val path = localAvatarPath?.takeIf { it.isNotBlank() } ?: return@remember null
        runCatching {
            val baseDir = File(context.applicationContext.filesDir, "avatars")
            val basePrefix = baseDir.canonicalPath + File.separator
            val candidate = File(path)
            if (candidate.exists() && candidate.canonicalPath.startsWith(basePrefix)) candidate else null
        }.getOrNull()
    }
    val model: Any? = localFile ?: photoUrl?.takeIf { it.startsWith("https://") && it.length <= 512 }
    val initial = remember(displayName) {
        displayName.trim().firstOrNull()?.uppercaseChar()?.toString().orEmpty()
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(NeonLimeContainer)
            .border(1.5.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = "الصورة الشخصية",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (initial.isNotBlank()) {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = NeonLime
            )
        } else {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "الحساب الشخصي",
                tint = NeonLime,
                modifier = Modifier.size(size * 0.54f)
            )
        }
    }
}
