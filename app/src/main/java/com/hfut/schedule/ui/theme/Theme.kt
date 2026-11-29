package com.hfut.schedule.ui.theme

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.hfut.schedule.logic.util.other.AppVersion
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.ui.model.choice.ColorMode
import com.hfut.schedule.ui.model.ColorStyle
import com.hfut.schedule.ui.util.deepen
import com.hfut.schedule.ui.util.isThemeDark
import com.hfut.schedule.ui.util.navigation.AppAnimationManager
import com.hfut.schedule.ui.util.state.GlobalUiStateHolder
import com.materialkolor.rememberDynamicColorScheme
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.ui.style.color.TransparentSystemBars

private val list = ColorStyle.entries

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    val currentColorModeIndex by DataStoreManager.colorMode.collectAsState(initial = null)
    val isInDark = when(currentColorModeIndex) {
        ColorMode.DARK.code -> true
        ColorMode.LIGHT.code -> false
        // 跟随系统深色模式
        else -> isSystemInDarkTheme()
    }

    // View体系跟随App深浅色
    LaunchedEffect(currentColorModeIndex) {
        when(currentColorModeIndex) {
            ColorMode.DARK.code -> {
                setNightMode(context,ColorMode.DARK)
            }
            ColorMode.LIGHT.code -> {
                setNightMode(context,ColorMode.LIGHT)
            }
            ColorMode.AUTO.code  -> {
                setNightMode(context, ColorMode.AUTO)
            }
        }
    }

    Theme(isInDark, true, content)
    TransparentSystemBars(isInDark)
}

/**
 * 需要自己处理状态栏颜色！
 * @param enableAnimate 颜色切换动画，启用后切换过程做其他动效会卡！！保证切换颜色时别做其他动效
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Theme(
    isInDark: Boolean,
    enableAnimate : Boolean = false,
    content: @Composable () -> Unit
) {
    // 自主取色
    val customColor by DataStoreManager.customColor.collectAsState(initial = -1L)
    val enableDynamicColor = customColor == -1L
    // OLED 纯黑
    val usePureBlack by DataStoreManager.enablePureDark.collectAsState(initial = false)

    val colorScheme = if(enableDynamicColor) {
        val context = LocalContext.current
        if(AppVersion.CAN_DYNAMIC_COLOR) {
            if(isInDark) {
                dynamicDarkColorScheme(context).let {
                    if(usePureBlack) {
                        it.copy(background = Color.Black, surface = Color.Black,)
                    } else {
                        it
                    }
                }
            } else {
                dynamicLightColorScheme(context)
            }
        } else {
            if(isInDark) {
                darkColorScheme().let {
                    if(usePureBlack) {
                        it.copy(background = Color.Black, surface = Color.Black,)
                    } else {
                        it
                    }
                }
            } else {
                lightColorScheme()
            }
        }
    } else {
        val style by DataStoreManager.customColorStyle.collectAsState(initial = ColorStyle.DEFAULT.code)
        val scheme = rememberDynamicColorScheme(
            seedColor = Color(customColor),
            isDark = isInDark,
            isAmoled = usePureBlack,
            style = list.find { it.code == style }?.style ?: ColorStyle.DEFAULT.style
        )
        scheme.let {
            if(style == ColorStyle.BLACK.code) {
                it.copy(
                    primaryContainer = it.secondaryContainer.deepen(if(isInDark) 0.3f else 0.2f,isInDark),
                    primary = it.primary.deepen(-0.2f,isInDark),
                    surfaceVariant = it.surface.deepen(0.1f,isInDark),
                    onPrimaryContainer = it.onSecondaryContainer.deepen(0.1f,isInDark)
                )
            } else {
                it
            }
        }
    }

    val animatedColorScheme = if(enableAnimate) {
        rememberAnimatedColorScheme(colorScheme)
    } else {
        colorScheme
    }

    MaterialExpressiveTheme (
        colorScheme = animatedColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun Theme(
    colorMode: ColorMode,
    enableAnimate : Boolean = false,
    content: @Composable () -> Unit
) {
    val isInDark = when(colorMode) {
        ColorMode.DARK -> true
        ColorMode.LIGHT -> false
        ColorMode.AUTO -> isThemeDark()
    }
    Theme(isInDark,enableAnimate, content)
}

@Composable
fun DifferentTheme(
    enable : Boolean = true,
    enableAnimate : Boolean = false,
    content: @Composable () -> Unit
) {
    val isThemeDark = isThemeDark()
    val isInDark = if(enable) !isThemeDark else isThemeDark
    Theme(isInDark, enableAnimate, content)
}

/**
 * 变色过渡
 * @author Chiu-xaH
 * @param target
 * @param durationMillis 时长毫秒
 * @param enableLowPerformance 启用低性能模式，只动态过度背景色surface与surfaceContainer,实测可以减少性能开销，但是效果变差
 * @return androidx.compose.material3.ColorScheme
 */
@Composable
fun rememberAnimatedColorScheme(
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



private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

@Composable
fun DefaultAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
    TransparentSystemBars(darkTheme)
}

fun setNightMode(
    context: Context,
    mode: ColorMode
) {
    if (AppVersion.CAN_DYNAMIC_COLOR) {
        // Android 12+
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
        uiModeManager.setApplicationNightMode(
            when(mode) {
                ColorMode.DARK -> UiModeManager.MODE_NIGHT_YES
                ColorMode.LIGHT -> UiModeManager.MODE_NIGHT_NO
                else -> UiModeManager.MODE_NIGHT_AUTO
            }
        )
    } else {
        // 低版本用
        AppCompatDelegate.setDefaultNightMode(
            when(mode) {
                ColorMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
                ColorMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        )
    }
}



