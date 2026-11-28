package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.VyronMagenta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

/**
 * Displays either a remote HTTPS URL or an embedded `data:image/...;base64,...` image via Coil,
 * with animated loading state and clean fallback icon or drawable resource.
 */
@Composable
fun VyronAsyncImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackIcon: ImageVector? = null,
    fallbackTint: Color = VyronMagenta,
    @DrawableRes fallbackResId: Int? = null,
    iconSize: Dp = 32.dp
) {
    val cleanUrl = imageUrl?.trim().orEmpty()
    if (cleanUrl.isBlank()) {
        VyronImageFallback(
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            fallbackIcon = fallbackIcon,
            fallbackTint = fallbackTint,
            fallbackResId = fallbackResId,
            iconSize = iconSize
        )
        return
    }

    val modelData: Any? = remember(cleanUrl) {
        if (cleanUrl.startsWith("data:image", ignoreCase = true)) {
            val base64Part = cleanUrl.substringAfter("base64,", "")
            if (base64Part.isNotBlank()) {
                runCatching { Base64.decode(base64Part, Base64.DEFAULT) }.getOrNull()
            } else {
                null
            }
        } else {
            cleanUrl
        }
    }

    if (modelData == null) {
        VyronImageFallback(
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            fallbackIcon = fallbackIcon,
            fallbackTint = fallbackTint,
            fallbackResId = fallbackResId,
            iconSize = iconSize
        )
        return
    }

    val context = LocalContext.current
    SubcomposeAsyncImage(
        model = ImageRequest.Builder(context)
            .data(modelData)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
        loading = {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = VyronMagenta,
                    strokeWidth = 2.dp
                )
            }
        },
        error = {
            VyronImageFallback(
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
                fallbackIcon = fallbackIcon,
                fallbackTint = fallbackTint,
                fallbackResId = fallbackResId,
                iconSize = iconSize
            )
        }
    )
}

@Composable
private fun VyronImageFallback(
    contentDescription: String?,
    modifier: Modifier,
    contentScale: ContentScale,
    fallbackIcon: ImageVector?,
    fallbackTint: Color,
    @DrawableRes fallbackResId: Int?,
    iconSize: Dp
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when {
            fallbackResId != null -> {
                Image(
                    painter = painterResource(id = fallbackResId),
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize()
                )
            }
            fallbackIcon != null -> {
                Box(
                    modifier = Modifier
                        .size(iconSize * 1.7f)
                        .clip(RoundedCornerShape(50))
                        .background(fallbackTint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = contentDescription,
                        tint = fallbackTint,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}

/**
 * Renders the official VYRON logo (`R.drawable.vyron_brand_logo` or Admin-configured URL/image)
 * inside a clean rounded surface that preserves its original gold-on-white emblem proportions
 * across both Light Mode and Dark Mode.
 */
@Composable
fun VyronOfficialLogo(
    logoUrl: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp,
    padding: Dp = 3.dp
) {
    val glass = LocalVyronGlass.current
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        color = Color.White,
        border = BorderStroke(1.dp, glass.glassBorder),
        shadowElevation = 6.dp
    ) {
        VyronAsyncImage(
            imageUrl = logoUrl,
            contentDescription = "VYRON Official Logo",
            contentScale = ContentScale.Fit,
            fallbackResId = R.drawable.vyron_brand_logo,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        )
    }
}

/**
 * Reads a user-selected Photo Picker URI using zero-permission ContentResolver access,
 * downscales cleanly, and encodes as a compact JPEG Base64 data URI suitable for Firestore.
 */
suspend fun encodePickedImageToDataUri(
    context: Context,
    uri: Uri,
    maxDim: Int = 512,
    maxBytes: Int = 75_000
): Result<String> = withContext(Dispatchers.IO) {
    try {
        val resolver = context.applicationContext.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        } ?: return@withContext Result.failure(IllegalArgumentException("Unable to read selected image."))

        val rawW = boundsOpts.outWidth
        val rawH = boundsOpts.outHeight
        if (rawW <= 0 || rawH <= 0) {
            return@withContext Result.failure(IllegalArgumentException("Unsupported or corrupted image file."))
        }

        var sampleSize = 1
        while ((rawW / sampleSize) > maxDim * 2 || (rawH / sampleSize) > maxDim * 2) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return@withContext Result.failure(IllegalArgumentException("Could not decode image."))

        val maxSide = max(decoded.width, decoded.height)
        val scaled = if (maxSide > maxDim) {
            val scale = maxDim.toFloat() / maxSide.toFloat()
            val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
            val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                if (it !== decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val baos = ByteArrayOutputStream()
        var quality = 84
        var compressedBytes: ByteArray
        do {
            baos.reset()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            compressedBytes = baos.toByteArray()
            quality -= 12
        } while (compressedBytes.size > maxBytes && quality >= 30)

        if (!scaled.isRecycled) {
            scaled.recycle()
        }

        if (compressedBytes.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Image compression failed."))
        }

        val encoded = Base64.encodeToString(compressedBytes, Base64.NO_WRAP)
        Result.success("data:image/jpeg;base64,$encoded")
    } catch (e: Exception) {
        Result.failure(e)
    }
}
