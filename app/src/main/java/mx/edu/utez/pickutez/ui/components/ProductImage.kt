package mx.edu.utez.pickutez.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import mx.edu.utez.pickutez.data.remote.RetrofitClient
import java.io.File

/** Muestra la foto local (si existe) o la descargada de la nube. */
@Composable
fun ProductImage(
    localImagePath: String?,
    imageFilename: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val imageModel: Any? = when {
        !localImagePath.isNullOrBlank() && File(localImagePath).exists() -> File(localImagePath)
        !imageFilename.isNullOrBlank() -> RetrofitClient.getImageUrl(imageFilename)
        else -> null
    }

    Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        if (imageModel != null) {
            AsyncImage(
                model = imageModel,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
