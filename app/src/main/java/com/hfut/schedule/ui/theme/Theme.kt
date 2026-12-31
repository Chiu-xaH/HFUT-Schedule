package com.hfut.schedule.ui.theme

import android.app.UiModeManager
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.hfut.schedule.logic.util.other.AppVersion
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.ui.model.ColorStyle
import com.hfut.schedule.ui.model.choice.ColorMode
import com.hfut.schedule.ui.theme.animate.ColorLerpTheme
import com.hfut.schedule.ui.theme.animate.SnapshotAlphaTheme
import com.hfut.schedule.ui.util.deepen
import com.hfut.schedule.ui.util.isThemeDark
import com.materialkolor.rememberDynamicColorScheme
import com.xah.common.ui.style.color.TransparentSystemBars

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
        if(currentColorModeIndex == null) {
            return@LaunchedEffect
        }
        setNightMode(
            context,
            when(currentColorModeIndex) {
                ColorMode.DARK.code -> ColorMode.DARK
                ColorMode.LIGHT.code -> ColorMode.LIGHT
                else -> ColorMode.AUTO
            }
        )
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
        val list = remember { ColorStyle.entries }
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

    if(true) {
        ColorLerpTheme(
            colorScheme = colorScheme,
            enableAnimate = enableAnimate,
            content = content
        )
    } else {
        // 还没调试好（冷启动变色问题），暂时不启用
        SnapshotAlphaTheme(
            colorScheme = colorScheme,
            enableAnimate = enableAnimate,
            content = content
        )
    }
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

private fun setNightMode(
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



