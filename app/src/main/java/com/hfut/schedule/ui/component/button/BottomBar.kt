package com.hfut.schedule.ui.component.button

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hfut.schedule.logic.util.other.AppVersion
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.model.ExperimentalNavigationBarApi
import com.hfut.schedule.ui.model.NavigationBarIcon
import com.hfut.schedule.ui.model.NavigationBarItemData
import com.hfut.schedule.ui.model.NavigationBarItemDataDynamic
import com.xah.common.ui.style.padding.appNavigationBarPadding
import com.hfut.schedule.ui.style.special.bottomBarBlur
import com.hfut.schedule.ui.style.special.bottomBarV2Blur
import com.hfut.schedule.ui.util.isThemeDark
import com.hfut.schedule.ui.util.navigation.isCurrentRouteWithoutArgs
import com.hfut.schedule.ui.util.navigation.navigateForBottomBar
import com.kyant.backdrop.Backdrop
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.color.ShimmerAngle
import com.xah.common.ui.style.color.shimmerEffect
import com.xah.common.ui.style.mask
import dev.chrisbanes.haze.HazeState

// 按索引顺序添加badge
@Composable
private fun BottomBarContent(
    list : List<NavigationBarItemData>,
    navController : NavController,
    enabled : Boolean = true,
) {
    val showLabel = remember { true }
    Row {
        list.forEachIndexed { index,item ->
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val scale = animateFloatAsState(
                targetValue = if (isPressed) 0.8f else 1f, // 按下时为0.9，松开时为1
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                label = EMPTY_STRING // 使用弹簧动画
            )
            val route = item.route
            val selected = navController.isCurrentRouteWithoutArgs(route)
            NavigationBarItem(
                enabled = enabled,
                alwaysShowLabel = showLabel,
                selected = selected,
                modifier = Modifier.let {
                    if(showLabel) it.scale(scale.value)
                    else it
                },
                interactionSource = interactionSource,
                onClick = {
                    if (!selected) {
                        navController.navigateForBottomBar(route)
                    }
                },
                label = { Text(text = item.label) },
                icon = {
                    Icon(painterResource(if(selected)item.filledIcon else item.icon), contentDescription = item.label)
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = .9f),
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}


@Composable
fun HazeBottomBar(
    hazeState : HazeState,
    list : List<NavigationBarItemData>,
    navController : NavController,
    enabled : Boolean = true,
    color: Color = MaterialTheme.colorScheme.surface
) {
    Column(modifier = Modifier.bottomBarBlur(hazeState,color)) {
        NavigationBarSpacer()
        NavigationBar(containerColor = Color.Transparent) {
            BottomBarContent(list,navController,enabled)
        }
    }
}



// 按索引顺序添加badge
@Composable
private fun BottomBarContentDynamic(
    list : List<NavigationBarItemDataDynamic>,
    navController : NavController,
    enabled : Boolean = true,
    showColor : Boolean = true,
) {
    val showLabel = remember { true }
    Row {
        list.forEachIndexed { index,item ->
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val scale = animateFloatAsState(
                targetValue = if (isPressed) 0.8f else 1f, // 按下时为0.9，松开时为1
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                label = EMPTY_STRING // 使用弹簧动画
            )
            val route = item.route
            val selected = navController.isCurrentRouteWithoutArgs(route)
            NavigationBarItem(
                enabled = enabled,
                alwaysShowLabel = showLabel,
                selected = selected,
                modifier = Modifier.let {
                    if(showLabel) it.scale(scale.value)
                    else it
                },
                interactionSource = interactionSource,
                onClick = {
                    if (!selected) {
                        navController.navigateForBottomBar(route)
                    }
                },
                label = { Text(text = item.label) },
                icon = {
                    BadgedBox(
                        badge = { item.badge?.invoke(this) },
                        content = { item.icon(selected) }
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = if(showColor) .9f else 0f),
                    selectedIconColor = if(showColor) MaterialTheme.colorScheme.primary else IconButtonDefaults.iconButtonColors().contentColor,
                    selectedTextColor = if(showColor) MaterialTheme.colorScheme.primary else IconButtonDefaults.iconButtonColors().contentColor,
                    unselectedIconColor = if(showColor) Color.Unspecified else IconButtonDefaults.iconButtonColors().contentColor,
                    unselectedTextColor = if(showColor) Color.Unspecified else IconButtonDefaults.iconButtonColors().contentColor,
                )
            )
        }
    }
}


@Composable
fun HazeBottomBarDynamic(
    hazeState : HazeState,
    list : List<NavigationBarItemDataDynamic>,
    navController : NavController,
    enabled : Boolean = true,
    color : Color? = MaterialTheme.colorScheme.surface,
) {
    Column(modifier = Modifier.let {
        color?.let { c ->
            it.bottomBarBlur(hazeState,c)
        } ?: it
    }) {
        NavigationBarSpacer()
        NavigationBar(containerColor = Color.Transparent) {
            BottomBarContentDynamic(list,navController,enabled)
        }
    }
}

@Composable
fun SpecialBottomBar(
    shaderState : Backdrop,
    list : List<NavigationBarItemDataDynamic>,
    navController : NavController,
    enabled : Boolean = true,
) {
    Column(modifier = Modifier.appNavigationBarPadding()) {
        Spacer(Modifier.height(CARD_NORMAL_DP))
        Box(
            modifier = Modifier
                .clip(MaterialTheme.shapes.large)
                .calendarSquareBackDrop(
                    shaderState,
                    CalendarSquareBackDropSource.BOTTOM,
                    shape = MaterialTheme.shapes.large
                )
        ) {
            Column {
                Spacer(Modifier.height(CARD_NORMAL_DP))
                BottomBarContentDynamic(list,navController,enabled,false)
            }
        }
    }
}

// 支持两种样式的底栏
@Composable
fun HazeBottomBarV2(
    hazeState: HazeState,
    backdrop : Backdrop,
    list: List<NavigationBarItemData>,
    navController: NavController,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.surface,
) {
    val enableNewBottomBar by DataStoreManager.enableNewBottomBar.collectAsState(initial = false)
    if (enableNewBottomBar){
        val enableLiquidGlass by DataStoreManager.enableLiquidGlass.collectAsState(initial = AppVersion.CAN_SHADER)
        val shape = remember { CircleShape }
        Box(
            modifier = Modifier.bottomBarV2Mask()
        ) {
            @OptIn(ExperimentalNavigationBarApi::class)
            (com.hfut.schedule.ui.model.NavigationBar(
                enabled = enabled,
                hazeState = null,
                hapticsEnabled = false,
                aimAssist = true,
                elevation = 0.dp,
                itemHorizontalPadding = 0.dp,
                indicatorBlur = 2.dp,
                indicatorColor = MaterialTheme.colorScheme.primary.copy(.1f),
                contentColor = MaterialTheme.colorScheme.onSurface,
                hazeModifier = Modifier
                    .bottomBarBackDrop(backdrop, color ,shape)
                    .let {
                        if(enableLiquidGlass) {
                            it
                        } else {
                            it.bottomBarV2Blur(hazeState, color)
                        }
                    }
                    .let {
                        if (enabled) {
                            it
                        } else {
                            it
                                .mask(color.copy(.5f))
                                .shimmerEffect(angle = ShimmerAngle.START_TO_END)
                        }
                    },
                shape = shape,
                modifier = Modifier
                    .padding(horizontal = APP_HORIZONTAL_DP)
                    .appNavigationBarPadding(false),
            ) {
                list.forEachIndexed { _, data ->
                    val selected = navController.isCurrentRouteWithoutArgs(data.route)
                    NavigationBarItem(
                        selected = selected,
                        icon = NavigationBarIcon.Resource(data.icon),
                        text = data.label,
                        route = data.route,
                        onClick = {
                            if (!selected) {
                                navController.navigateForBottomBar(data.route)
                            }
                        },
                    )
                }
            })
        }
    } else {
        HazeBottomBar(hazeState,list,navController,enabled,color)
    }
}

@Composable
fun Modifier.bottomBarV2Mask(): Modifier {
    val maskColor = if(isThemeDark()) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    return this.background(
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to maskColor.copy(alpha = 0f),
                1.0f to maskColor.copy(alpha = 0.9f),
            )
        )
    )
}

/**
 * 使用底栏BottomBar之后，需要在其上面加组件，可以用这个。如果没有底栏，用Modifier.appNavigationBarPadding
 */
fun Modifier.bottomBarPadding(innerPadding: PaddingValues) : Modifier = composed {
    val enableBottomBarV2 by DataStoreManager.enableNewBottomBar.collectAsState(false)
    val padding = innerPadding.calculateBottomPadding() + APP_HORIZONTAL_DP
    if(enableBottomBarV2) {
        return@composed this
            .padding(bottom = padding)
    } else {
        return@composed this
            .padding(bottom = padding-navigationBarHeightPadding)
    }
}

fun Modifier.bottomBarPaddingForFab() : Modifier = composed {
    val enableBottomBarV2 by DataStoreManager.enableNewBottomBar.collectAsState(false)
    this
        // Scaffold 会在 FAB 与 bottomBar 之间强制留 16.dp，抵消他
        .removePaddingForFab()
        .padding(bottom = APP_HORIZONTAL_DP)
        .let {
            if(enableBottomBarV2) {
                it
            } else {
                it.offset(y = navigationBarHeightPadding)
            }
        }
}

fun Modifier.removePaddingForFab() = this.offset(y = 16.dp)

private val navigationBarHeightPadding = APP_HORIZONTAL_DP/3*4

@Composable
private fun NavigationBarSpacer() {
    Spacer(Modifier.height(navigationBarHeightPadding))
}