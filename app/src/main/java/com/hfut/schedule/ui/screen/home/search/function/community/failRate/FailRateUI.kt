package com.hfut.schedule.ui.screen.home.search.function.community.failRate

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.hfut.schedule.R
import com.hfut.schedule.network.api.model.response.json.community.CommunityCourseFailRate
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.CardListItem
import com.hfut.schedule.ui.component.container.CustomCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.divider.PaddingHorizontalDivider
import com.hfut.schedule.ui.component.screen.pager.PaddingForPageControllerButton
import com.hfut.schedule.ui.component.screen.pager.PageController
import com.hfut.schedule.ui.component.status.EmptyIcon
import com.hfut.schedule.ui.nav.destination.FailRateDestination
import com.hfut.schedule.ui.nav.destination.FailRateDetailDestination
import com.xah.common.ui.style.padding.appNavigationBarPadding
import com.hfut.schedule.ui.util.layout.currentUiWidthSizeColumnsForCard
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.sharednav.common.helper.NoneRoundShape
import com.xah.common.logic.state.NetworkUiState
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.align.CenterScreen
import com.xah.common.ui.style.padding.InnerPaddingHeight
import com.xah.container.component.base.sharedContainer
import com.xah.navigation.util.LocalNavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FailRateUI(
    vm : NetWorkViewModel,
    page : Int,
    nextPage : (Int) -> Unit,
    previousPage : (Int) -> Unit,
    innerPadding : PaddingValues,
    filterCode : String? = null
) {
    val navController = LocalNavController.current
    val uiState by vm.failRateData.state.collectAsState()
    val listState = rememberLazyListState()
    val list = (uiState as NetworkUiState.Success).data.second.let {
        filterCode?.let { _ ->
            it.filter { record -> record.courseCode == filterCode }
        } ?: it
    }
    Box(modifier = Modifier.fillMaxSize()) {
        if(list.isEmpty()) {
            CenterScreen {
                EmptyIcon("未搜到课程" + (filterCode?.let { "($it)" } ?: EMPTY_STRING))
            }
        } else {
            LazyColumn(state = listState) {
                item { Spacer(Modifier.height(CARD_NORMAL_DP)) }
                item { InnerPaddingHeight(innerPadding,true) }
                items(list.size){ item ->
                    val bean = list[item]
                    val dest = FailRateDetailDestination(bean.courseName,bean.courseCode,bean.courseFailRateList)
                    CardListItem(
                        cardModifier = Modifier.sharedContainer(
                            key = dest.key,
                            shape = MaterialTheme.shapes.medium,
                            containerColor = cardNormalColor()
                        ),
                        shape = NoneRoundShape,
                        overlineContent = { Text(list[item].courseCode)},
                        headlineContent = {  Text(list[item].courseName) },
                        leadingContent = { Icon(painterResource(FailRateDestination.icon), contentDescription = "Localized description",) },
                        modifier = Modifier.clickable {
                            navController.push(dest)
                        },
                    )
                }
                item { PaddingForPageControllerButton() }
                item { InnerPaddingHeight(innerPadding,false) }
            }
        }
        PageController(
            listState,
            page,
            modifier = Modifier.appNavigationBarPadding(),
            onNextPage=nextPage,
            onPreviousPage=previousPage
        )
    }
}

// 大屏适配参考用例
@Composable
fun FailRateDetailScreen(
    innerPadding : PaddingValues,
    detailList : List<CommunityCourseFailRate>
) {
    val columns = currentUiWidthSizeColumnsForCard()

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = Modifier.padding(horizontal = APP_HORIZONTAL_DP),
        horizontalArrangement = Arrangement.spacedBy(CARD_NORMAL_DP*2),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            InnerPaddingHeight(innerPadding,true)
        }
        items(detailList.size,key = { it }){ item ->
            val dataItem = detailList[item]
            val rate = (1 - dataItem.successRate) * 100
            CustomCard(
                color = cardNormalColor(),
                horizontalPadding = false
            ) {
                TransplantListItem(
                    headlineContent = {
                        Text( "${dataItem.termYear}年 第${dataItem.termPeriod}学期")
                    },
                    trailingContent = {
                        Text("${String.format("%.2f", rate)}%")
                    }
                )
                PaddingHorizontalDivider()
                Row {
                    TransplantListItem(
                        headlineContent = {
                            ScrollText("${dataItem.failCount}/${dataItem.totalCount}")
                        },
                        overlineContent = {
                            Text("挂科人数")
                        },
                        leadingContent = {
                            Icon(
                                painterResource(R.drawable.leaderboard),
                                null
                            )
                        },
                        modifier = Modifier.weight(.5f)
                    )
                    TransplantListItem(
                        headlineContent = {
                            ScrollText(dataItem.avgScore.toString())
                        },
                        overlineContent = {
                            Text("平均分")
                        },
                        leadingContent = {
                            Icon(
                                painterResource(R.drawable.filter_vintage),
                                null
                            )
                        },
                        modifier = Modifier.weight(.5f)
                    )
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            InnerPaddingHeight(innerPadding,false)
        }
    }
}