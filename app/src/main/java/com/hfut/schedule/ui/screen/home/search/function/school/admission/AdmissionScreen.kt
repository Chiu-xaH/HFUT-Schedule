package com.hfut.schedule.ui.screen.home.search.function.school.admission

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.zIndex
import com.hfut.schedule.R
import com.hfut.schedule.network.api.model.request.admission.AdmissionType
import com.hfut.schedule.network.api.model.response.json.admission.AdmissionDetailBean
import com.hfut.schedule.network.api.model.response.json.admission.Admission
import com.xah.common.logic.state.NetworkUiState
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.CustomCard
import com.hfut.schedule.ui.component.container.LargeCard
import com.hfut.schedule.ui.component.container.SmallCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.divider.PaddingHorizontalDivider
import com.hfut.schedule.ui.component.network.CommonNetworkScreen
import com.hfut.schedule.ui.component.screen.RefreshIndicator
import com.hfut.schedule.ui.component.screen.pager.CustomTabRow
import com.hfut.schedule.ui.component.status.EmptyIcon
import com.hfut.schedule.ui.component.text.DividerText
import com.hfut.schedule.ui.nav.destination.AdmissionDetailDestination
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.rememberHazeBlur

import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.xah.navigation.util.LocalNavController
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.ClickScale
import com.xah.common.ui.style.clickableWithScale
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.container.component.base.sharedContainer
import com.sharednav.common.helper.NoneRoundShape
import com.xah.common.ui.style.align.CenterScreen
import com.xah.common.ui.style.padding.InnerPaddingHeight
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch

private val pageList = AdmissionType.entries

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AdmissionScreen(
    vm : NetWorkViewModel,
) {
    val hazeState = rememberHazeBlur()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    val titles = remember {
        pageList.map { it.description }
    }
    val pagerState = rememberPagerState { pageList.size }

    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column(
                modifier = Modifier.topBarBlur(hazeState),
            ) {
                MediumTopAppBar(
                    scrollBehavior = scrollBehavior,
                    colors = topBarTransplantColor(),
                    title = { Text("本科招生", style = topBarTitleStyle()) },
                    navigationIcon = {
                        TopBarNavigationIcon()
                    },
                )
                CustomTabRow(pagerState,titles)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .hazeSource(hazeState)
                .fillMaxSize()
        ) {
            AdmissionListUI(vm,innerPadding,pagerState)
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterialApi::class)
@Composable
fun AdmissionListUI(
    vm: NetWorkViewModel,
    innerPadding : PaddingValues,
    pagerState : PagerState,
) {
    val navController = LocalNavController.current

    val uiState by vm.admissionListResp.state.collectAsState()
    val refreshNetwork : suspend(Boolean) -> Unit = m@ { skip : Boolean ->
        val type = pageList[pagerState.currentPage]
        if(skip && uiState is NetworkUiState.Success && (uiState as NetworkUiState.Success).data.first == type) return@m
        vm.admissionListResp.clear()
        vm.getAdmissionList(type)
    }
    LaunchedEffect(pagerState.currentPage) {
        refreshNetwork(true)
    }
    val refreshing = uiState is NetworkUiState.Loading
    val scope = rememberCoroutineScope()
    val pullRefreshState = rememberPullRefreshState(refreshing = refreshing, onRefresh = {
        scope.launch {
            refreshNetwork(false)
        }
    })
    Box(modifier = Modifier.fillMaxSize().pullRefresh(pullRefreshState)) {
        HorizontalPager(pagerState) { page ->
            CommonNetworkScreen(uiState, onReload = { refreshNetwork(false) }) {
                val list = (uiState as NetworkUiState.Success).data.second.entries.toList()
                if(list.isEmpty()) {
                    CenterScreen {
                        EmptyIcon()
                    }
                    return@CommonNetworkScreen
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.padding(horizontal = APP_HORIZONTAL_DP - CARD_NORMAL_DP),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) { InnerPaddingHeight(innerPadding,true) }
                    items(list.size) { index ->
                        val item = list[index]
                        val dest = AdmissionDetailDestination(
                            list[index],
                            pageList[page].description
                        )
                        SmallCard (
                            shape = NoneRoundShape,
                            color = cardNormalColor(),
                            modifier = Modifier
                                .padding(CARD_NORMAL_DP)
                                .sharedContainer(
                                    dest.key,
                                    MaterialTheme.shapes.small,
                                    cardNormalColor()
                                )
                                .clickableWithScale(ClickScale.SMALL.scale) {
                                    navController.push(dest)
                                }
                        ) {
                            TransplantListItem(
                                headlineContent = { Text(item.key) },
                            )
                        }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) { InnerPaddingHeight(innerPadding,false) }
                }
            }
        }
        RefreshIndicator(
            refreshing,
            pullRefreshState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AdmissionRegionScreen(
    vm : NetWorkViewModel,
    bean : Map.Entry<String, List<Admission>>,
    typeStr : String,
) {
    val hazeState = rememberHazeBlur()
    val data = bean
    val titles = remember { data.value.map { it.toString() } }
    val pagerState = rememberPagerState { titles.size }
    val uiState by vm.admissionDetailResp.state.collectAsState()
    val refreshNetwork : suspend (AdmissionType, Admission, String) -> Unit = { type: AdmissionType, bean: Admission, region: String ->
        vm.admissionDetailResp.clear()
        vm.getAdmissionToken()
        vm.getAdmissionDetail(type,bean,region)
    }

    LaunchedEffect(pagerState.currentPage) {
        val bean = data.value[pagerState.currentPage]
        val typeE = AdmissionType.entries.find { it.description == typeStr }!!
        val region = data.key
        refreshNetwork(typeE,bean,region)
    }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column(modifier = Modifier.topBarBlur(hazeState)) {
                MediumTopAppBar(
                    scrollBehavior = scrollBehavior,
                    colors = topBarTransplantColor(),
                    title = { Text(typeStr + " : "+ data.key, style = topBarTitleStyle()) },
                    navigationIcon = {
                        TopBarNavigationIcon()
                    }
                )
                CustomTabRow(pagerState,titles)
            }
        },
    ) { innerPadding ->
        HorizontalPager(pagerState) { page ->
            val bean = data.value[page]
            val typeE = AdmissionType.entries.find { it.description == typeStr }!!
            val region = data.key
            CommonNetworkScreen(uiState, onReload = { refreshNetwork(typeE,bean,region)}) {
                val data = (uiState as NetworkUiState.Success).data

                LazyColumn(modifier = Modifier.hazeSource(hazeState)) {
                    item { Spacer(Modifier.height(innerPadding.calculateTopPadding())) }
                    when (data) {
                        is AdmissionDetailBean.History -> {
                            val majorList = data.data.majorSituationList
                            val generalList = data.data.generalSituationList
                            items(generalList.size,key = { it }) { index ->
                                val item = generalList[index]
                                CustomCard (color =cardNormalColor()) {
                                    Column {
                                        Row {
                                            item.minScore?.let {
                                                TransplantListItem(
                                                    headlineContent = { Text(it.toString()) },
                                                    overlineContent = { Text("最低分") },
                                                    leadingContent = { Icon(painterResource(R.drawable.arrow_downward),null)},
                                                    modifier = Modifier.weight(.5f)
                                                )
                                            }
                                            item.maxScore?.let {
                                                TransplantListItem(
                                                    headlineContent = { Text(it.toString()) },
                                                    overlineContent = { Text("最高分") },
                                                    leadingContent = { Icon(painterResource(R.drawable.arrow_upward),null)},
                                                    modifier = Modifier.weight(.5f)
                                                )
                                            }
                                        }
                                        Row {
                                            item.avgScore?.let {
                                                TransplantListItem(
                                                    headlineContent = { Text(it.toString()) },
                                                    overlineContent = { Text("平均分") },
                                                    leadingContent = { Icon(painterResource(R.drawable.filter_vintage),null)},
                                                    modifier = Modifier.weight(.5f)
                                                )
                                            }
                                            item.fsx?.let {
                                                TransplantListItem(
                                                    headlineContent = { Text(it.toString()) },
                                                    overlineContent = { Text("控制线") },
                                                    leadingContent = { Icon(painterResource(R.drawable.stat_minus_2),null)},
                                                    modifier = Modifier.weight(.5f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            item { DividerText("专业分数线") }
                            items(majorList.size,key= { it + generalList.size }) { index ->
                                val item = majorList[index]
                                CustomCard  (color = cardNormalColor()) {
                                    Column {
                                        TransplantListItem(
                                            headlineContent = { Text(item.major,fontWeight = FontWeight.Bold) }
                                        )
                                        PaddingHorizontalDivider()
                                        Row {
                                            item.minScore?.let {
                                                TransplantListItem(
                                                    headlineContent = { Text(it.toString()) },
                                                    overlineContent = { Text("最低分") },
                                                    leadingContent = { Icon(painterResource(R.drawable.arrow_downward),null)},
                                                    modifier = Modifier.weight(.5f)
                                                )
                                            }
                                            item.maxScore?.let {
                                                TransplantListItem(
                                                    headlineContent = { Text(it.toString()) },
                                                    overlineContent = { Text("最高分") },
                                                    leadingContent = { Icon(painterResource(R.drawable.arrow_upward),null)},
                                                    modifier = Modifier.weight(.5f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        is AdmissionDetailBean.Plan -> {
                            val majorList = data.data.majorSituationList
                            val generalList = data.data.generalSituationList
                            items(generalList.size, key = { it }) { index ->
                                val item = generalList[index]
                                Column {
                                    Spacer(Modifier.height(CARD_NORMAL_DP))
                                    LargeCard("合计招生 ${item.count} 人") {
                                        Column {
                                            item.firstSubjectRequirement?.let {
                                                TransplantListItem(
                                                    headlineContent = { Text(it) },
                                                    overlineContent = { Text("首选科目要求") }
                                                )
                                            }
                                            TransplantListItem(
                                                headlineContent = { Text(item.subjectRequirement) },
                                                overlineContent = { Text("选科要求") }
                                            )
                                        }
                                    }
                                }
                            }
                            item { DividerText("招生专业") }
                            items(majorList.size,key = { generalList.size + it }) { index ->
                                val item = majorList[index]
                                CustomCard (color = cardNormalColor()) {
                                    Column {
                                        TransplantListItem(
                                            headlineContent = { Text(item.major, fontWeight = FontWeight.Bold)},
                                            trailingContent = { Text(item.count.toString() + "人")}
                                        )
                                        PaddingHorizontalDivider()
                                        item.firstSubjectRequirement?.let {
                                            TransplantListItem(
                                                headlineContent = { Text(it) },
                                                overlineContent = { Text("首选科目要求") }
                                            )
                                        }
                                        TransplantListItem(
                                            headlineContent = { Text(item.subjectRequirement) },
                                            overlineContent = { Text("选科要求") }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(innerPadding.calculateBottomPadding())) }
                }
            }
        }
    }
}