package com.hfut.schedule.ui.util.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize

/**
 * 实时测量组件宽高
 * @param onSize CallBack -> (width, height)
 */
@Composable
fun Modifier.onSizeChangedDp(
    onSize: (Dp, Dp) -> Unit
): Modifier {
    val density = LocalDensity.current
    val currentCallback = rememberUpdatedState(onSize)

    return this.then(
        Modifier.onSizeChangedPx { width, height ->
            with(density) {
                currentCallback.value(width.toDp(), height.toDp())
            }
        }
    )
}

/**
 * 实时测量组件宽高
 * @param onSize CallBack -> (width, height)
 */
@Composable
fun Modifier.onSizeChangedPx(
    onSize: (Int, Int) -> Unit
): Modifier {
    val currentCallback = rememberUpdatedState(onSize)

    return this.then(
        Modifier.onSizeChangedPx { size ->
            currentCallback.value(size.width, size.height)
        }
    )
}

/**
 * 实时测量组件宽高
 * @param onSize CallBack -> (IntSize)
 */
@Composable
fun Modifier.onSizeChangedPx(
    onSize: (IntSize) -> Unit
): Modifier {
    val currentCallback = rememberUpdatedState(onSize)

    return this.then(
        Modifier.onSizeChanged { size ->
            currentCallback.value(size)
        }
    )
}