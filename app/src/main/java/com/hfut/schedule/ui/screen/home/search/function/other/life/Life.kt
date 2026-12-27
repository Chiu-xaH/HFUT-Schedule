package com.hfut.schedule.ui.screen.home.search.function.other.life

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.hfut.schedule.R
import com.hfut.schedule.ui.model.NavigationBarItemData
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.ui.component.button.HazeBottomBar
import com.hfut.schedule.ui.component.button.HazeBottomBarV2
import com.hfut.schedule.ui.component.button.NoPadding
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.icon.BrushIcon
import com.hfut.schedule.ui.nav.destination.LifeDestination
import com.hfut.schedule.ui.nav.destination.TermReportDestination
import com.hfut.schedule.ui.screen.home.search.QuickButtonForSearchScreen
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.ui.util.nav2Composable
import com.hfut.schedule.ui.util.navigation.AppAnimationManager
import com.hfut.schedule.ui.util.navigation.currentRouteWithoutArgs
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.sharednav.common.helper.NoneRoundShape
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.common.ui.style.padding.InnerPaddingHeight
import com.xah.container.component.base.SharedContainer
import com.xah.navigation.util.LocalNavController
import com.xah.common.logic.util.LogUtil
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun Life() {
    val navController = LocalNavController.current

    TransplantListItem(
        headlineContent = { ScrollText(text = LifeDestination.TITLE.asString()) },
        leadingContent = {
            Icon(painterResource(LifeDestination.ICON), contentDescription = null)
        },
        trailingContent = {
            SharedContainer(
                key = TermReportDestination.key,
                shape = CircleShape,
                containerColor = IconButtonDefaults.filledTonalIconButtonColors().containerColor
            ) {
                QuickButtonForSearchScreen(
                    shape = NoneRoundShape,
                    onClick = {
                        navController.push(TermReportDestination)
                    }
                ) {
                    val brush = Brush.sweepGradient(
                        colors = listOf(
                            Color(0xFFE53935), // 红
                            Color(0xFFFB8C00), // 橙
                            Color(0xFFFDD835), // 黄
                            Color(0xFF43A047), // 绿
                            Color(0xFF1E88E5), // 蓝
                            Color(0xFF8E24AA), // 紫
                            Color(0xFFE53935), // 闭环
                        )
                    )
//                        val angle by rememberInfiniteTransition()
//                            .animateFloat(
//                                initialValue = 0f,
//                                targetValue = 360f,
//                                animationSpec = infiniteRepeatable(
//                                    animation = tween(
//                                        durationMillis = 5000,
//                                        easing = LinearEasing
//                                    )
//                                )
//                            )
                    BrushIcon(
                        icon = R.drawable.kid_star,
                        modifier = Modifier.size(CARD_NORMAL_DP*8)
                    )
                }
            }
        },
        modifier = Modifier.clickable {
            navController.push(LifeDestination())
        }
    )
}

enum class LifeBarItems(val page : Int) {
    WEATHER(0),
    CAMPUS(1),
    STARTER(2)
}

private val items = listOf(
    NavigationBarItemData(
        LifeBarItems.WEATHER.name,
        "生活服务",
        R.drawable.near_me,
        R.drawable.near_me_filled,
    ),
    NavigationBarItemData(
        LifeBarItems.CAMPUS.name,
        "楼层导向",
        R.drawable.directions_alt,
        R.drawable.directions_alt_filled,
    ),
    NavigationBarItemData(
        LifeBarItems.STARTER.name,
        "第三方应用",
        R.drawable.widgets,
        R.drawable.widgets_filled,
    )
)


@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LifeScreen(
    vm : NetWorkViewModel,
    subStartDestination : LifeBarItems = LifeBarItems.WEATHER,
) {
    val hazeState = rememberHazeBlur()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val lifeNavController = rememberNavController()
    val targetRoute = lifeNavController.currentRouteWithoutArgs()
    val targetPage = remember(targetRoute) {
        try {
            LifeBarItems.valueOf(targetRoute!!)
        } catch (e : Exception) {
            LogUtil.error(e)
            subStartDestination
        }
    }

    val backdrop = rememberLayerBackdrop()

    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumTopAppBar(
                scrollBehavior = scrollBehavior,
                modifier = Modifier.topBarBlur(hazeState, ),
                colors = topBarTransplantColor(),
                title = { Text(
                    when(targetPage) {
                        LifeBarItems.CAMPUS -> "楼层导向"
                        LifeBarItems.STARTER -> "第三方应用"
                        LifeBarItems.WEATHER -> "生活服务"
                    },
                    style = topBarTitleStyle()
                ) },
                navigationIcon = {
                    TopBarNavigationIcon()
                },
            )
        },
        bottomBar = {
            HazeBottomBarV2(
                hazeState,
                backdrop,
                items,
                lifeNavController,
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = lifeNavController,
            startDestination = subStartDestination.name,
            enterTransition = {
                AppAnimationManager.centerAnimation.enter
            },
            exitTransition = {
                AppAnimationManager.centerAnimation.exit
            },
            modifier = Modifier
                .hazeSource(state = hazeState)
                .backDropSource(backdrop)
        ) {
            nav2Composable(LifeBarItems.CAMPUS.name) {
                Box(modifier = Modifier.fillMaxSize()) {
                    CampusMapScreen(vm,innerPadding)
                }
            }
            nav2Composable(LifeBarItems.WEATHER.name) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                        InnerPaddingHeight(innerPadding,true)
                        WeatherScreen(vm)
                        InnerPaddingHeight(innerPadding,false)
                    }
                }
            }
            nav2Composable(LifeBarItems.STARTER.name) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                        InnerPaddingHeight(innerPadding,true)
                        StarterScreen()
                        InnerPaddingHeight(innerPadding,false)
                    }
                }
            }
        }
    }
}