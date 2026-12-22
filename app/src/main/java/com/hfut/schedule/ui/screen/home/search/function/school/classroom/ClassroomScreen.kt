package com.hfut.schedule.ui.screen.home.search.function.school.classroom

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.hfut.schedule.R
import com.hfut.schedule.application.MyApplication
import com.xah.common.logic.model.Campus
import com.hfut.schedule.logic.util.helper.getCampus
import com.hfut.schedule.ui.model.NavigationBarItemData
import com.hfut.schedule.network.api.model.response.json.uniapp.ClassroomOccupiedCause
import com.hfut.schedule.network.api.model.response.json.uniapp.UniAppBuilding
import com.hfut.schedule.network.api.util.getUinAppCampusId
import com.hfut.schedule.network.api.model.response.json.uniapp.UniAppClassroomCourse
import com.hfut.schedule.network.api.model.response.json.uniapp.UniAppEmptyClassroomLesson
import com.hfut.schedule.logic.network.repo.UniAppRepository
import com.xah.common.logic.state.NetworkUiState
import com.hfut.schedule.logic.util.parse.SemesterParser
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.sys.datetime.DateTimeManager
import com.hfut.schedule.logic.util.sys.showToast
import com.hfut.schedule.ui.component.button.AnimatedExpandLiquidIconButton
import com.hfut.schedule.ui.component.button.BUTTON_END_PADDING
import com.hfut.schedule.ui.component.button.BUTTON_PADDING
import com.hfut.schedule.ui.component.button.HazeBottomBarV2
import com.hfut.schedule.ui.component.button.LiquidButton
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.button.containerBackDrop
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.CardListItem
import com.hfut.schedule.ui.component.container.CustomCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.dialog.DatePickerDialog
import com.hfut.schedule.ui.component.icon.CircleProgressIcon
import com.hfut.schedule.ui.component.input.CustomTextField
import com.hfut.schedule.ui.component.network.CommonNetworkScreen
import com.hfut.schedule.ui.component.screen.RefreshIndicator
import com.hfut.schedule.ui.component.screen.pager.PaddingForPageControllerButton
import com.hfut.schedule.ui.component.screen.pager.PageController
import com.hfut.schedule.ui.component.status.PrepareSearchIcon
import com.hfut.schedule.ui.nav.destination.ClassroomCourseTableDestination
import com.hfut.schedule.ui.nav.destination.ClassroomDestination
import com.hfut.schedule.ui.nav.window.ClassroomSquareWindow
import com.hfut.schedule.ui.nav.window.TimeTablePreviewWindow
import com.hfut.schedule.ui.screen.home.calendar.common.DraggableWeekButton
import com.hfut.schedule.ui.screen.home.calendar.common.ScheduleTopDate
import com.hfut.schedule.ui.screen.home.calendar.common.TimeTableWeekSwap
import com.hfut.schedule.ui.screen.home.calendar.timetable.logic.TimeTableDetail
import com.hfut.schedule.ui.screen.home.calendar.timetable.logic.TimeTableItem
import com.hfut.schedule.ui.screen.home.calendar.timetable.logic.TimeTableType
import com.hfut.schedule.ui.screen.home.calendar.timetable.logic.distinctForUniApp
import com.hfut.schedule.ui.screen.home.calendar.timetable.logic.parseJxglstuIntTime
import com.hfut.schedule.ui.screen.home.calendar.timetable.ui.TimeTable
import com.hfut.schedule.ui.screen.home.smoothToOne
import com.hfut.schedule.ui.style.color.textFiledAllTransplant
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.ui.theme.greenColor
import com.hfut.schedule.ui.theme.warnColor
import com.hfut.schedule.ui.util.isThemeDark
import com.hfut.schedule.ui.util.nav2Composable
import com.hfut.schedule.ui.util.navigation.AppAnimationManager
import com.hfut.schedule.ui.util.navigation.currentRouteWithoutArgs
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.common.ui.style.padding.InnerPaddingHeight
import com.xah.container.component.base.sharedContainer
import com.sharednav.common.helper.NoneRoundShape
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.floating.util.LocalFloatingController
import com.xah.navigation.util.LocalNavController
import com.xah.common.logic.util.LogUtil
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.Calendar
import kotlin.math.min

private enum class ClassroomBarItems {
    EMPTY_CLASSROOM,CLASSROOM_LESSONS
}

private val items = listOf(
    NavigationBarItemData(
        ClassroomBarItems.EMPTY_CLASSROOM.name,"空教室", R.drawable.meeting_room, R.drawable.meeting_room_filled
    ),
    NavigationBarItemData(
        ClassroomBarItems.CLASSROOM_LESSONS.name,"教室课程表", R.drawable.calendar, R.drawable.calendar_month_filled
    ),
)

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun ClassroomScreen(
    vm : NetWorkViewModel,
    keyword : String?
) {
    val hazeState = rememberHazeBlur()
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val targetPage = when(navController.currentRouteWithoutArgs()) {
        ClassroomBarItems.EMPTY_CLASSROOM.name -> ClassroomBarItems.EMPTY_CLASSROOM
        ClassroomBarItems.CLASSROOM_LESSONS.name -> ClassroomBarItems.CLASSROOM_LESSONS
        else -> ClassroomBarItems.EMPTY_CLASSROOM
    }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val backDrop = rememberLayerBackdrop()

    val chipsUiState by vm.uniAppBuildingsResp.state.collectAsState()

    var date by rememberSaveable { mutableStateOf(DateTimeManager.Date_yyyy_MM_dd) }
    var campus by remember { mutableStateOf(getCampus()) }
    val selectedBuildings = remember { mutableStateListOf<UniAppBuilding>() }
    val selectedFloors = remember { mutableStateListOf<Int>() }
    var input by rememberSaveable { mutableStateOf(keyword ?: EMPTY_STRING) }

    val refreshNetworkSearch = suspend m@ {
        var jwt = DataStoreManager.uniAppJwt.first()
        if(jwt.isEmpty() || jwt.isEmpty()) {
            val loginResult = UniAppRepository.login()
            if(!loginResult) {
                return@m
            }
            jwt = DataStoreManager.uniAppJwt.first()
        }
        vm.uniAppSearchClassroomsResp.clear()
        vm.searchClassrooms(input,jwt,1)
    }

    LaunchedEffect(keyword) {
        if(keyword != null) {
            refreshNetworkSearch()
        }
    }

    var showFilterBox by rememberSaveable { mutableStateOf(true) }
    var showSelectDateDialog by remember { mutableStateOf(false) }
    if(showSelectDateDialog) {
        DatePickerDialog(onConfirm = { date = it }) { showSelectDateDialog = false }
    }

    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column(
                modifier = Modifier.topBarBlur(hazeState),
            ) {
                MediumTopAppBar(
                    scrollBehavior = scrollBehavior,
                    colors = topBarTransplantColor(),
                    title = { Text(ClassroomDestination.TITLE.asString(), style = topBarTitleStyle()) },
                    navigationIcon = {
                        TopBarNavigationIcon()
                    },
                    actions = {
                        if(targetPage == ClassroomBarItems.EMPTY_CLASSROOM) {
                            Row(
                                modifier = Modifier.padding(end = BUTTON_END_PADDING),
                            ) {
                                LiquidButton(
                                    onClick = {
                                        showFilterBox = !showFilterBox
                                    },
                                    isCircle = true,
                                    hazeState = hazeState,
                                    backdrop = backDrop
                                ) {
                                    Icon(
                                        painterResource(
                                            if(showFilterBox) R.drawable.filter_alt_filled else R.drawable.filter_alt
                                        ),
                                        null,
                                    )
                                }
                                Spacer(modifier = Modifier.width(BUTTON_PADDING))
                                LiquidButton(
                                    onClick = {
                                        showSelectDateDialog = true
                                    },
                                    isCircle = false,
                                    hazeState = hazeState,
                                    backdrop = backDrop
                                ) {
                                    Text(date)
                                }
                            }
                        }
                    }
                )

                if(targetPage == ClassroomBarItems.EMPTY_CLASSROOM) {
                    AnimatedVisibility(
                        visible = showFilterBox,
                        enter = AppAnimationManager.downUpAnimation.enter,
                        exit = AppAnimationManager.downUpAnimation.exit
                    ) {
                        CustomCard(
                            color = Color.Transparent,
                            modifier = Modifier.containerBackDrop(backDrop, hazeState,MaterialTheme.shapes.medium, surfaceColor = MaterialTheme.colorScheme.primaryContainer.copy(.35f))
                        ) {
                            // 校区选择 多个Chip
                            val campusList = Campus.entries
                            LazyRow(modifier = Modifier.padding(top = CARD_NORMAL_DP*3)) {
                                item { Spacer(Modifier.width(APP_HORIZONTAL_DP)) }
                                items(campusList.size) { index ->
                                    val item = campusList[index]
                                    val selected = item == campus
                                    FilterChip (
                                        border = null,
                                        colors = FilterChipDefaults.filterChipColors(containerColor = MaterialTheme.colorScheme.surface, selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary),
                                        selected = selected,
                                        onClick = {
                                            campus = if(selected) {
                                                null
                                            } else {
                                                item
                                            }
                                        },
                                        label = { Text(item.description) },
                                        modifier = Modifier.padding(end = if(index == campusList.size-1) 0.dp else CARD_NORMAL_DP*2)
                                    )
                                }
                                item { Spacer(Modifier.width(APP_HORIZONTAL_DP)) }
                            }
                            // 建筑选择（可多选） 多个Chip
                            if(chipsUiState is NetworkUiState.Success) {
                                val buildingList = (chipsUiState as NetworkUiState.Success).data.filter {
                                    campus?.let { it1 ->
                                        getUinAppCampusId(it1) == it.campusAssoc
                                    } ?: true
                                }
                                LazyRow {
                                    item { Spacer(Modifier.width(APP_HORIZONTAL_DP)) }
                                    items(buildingList.size) { index ->
                                        val item = buildingList[index]
                                        val selected = item in selectedBuildings
                                        FilterChip (
                                            border = null,
                                            colors = FilterChipDefaults.filterChipColors(containerColor = MaterialTheme.colorScheme.surface, selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary),
                                            selected = selected,
                                            onClick = {
                                                if(selected) {
                                                    selectedBuildings.remove(item)
                                                } else {
                                                    selectedBuildings.add(item)
                                                }
                                            },
                                            label = { Text(item.nameZh) },
                                            modifier = Modifier.padding(end = if(index == buildingList.size-1) 0.dp else CARD_NORMAL_DP*2)
                                        )
                                    }
                                    item { Spacer(Modifier.width(APP_HORIZONTAL_DP)) }
                                }
                            }
                            // 楼层选择（可多选） 多个Chip
                            LazyRow(modifier = Modifier.padding(bottom = CARD_NORMAL_DP*3)) {
                                item { Spacer(Modifier.width(APP_HORIZONTAL_DP)) }
                                items(20) { index ->
                                    val item = index + 1
                                    val selected = item in selectedFloors
                                    FilterChip (
                                        border = null,
                                        colors = FilterChipDefaults.filterChipColors(containerColor = MaterialTheme.colorScheme.surface, selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary),
                                        selected = selected,
                                        onClick = {
                                            if(selected) {
                                                selectedFloors.remove(item)
                                            } else {
                                                selectedFloors.add(item)
                                            }
                                        },
                                        label = { Text("${item}F") },
                                        modifier = Modifier.padding(end = if(index == 20-1) 0.dp else CARD_NORMAL_DP*2)
                                    )
                                }
                                item { Spacer(Modifier.width(APP_HORIZONTAL_DP)) }
                            }
                        }
                    }
                } else {
                    CustomTextField(
                        colors = textFiledAllTransplant(),
                        input = input,
                        modifier = Modifier
                            .padding(horizontal = APP_HORIZONTAL_DP)
                            .containerBackDrop(backDrop, hazeState,MaterialTheme.shapes.medium),
                        label = { Text("搜索教室") },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        refreshNetworkSearch()
                                    }
                                }
                            ) {
                                Icon(painterResource(R.drawable.search),null)
                            }
                        }
                    ) { input = it }
                    Spacer(Modifier.height(CARD_NORMAL_DP))
                }
            }
        },
        bottomBar = {
            HazeBottomBarV2(hazeState, backDrop,items,navController)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if(keyword != null) {
                ClassroomBarItems.CLASSROOM_LESSONS.name
            } else {
                ClassroomBarItems.EMPTY_CLASSROOM.name
            },
            modifier = Modifier
                .backDropSource(backDrop)
                .hazeSource(state = hazeState)
        ) {
            nav2Composable(ClassroomBarItems.EMPTY_CLASSROOM.name) {
                EmptyClassroomScreen(vm,innerPadding,date,campus,selectedBuildings,selectedFloors)
            }
            nav2Composable(ClassroomBarItems.CLASSROOM_LESSONS.name) {
                SearchClassroomScreen(vm,innerPadding) {
                    scope.launch {
                        refreshNetworkSearch()
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
private fun EmptyClassroomScreen(
    vm : NetWorkViewModel,
    innerPadding : PaddingValues,
    date : String,
    campus : Campus?,
    selectedBuildings: SnapshotStateList<UniAppBuilding>,
    selectedFloors: SnapshotStateList<Int>,
) {
    val navTopController = LocalNavController.current
    val chipsUiState by vm.uniAppBuildingsResp.state.collectAsState()
    val refreshNetworkChips = suspend m@ {
        if(chipsUiState is NetworkUiState.Success) {
            return@m
        }
        var jwt = DataStoreManager.uniAppJwt.first()
        if(jwt.isEmpty() || jwt.isEmpty()) {
            val loginResult = UniAppRepository.login()
            if(!loginResult) {
                return@m
            }
            jwt = DataStoreManager.uniAppJwt.first()
        }
        vm.uniAppBuildingsResp.clear()
        vm.getBuildings(token = jwt)
    }
    LaunchedEffect(Unit) {
        refreshNetworkChips()
    }

    val itemsUiState by vm.uniAppEmptyClassroomsResp.state.collectAsState()

    var page by remember { mutableIntStateOf(1) }
    val refreshNetworkItems = suspend m@ {
        var jwt = DataStoreManager.uniAppJwt.first()
        if(jwt.isEmpty() || jwt.isEmpty()) {
            val loginResult = UniAppRepository.login()
            if(!loginResult) {
                return@m
            }
            jwt = DataStoreManager.uniAppJwt.first()
        }
        vm.uniAppEmptyClassroomsResp.clear()
        vm.getEmptyClassrooms(
            page = page,
            date = date,
            campus = campus,
            buildings = selectedBuildings.map { it.id },
            floors = selectedFloors,
            token = jwt
        )
    }

    LaunchedEffect(date,page,campus,selectedFloors.size,selectedBuildings.size) {
        refreshNetworkItems()
    }
    val isToday = DateTimeManager.Date_yyyy_MM_dd == date
    val floatingController = LocalFloatingController.current
    var currentTime by remember { mutableFloatStateOf(currentTimeInMinutes()) }

    // 整分钟对齐刷新
    LaunchedEffect(Unit) {
        while (true) {
            val now = Calendar.getInstance()
            val second = now.get(Calendar.SECOND)
            val millis = now.get(Calendar.MILLISECOND)
            delay((60 - second) * 1000L - millis)
            currentTime = currentTimeInMinutes()
        }
    }
    val enableNewBottomBar by DataStoreManager.enableNewBottomBar.collectAsState(initial = false)

    val listState = rememberLazyListState()
    val scheduleModifier =  Modifier
        .fillMaxWidth()
        .height(45.dp)
        .padding(horizontal = APP_HORIZONTAL_DP)
        .padding(bottom = APP_HORIZONTAL_DP)
    Box(modifier = Modifier.fillMaxSize()) {
        CommonNetworkScreen(itemsUiState, onReload = refreshNetworkItems) {
            val list = (itemsUiState as NetworkUiState.Success).data
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(state = listState) {
                    item { InnerPaddingHeight(innerPadding,true) }
                    items(list.size,key = { it }) { index ->
                        val item = list[index]
                        val dest = ClassroomCourseTableDestination(
                            item.id,
                            item.nameZh
                        )
                        val activities = item.roomOccupationInfoVms ?: emptyList()
                        val isAllDayFree = activities.isEmpty()
                        val square = remember(activities,currentTime) {
                            activities.find { DateTimeManager.getTimeStateReal(it.startTimeString,it.endTimeString).first == DateTimeManager.TimeState.ONGOING }
                        }
                        val isOccupied = square != null
                        val isForeverFree = remember(activities,currentTime) { isForeverFreeToday(activities, currentTime) }
                        CustomCard(
//                            shape = NoneRoundShape,
                            color = cardNormalColor(),
                            modifier = Modifier
                                .clickable { navTopController.push(dest) }
//                                .sharedContainer(
//                                    dest.key,
//                                    MaterialTheme.shapes.medium
//                                )
                        ) {
                            TransplantListItem(
                                headlineContent = { Text(item.nameZh) },
                                overlineContent = { Text(item.campusNameZh) },
                                leadingContent = {
                                    if(isToday) {
                                        // 是否正在占用
                                        if(isOccupied) {
                                            val timeState = remember(square,currentTime) { DateTimeManager.getTimeStateReal(square.startTimeString,square.endTimeString) }
                                            val containerColor = getClassroomSquareContainerColor(square)
                                            CircleProgressIcon(timeState.second, animate = false)
                                        } else {
                                            Icon(painterResource(R.drawable.lasso_select),null)
                                        }
                                    } else {
                                        Icon(painterResource(R.drawable.meeting_room),null)
                                    }
                                },
                                trailingContent = {
                                    if(isToday) {
                                        Text(
                                            if(isAllDayFree) {
                                                "全天空闲"
                                            } else {
                                                // 是否正在占用
                                                if(isOccupied) {
                                                    "占用中"
                                                } else if(isForeverFree) {
                                                    "空闲中"
                                                } else {
                                                    "暂时空闲"
                                                }
                                            },
                                            color = if(isAllDayFree) {
                                                greenColor()
                                            } else {
                                                // 是否正在占用
                                                if(isOccupied) {
                                                    MaterialTheme.colorScheme.error
                                                } else if(isForeverFree) {
                                                    greenColor()
                                                } else {
                                                    warnColor()
                                                }
                                            },
                                        )
                                    } else {
                                        if(isAllDayFree) {
                                            Text("全天空闲")
                                        }
                                    }
                                }
                            )
                            // 横向时间轴
                            if(!isAllDayFree) {
                                ClassroomSchedule(
                                    activities,
                                    item.nameZh,
                                    modifier = scheduleModifier,
                                    currentTime,
                                    !isForeverFree && isToday,
                                ) {
                                    floatingController.push(ClassroomSquareWindow(it,item.nameZh))
                                }
                            }
                        }
                    }
                    item { PaddingForPageControllerButton() }
                    item { InnerPaddingHeight(innerPadding,false) }
                }
                PageController(
                    listState,
                    page,
                    onNextPage = { page = it },
                    onPreviousPage = { page = it },
                    paddingBottom = false,
                    paddingSafely = enableNewBottomBar,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun ClassroomSchedule(
    lessons: List<UniAppEmptyClassroomLesson>,
    room : String,
    modifier: Modifier = Modifier,
    currentTime : Float,
    display : Boolean,
    rangeMinutes :  Pair<Int,Int> = Pair(8 * 60,22 * 60),
    onClick : (UniAppEmptyClassroomLesson) -> Unit
) {
    // 时间范围从 8:00 (480 分钟) 到 22:00 (1320 分钟)
    val startTimeInMinutes = rangeMinutes.first
    val endTimeInMinutes = rangeMinutes.second

    BoxWithConstraints(
        modifier = modifier.drawTimeLine(
            startTimeInMinutes.toFloat(),
            endTimeInMinutes.toFloat(),
            currentTime,
            display
        )
    ) {
        val timelineWidth = maxWidth
        val dpPerMinute = timelineWidth / (endTimeInMinutes - startTimeInMinutes)

        // 绘制课程时间块
        lessons.forEach { lesson ->
            val containerColor = getClassroomSquareContainerColor(lesson)
            val contentColor = contentColorFor(containerColor)
            val startMinutes = convertTimeToMinutes(lesson.startTimeString)
            val endMinutes = convertTimeToMinutes(lesson.endTimeString)

            val safeStart = startMinutes.coerceIn(startTimeInMinutes, endTimeInMinutes)
            val safeEnd = endMinutes.coerceIn(startTimeInMinutes, endTimeInMinutes)

            val offsetX = (safeStart - startTimeInMinutes) * dpPerMinute.value
            val width = (safeEnd - safeStart) * dpPerMinute.value
            val height = maxHeight.value

            Box(
                modifier = Modifier
                    .offset(x = offsetX.dp)
                    .width(width.dp)
                    .fillMaxHeight()
                    .align(Alignment.TopStart)
                    .sharedContainer(
                        ClassroomSquareWindow(lesson, room).key,
                        shape = MaterialTheme.shapes.extraSmall,
                        containerColor = containerColor
                    )
                    .background(containerColor)
                    .clickable {
                        onClick(lesson)
                    }
                ,
            ) {
                val timeFontSize = with(LocalDensity.current) {
                    val byHeight = height / 2f * 0.7f
                    val byWidth = width / 3f
                    min(byHeight, byWidth).coerceIn(9f, 24f).sp
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.5f)
                        .align(Alignment.TopCenter),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = lesson.startTimeString,
                        color = contentColor,
                        fontSize = timeFontSize,
                        lineHeight = timeFontSize,
                        maxLines = 1,
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.5f)
                        .align(Alignment.BottomCenter),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = lesson.endTimeString,
                        color = contentColor,
                        fontSize = timeFontSize,
                        lineHeight = timeFontSize,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun getClassroomSquareContainerColor(lesson : UniAppEmptyClassroomLesson) : Color {
    val containerColor = when(lesson.activityType) {
        ClassroomOccupiedCause.BORROWED.activityType -> {
            MaterialTheme.colorScheme.primary
        }
        ClassroomOccupiedCause.IN_LESSON.activityType -> {
            MaterialTheme.colorScheme.inversePrimary
        }
        ClassroomOccupiedCause.EXAM.activityType -> {
            MaterialTheme.colorScheme.error
        }
        else -> {
            MaterialTheme.colorScheme.primary
        }
    }
    return containerColor
}


// 辅助函数：转换HH-MM格式的时间为分钟数
private fun convertTimeToMinutes(time: String): Int {
    val (hour, minute) = time.split(':').map { it.toInt() }
    return hour * 60 + minute
}


@Composable
private fun Modifier.drawTimeLine(
    startMinutes: Float,
    endMinutes: Float,
    currentTime : Float,
    display : Boolean,
): Modifier {
    val color = remember { Color.Red }
    val shadowColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.2f)
    val lineWidth = remember { 1.5.dp }
    val dotRadius = lineWidth * 2

    if (display && currentTime in startMinutes..endMinutes) {
        return this.drawWithContent {
            drawContent()
            val x = (currentTime - startMinutes) / (endMinutes - startMinutes) * size.width

            // 阴影
            val shadowHeight = APP_HORIZONTAL_DP.toPx()
            val shadowLeft = x - shadowHeight / 2f
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, shadowColor, Color.Transparent),
                    startX = shadowLeft,
                    endX = shadowLeft + shadowHeight
                ),
                topLeft = Offset(shadowLeft, 0f),
                size = Size(shadowHeight, size.height)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(shadowColor, Color.Transparent),
                    center = Offset(x, 0f),
                    radius = shadowHeight
                ),
                radius = shadowHeight,
                center = Offset(x, 0f)
            )

            drawLine(
                color = color,
                strokeWidth = lineWidth.toPx(),
                start = Offset(x, 0f),
                end = Offset(x, size.height)
            )
            // 圆点
            drawCircle(
                color = color,
                radius = dotRadius.toPx(),
                center = Offset(x, 0f)
            )
        }
    }

    return this
}

private fun currentTimeInMinutes(): Float {
    val now = Calendar.getInstance()
    return now.get(Calendar.HOUR_OF_DAY) * 60f + now.get(Calendar.MINUTE) + now.get(Calendar.SECOND) / 60f
}

// 判断今天在 currentTimeMinutes 之后是否永远空闲
private fun isForeverFreeToday(
    lessons: List<UniAppEmptyClassroomLesson>,
    currentTimeMinutes: Float,
): Boolean {
    return lessons.none { lesson ->
        convertTimeToMinutes(lesson.endTimeString) > currentTimeMinutes
    }
}

// 返回距下一次“进入占用”（课程开始）的分钟数：
// null = 今天后续永远空闲（当天已无任何课程）
// 0f   = 当前正在上课（已在占用中）
// >0   = 当前空闲，还有这么多分钟下一节课开始
private fun minutesUntilBusy(
    lessons: List<UniAppEmptyClassroomLesson>,
    currentTimeMinutes: Float,
): Float? {
    val nextStart = lessons
        .map { convertTimeToMinutes(it.startTimeString).toFloat() }
        .filter { it > currentTimeMinutes }
        .minOrNull()
    if (nextStart != null) {
        return nextStart - currentTimeMinutes
    }
    // 没有未开始的课；若还有进行中的课则已在占用中，否则永远空闲
    val hasOngoingLesson = lessons.any { lesson ->
        convertTimeToMinutes(lesson.endTimeString) > currentTimeMinutes
    }
    return if (hasOngoingLesson) 0f else null
}

// 返回下一次进入占用的时间
private fun nextBusyStartTime(
    lessons: List<UniAppEmptyClassroomLesson>,
    currentTimeMinutes: Float,
): String? {
    // 下一节未开始的课（最早开始）
    val nextStart = lessons
        .filter { convertTimeToMinutes(it.startTimeString) > currentTimeMinutes }
        .minByOrNull { convertTimeToMinutes(it.startTimeString) }
    if (nextStart != null) return nextStart.startTimeString

    // 没有未开始的课：若还在上课则处于最后一次占用中，否则永远空闲
    val hasOngoing = lessons.any { lesson ->
        convertTimeToMinutes(lesson.endTimeString) > currentTimeMinutes
    }
    if (!hasOngoing) return null

    return lessons
        .filter { convertTimeToMinutes(it.endTimeString) > currentTimeMinutes }
        .minByOrNull { convertTimeToMinutes(it.startTimeString) }
        ?.startTimeString
}
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
private fun SearchClassroomScreen(
    vm : NetWorkViewModel,
    innerPadding : PaddingValues,
    refreshNetwork : () -> Unit
) {
    val navTopController = LocalNavController.current
    val uiState by vm.uniAppSearchClassroomsResp.state.collectAsState()
    LaunchedEffect(Unit) {
        if(uiState is NetworkUiState.Loading) {
            vm.uniAppSearchClassroomsResp.emitPrepare()
        }
    }
    val refreshing = uiState is NetworkUiState.Loading
    val pullRefreshState = rememberPullRefreshState(refreshing = refreshing, onRefresh = refreshNetwork)
    val listState = rememberLazyListState()
    Box(modifier = Modifier
        .fillMaxSize()
        .pullRefresh(pullRefreshState)) {
        RefreshIndicator(
            refreshing,
            pullRefreshState,
            Modifier
                .align(Alignment.TopCenter)
                .zIndex(1f)
                .padding(innerPadding)
        )
        CommonNetworkScreen(uiState, onReload = refreshNetwork, prepareContent = { PrepareSearchIcon() }) {
            val list = (uiState as NetworkUiState.Success).data
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(state = listState) {
                    item { InnerPaddingHeight(innerPadding,true) }
                    items(list.size, key = { list[it].id }) { index ->
                        val item = list[index]
                        val dest = ClassroomCourseTableDestination(
                            item.id,
                            item.nameZh
                        )
                        CardListItem(
                            shape = NoneRoundShape,
                            leadingContent = {
                                Icon(painterResource(R.drawable.meeting_room),null)
                            },
                            headlineContent = { Text(item.nameZh) },
                            overlineContent = { Text("${item.building.campus.nameZh} ${item.building.nameZh}")},
                            supportingContent = { Text("${item.floor}F | ${item.roomType.nameZh} | ${item.seatsForLesson}人") },
                            color = cardNormalColor(),
                            cardModifier = Modifier.sharedContainer(
                                dest.key,
                                MaterialTheme.shapes.medium
                            ),
                            modifier = Modifier.clickable {
                                navTopController.push(dest)
                            }
                        )
                    }
                    item { InnerPaddingHeight(innerPadding,false) }
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ClassroomLessonsScreen(
    vm : NetWorkViewModel,
    roomId : Int,
    name: String
) {
    val backdrop = rememberLayerBackdrop()
    var showAll by rememberSaveable { mutableStateOf(false) }
    val hazeState = rememberHazeBlur()
    val semester by produceState<Int?>(initialValue = null) {
        value = SemesterParser.getSemester()
    }
    val uiState by vm.uniAppClassroomLessonsResp.state.collectAsState()
    val refreshNetwork = suspend m@ {
        vm.uniAppClassroomLessonsResp.emitPrepare()
        if(semester == null) {
            return@m
        }
        var jwt = DataStoreManager.uniAppJwt.first()
        if(jwt.isEmpty() || jwt.isEmpty()) {
            val loginResult = UniAppRepository.login()
            if(!loginResult) {
                return@m
            }
            jwt = DataStoreManager.uniAppJwt.first()
        }
        vm.uniAppClassroomLessonsResp.clear()
        vm.getClassroomLessons(semester!!,roomId,jwt)
    }

    LaunchedEffect(semester) {
        refreshNetwork()
    }
    val scaleFactor = rememberSaveable { mutableFloatStateOf(1f) } // 捏合手势缩放因子

    var today by remember { mutableStateOf(DateTimeManager.getToday()) }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column(modifier = Modifier.topBarBlur(hazeState)) {
                MediumTopAppBar(
                    scrollBehavior = scrollBehavior,
                    colors = topBarTransplantColor(),
                    title = { Text(name, style = topBarTitleStyle()) },
                    navigationIcon = {
                        TopBarNavigationIcon()
                    },
                    actions = {
                        AnimatedExpandLiquidIconButton(
                            valueState = showAll,
                            onClick = { showAll = !showAll },
                            modifier = Modifier.padding(end = BUTTON_END_PADDING),
                            hazeState = hazeState,
                            backdrop = backdrop
                        )
                    }
                )
                ScheduleTopDate(showAll, today)
            }
        },
    ) { innerPadding ->
        Column(modifier = Modifier
            .hazeSource(hazeState)
            .backDropSource(backdrop)
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, _, zoom, _ ->
                    scaleFactor.floatValue *= zoom
                }
            }
        ) {
            CommonNetworkScreen(uiState, onReload = refreshNetwork) {
                val list = (uiState as NetworkUiState.Success).data
                val scrollState = rememberScrollState()

                val termStartDate by DataStoreManager.termStartDate.collectAsState(initial = null)
                var currentWeek by rememberSaveable { mutableLongStateOf(1) }
                // 记录上一次的学期开始时间
                var lastTermStartDate by rememberSaveable { mutableStateOf<String?>(null) }


                val weekSwap = remember(currentWeek,today) { object : TimeTableWeekSwap {
                    override fun backToCurrentWeek() {
                        if(DateTimeManager.currentWeek !in 1..MyApplication.MAX_WEEK) {
                            currentWeek = 1
                            today = LocalDate.parse(
                                termStartDate, DateTimeManager.formatter_YYYY_MM_DD
                            )
                        } else {
                            currentWeek = DateTimeManager.currentWeek
                            today = LocalDate.now()
                        }
                    }

                    override fun goToWeek(i: Long) {
                        if(currentWeek == i) {
                            return
                        }
                        if (i in 1..MyApplication.MAX_WEEK) {
                            val day = 7L*(i - currentWeek)
                            today = today.plusDays(day)
                            currentWeek = i
                        }
                        showToast("第${currentWeek}周")
                    }

                    override fun nextWeek() {
                        if (currentWeek < MyApplication.MAX_WEEK) {
                            today = today.plusDays(7)
                            currentWeek++
                        }
                    }

                    override fun previousWeek() {
                        if (currentWeek > 1) {
                            today = today.minusDays(7)
                            currentWeek--
                        }
                    }
                } }

                /**
                 * 用户修改学期开始时间  termStartDate变化且不为空  ----->   重新初始化currentWeek
                 * 第一次启动     ----->   初始化currentWeek    后续开关界面不要初始化（rememberSaveable）
                 */
                LaunchedEffect(termStartDate) {
                    val start = termStartDate ?: return@LaunchedEffect

                    // 冷启动 or 用户修改学期开始时间
                    if (lastTermStartDate != start) {
                        LogUtil.debug("重新初始化currentWeek")
                        weekSwap.backToCurrentWeek()
                        lastTermStartDate = start
                    }
                }

                var totalDragX by rememberSaveable { mutableFloatStateOf(0f) }
                val shouldShowAddButton by remember { derivedStateOf { scrollState.value == 0 } }

                val items by produceState(initialValue = List(MyApplication.MAX_WEEK) { emptyList() }) {
                    value = withContext(Dispatchers.Default) {
                        uniAppToTimeTableData(name,list)
                    }
                }

                LaunchedEffect(currentWeek,items) {
                    if(currentWeek > items.size) {
                        LogUtil.error("LaunchedEffect received week out of bounds for length ${items.size} of items[${currentWeek - 1}]")
                        return@LaunchedEffect
                    } else {
                        val list = items[currentWeek.toInt()-1]
                        val weekend = list.find { it.dayOfWeek == 6 || it.dayOfWeek == 7 } != null
                        if(weekend && !showAll) {
                            // 展开
                            showAll = true
                        }
                    }
                }
                val floatingController = LocalFloatingController.current
                val isExpand = floatingController.isRunning
                // 课程表布局
                Box(modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                // 手指松开后根据累积的水平拖动量决定
                                if (totalDragX > MyApplication.SWIPE) { // 阈值
                                    weekSwap.previousWeek()
                                } else if (totalDragX < -MyApplication.SWIPE) {
                                    weekSwap.nextWeek()
                                }
                                totalDragX = 0f // 重置
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume() // 防止滚动穿透
                                totalDragX += dragAmount
                            }
                        )
                    }
                ) {
                    TimeTablePreviewWindow.Listener(weekSwap)
                    TimeTable(
                        items,
                        currentWeek.toInt(),
                        showAll,
                        modifier = Modifier
                            .padding(horizontal = APP_HORIZONTAL_DP - (if (showAll) 1.75.dp else 2.5.dp) - 1.dp)
                            .verticalScroll(scrollState)
                        ,
                        innerPadding = innerPadding,
                        scrollState = scrollState,
                        onTapBlankRegion = {
                            if(!isExpand) {
                                smoothToOne(scaleFactor)
                            }
                        },
                        scaleFactor = scaleFactor.floatValue,
                        onLongTapBlankRegion = {
                            floatingController.push(TimeTablePreviewWindow(items,currentWeek.toInt()))
                        },
                        onSquareClick = null
                    )

                    DraggableWeekButton(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = innerPadding.calculateBottomPadding())
                            .padding(APP_HORIZONTAL_DP),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(.5f).compositeOver(MaterialTheme.colorScheme.surface),
                        expanded = shouldShowAddButton,
                        onClick = {
                            weekSwap.backToCurrentWeek()
                        },
                        shaderState = null,
                        currentWeek = currentWeek,
                        key = null,
                        onNext = { weekSwap.nextWeek() },
                        onPrevious = { weekSwap.previousWeek() },
                        onLongClick = {
                            floatingController.push(TimeTablePreviewWindow(items,currentWeek.toInt()))
                        }
                    )
                }
            }
        }
    }
}

private fun uniAppToTimeTableData(targetPlace : String, list: List<UniAppClassroomCourse>): List<List<TimeTableItem>> {
    try {
        val result = List(MyApplication.MAX_WEEK) { mutableStateListOf<TimeTableItem>() }
        for(item in list) {
            val courseName = item.course.nameZh
            for(schedule in item.schedules) {
                val place = schedule.room?.nameZh ?: continue
                if(targetPlace != place) {
                    continue
                }
                val list = result[schedule.weekIndex-1]
                list.add(
                    TimeTableItem(
                        teacher = schedule.teacherName,
                        type = TimeTableType.COURSE,
                        name = courseName,
                        dayOfWeek = schedule.weekday,
                        startTime = parseJxglstuIntTime(schedule.startTime),
                        endTime = parseJxglstuIntTime(schedule.endTime),
                        place = null,
                        detail = TimeTableDetail(
                            date = schedule.date,
                            teacher = schedule.teacherName,
                            classes = item.className,
                            code = item.code
                        )
                    )
                )
            }
        }
        // 去重
        distinctForUniApp(result)
        // 如果只有教师不同则合并
        return result
    } catch (e : Exception) {
        LogUtil.error(e)
        return List(MyApplication.MAX_WEEK) {
            emptyList()
        }
    }
}
