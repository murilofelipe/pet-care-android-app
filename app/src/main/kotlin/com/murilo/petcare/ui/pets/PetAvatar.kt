package com.murilo.petcare.ui.pets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.murilo.petcare.data.photo.petPhotoFile

/**
 * Foto redonda do pet: arquivo local (ADR 002) > URL antiga do backend > ícone.
 * [overrideModel] mostra uma foto recém-escolhida (ainda não salva) no formulário.
 */
@Composable
fun PetAvatar(
    petId: String?,
    name: String?,
    remoteUrl: String?,
    size: Dp = 52.dp,
    overrideModel: Any? = null,
    hideStored: Boolean = false,
) {
    val filesDir = LocalContext.current.filesDir
    val local = petId?.let { petPhotoFile(filesDir, it) }?.takeIf { !hideStored && it.exists() }
    val model: Any? = overrideModel ?: local ?: remoteUrl?.takeIf { it.isNotBlank() && !hideStored }
    if (model == null) {
        Box(Modifier.size(size).clip(CircleShape), contentAlignment = Alignment.Center) {
            Icon(
                Icons.Default.Pets,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(size * 0.7f),
            )
        }
    } else {
        AsyncImage(
            model = model,
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(CircleShape),
        )
    }
}
