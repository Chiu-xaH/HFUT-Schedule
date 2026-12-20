package com.hfut.schedule.ui.screen.card.bill.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.hfut.schedule.R
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs.prefs
import com.hfut.schedule.logic.util.sys.ClipBoardHelper
import com.hfut.schedule.logic.util.sys.datetime.DateTimeManager
import com.hfut.schedule.ui.component.container.CardListItem
import com.hfut.schedule.ui.component.container.CustomCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.icon.BillsIcons
import com.hfut.schedule.ui.component.network.CommonNetworkScreen
import com.hfut.schedule.ui.component.screen.RefreshIndicator
import com.hfut.schedule.ui.component.screen.pager.PaddingForPageControllerButton
import com.hfut.schedule.ui.component.screen.pager.PageController
import com.hfut.schedule.ui.component.text.HazeBottomSheetTopBar
import com.hfut.schedule.ui.screen.card.bill.CardRow
import com.hfut.schedule.ui.style.special.HazeBottomSheet
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.xah.common.logic.model.HuiXinBillRecord
import com.xah.common.logic.state.NetworkUiState
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.isNullOrEmptyOrBlank
import com.xah.common.logic.util.remove
import com.xah.common.ui.component.text.BottomTip
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.padding.InnerPaddingHeight
import com.xah.common.ui.style.padding.navigationBarHeightPadding
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun BillScreen(vm : NetWorkViewModel, innerPaddings : PaddingValues, hazeState : HazeState) {
    var page by remember { mutableIntStateOf(1) }
    val uiState by vm.huiXinBillResult.state.collectAsState()
    val refreshNetwork : suspend () -> Unit = refreshNetwork@ {
        val auth = getHuiXinAuth() ?: return@refreshNetwork
        // 有缓存
        vm.huiXinBillResult.clear()
        vm.getCardBill(auth,page)
    }
    val refreshing = uiState is NetworkUiState.Loading
    val scope = rememberCoroutineScope()
    val pullRefreshState = rememberPullRefreshState(refreshing = refreshing, onRefresh = {
        scope.launch {
            refreshNetwork()
        }
    })


    LaunchedEffect(page) {
        refreshNetwork()
    }


    var showBottomSheet by remember { mutableStateOf(false) }
    var infoNum by remember { mutableStateOf<HuiXinBillRecord?>(null) }

    if(showBottomSheet && infoNum != null) {
        HazeBottomSheet (
            onDismissRequest = { showBottomSheet = false },
//            isFullScreen = false,
            showBottomSheet = showBottomSheet,
        ){
            BillsInfo(infoNum!!)
        }
    }

    CommonNetworkScreen(uiState, onReload = refreshNetwork) {
        val data = (uiState as NetworkUiState.Success).data
        val list = data.records.sortedByDescending {
//            if(sorted) {
                it.jndatetimeStr
//            } else {
//                it.effectdateStr
//            }
        }
        val listState = rememberLazyListState()

        Box(modifier = Modifier.fillMaxSize().pullRefresh(pullRefreshState)) {
            RefreshIndicator(refreshing, pullRefreshState, Modifier.align(Alignment.TopCenter).padding(innerPaddings).zIndex(1f))
            LazyColumn(state = listState) {
                item { InnerPaddingHeight(innerPaddings,true) }
                if (page == 1)
                    item { CardRow(vm, hazeState) }
                items(list.size, key = { list[it].orderId }) { item ->
                    val bills = list[item]
                    val name = bills.resume.remove("有限公司")

                    val paidTime =bills.jndatetimeStr
                    val finalTime = bills.effectdateStr
                    val finalDate = finalTime?.substringBefore(" ")
                    val paidDate = paidTime.substringBefore(" ")
                    val delay = finalDate != null && finalDate != paidDate
                    Box(modifier = Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)) {
                        CardListItem(
                            headlineContent = { ScrollText(text = name) },
                            supportingContent = { Text(text = processTranamt(bills)) },
                            overlineContent = { Text(text = paidTime  + (if(delay) " (延迟入账)" else EMPTY_STRING)) },
                            leadingContent = { BillsIcons(name) },
                            trailingContent = if(DateTimeManager.Date_yyyy_MM_dd == paidDate || DateTimeManager.Date_yyyy_MM_dd == finalDate) {
                                { Text("今天") }
                            } else {
                                null
                            },
                            modifier = Modifier.clickable {
                                infoNum = bills
                                showBottomSheet = true
                            }
                        )
                    }
                }
                item {
                    BottomTip("总 ${data.total} 条")
                }
                item { InnerPaddingHeight(innerPaddings,false) }
                item { PaddingForPageControllerButton() }
            }
            val enableNewBottomBar by DataStoreManager.enableNewBottomBar.collectAsState(initial = false)
            PageController(
                listState,
                page,
                onNextPage = { page = it },
                onPreviousPage = { page = it },
                modifier = Modifier.padding(bottom = innerPaddings.calculateBottomPadding()-if(enableNewBottomBar) 0.dp else navigationBarHeightPadding),
                paddingBottom = false,
                paddingSafely = enableNewBottomBar
            )
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillsInfo( bills :  HuiXinBillRecord) {
    Column {
        HazeBottomSheetTopBar("详情", isPaddingStatusBar = false)
        CustomCard( color = cardNormalColor()){
            TransplantListItem(
                headlineContent = { Text( bills.resume.substringBefore("-") ) },
                leadingContent = {
                    BillsIcons(bills.resume)
                },
                overlineContent = { Text(text = "商家")}
            )
            TransplantListItem(
                headlineContent = { Text( bills.resume.substringAfter("-")) },
                leadingContent = {
                    Icon(
                        painter = painterResource(id = R.drawable.credit_card),
                        contentDescription = "Localized description",
                    )
                },
                overlineContent = { Text(text = "类型 ${Text( bills.turnoverType)}")}
            )
            TransplantListItem(
                headlineContent = { Text( "交易 "+ bills.jndatetimeStr+ (bills.effectdateStr?.let { "\n入账 $it" } ?: EMPTY_STRING)) },
                leadingContent = {
                    Icon(
                        painterResource(id = R.drawable.schedule),
                        contentDescription = "Localized description",
                    )
                },
                overlineContent = { Text(text = "时间")}
            )
            TransplantListItem(
                headlineContent = { Text( processTranamt(bills)) },
                leadingContent = {
                    Icon(
                        painterResource(id = R.drawable.paid),
                        contentDescription = "Localized description",
                    )
                },
                overlineContent = { Text(text = "金额")}
            )
            TransplantListItem(
                headlineContent = { Text(bills.orderId) },
                leadingContent = {
                    Icon(
                        painterResource(id = R.drawable.tag),
                        contentDescription = "Localized description",
                    )
                },
                modifier = Modifier.clickable {
                    ClipBoardHelper.copy(bills.orderId)
                },
                overlineContent = { Text(text = "订单号")}
            )
        }
        Spacer(Modifier.height(APP_HORIZONTAL_DP*2).navigationBarsPadding())
    }
}


fun processTranamt(bills : HuiXinBillRecord) : String {
    var num =( bills.tranamt ?: 1000 ).toString()
    //优化0.0X元Bug
    if(num.length == 1)
        num = "00$num"
    num = num.substring(0, num.length - 2) + "." + num.substring(num.length - 2)
    val big = BigDecimal(num)
    val numFloat = big.toFloat()
    var pay = "$numFloat 元"
    pay = if (bills.resume.contains("充值") || bills.resume.contains("补助")) "+$pay"
    else "-$pay"
    return pay
}

fun getHuiXinAuth() : String? {
    val auth = prefs.getString("auth", EMPTY_STRING)
    if(auth.isNullOrEmptyOrBlank()) {
        return null
    }
    return "$auth"
}