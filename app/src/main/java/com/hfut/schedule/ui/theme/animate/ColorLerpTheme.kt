package com.hfut.schedule.ui.theme.animate

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.hfut.schedule.ui.theme.Typography
import com.hfut.schedule.ui.util.navigation.AppAnimationManager
import com.xah.common.logic.util.EMPTY_STRING

/** 切换颜色时对前后颜色做插值
- 缺点：动画过程帧率不稳定，吃性能，此时再做其他动画会卡
- 优点：真正实时变化的动画，不影响其他操作
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ColorLerpTheme(
    colorScheme : ColorScheme,
    enableAnimate : Boolean = true,
    durationMillis: Int = AppAnimationManager.ANIMATION_SPEED,
    content: @Composable () -> Unit
) {

    val animatedColorScheme = if(enableAnimate) {
        rememberAnimatedColorScheme(colorScheme, durationMillis)
    } else {
        colorScheme
    }
    MaterialExpressiveTheme(
        colorScheme = animatedColorScheme,
        typography = Typography,
        content = content
    )
}


/**
 * 变色过渡
 * @author Chiu-xaH
 * @param target
 * @param durationMillis 时长毫秒
 * @param enableLowPerformance 启用低性能模式，只动态过度背景色surface与surfaceContainer,实测可以减少性能开销，但是效果变差
 * @return androidx.compose.material3.ColorScheme
 *
 * 注意：性能占用高，不要同时做别的动画
 */
@Composable
private fun rememberAnimatedColorScheme(
    target: ColorScheme,
    durationMillis: Int = AppAnimationManager.ANIMATION_SPEED,
    enableLowPerformance : Boolean = false
): ColorScheme {
    @Composable
    fun anim(color: Color) = animateColorAsState(
        targetValue = color,
        animationSpec = tween(
            durationMillis = durationMillis,
            easing = FastOutSlowInEasing
        ),
        label = EMPTY_STRING
    ).value
    return if(enableLowPerformance) {
        ColorScheme(
            primary = target.primary,
            onPrimary = target.onPrimary,
            primaryContainer = target.primaryContainer,
            onPrimaryContainer = target.onPrimaryContainer,
            inversePrimary = target.inversePrimary,
            secondary = target.secondary,
            onSecondary = target.onSecondary,
            secondaryContainer = target.secondaryContainer,
            onSecondaryContainer = target.onSecondaryContainer,
            tertiary = target.tertiary,
            onTertiary = target.onTertiary,
            tertiaryContainer = target.tertiaryContainer,
            onTertiaryContainer = target.onTertiaryContainer,
            background = target.background,
            onBackground = target.onBackground,
            surface = anim(target.surface),
            onSurface = target.onSurface,
            surfaceVariant = target.surfaceVariant,
            onSurfaceVariant = target.onSurfaceVariant,
            surfaceTint = target.surfaceTint,
            inverseSurface = target.inverseSurface,
            inverseOnSurface = target.inverseOnSurface,
            error = target.error,
            onError = target.onError,
            errorContainer = target.errorContainer,
            onErrorContainer = target.onErrorContainer,
            outline = target.outline,
            outlineVariant = target.outlineVariant,
            scrim = target.scrim,
            surfaceBright = target.surfaceBright,
            surfaceDim = target.surfaceDim,
            surfaceContainer = anim(target.surfaceContainer),
            surfaceContainerHigh = target.surfaceContainerHigh,
            surfaceContainerHighest = target.surfaceContainerHighest,
            surfaceContainerLow = target.surfaceContainerLow,
            surfaceContainerLowest = target.surfaceContainerLowest
        )
    } else {
        ColorScheme(
            primary = anim(target.primary),
            onPrimary = anim(target.onPrimary),
            primaryContainer = anim(target.primaryContainer),
            onPrimaryContainer = anim(target.onPrimaryContainer),
            inversePrimary = anim(target.inversePrimary),
            secondary = anim(target.secondary),
            onSecondary = anim(target.onSecondary),
            secondaryContainer = anim(target.secondaryContainer),
            onSecondaryContainer = anim(target.onSecondaryContainer),
            tertiary = anim(target.tertiary),
            onTertiary = anim(target.onTertiary),
            tertiaryContainer = anim(target.tertiaryContainer),
            onTertiaryContainer = anim(target.onTertiaryContainer),
            background = anim(target.background),
            onBackground = anim(target.onBackground),
            surface = anim(target.surface),
            onSurface = anim(target.onSurface),
            surfaceVariant = anim(target.surfaceVariant),
            onSurfaceVariant = anim(target.onSurfaceVariant),
            surfaceTint = anim(target.surfaceTint),
            inverseSurface = anim(target.inverseSurface),
            inverseOnSurface = anim(target.inverseOnSurface),
            error = anim(target.error),
            onError = anim(target.onError),
            errorContainer = anim(target.errorContainer),
            onErrorContainer = anim(target.onErrorContainer),
            outline = anim(target.outline),
            outlineVariant = anim(target.outlineVariant),
            scrim = anim(target.scrim),
            surfaceBright = anim(target.surfaceBright),
            surfaceDim = anim(target.surfaceDim),
            surfaceContainer = anim(target.surfaceContainer),
            surfaceContainerHigh = anim(target.surfaceContainerHigh),
            surfaceContainerHighest = anim(target.surfaceContainerHighest),
            surfaceContainerLow = anim(target.surfaceContainerLow),
            surfaceContainerLowest = anim(target.surfaceContainerLowest)
        )
    }
}
