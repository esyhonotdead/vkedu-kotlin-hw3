package com.vasko.vastur.presentation.ui.components.routes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage
import com.vasko.vastur.R
import com.vasko.vastur.presentation.ui.theme.Dimens
import java.net.URI

internal fun usablePhotoUrl(value: String?): String? {
    val url = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val uri = runCatching { URI(url) }.getOrNull() ?: return null
    val host = uri.host ?: return null
    // The API still returns example.com placeholders for stops without photos.
    if (host.equals("example.com", ignoreCase = true)) return null
    return url.takeIf { uri.scheme == "https" || uri.scheme == "http" }
}

private enum class PhotoState { LOADING, READY, ERROR }

@Composable
internal fun RoutePhoto(imageUrl: String?, modifier: Modifier = Modifier) {
    val url = remember(imageUrl) { usablePhotoUrl(imageUrl) }
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainer),
        contentAlignment = Alignment.Center
    ) {
        if (LocalInspectionMode.current) {
            Image(
                painter = painterResource(R.drawable.route_old_moscow_cover),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            return@Box
        }
        var state by remember(url) {
            mutableStateOf(if (url == null) PhotoState.ERROR else PhotoState.LOADING)
        }
        if (url != null && state != PhotoState.ERROR) {
            AsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                onLoading = { state = PhotoState.LOADING },
                onSuccess = { state = PhotoState.READY },
                onError = { state = PhotoState.ERROR }
            )
        }
        when (state) {
            PhotoState.LOADING -> CircularProgressIndicator(
                modifier = Modifier.size(Dimens.IconSizeMedium),
                color = MaterialTheme.colorScheme.secondary
            )

            PhotoState.ERROR -> if (url == null) {
                Icon(
                    painter = painterResource(R.drawable.ic_map),
                    contentDescription = stringResource(R.string.route_photo_unavailable),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(Dimens.IconSizeLarge)
                )
            } else {
                IconButton(onClick = { state = PhotoState.LOADING }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.route_photo_retry)
                    )
                }
            }

            PhotoState.READY -> Unit
        }
    }
}
