package com.hfut.schedule.ui.style.special

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.other.AppVersion
import com.hfut.schedule.logic.util.other.AppVersion.CAN_MOTION_BLUR
import com.hfut.schedule.logic.util.other.AppVersion.HAZE_BLUR_FOR_S
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.hfut.schedule.ui.component.container.largeCardColor
import com.hfut.schedule.ui.style.corner.bottomSheetRound
import com.hfut.schedule.ui.util.navigation.AppAnimationManager
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.hfut.schedule.ui.util.state.GlobalUiStateHolder
import com.xah.common.logic.util.LogUtil
import com.xah.navigation.model.action.ActionType
import com.xah.navigation.model.anim.EffectLevel
import com.xah.navigation.util.LocalNavControllerSafely
import com.xah.navigation.util.LocalNavStackEntry
import com.xah.navigation.util.shouldFrozenRecordEffect
import dev.chrisbanes.haze.HazeEffectScope
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun rememberHazeBlur(): HazeState {
    val blur by DataStoreManager.enableHazeBlur.collectAsState(initial = true)
    return rememberHazeState(blurEnabled = blur)
}

val progressiveBarBlur = 8.75.dp

// fixme:转场时保证动画流畅，必须关闭一些录制的特效（即使画面不动，只要它还留存，就会导致缓存失效,就特别吃性能）
@Composable
fun enableEffect() : Boolean = !shouldFrozenRecordEffect()

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun Modifier.bottomBarV2Blur(
    hazeState: HazeState,
    color : Color = MaterialTheme.colorScheme.surface
) : Modifier = hazeBlur(
    hazeState,
    color,
    MaterialTheme.colorScheme.surfaceContainerHighest.copy(.3f),
    4.dp
)

/**
 * 之前的函数太乱了，用这个
 * @param backgroundColor 背景颜色 必须传入非透明纯色
 * @param tintColor 蒙层颜色 必须带透明度
 */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun Modifier.hazeBlur(
    hazeState: HazeState,
    backgroundColor : Color = MaterialTheme.colorScheme.surface,
    tintColor: Color = Color.Transparent,
    blurDp: Dp,
) : Modifier {
    if(tintColor.alpha == 1f) {
        return this.background(tintColor)
    }
    if(canLayerBlur() && enableEffect()) {
        return this.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                tint = HazeTint(color = tintColor),
                backgroundColor = backgroundColor,
                blurRadius = blurDp,
                noiseFactor = 0f
            )
        )
    }
    return this
}

@Composable
fun Modifier.bottomBarBlur(
    hazeState : HazeState,
    color : Color = MaterialTheme.colorScheme.surface,
) : Modifier {
    return if(
        canLayerBlur()
        && !HAZE_BLUR_FOR_S
        ) {
        this.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                tint = null,
//                tint = HazeTint(color = color.copy(0.4f)),
                backgroundColor = color,
                blurRadius = progressiveBarBlur,
                noiseFactor = 0f
            ),
            block = fun HazeEffectScope.() {
                progressive = HazeProgressive.verticalGradient(
                    startIntensity = 0f,
                    endIntensity = 1f,
                )
            }
        )
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to color.copy(alpha = 0f),
                        1.0f to color.copy(alpha = 0.9f),
                    )
                )
            )
    } else {
        return this.background(
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to color.copy(alpha = 0f),
                    0.25f to color.copy(alpha = 0.65f),
                    0.50f to color.copy(alpha = 0.80f),
                    0.75f to color.copy(alpha = 0.95f),
                    1.0f to color.copy(alpha = 0.95f),
                )
            )
        )
    }
}

@Composable
fun canLayerBlur(): Boolean {
    val blur by DataStoreManager.enableHazeBlur.collectAsState(initial = true)
    return enableEffect() && blur && CAN_MOTION_BLUR
}

@Composable
private fun ChangeNavBgColorEffect(
    backgroundColor : Color
) {
    val currentNavEntry = LocalNavStackEntry.current ?: return
    val navController = LocalNavControllerSafely.current ?: return
    val transitionEntry = navController.transitionEntry
    val surfaceColor = MaterialTheme.colorScheme.surface
    LaunchedEffect(transitionEntry,backgroundColor) {
        when(transitionEntry?.type) {
            ActionType.PUSH -> {
                // PUSH的时候使用from的颜色
                if(transitionEntry.from == currentNavEntry) {
                    GlobalUiStateHolder.backgroundColor = backgroundColor
                }
            }
            ActionType.POP -> {
                // POP的时候使用to的颜色
                if(transitionEntry.to == currentNavEntry) {
                    GlobalUiStateHolder.backgroundColor = backgroundColor
                }
            }
            null -> {
                GlobalUiStateHolder.backgroundColor = backgroundColor
            }
        }
    }
}

@Composable
fun Modifier.topBarBlur(
    hazeState : HazeState,
    backgroundColor : Color = MaterialTheme.colorScheme.surface,
    color : Color = backgroundColor
) : Modifier {
    // 挂载到这里，是因为所有页面都会有顶栏、返回图标，当然
    ChangeNavBgColorEffect(backgroundColor)

    return if(canLayerBlur()) {
        this.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                tint = null,
//                tint = HazeTint(color = color.let { if(it == Color.Transparent) it else it.copy(.4f) }),
                backgroundColor = color,
                blurRadius = progressiveBarBlur,
                noiseFactor = 0f
            ),
            block = fun HazeEffectScope.() {
                progressive = HazeProgressive.verticalGradient(
                    // 适配安卓12不了一点儿，效果比较差，直接砍了
                    startIntensity = if(HAZE_BLUR_FOR_S) 0.9f else 1f,
                    endIntensity = if(HAZE_BLUR_FOR_S) 0.1f else 0f,
                )
            }
        )
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to color.copy(alpha = 0.9f),
                        1.0f to color.copy(alpha = 0f),
                    )
                )
            )
    } else {
        this.background(
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to color.copy(alpha = 0.95f),
                    0.25f to color.copy(alpha = 0.95f),
                    0.50f to color.copy(alpha = 0.80f),
                    0.75f to color.copy(alpha = 0.65f),
                    1.0f to color.copy(alpha = 0f),
                )
            )
        )
    }
}

@Composable
fun Modifier.backDropSource(
    backdrop : LayerBackdrop
): Modifier {
    val enableEffect = enableEffect()
    val enableLiquidGlass by DataStoreManager.enableLiquidGlass.collectAsState(initial = AppVersion.CAN_SHADER)
    return if(enableLiquidGlass && enableEffect) {
        this.layerBackdrop(backdrop)
    } else {
        this
    }
}

@Composable
fun Modifier.normalTopAndBottomBarBlur(
    hazeState: HazeState,
    backgroundColor : Color = MaterialTheme.colorScheme.surface,
    color : Color = Color.Transparent
) : Modifier {
    return if(canLayerBlur()) {
        this.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                tint = HazeTint(color = color.let { if(it == Color.Transparent) it else it.copy(.35f) }),
                backgroundColor = backgroundColor,
                blurRadius = 24.dp,
                noiseFactor = 0f
            ),
        )
    } else {
        this.background(backgroundColor.copy(.925f))
    }
}

@Composable
fun Modifier.dialogBlur(hazeState: HazeState) : Modifier = hazeBlur(
    hazeState,
    tintColor = MaterialTheme.colorScheme.surface.copy(.75f),
    blurDp = 20.dp
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HazeBottomSheet(
    showBottomSheet : Boolean,
    onDismissRequest : () -> Unit,
    content : @Composable () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var height by remember { mutableStateOf<Int?>(null) }
    val density = LocalDensity.current
    val statusBarHeight = WindowInsets.statusBars.getTop(density)
    val navigationBarHeight = WindowInsets.navigationBars.getBottom(density)
    val screenHeight = with(density) { LocalConfiguration.current.screenHeightDp.dp.roundToPx() }
    val finalScreenHeight = screenHeight - statusBarHeight - navigationBarHeight
    val isFullScreen = height != null && height!! >= finalScreenHeight
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = bottomSheetRound(sheetState, isFullScreen)
    ) {
        Column {
            if(!isFullScreen) {
                Spacer(Modifier.height(APP_HORIZONTAL_DP))
            }
            Box(
                Modifier.onGloballyPositioned { coordinates ->
                    height = coordinates.size.height
                }
            ) {
                content()
            }
        }
    }
}

// 用于遮挡的blur
@Composable
fun Modifier.coverBlur(
    showBlur: Boolean,
    radius: Dp = 10.dp,
    tweenDuration: Int = AppAnimationManager.ANIMATION_SPEED / 2
): Modifier {
    val motionBlur by DataStoreManager.enableMotionBlur.collectAsState(initial = CAN_MOTION_BLUR)

    val blurRadius by animateDpAsState(
        targetValue = if (showBlur && motionBlur) radius else 0.dp,
        animationSpec = tween(tweenDuration, easing = LinearOutSlowInEasing),
        label = "BlurAnimation"
    )

    val overlayAlpha by animateFloatAsState(
        targetValue = if (showBlur && !motionBlur) 1f else 0f,
        animationSpec = tween(tweenDuration, easing = LinearOutSlowInEasing),
        label = "OverlayAlphaAnimation"
    )
    val color = largeCardColor()

    return this
        .then(if (motionBlur) this.blur(blurRadius) else this)
        .let {
            if(!motionBlur) {
                it.drawWithContent {
                    drawContent()
                    drawRect(
                        color = color.copy(alpha = overlayAlpha)
                    )
                }
            } else it
        }
}


