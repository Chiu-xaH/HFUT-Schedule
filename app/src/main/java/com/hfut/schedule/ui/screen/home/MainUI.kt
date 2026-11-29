package com.hfut.schedule.ui.screen.home

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.graphics.ExperimentalAnimationGraphicsApi
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hfut.schedule.R
import com.hfut.schedule.application.MyApplication
import com.hfut.schedule.logic.database.core.DataBaseManager
import com.hfut.schedule.logic.database.entity.FriendEntity
import com.hfut.schedule.logic.model.enumeration.BottomBarItems
import com.hfut.schedule.logic.model.enumeration.BottomBarItems.CALENDAR
import com.hfut.schedule.logic.model.enumeration.BottomBarItems.FOCUS
import com.hfut.schedule.logic.model.enumeration.BottomBarItems.FUNCTIONS
import com.hfut.schedule.logic.model.enumeration.BottomBarItems.SETTINGS
import com.hfut.schedule.logic.util.other.AppVersion
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager.SEARCH_DEFAULT_STR
import com.hfut.schedule.logic.util.sys.JumpTransitionEffectWallpaper
import com.hfut.schedule.logic.util.sys.LanguageHelper
import com.hfut.schedule.logic.util.sys.Starter.refreshLogin
import com.hfut.schedule.logic.util.sys.datetime.DateTimeManager
import com.hfut.schedule.logic.util.sys.showToast
import com.hfut.schedule.network.api.model.response.json.gitee.GiteeReleaseResponse
import com.hfut.schedule.ui.component.button.AnimatedExpandLiquidIconButton
import com.hfut.schedule.ui.component.button.BUTTON_END_PADDING
import com.hfut.schedule.ui.component.button.BUTTON_PADDING
import com.hfut.schedule.ui.component.button.CalendarSquareBackDropSource
import com.hfut.schedule.ui.component.button.HazeBottomBarDynamic
import com.hfut.schedule.ui.component.button.LiquidButton
import com.hfut.schedule.ui.component.button.SpecialBottomBar
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.button.bottomBarBackDrop
import com.hfut.schedule.ui.component.button.calendarSquareBackDrop
import com.hfut.schedule.ui.component.button.containerBackDrop
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.CustomCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.dialog.LittleDialog
import com.hfut.schedule.ui.component.divider.PaddingHorizontalDivider
import com.hfut.schedule.ui.component.divider.ScrollHorizontalTopDivider
import com.hfut.schedule.ui.component.input.CustomTextField
import com.hfut.schedule.ui.component.network.onListenStateHolder
import com.hfut.schedule.ui.component.screen.pager.CustomTabRow
import com.hfut.schedule.ui.model.ExperimentalNavigationBarApi
import com.hfut.schedule.ui.model.IconType
import com.hfut.schedule.ui.model.NavigationBar
import com.hfut.schedule.ui.model.NavigationBarIcon
import com.hfut.schedule.ui.model.NavigationBarItemDataDynamic
import com.hfut.schedule.ui.model.NavigationBarItemDynamicIconModern
import com.hfut.schedule.ui.model.NewNavigationBarItemData
import com.hfut.schedule.ui.model.choice.ColorMode
import com.hfut.schedule.ui.nav.destination.AddEventDestination
import com.hfut.schedule.ui.nav.destination.ControlCenterDestination
import com.hfut.schedule.ui.nav.destination.FunctionsSortDestination
import com.hfut.schedule.ui.nav.destination.HomeDestination
import com.hfut.schedule.ui.nav.destination.NotificationBoxDestination
import com.hfut.schedule.ui.nav.destination.SettingsSearchDestination
import com.hfut.schedule.ui.nav.destination.TermCoursesDestination
import com.hfut.schedule.ui.nav.destination.WorkAndRestDestination
import com.hfut.schedule.ui.nav.effect.ControlCenterTransitionEffect
import com.hfut.schedule.ui.nav.window.AppEnvWarningWindow
import com.hfut.schedule.ui.screen.home.calendar.common.ScheduleTopDate
import com.hfut.schedule.ui.screen.home.calendar.common.numToChinese
import com.hfut.schedule.ui.screen.home.calendar.communtiy.CommunityCourseTableUI
import com.hfut.schedule.ui.screen.home.calendar.jxglstu.JxglstuCourseTableTwo
import com.hfut.schedule.ui.screen.home.calendar.jxglstu.JxglstuCourseTableUI
import com.hfut.schedule.ui.screen.home.calendar.multi.CourseType
import com.hfut.schedule.ui.screen.home.calendar.multi.MultiScheduleSettings
import com.hfut.schedule.ui.screen.home.calendar.uniapp.UniAppCoursesScreen
import com.hfut.schedule.ui.screen.home.calendar.zjgd.ZhiJianCourseTableUI
import com.hfut.schedule.ui.screen.home.cube.HomeSettingScreen
import com.hfut.schedule.ui.screen.home.cube.screen.CalendarUISettings
import com.hfut.schedule.ui.screen.home.cube.sub.update.logic.getUpdates
import com.hfut.schedule.ui.screen.home.focus.TodayScreen
import com.hfut.schedule.ui.screen.home.search.SearchAppBeanLite
import com.hfut.schedule.ui.screen.home.search.SearchFuncs
import com.hfut.schedule.ui.screen.home.search.SearchScreen
import com.hfut.schedule.ui.screen.home.search.function.jxglstu.person.getPersonInfo
import com.hfut.schedule.ui.screen.home.search.function.jxglstu.totalCourse.TotalCourseDataSource
import com.hfut.schedule.ui.screen.home.search.function.my.notification.calculatedReadNotificationCount
import com.hfut.schedule.ui.style.color.textFiledTransplant
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.navigationBarSupplementPadding
import com.hfut.schedule.ui.style.special.HazeBottomSheet
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.enableEffect
import com.hfut.schedule.ui.style.special.newBottomBarBlur
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.ui.theme.DifferentTheme
import com.hfut.schedule.ui.theme.Theme
import com.hfut.schedule.ui.theme.warnColor
import com.hfut.schedule.ui.util.isThemeDark
import com.hfut.schedule.ui.util.loadBitmap
import com.hfut.schedule.ui.util.nav2Composable
import com.hfut.schedule.ui.util.navigation.AppAnimationManager
import com.hfut.schedule.ui.util.navigation.currentRouteWithoutArgs
import com.hfut.schedule.ui.util.navigation.isCurrentRouteWithoutArgs
import com.hfut.schedule.ui.util.navigation.navigateForBottomBar
import com.hfut.schedule.ui.util.pickColorFromTop
import com.hfut.schedule.ui.util.state.GlobalUiStateHolder
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.sharednav.common.helper.NoneRoundShape
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.LogUtil
import com.xah.common.logic.util.isEmptyOrBlank
import com.xah.common.ui.component.text.BottomTip
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.align.RowHorizontal
import com.xah.common.ui.style.color.ShimmerAngle
import com.xah.common.ui.style.color.TransparentSystemBars
import com.xah.common.ui.style.color.shimmerEffect
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.common.ui.style.mask
import com.xah.container.component.base.SharedContainer
import com.xah.floating.util.LocalFloatingController
import com.xah.navigation.anim.effect.Direction
import com.xah.navigation.anim.effect.RollTransitionEffect
import com.xah.navigation.anim.effect.SlideTransitionEffect
import com.xah.navigation.model.action.LaunchMode
import com.xah.navigation.util.LocalNavController
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState
import java.io.File

private val titles = listOf("重要安排","其他事项")

fun smoothToOne(scaleFactor: MutableState<Float>) {
    // 创建一个 ValueAnimator，从当前值平滑过渡到 1f
    val animator = ValueAnimator.ofFloat(scaleFactor.value, 1f)
    animator.duration = AppAnimationManager.ANIMATION_SPEED*1L

    // 更新 scaleFactor 的值
    animator.addUpdateListener { animation ->
        scaleFactor.value = animation.animatedValue as Float
    }

    // 开始动画
    animator.start()
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@SuppressLint("SuspiciousIndentation", "CoroutineCreationDuringComposition",
    "UnusedMaterial3ScaffoldPaddingParameter"
)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class,
    ExperimentalGlideComposeApi::class, ExperimentalAnimationGraphicsApi::class,
    ExperimentalHazeMaterialsApi::class
)
@Composable
fun MainScreen(
    vm : NetWorkViewModel,
    celebrationText : String?,
    isLogin : Boolean,
    subStartDestination : BottomBarItems?
) {
    val navHostTopController = LocalNavController.current
    val navController = rememberNavController()
    var isEnabled by rememberSaveable { mutableStateOf(!isLogin) }
    val hazeState = rememberHazeBlur()
    val backdrop = rememberLayerBackdrop()

    val update by produceState<GiteeReleaseResponse?>(initialValue = null) {
        value = getUpdates(vm)
    }
    val showBadge = update?.assets?.isNotEmpty() ?: false

    //判定是否以聚焦作为第一页
    val first  by rememberSaveable { mutableStateOf(
        if(isLogin) CALENDAR else (subStartDestination ?: FOCUS)
    ) }
    val targetPage = when(navController.currentRouteWithoutArgs()) {
        CALENDAR.name -> CALENDAR
        FOCUS.name -> FOCUS
        FUNCTIONS.name -> FUNCTIONS
        SETTINGS.name -> SETTINGS
        else -> first
    }

    var showAll by rememberSaveable { mutableStateOf(false) }

    var ifSaved by rememberSaveable { mutableStateOf(!isLogin) }

    var swapUI by rememberSaveable { mutableIntStateOf(
        if(ifSaved)
            DataStoreManager.getSyncDefaultCalendar() ?: CourseType.JXGLSTU.code
        else
            CourseType.JXGLSTU.code
    ) }
    

    var showBottomSheet_multi by remember { mutableStateOf(false) }

    var showUiSettings by remember { mutableStateOf(false) }
    if (showUiSettings) {
        Dialog(
            onDismissRequest = { showUiSettings = false }
        ) {
            CustomCard(
                color= MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large
            ) {
                CalendarUISettings(true)
            }
        }
    }
    if (showBottomSheet_multi) {
        HazeBottomSheet (
            showBottomSheet = showBottomSheet_multi,
            onDismissRequest = { showBottomSheet_multi = false },
//            isFullScreen = false
        ) {
            Column {
                MultiScheduleSettings(
                    ifSaved = ifSaved,
                    select = swapUI,
                    onDismissed = { showBottomSheet_multi = false },
                    onSelectedChange = { newSelected ->
                        swapUI = newSelected
                    },
                    onShowUiSettings = {
                        showUiSettings = it
                        showBottomSheet_multi = false
                    },
                    vm = vm,
                )
                Spacer(modifier = Modifier.height(APP_HORIZONTAL_DP))
            }
        }
    }

    var today by rememberSaveable() { mutableStateOf(DateTimeManager.getToday()) }
    val pagerState = rememberPagerState(pageCount = { titles.size })
    var searchText by rememberSaveable() { mutableStateOf(EMPTY_STRING) }
    var showSearch by rememberSaveable() { mutableStateOf(false) }

    val floatingController = LocalFloatingController.current

    LaunchedEffect(Unit) {
        if(!isLogin) {
            onListenStateHolder(vm.bizTypeIdResponse) { data ->
                // 检测是否教务token还有效
                ifSaved = data == -1
            }
        }
        // 等待加载完毕可切换标签
        if(isLogin) {
            if(!GlobalUiStateHolder.webVpn) ifSaved = false
        }
    }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    var isNavigationIconVisible by rememberSaveable { mutableStateOf(true) }
    // 监听滚动状态
    if(targetPage == FOCUS) {
        LaunchedEffect(scrollBehavior.state) {
            snapshotFlow { scrollBehavior.state.collapsedFraction }
                .collect { collapsedFraction -> isNavigationIconVisible = collapsedFraction < 0.5f }
        }
    }

    val backGroundSource = rememberLayerBackdrop()

    val customBackground by DataStoreManager.customBackground.collectAsState(initial = EMPTY_STRING)
    val useCustomBackground = customBackground != EMPTY_STRING
    val inCustomBackgroundCalendar = targetPage == CALENDAR && useCustomBackground
    val context = LocalContext.current
    var zhiJianStudentId by rememberSaveable { mutableStateOf(getPersonInfo().getStudentIdFinally() ?: EMPTY_STRING) }
    // 捏合手势
    val scaleFactor = rememberSaveable { mutableFloatStateOf(1f) } // 捏合手势缩放因子

    val count by produceState(initialValue = 0) {
        value = calculatedReadNotificationCount()
    }
    var drag by remember { mutableFloatStateOf(0f) }
    val surfaceColor = MaterialTheme.colorScheme.surface

    fun Modifier.controlCenterDrag() : Modifier = this.pointerInput(Unit) {
        detectVerticalDragGestures(
            onVerticalDrag = { _, dragAmount ->
                if (dragAmount > 0) {
                    drag += dragAmount
                    if (drag >= 300f) {
                        drag = 0f
                        navHostTopController.push(
                            destination = ControlCenterDestination,
                            effect = ControlCenterTransitionEffect(compositeOverColor = surfaceColor),
                            launchMode = LaunchMode.Push(keepPreviousAlive = true)
                        )
                    }
                }
            },
            onDragEnd = {
                drag = 0f
            },
            onDragCancel = {
                drag = 0f
            }
        )
    }

    val currentColorModeIndex by DataStoreManager.colorModeForCalendar.collectAsState(initial = ColorMode.AUTO.code)
    Theme(
        if(inCustomBackgroundCalendar) {
            when(currentColorModeIndex) {
                ColorMode.DARK.code -> true
                ColorMode.LIGHT.code -> false
                else -> isThemeDark()
            }
        } else {
            isThemeDark()
        }
    ) {
        Scaffold (
            modifier = Modifier.let {
                if (targetPage != CALENDAR) {
                    it.nestedScroll(scrollBehavior.nestedScrollConnection)
                } else {
                    it
                }
            },
            floatingActionButton = {
                val dest = AddEventDestination(origin = HomeDestination(FOCUS).key)
                AnimatedVisibility(
                    enter = scaleIn(),
                    exit = scaleOut(),
                    visible = isNavigationIconVisible && (targetPage == FOCUS)
                ) {
                    SharedContainer(
                        key = dest.key,
                        shape = (FloatingActionButtonDefaults.shape as? CornerBasedShape) ?: MaterialTheme.shapes.large,
                        containerColor = FloatingActionButtonDefaults.containerColor,
                    ) {
                        FloatingActionButton(
                            shape = NoneRoundShape,
                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp),
                            onClick = {
                                navHostTopController.push(dest)
                            },
                        ) {
                            Icon(
                                painterResource(AddEventDestination.ADD_ICON),
                                "Add Button",
                            )
                        }
                    }
                }
            },
            topBar = {
                Column(
                    modifier = Modifier.let {
                        if(inCustomBackgroundCalendar) {
                            it
                        } else {
                            it.topBarBlur(
                                hazeState,
                                backgroundColor = if(targetPage == SETTINGS) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surface
                            )
                        }
                    }
                ) {
                    if (targetPage != CALENDAR) {
                        MediumTopAppBar(
                            colors = topBarTransplantColor(),
                            navigationIcon = {
                                if (targetPage == FOCUS && isNavigationIconVisible && celebrationText != null) {
                                    Box(modifier = Modifier.padding(horizontal = APP_HORIZONTAL_DP - 7.dp)) {
                                        ScrollText(
                                            text = celebrationText,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        )
                                    }
                                }
                            },
                            title = {
                                ScrollText(
                                    topBarText(targetPage,context),
                                    modifier = Modifier.controlCenterDrag(),
                                    style = topBarTitleStyle()
                                )
                            },
                            actions = {
                                when (targetPage) {
                                    FUNCTIONS -> {
                                        Row(modifier = Modifier.padding(horizontal = BUTTON_END_PADDING)){
                                            LiquidButton(
                                                onClick = {
                                                    navHostTopController.push(
                                                        FunctionsSortDestination,
                                                        effect = SlideTransitionEffect()
                                                    )
                                                },
                                                backdrop = backdrop,
                                                isCircle = true,
                                            ) {
                                                Icon(
                                                    painterResource(id = R.drawable.edit),
                                                    contentDescription = EMPTY_STRING,
                                                )
                                            }
                                            Spacer(Modifier.width(BUTTON_PADDING))
                                            LiquidButton(
                                                onClick = {
                                                    showSearch = !showSearch
                                                },
                                                backdrop = backdrop,
                                                isCircle = true,
                                            ) {
                                                Icon(
                                                    painterResource(id = R.drawable.search),
                                                    contentDescription = EMPTY_STRING,
                                                )
                                            }
                                        }
                                    }

                                    FOCUS -> {
                                        Row(modifier = Modifier.padding(end = APP_HORIZONTAL_DP-CARD_NORMAL_DP)) {
                                            // ApiToSupabase(vm)
                                            LiquidButton(
                                                onClick = {
                                                    navHostTopController.push(NotificationBoxDestination, effect = SlideTransitionEffect(Direction.BOTTOM))
                                                },
                                                backdrop = backdrop,
                                                isCircle = count == 0
                                            ) {
                                                BadgedBox(badge = {
                                                    if (count != 0) {
                                                        Badge {
                                                            Text(text = count.toString())
                                                        }
                                                    }
                                                }) {
                                                    Icon(
                                                        painterResource(NotificationBoxDestination.icon),
                                                        contentDescription = EMPTY_STRING
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.width(BUTTON_PADDING))
                                            if (ifSaved) {
                                                LiquidButton(
                                                    onClick = {
                                                        refreshLogin(context)
                                                    },
                                                    backdrop = backdrop,
                                                    isCircle = true,
                                                ) {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.login),
                                                        contentDescription = EMPTY_STRING,
                                                    )
                                                }
                                            } else {
                                                LiquidButton(
                                                    onClick = {},
                                                    backdrop = backdrop,
                                                    isCircle = false,
                                                ) {
                                                    Text(
                                                        text = if (GlobalUiStateHolder.webVpn) "WebVpn" else "已登录",
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    SETTINGS -> {
                                        Row(modifier = Modifier.padding(end = APP_HORIZONTAL_DP-CARD_NORMAL_DP)) {
                                            val enableDataStore by DataStoreManager.enableDataStore.collectAsState(initial = true)

                                            if(!AppVersion.isNormalEnv || !enableDataStore) {
                                                LiquidButton(
                                                    onClick = {
                                                        floatingController.push(AppEnvWarningWindow)
                                                    },
                                                    isCircle = true,
                                                    backdrop = backdrop
                                                ) {
                                                    Icon(
                                                        painterResource(R.drawable.planner_review),
                                                        null,
                                                        tint = warnColor()
                                                    )
                                                }
                                                Spacer(Modifier.width(BUTTON_PADDING))
                                            }
                                            LiquidButton(
                                                onClick = {
                                                    navHostTopController.push(SettingsSearchDestination, effect = RollTransitionEffect())
                                                },
                                                isCircle = true,
                                                backdrop = backdrop
                                            ) {
                                                Icon(
                                                    painterResource(R.drawable.search),
                                                    null
                                                )
                                            }
                                        }
                                    }
                                    else -> {}
                                }
                            },
                            scrollBehavior = scrollBehavior,
                        )
                        when (targetPage) {
                            FOCUS -> CustomTabRow(pagerState, titles)
                            FUNCTIONS -> {
                                if (showSearch) {
                                    SearchFuncs(searchText,backdrop, onShow = {
                                        searchText = EMPTY_STRING
                                        showSearch = it
                                    }) {
                                        searchText = it
                                    }
                                }
                            }

                            else -> {}
                        }
                    } else {
                        val density = LocalDensity.current
                        if(useCustomBackground) {
                            var rightOffsetPx by remember { mutableStateOf<Float?>(null) }
                            val iconColor = IconButtonDefaults.iconButtonColors().contentColor
                            TopAppBar(
                                colors = topBarTransplantColor(),
                                navigationIcon = {
                                    Surface(
                                        shape = CircleShape,
                                        modifier = Modifier
                                            // 限制右边界
                                            .let {
                                                rightOffsetPx?.let { offset ->
                                                    it.widthIn(max = with(density) { offset.toDp() } - CARD_NORMAL_DP*1)
                                                } ?: it
                                            }
                                            .padding(horizontal = APP_HORIZONTAL_DP - (if (showAll) 1.75.dp else 2.5.dp) * 3)
                                            .clip(CircleShape)
                                            .calendarSquareBackDrop(
                                                backdrop = backdrop,
                                                CalendarSquareBackDropSource.BUTTON,
                                            ),
                                        color = Color.Transparent
                                    ) {
                                        ScrollText(
                                            topBarText(CALENDAR,context),
                                            modifier = Modifier
                                                .padding(
                                                    vertical = CARD_NORMAL_DP * 2,
                                                    horizontal = CARD_NORMAL_DP * 3
                                                )
                                                .controlCenterDrag(),
                                            fontSize = 20.5.sp
                                        )
                                    }
                                },
                                title = {},
                                actions = {
                                    Row(
                                        modifier = Modifier.onGloballyPositioned {
                                            rightOffsetPx = it.positionInWindow().x
                                        }
                                    ) {
                                        val isFriend = CourseType.entries.all { swapUI > it.code }
                                        if (isFriend) {
                                            Surface(
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .calendarSquareBackDrop(
                                                        backdrop,
                                                        CalendarSquareBackDropSource.BUTTON
                                                    )
                                                    .clickable {
                                                        navHostTopController.push(
                                                            WorkAndRestDestination(
                                                                swapUI.toString()
                                                            ),
                                                            effect = JumpTransitionEffectWallpaper()
                                                        )
                                                    },
                                                color = Color.Transparent
                                            ) {
                                                Icon(
                                                    tint = iconColor,
                                                    painter = painterResource(id = WorkAndRestDestination.ICON),
                                                    contentDescription = EMPTY_STRING,
                                                    modifier = Modifier
                                                        .padding(CARD_NORMAL_DP * 3)
                                                )
                                            }
                                        } else {
                                            Surface(
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .calendarSquareBackDrop(
                                                        backdrop,
                                                        CalendarSquareBackDropSource.BUTTON
                                                    )
                                                    .clickable {
                                                        navHostTopController.push(
                                                            TermCoursesDestination(
                                                                ifSaved,
                                                                CALENDAR.name,
                                                            ),
                                                            effect = JumpTransitionEffectWallpaper()
                                                        )
                                                    }
                                                ,
                                                color = Color.Transparent
                                            ) {
                                                Icon(
                                                    tint = iconColor,
                                                    painter = painterResource(id = R.drawable.category),
                                                    contentDescription = EMPTY_STRING,
                                                    modifier = Modifier
                                                        .padding(CARD_NORMAL_DP * 3)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(BUTTON_PADDING))
                                        Surface(
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .calendarSquareBackDrop(
                                                    backdrop,
                                                    CalendarSquareBackDropSource.BUTTON
                                                )
                                                .clickable {
                                                    showBottomSheet_multi = true
                                                }
                                            ,
                                            color = Color.Transparent
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.tab_inactive),
                                                contentDescription = EMPTY_STRING,
                                                tint = iconColor,
                                                modifier = Modifier.padding(CARD_NORMAL_DP*3)
                                            )
                                        }
                                        Spacer(Modifier.width(BUTTON_PADDING))
                                        Surface(
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .calendarSquareBackDrop(
                                                    backdrop,
                                                    CalendarSquareBackDropSource.BUTTON
                                                )
                                                .clickable {
                                                    showAll = !showAll
                                                }
                                            ,
                                            color = Color.Transparent
                                        ) {
                                            val animatedImageVector = AnimatedImageVector.animatedVectorResource(id = R.drawable.ic_anim_expand)
                                            val painter = rememberAnimatedVectorPainter(animatedImageVector, showAll)
                                            Icon(
                                                painter = painter,
                                                contentDescription = EMPTY_STRING,
                                                modifier = Modifier.padding(CARD_NORMAL_DP*3),
                                                tint = iconColor,
                                            )
                                        }
                                        Spacer(Modifier.width(APP_HORIZONTAL_DP-(if (showAll) 1.75.dp else 2.5.dp)*3))
                                    }
                                },
                            )
                            if(swapUI == CourseType.ZHI_JIAN.code) {
                                ZhiJianSearchBar(backdrop,true,zhiJianStudentId,showAll) {
                                    zhiJianStudentId = it
                                }
                            }
                            ScheduleTopDate(showAll, today,backdrop)
                        } else {
                            TopAppBar(
                                colors = topBarTransplantColor(),
                                title = {
                                    ScrollText(
                                        topBarText(CALENDAR,context),
                                        modifier = Modifier.controlCenterDrag(),
                                        style = topBarTitleStyle()
                                    )
                                },
                                actions = {
                                    Row(modifier = Modifier.padding(end = BUTTON_END_PADDING)) {
                                        val courseTypeEntries = remember { CourseType.entries }
                                        val isFriend = remember(swapUI) { courseTypeEntries.all { swapUI > it.code } }
                                        if (isFriend) {
                                            val dest = remember(swapUI) { WorkAndRestDestination(swapUI.toString()) }
                                            LiquidButton(
                                                onClick = {
                                                    navHostTopController.push(
                                                        dest,
                                                        effect = JumpTransitionEffectWallpaper()
                                                    )
                                                },
                                                backdrop = backdrop,
                                                isCircle = true
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = WorkAndRestDestination.ICON),
                                                    contentDescription = EMPTY_STRING,
                                                )
                                            }
                                        } else {
                                            val dest = remember(ifSaved) { TermCoursesDestination(ifSaved, CALENDAR.name) }
                                            LiquidButton(
                                                onClick = {
                                                    navHostTopController.push(
                                                        dest,
                                                        effect = JumpTransitionEffectWallpaper()
                                                    )
                                                },
                                                backdrop = backdrop,
                                                isCircle = true
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = TermCoursesDestination.ICON),
                                                    contentDescription = EMPTY_STRING,
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(BUTTON_PADDING))
                                        LiquidButton(
                                            onClick = {
                                                showBottomSheet_multi = true
                                            },
                                            backdrop = backdrop,
                                            isCircle = true
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.tab_inactive),
                                                contentDescription = EMPTY_STRING,
                                            )
                                        }
                                        Spacer(Modifier.width(BUTTON_PADDING))
                                        // 动画写在内部
                                        AnimatedExpandLiquidIconButton(
                                            backdrop = backdrop,
                                            valueState = showAll,
                                            onClick = { showAll = !showAll }
                                        )
                                    }
                                },
                            )
                            if(swapUI == CourseType.ZHI_JIAN.code) {
                                ZhiJianSearchBar(backdrop,false,zhiJianStudentId,showAll) {
                                    zhiJianStudentId = it
                                }
                            }
                            ScheduleTopDate(showAll, today)
                        }
                    }
                }
            },
            bottomBar = {
                @OptIn(ExperimentalNavigationBarApi::class)
                val newItems = remember(showBadge, update) {
                    listOf(
                        NewNavigationBarItemData(
                            icon = NavigationBarIcon.Resource(
                                resId = R.drawable.avd_calendar
                            ),
                            iconType = IconType.ANIMATED,
                            text = "课程表",
                            route = CALENDAR.name
                        ),
                        NewNavigationBarItemData(
                            icon = NavigationBarIcon.Resource(
                                resId = R.drawable.avd_lightbulb
                            ),
                            iconType = IconType.ANIMATED,
                            text = "聚焦",
                            route = FOCUS.name
                        ),
                        NewNavigationBarItemData(
                            icon = NavigationBarIcon.Resource(
                                resId = R.drawable.avd_category_search
                            ),
                            iconType = IconType.ANIMATED,
                            text = "查询中心",
                            route = FUNCTIONS.name
                        ),
                        NewNavigationBarItemData(
                            icon = NavigationBarIcon.Resource(
                                resId = if (showBadge) R.drawable.avd_deployed_code_update else R.drawable.avd_deployed_code
                            ),
                            iconType = IconType.ANIMATED,
                            text = "选项",
                            badge = {
                                if (showBadge) Badge{ Text("1") }
                            },
                            route = SETTINGS.name
                        )
                    )
                }
                val items = listOf(
                    NavigationBarItemDataDynamic(
                        CALENDAR.name,
                        "课程表",
                        icon = { selected ->
                            NavigationBarItemDynamicIconModern(
                                selected,
                                R.drawable.avd_calendar
                            )
                        },
                    ),
                    NavigationBarItemDataDynamic(
                        FOCUS.name,
                        "聚焦",
                        icon = { selected ->
                            NavigationBarItemDynamicIconModern(
                                selected,
                                R.drawable.avd_lightbulb
                            )
                        },
                    ),
                    NavigationBarItemDataDynamic(
                        FUNCTIONS.name,
                        "查询中心",
                        icon = { selected ->
                            NavigationBarItemDynamicIconModern(
                                selected,
                                R.drawable.avd_category_search,
                            )
                        },
                    ),
                    NavigationBarItemDataDynamic(
                        SETTINGS.name,
                        "选项",
                        icon = { selected ->
                            NavigationBarItemDynamicIconModern(
                                selected,
                                if (!showBadge) R.drawable.avd_deployed_code else R.drawable.avd_deployed_code_update,
                            )
                        },
                        badge = {
                            if (showBadge) Badge { Text("1") }
                        }
                    )
                )
                val enableNewBottomBar by DataStoreManager.enableNewBottomBar.collectAsState(initial = false)
                val color = if(targetPage == SETTINGS) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surface
                if (enableNewBottomBar){
                    val useBackground = useCustomBackground && targetPage == CALENDAR
                    val paddingSafely by DataStoreManager.enableNewBottomBarSafelyPadding.collectAsState(initial = true)
                    val shape = remember(
//                    paddingSafely
                    ) {
//                    val corner = ScreenCornerHelper.corner
//                    if(paddingSafely || corner == 0.dp) {
                        CircleShape
//                    } else {
//                        RoundedCornerShape(corner)
//                    }
                    }
                    Box(
                        modifier = Modifier
                            .let {
                                if (useBackground) {
                                    it
                                } else {
                                    it
                                        .background(
                                            Brush.verticalGradient(
                                                colorStops = arrayOf(
                                                    0.0f to color.copy(alpha = 0f),
                                                    1.0f to color.copy(alpha = 0.95f),
                                                )
                                            )
                                        )
                                }
                            }
                    ) {
                        /*
                        Spacer(
                            modifier = Modifier
                                .let {
                                    if (useBackground) {
                                        it
                                    } else {
                                        it.newBottomBarBlur(hazeState, color)
                                    }
                                }
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .height(APP_HORIZONTAL_DP * if(paddingSafely) 1.75f else 1f)
                        )
                         */
                        val customBackgroundAlpha by DataStoreManager.customCalendarSquareAlpha.collectAsState(initial = MyApplication.CALENDAR_SQUARE_ALPHA)
//                    val maxValue = remember { .8f }
                        val finalColor = if(useBackground) {
//                        val backgroundAlpha = customBackgroundAlpha.coerceIn(maxValue/2f,maxValue)
                            MaterialTheme.colorScheme.onSurface.copy(.1f)
                        } else {
                            MaterialTheme.colorScheme.primary.copy(.1f)
//                        (
//                                if(isThemeDark())
//                                    MaterialTheme.colorScheme.secondaryContainer
//                                else
//                                    MaterialTheme.colorScheme.surfaceBright
//                        ).copy(maxValue)
//                        MaterialTheme.colorScheme.surfaceBright.copy(maxValue)
                        }
                        @OptIn(ExperimentalNavigationBarApi::class)
                        NavigationBar(
                            enabled = isEnabled,
                            hazeState = null,
                            hapticsEnabled = false,
                            trackColor = if(useBackground) MaterialTheme.colorScheme.surfaceContainer.copy(customBackgroundAlpha) else MaterialTheme.colorScheme.surfaceContainerLow.copy(.75f),
                            aimAssist = true,
                            elevation = 0.dp,
                            itemHorizontalPadding = 0.dp,
                            indicatorBlur = if(useBackground) 0.dp else 2.dp,
                            indicatorColor = finalColor,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            selectedContentColor = if(useBackground) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
                            hazeModifier = Modifier
                                .let {
                                    if(useBackground) {
                                        it.calendarSquareBackDrop(backdrop,CalendarSquareBackDropSource.BOTTOM, shape = shape)
                                    } else {
                                        it.bottomBarBackDrop(backdrop,color ,shape)
                                    }
                                }
                                .let {
                                    if(isEnabled) {
                                        it
                                    } else {
                                        it
                                            .mask(color.copy(.5f))
                                            .shimmerEffect(angle = ShimmerAngle.START_TO_END)
                                    }
                                }
                            ,
                            shape = shape,
                            modifier = Modifier
                                .padding(horizontal = APP_HORIZONTAL_DP)
                                .let {
                                    if (paddingSafely) {
                                        it.padding(bottom = APP_HORIZONTAL_DP)
                                    } else {
                                        // 额外垫高
                                        it.navigationBarSupplementPadding()
                                    }
                                }
                                .navigationBarsPadding()
                            ,
                        ) {
                            newItems.forEachIndexed { _, data ->
                                val selected = navController.isCurrentRouteWithoutArgs(data.route)
                                /*
                                 * 我试着在内部做校验， 但是内部
                                 * items.isNotEmpty() 和 items.count { it.selected }  ==  1 都不能作为验证，
                                 * 因为在初始阶段这样无意义且一定会返回失败相关的部分
                                 * 所以使用时尽量用单点源， 如果一下子多个 Item 声明自己被选中， 会发生什么我也不清楚
                                 * */
                                NavigationBarItem(
                                    selected = selected,
                                    icon = data.icon,
                                    iconType = data.iconType,
                                    text = data.text,
                                    badge = data.badge,
                                    route = data.route,
                                    onClick = {
                                        if (!selected) {
                                            navController.navigateForBottomBar(data.route)
                                        }
                                    },
                                )
                            }
                        }
                    }
                } else {
                    if(useCustomBackground && targetPage == CALENDAR) {
                        // TDOO
                        SpecialBottomBar(backdrop,items,navController,isEnabled)
                    } else {
                        HazeBottomBarDynamic(hazeState,items,navController,isEnabled,color)
                    }
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = first.name,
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
                nav2Composable(CALENDAR.name) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // 背景图层
                        if (useCustomBackground) {
                            // 状态栏反色
                            val file = remember(customBackground) { File(customBackground) }
                            val color by produceState<Int?>(initialValue = null) {
                                value = withContext(Dispatchers.IO) {
                                    val bitmap = loadBitmap(file) ?: return@withContext null
                                    val result = pickColorFromTop(bitmap)
                                    bitmap.recycle()
                                    result
                                }
                            }
                            TransparentSystemBars(color?.let { it1 -> Color(it1) })
                            GlideImage(
                                model = file,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .backDropSource(backGroundSource)
                                    .fillMaxSize()
                            )
                        }

                        Scaffold(
                            containerColor = if (!useCustomBackground) {
                                MaterialTheme.colorScheme.background
                            } else {
                                Color.Transparent
                            },

                            modifier = Modifier
                                .pointerInput(Unit) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        scaleFactor.floatValue *= zoom
                                    }
                                }
                        ) {
                            val isFriend = CourseType.entries.all { swapUI > it.code }
                            if (!isFriend) {
                                // 非好友课表
                                when (swapUI) {
                                    // 社区
                                    CourseType.COMMUNITY.code -> CommunityCourseTableUI(
                                        scaleFactor.floatValue,
                                        showAll,
                                        innerPadding,
                                        onDateChange = { new -> today = new },
                                        today = today,
                                        hazeState = hazeState,
                                        backGroundHaze = if (useCustomBackground) backGroundSource else null,
                                        onSwapShowAll = { showAll = it },
                                        onRestoreHeight = { smoothToOne(scaleFactor) }
                                    )
                                    // 合工大教务
                                    CourseType.UNI_APP.code -> UniAppCoursesScreen(
                                        scaleFactor.floatValue,
                                        showAll,
                                        innerPadding,
                                        { newDate -> today = newDate },
                                        today,
                                        hazeState,
                                        if (useCustomBackground) backGroundSource else null,
                                        { showAll = it },
                                        { smoothToOne(scaleFactor) }
                                    )
                                    // 教务
                                    CourseType.JXGLSTU.code -> JxglstuCourseTableUI(
                                        scaleFactor.floatValue,
                                        showAll,
                                        vm,
                                        innerPadding,
                                        if (isLogin) GlobalUiStateHolder.webVpn else false,
                                        isLogin,
                                        { newDate -> today = newDate },
                                        today,
                                        hazeState,
                                        if (useCustomBackground) backGroundSource else null,
                                        isEnabled,
                                        { isEnabled = it },
                                        { showAll = it },
                                        { smoothToOne(scaleFactor) }
                                    )
                                    // 教务2
                                    CourseType.JXGLSTU2.code -> JxglstuCourseTableTwo(
                                        showAll,
                                        vm,
                                        hazeState,
                                        innerPadding,
                                        TotalCourseDataSource.MINE,
                                        onDateChange = { new -> today = new },
                                        today = today,
                                        backGroundHaze = if (useCustomBackground) backGroundSource else null,
                                        { showAll = it },
                                    )
                                    // 指尖工大
                                    CourseType.ZHI_JIAN.code -> ZhiJianCourseTableUI(
                                        showAll,
                                        vm,
                                        innerPadding,
                                        zhiJianStudentId,
                                        today = today,
                                        onDateChange = { new -> today = new },
                                        backGroundHaze = if (useCustomBackground) backGroundSource else null,
                                        hazeState,
                                        { showAll = it }
                                    )
                                    // 自定义导入课表 数据库id+3=swapUI
//                                else -> CustomSchedules(showAll,innerPadding,vmUI,swapUI-4,{newDate-> today = newDate}, today)
                                }
                            } else // 好友课表 swapUI为学号
                                CommunityCourseTableUI(
                                    scaleFactor.floatValue,
                                    showAll,
                                    innerPadding,
                                    friendUserName = swapUI.toString(),
                                    onDateChange = { new -> today = new },
                                    today = today,
                                    hazeState,
                                    backGroundHaze = if (useCustomBackground) backGroundSource else null,
                                    onSwapShowAll = { showAll = it },
                                    onRestoreHeight = { smoothToOne(scaleFactor) }
                                )
                        }
                    }
                }
                nav2Composable(FOCUS.name) {
                    Scaffold {
                        TodayScreen(
                            vm,
                            innerPadding,
                            ifSaved,
                            pagerState,
                            hazeState = hazeState,
                        )
                    }
                }
                nav2Composable(FUNCTIONS.name) {
                    Scaffold {
                        SearchScreen(
                            vm,
                            ifSaved,
                            innerPadding,
                            searchText,
                            hazeState = hazeState,
                        )
                    }
                }
                nav2Composable(SETTINGS.name) {
                    Scaffold {
                        HomeSettingScreen(innerPadding,vm)
                    }
                }
            }
        }
    }
}


fun topBarText(num : BottomBarItems,context: Context) : String = when(num) {
    FUNCTIONS -> MyApplication.context.getString(R.string.functions_center_title)
    SETTINGS -> context.getString(R.string.settings_title)
    else -> {
        val chineseNumber  =
            if(LanguageHelper.isChineseLanguage(context)) {
                "周${numToChinese(DateTimeManager.dayWeek)}"
            } else {
                when(DateTimeManager.dayWeek) {
                    1 -> "Mon."
                    2 -> "Tue."
                    3 -> "Wed."
                    4 -> "Thur."
                    5 -> "Fri."
                    6 -> "Sat."
                    0,7 -> "Sun."
                    else -> ""
                }
            }
        context.getString(R.string.focus_and_calendar_title, DateTimeManager.Date_MM_dd, DateTimeManager.currentWeek, chineseNumber)
    }
}

fun <T> MutableList<T>.swap(index1: Int, index2: Int) {
    if (index1 in indices && index2 in indices) {
        val tmp = this[index1]
        this[index1] = this[index2]
        this[index2] = tmp
    }
}


// 按 List<Int> 排序，并把未出现的新元素追加到末尾
private fun MutableList<SearchAppBeanLite>.reorderByIds(idOrder: List<Int>): MutableList<SearchAppBeanLite> {
    val map = this.associateBy { it.id }

    // 按顺序取出原有元素
    val sorted = idOrder.mapNotNull { map[it] }.toMutableList()

    // 追加未在 idOrder 中的新元素
    val remaining = this.filter { it.id !in idOrder }
    sorted.addAll(remaining)

    this.clear()
    this.addAll(sorted)
    return this
}

// 按字符串排序
fun MutableList<SearchAppBeanLite>.reorderByIdsStr(idOrder: String): MutableList<SearchAppBeanLite> {
    return try {
        val order = idOrder.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
        reorderByIds(order)
    } catch (e: Exception) {
        LogUtil.error(e)
        reorderByIds(GlobalUiStateHolder.funcDefault.map { it.id })
    }
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SearchEditScreen() {
    val searchSort by DataStoreManager.searchSort.collectAsState(initial = SEARCH_DEFAULT_STR)
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val funcMaps by produceState(initialValue = GlobalUiStateHolder.funcMaps, key1 = searchSort, key2 = GlobalUiStateHolder.funcMaps) {
        if(searchSort.isNotEmpty() && searchSort.isNotBlank()) {
            value = GlobalUiStateHolder.funcMaps.reorderByIdsStr(searchSort) as SnapshotStateList<SearchAppBeanLite>
        }
    }
    val scope = rememberCoroutineScope()
    var inEdit by remember { mutableStateOf(false) }
    val hapticFeedback = LocalHapticFeedback.current
    val state = rememberLazyGridState()
    val reorderableLazyGridState = rememberReorderableLazyGridState(state,) { from, to ->
        // 交换
        funcMaps.swap(from.index, to.index)
        // 保存
        DataStoreManager.saveSearchSort(funcMaps.map { it.id })
        hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
    }
    val transition = rememberInfiniteTransition(label = "shake")

    // 在 -3° 到 3° 之间来回旋转
    val rotation by transition.animateFloat(
        initialValue = -.75f,
        targetValue = .75f,
        animationSpec = infiniteRepeatable(
            animation = tween(100, easing = LinearEasing), // 越短越快
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )
    val hazeState = rememberHazeBlur()
    var showDialog by remember { mutableStateOf(false) }
    if(showDialog) {
        LittleDialog(
            onDismissRequest = { showDialog = false },
            onConfirmation = {
                scope.launch {
                    DataStoreManager.saveSearchSort(GlobalUiStateHolder.funcDefault.map { it.id })
                    showDialog = false
                    showToast("已恢复")
                }
            },
            dialogText = "恢复为初始顺序",
            hazeState = hazeState
        )
    }
    var show by remember { mutableStateOf(false) }

    BackHandler(enabled = inEdit) {
        inEdit = false
    }

    Column (modifier = Modifier
        .background(MaterialTheme.colorScheme.surface)
        .fillMaxSize()
        .hazeSource(hazeState)) {
        MediumTopAppBar(
            modifier = Modifier.let {
                if(show) it
                else {
                    it.onSizeChanged {
                        if(it.height != 0) {
                            show = true
                        }
                    }
                }
            },
            scrollBehavior = scrollBehavior,
            colors = topBarTransplantColor(),
            title = { Text(FunctionsSortDestination.title.asString(), style = topBarTitleStyle()) },
            navigationIcon = {
                TopBarNavigationIcon()
            },
            actions = {
                Row(modifier = Modifier.padding(horizontal = APP_HORIZONTAL_DP)) {
                    FilledTonalIconButton(
                        onClick = {
                            showDialog = true
                        }
                    ) {
                        Icon(painterResource(R.drawable.rotate_right),null)
                    }
                    Spacer(Modifier.width(APP_HORIZONTAL_DP/5))
                    if(!inEdit) {
                        FilledTonalButton(
                            onClick = {
                                inEdit = true
                            }
                        ) {
                            Text("编辑")
                        }
                    } else {
                        FilledTonalButton(
                            onClick = {
                                inEdit = false
                            }
                        ) {
                            Text("完成")
                        }
                    }
                }
            }
        )
        ScrollHorizontalTopDivider(state,startPadding = false,endPadding = false)
        AnimatedVisibility(
            visible = show,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LazyVerticalGrid (
                columns = GridCells.Fixed(2),
                state = state,
                modifier = Modifier
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .padding(horizontal = APP_HORIZONTAL_DP - 3.dp),
            ) {
                items(funcMaps.size, key = { funcMaps[it].id }) { index->
                    val item = funcMaps[index]
                    ReorderableItem (reorderableLazyGridState, key = item.id, enabled = inEdit) { isDragging ->
                        val elevation by animateDpAsState(
                            targetValue = if (isDragging) APP_HORIZONTAL_DP else 0.dp,
                        )
                        Surface (
                            shadowElevation = elevation,
                            modifier = Modifier
                                .padding(horizontal = 3.dp, vertical = 3.dp)
                                .let {
                                    if(inEdit) {
                                        if(isDragging) it else it.graphicsLayer { rotationZ = rotation }
                                    } else {
                                        it
                                    }
                                },
                            color = cardNormalColor(),
                            shape = MaterialTheme.shapes.small
                        ) {
                            TransplantListItem(
                                headlineContent = { ScrollText(stringResource(item.name)) },
                                leadingContent = {
                                    Icon(painterResource(item.icon),null)
                                },
                                modifier = Modifier
                                    .combinedClickable(
                                        onClick = {
                                            if (!inEdit) {
                                                showToast("长按卡片开始编辑")
                                            } else {
                                                showToast("双击卡片结束编辑")
                                            }
                                        },
                                        onDoubleClick = {
                                            inEdit = false
                                        },
                                        onLongClick = {
                                            inEdit = true
                                        }
                                    )
                                    .longPressDraggableHandle(
                                        enabled = inEdit,
                                        onDragStarted = {
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                        },
                                        onDragStopped = {
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureEnd)
                                        },
                                    )
                            )
                        }
                    }
                }
                items(2) { Spacer(Modifier
                    .navigationBarsPadding()
                    .height(APP_HORIZONTAL_DP)) }
            }
        }
    }
}

@Composable
private fun ZhiJianSearchBar(
    backdrop: Backdrop,
    useBg : Boolean,
    input : String,
    showAll : Boolean,
    onValueChange : (String) -> Unit,
) {
    var showDelDialog by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showSelectDialog by remember { mutableStateOf(false) }
    val savedList by produceState(initialValue = emptyList(), key1 = showAddDialog, key2 = showDelDialog) {
        value = withContext(Dispatchers.IO) {
            DataBaseManager.friendDao.getAll()
        }
    }
    var delId by remember { mutableIntStateOf(-1) }
    val scope = rememberCoroutineScope()
    val savedData = savedList.find { it.studentId == input }
    val saved = savedData != null

    if(showDelDialog && delId > 0) {
        LittleDialog(
            onDismissRequest = { showDelDialog = false },
            dialogText = "是否删除",
            onConfirmation = {
                scope.launch {
                    val result = DataBaseManager.friendDao.del(delId)
                    if(result <= 0) {
                        showToast("执行失败")
                    } else {
                        showToast("执行成功")
                    }
                    showDelDialog = false
                }
            }
        )
    }
    if(showAddDialog) {
        Dialog(
            onDismissRequest = { showAddDialog = false }
        ) {
            var inputName by remember { mutableStateOf(EMPTY_STRING) }
            var inputRemark by remember { mutableStateOf(EMPTY_STRING) }
            Box(modifier = Modifier.background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)) {
                Column(modifier = Modifier.padding(vertical = APP_HORIZONTAL_DP)) {
                    CustomTextField(
                        input = inputName,
                        label = { Text("姓名") },
                        singleLine = true
                    ) { inputName = it }
                    Spacer(Modifier.height(APP_HORIZONTAL_DP))

                    CustomTextField(
                        input = inputRemark,
                        label = { Text("备注(可填专业或班级等)") },
                        singleLine = false,
                    ) { inputRemark = it }

                    Spacer(Modifier.height(APP_HORIZONTAL_DP/2))

                    RowHorizontal(modifier = Modifier.padding(horizontal = APP_HORIZONTAL_DP)) {
                        FilledTonalButton (
                            onClick = {
                                showAddDialog = false
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(.5f)
                        ) {
                            Text("取消")
                        }
                        Spacer(Modifier.width(APP_HORIZONTAL_DP/2))

                        Button(
                            onClick = {
                                scope.launch {
                                    if(inputName.isEmptyOrBlank()) {
                                        showToast("空名")
                                        return@launch
                                    }
                                    if(input.length != 10) {
                                        showToast("学号长度不规范(10位)")
                                        return@launch
                                    }
                                    val result = DataBaseManager.friendDao.insert(FriendEntity(
                                        name = inputName,
                                        studentId = input,
                                        major = inputRemark
                                    ))
                                    if(result <= 0) {
                                        showToast("执行失败")
                                    } else {
                                        showToast("执行成功")
                                    }
                                    showAddDialog = false
                                }
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(.5f)
                        ) {
                            Text("保存")
                        }
                    }
                }
            }
        }
    }
    if(showSelectDialog) {
        Dialog(
            onDismissRequest = { showSelectDialog = false }
        ) {
            Box(modifier = Modifier.background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)) {
                Column(modifier = Modifier.padding(vertical = APP_HORIZONTAL_DP)) {
                    LazyColumn {
                        items(savedList.size,key = { savedList[it].id }) { index ->
                            val item = savedList[index]
                            TransplantListItem(
                                headlineContent = {
                                    Text(item.name)
                                },
                                supportingContent = {
                                    item.major?.let { Text(it) }
                                },
                                leadingContent = {
                                    Icon(painterResource(
                                        if(input == item.studentId)
                                            R.drawable.check
                                        else R.drawable.person
                                    ),null)
                                },
                                overlineContent = {
                                    Text(item.studentId)
                                },
                                trailingContent = {
                                    FilledTonalIconButton(
                                        onClick = {
                                            delId = item.id
                                            showDelDialog = true
                                        }
                                    ) {
                                        Icon(painterResource(R.drawable.delete),null)
                                    }
                                },
                                modifier = Modifier.clickable {
                                    onValueChange(item.studentId)
                                    showSelectDialog = false
                                }
                            )
                                PaddingHorizontalDivider()
                        }
                        item {
                            Spacer(Modifier.height(10.dp))
                            BottomTip("新增请先将学号输入到输入框后再点击右侧保存")
                        }
                    }
                }
            }
        }
    }


    Column {
        Row(modifier = Modifier.padding(horizontal =
            APP_HORIZONTAL_DP - (if (showAll) 1.75.dp else 2.5.dp)
        )) {
            TextField(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .let {
                        if(useBg) {
                            it.calendarSquareBackDrop(
                                backdrop,
                                CalendarSquareBackDropSource.SQUARE,
                                MaterialTheme.shapes.medium
                            )
                        } else {
                            it.containerBackDrop(
                                backdrop,
                                MaterialTheme.shapes.medium,
                                surfaceColor = Color.Transparent
                            )
                        }
                    }
                    .weight(1f),
                value = input,
                onValueChange = onValueChange,
                leadingIcon = {
                    if(savedList.isEmpty()) {
                        Icon(painterResource(R.drawable.person),null)
                    } else {
                        IconButton(
                            onClick = {
                                showSelectDialog = true
                            }
                        ) {
                            Icon(painterResource(R.drawable.swap_vert),null)
                        }
                    }
                },
                trailingIcon = {
                    if(saved) {
                        IconButton(
                            onClick = {
                                delId = savedData.id
                                showDelDialog = true
                            }
                        ) {
                            Icon(painterResource(R.drawable.delete),null)
                        }
                    } else {
                        IconButton(
                            onClick = {
                                showAddDialog = true
                            },
                            enabled = input.length == 10
                        ) {
                            Icon(painterResource(R.drawable.save),null)
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = textFiledTransplant()
            )
        }
        Spacer(Modifier.height(CARD_NORMAL_DP*2))
    }
}

