package com.hfut.schedule.ui.theme.animate

import android.graphics.Bitmap
import android.graphics.Rect as AndroidRect
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.Window
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.core.view.drawToBitmap
import com.hfut.schedule.ui.util.navigation.AppAnimationManager
import com.xah.common.logic.util.LogUtil
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.math.roundToInt
import androidx.core.graphics.createBitmap
import com.hfut.schedule.ui.theme.Typography

/** 切换颜色瞬间进行截图，然后对截图进行透明度从1f到0f过度，实现切换动画
- 缺点：会卡一下
- 优点：动画过程帧率比较稳定
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SnapshotAlphaTheme(
    colorScheme: ColorScheme,
    enableAnimate : Boolean = true,
    durationMillis: Int = AppAnimationManager.ANIMATION_SPEED*2,
    content: @Composable () -> Unit
) {
    val targetColors = colorScheme.toColors()
    val view = LocalView.current
    val window = LocalActivity.current?.window
    val displayedColors = remember { mutableStateOf(targetColors) }
    val displayedScheme = remember { mutableStateOf(colorScheme) }
    val snapshot = remember { mutableStateOf<ImageBitmap?>(null) }
    val fade = remember { Animatable(1f) }
    val bounds = remember { mutableStateOf<Rect?>(null) }

    LaunchedEffect(targetColors,enableAnimate) {
        if (targetColors == displayedColors.value) {
            return@LaunchedEffect
        }
        if (!enableAnimate) {
            displayedColors.value = targetColors
            displayedScheme.value = colorScheme
            return@LaunchedEffect
        }

        val region = bounds.value
        val bitmap = try {
            if (window != null && region != null) {
                captureWindowRegion(window, region)
            } else {
                view.drawToBitmap()
            }
        } catch (e : Exception) {
            LogUtil.error(e)
            null
        }

        snapshot.value = bitmap?.asImageBitmap()
        if (bitmap != null) {
            fade.snapTo(1f)
        }

        displayedColors.value = targetColors
        displayedScheme.value = colorScheme

        if (bitmap != null) {
            fade.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = durationMillis,
                    easing = FastOutSlowInEasing
                )
            )
            snapshot.value = null
        }
    }

    MaterialExpressiveTheme(
        colorScheme = displayedScheme.value,
        typography = Typography,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coordinates ->
                    val current = coordinates.boundsInWindow()
                    if (bounds.value != current) {
                        bounds.value = current
                    }
                }
        ) {
            content()
            snapshot.value?.let { bmp ->
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = fade.value
                        }
                )
            }
        }
    }
}

private fun ColorScheme.toColors(): List<Color> = listOf(
    primary, onPrimary, primaryContainer, onPrimaryContainer, inversePrimary,
    secondary, onSecondary, secondaryContainer, onSecondaryContainer,
    tertiary, onTertiary, tertiaryContainer, onTertiaryContainer,
    background, onBackground, surface, onSurface, surfaceVariant, onSurfaceVariant,
    surfaceTint, inverseSurface, inverseOnSurface,
    error, onError, errorContainer, onErrorContainer,
    outline, outlineVariant, scrim,
    surfaceBright, surfaceDim, surfaceContainer, surfaceContainerHigh,
    surfaceContainerHighest, surfaceContainerLow, surfaceContainerLowest
)

// 截图
private suspend fun captureWindowRegion(window: Window, region: Rect): Bitmap? {
    val width = region.width.roundToInt()
    val height = region.height.roundToInt()
    if (width <= 0 || height <= 0) {
        return null
    }

    val srcRect = AndroidRect(
        region.left.roundToInt(),
        region.top.roundToInt(),
        region.right.roundToInt(),
        region.bottom.roundToInt()
    )
    val bitmap = createBitmap(width, height)
    val handler = Handler(Looper.getMainLooper())

    return suspendCancellableCoroutine { continuation ->
        val listener = PixelCopy.OnPixelCopyFinishedListener { result ->
            if (continuation.isActive) {
                if (result == PixelCopy.SUCCESS) {
                    continuation.resume(bitmap)
                } else {
                    bitmap.recycle()
                    continuation.resume(null)
                }
            } else {
                bitmap.recycle()
            }
        }
        try {
            PixelCopy.request(window, srcRect, bitmap, listener, handler)
        } catch (e: Exception) {
            bitmap.recycle()
            if (continuation.isActive) {
                continuation.resume(null)
            }
            LogUtil.error(e)
        }
    }
}
