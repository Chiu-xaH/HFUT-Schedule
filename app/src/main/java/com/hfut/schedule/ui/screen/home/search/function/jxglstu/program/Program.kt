package com.hfut.schedule.ui.screen.home.search.function.jxglstu.program

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hfut.schedule.R
import com.hfut.schedule.logic.util.storage.file.LargeStringDataManager
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs.prefs
import com.hfut.schedule.logic.util.sys.Starter.refreshLogin
import com.hfut.schedule.ui.component.button.BUTTON_END_PADDING
import com.hfut.schedule.ui.component.button.BUTTON_PADDING
import com.hfut.schedule.ui.component.button.LARGE_BUTTON_PADDING
import com.hfut.schedule.ui.component.button.LargeButton
import com.hfut.schedule.ui.component.button.LiquidButton
import com.hfut.schedule.ui.component.button.NoPadding
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.screen.pager.CustomTabRow
import com.hfut.schedule.ui.nav.destination.AllProgramsDestination
import com.hfut.schedule.ui.nav.destination.ProgramCompetitionDestination
import com.hfut.schedule.ui.nav.destination.ProgramConfirmationDestination
import com.hfut.schedule.ui.nav.destination.ProgramDestination
import com.hfut.schedule.ui.screen.home.search.QuickButtonForSearchScreen
import com.xah.common.ui.style.padding.appNavigationBarPadding
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.bottomBarBlur
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.ui.util.navigation.AppAnimationManager
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.container.component.base.SharedContainer
import com.xah.container.component.base.sharedContainer
import com.sharednav.common.helper.NoneRoundShape
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.navigation.util.LocalNavController
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun Program(
    ifSaved : Boolean,
) {
    val navController = LocalNavController.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dest = AllProgramsDestination(ifSaved)

    TransplantListItem(
        headlineContent = { ScrollText(text = ProgramDestination.TITLE.asString()) },
        leadingContent = {
            Icon(painterResource(ProgramDestination.ICON), contentDescription = null)
        },
        trailingContent = {
            SharedContainer(
                key = dest.key,
                shape = CircleShape,
                containerColor = IconButtonDefaults.filledTonalIconButtonColors().containerColor
            ) {
                QuickButtonForSearchScreen(
                    shape = NoneRoundShape,
                    onClick = {
                        navController.push(dest)
                    }
                ) {
                    Icon(painterResource(R.drawable.search),null, modifier = Modifier.size(CARD_NORMAL_DP*8))
                }
            }
        },
        modifier = Modifier.clickable {
            scope.launch {
                val json = LargeStringDataManager.read(LargeStringDataManager.PROGRAM)

                if (json?.contains("children") == true || !ifSaved) {
                    navController.push(ProgramDestination(ifSaved))
                }
                else refreshLogin(context)
            }
        }
    )
}


private const val PAGE_COMPETITION = 0
private const val PAGE_PROGRAM = 1
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class,
)
@Composable
fun ProgramScreen(
    vm: NetWorkViewModel,
    ifSaved: Boolean,
) {
    val navController = LocalNavController.current
    val hazeState = rememberHazeBlur()
    val titles = remember { listOf("完成情况","教学计划") }
    val pageState = rememberPagerState(
        initialPage = if(prefs.getString("PROGRAM_COMPETITION",EMPTY_STRING) != null) PAGE_COMPETITION else PAGE_PROGRAM
    ) { titles.size }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val context = LocalContext.current
    val backDrop = rememberLayerBackdrop()
    val scope = rememberCoroutineScope()
    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        bottomBar = {
            AnimatedVisibility(
                visible = pageState.currentPage == PAGE_COMPETITION,
                exit = AppAnimationManager.toBottomAnimation.exit,
                enter = AppAnimationManager.toBottomAnimation.enter
            ) {
                val dest = ProgramCompetitionDestination(ifSaved)
                Column (modifier = Modifier
                    .bottomBarBlur(hazeState)
                    .appNavigationBarPadding()) {
                    NoPadding {
                        Row(
                            modifier = Modifier.padding(horizontal = APP_HORIZONTAL_DP)
                        ) {
                            LargeButton(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(.5f)
                                    .sharedContainer(
                                        dest.key,
                                        MaterialTheme.shapes.medium,
                                        MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                onClick = {
                                    scope.launch {
                                        val json =
                                            LargeStringDataManager.read(LargeStringDataManager.PROGRAM_PERFORMANCE)
                                        if (json?.contains("children") == true || !ifSaved) navController.push(
                                            dest
                                        )
                                        else refreshLogin(context)
                                    }
                                },
                                icon = ProgramCompetitionDestination.ICON,
                                text = "完成情况",
                                shape = NoneRoundShape,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(Modifier.width(LARGE_BUTTON_PADDING))
                            LargeButton(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(.5f)
                                    .sharedContainer(
                                        ProgramConfirmationDestination.key,
                                        MaterialTheme.shapes.medium,
                                        MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                onClick = {
                                    if (!ifSaved) {
                                        navController.push(ProgramConfirmationDestination)
                                    } else {
                                        refreshLogin(context)
                                    }
                                },
                                icon = ProgramConfirmationDestination.icon,
                                text = ProgramConfirmationDestination.title.asString(),
                                shape = NoneRoundShape,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        },
        topBar = {
            Column(
                modifier = Modifier.topBarBlur(hazeState),
            ) {
                MediumTopAppBar(
                    scrollBehavior = scrollBehavior,
                    colors = topBarTransplantColor(),
                    title = { Text(ProgramDestination.TITLE.asString(), style = topBarTitleStyle()) },
                    navigationIcon = {
                        TopBarNavigationIcon()
                    },
                    actions = {
                        val dest = AllProgramsDestination(ifSaved)
                        SharedContainer(
                            key = dest.key,
                            shape = CircleShape,
                            modifier = Modifier.padding(end = BUTTON_END_PADDING),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            LiquidButton(
                                shape = NoneRoundShape,
                                backdrop = backDrop,
                                hazeState = hazeState,
                                onClick = {
                                    navController.push(dest)
                                },
                            ) {
                                Text("全校培养方案")
                            }
                        }
                    }
                )
                CustomTabRow(pageState,titles)
            }
        },
    ) { innerPadding ->
        Column (
            modifier = Modifier
                .backDropSource(backDrop)
                .hazeSource(hazeState)
                .fillMaxSize()
        ) {
            HorizontalPager(state = pageState) { page ->
                Column(
                ) {
                    when(page) {
                        PAGE_PROGRAM -> {
                            Box(modifier = Modifier.fillMaxSize()) {
                                ProgramScreenMini(vm,ifSaved,hazeState,innerPadding)
                            }
                        }
                        PAGE_COMPETITION -> {
                            Box(modifier = Modifier.fillMaxSize()) {
                                ProgramCompetitionScreenMini(vm,ifSaved,innerPadding)
                            }
                        }
                    }
                }
            }
        }
    }
}


