package com.hfut.schedule.ui.screen.card.bill

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.hfut.schedule.R
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs.prefs
import com.hfut.schedule.logic.util.sys.Starter
import com.hfut.schedule.logic.util.sys.datetime.DateTimeManager
import com.hfut.schedule.network.api.model.Constant
import com.hfut.schedule.ui.component.container.CardListItem
import com.hfut.schedule.ui.component.container.CustomCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.icon.BillsIcons
import com.hfut.schedule.ui.component.text.HazeBottomSheetTopBar
import com.hfut.schedule.ui.screen.card.bill.main.BillsInfo
import com.hfut.schedule.ui.screen.card.bill.main.processTranamt
import com.hfut.schedule.ui.screen.card.function.main.loadTodayPay
import com.hfut.schedule.ui.style.special.HazeBottomSheet
import com.hfut.schedule.ui.util.state.GlobalUiStateHolder
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.xah.common.logic.model.HuiXinBillRecord
import com.xah.common.logic.state.NetworkUiState
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.remove
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.padding.NavigationBarPaddingSpacer
import dev.chrisbanes.haze.HazeState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardRow(vm : NetWorkViewModel, hazeState: HazeState) {
    val cardValue by remember { derivedStateOf { GlobalUiStateHolder.cardValue } }
    val card = prefs.getString("card","00")
    val settle = prefs.getString("card_settle","00")
    val str by loadTodayPay(vm)
    val context = LocalContext.current

    var showBottomSheet by remember { mutableStateOf(false) }

    if(showBottomSheet) {
        HazeBottomSheet(
            onDismissRequest = { showBottomSheet = false },
//            expandFully = false,
            showBottomSheet = showBottomSheet,
        ){
           TodayBills(vm)
        }
    }

    //添加间距
//    Spacer(modifier = Modifier.height(CARD_NORMAL_DP*2))

    CustomCard(color = cardNormalColor()) {
        Row {
            TransplantListItem(
                headlineContent = { ScrollText(text = "￥${cardValue?.balance ?: card}") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(.5f)
                    .clickable { Starter.startAppUrl(context,Constant.ALIPAY_CARD_URL) },
                overlineContent = { ScrollText(text = "可用余额") },
                leadingContent = { Icon(painterResource(R.drawable.account_balance_wallet), contentDescription = "Localized description",) },
            )
            TransplantListItem(
                headlineContent = { ScrollText(text = "￥${str}") },
                overlineContent = { Text(text = " 今日消费") },
                leadingContent = { Icon(painterResource(R.drawable.send_money), contentDescription = "Localized description",) },
                modifier = Modifier
                    .clickable { showBottomSheet = true }
                    .weight(.5f)
            )
        }
    }
}
@SuppressLint("SuspiciousIndentation")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayBills(vm: NetWorkViewModel) {
    val uiState by vm.huiXinBillResult.state.collectAsState()
    var infoNum by remember { mutableStateOf<HuiXinBillRecord?>(null) }
    var showBottomSheet by remember { mutableStateOf(false) }

    if(showBottomSheet && infoNum != null) {
        HazeBottomSheet(
            onDismissRequest = { showBottomSheet = false },
//            isFullScreen = false,
            showBottomSheet = showBottomSheet,
        ){
            BillsInfo(infoNum!!)
        }
    }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            HazeBottomSheetTopBar("今日消费")
        },
    ) {innerPadding ->
        if(uiState is NetworkUiState.Success) {
            val list = (uiState as NetworkUiState.Success).data.records
            LazyColumn(modifier = Modifier.padding(innerPadding)) {
                items(list.size) { item ->
                    val bean = list[item]
                    TodayCount(bean) {
                        infoNum = bean
                        showBottomSheet = true
                    }
                }
                item { NavigationBarPaddingSpacer() }
            }
        }
    }
}
@Composable
fun TodayCount(item : HuiXinBillRecord,onClick : () -> Unit) = with(item) {

    val name = resume.remove("有限公司")

    val time = effectdateStr
    val getTime = time?.substringBefore(" ")
    val finalTime = jndatetimeStr.substringBefore(" ")

    if(DateTimeManager.Date_yyyy_MM_dd == getTime || DateTimeManager.Date_yyyy_MM_dd == finalTime) {
        CardListItem(
            headlineContent = { Text(text = name) },
            supportingContent = { Text(text = processTranamt(item)) },
            overlineContent = { Text(text = "交易 $jndatetimeStr" + (effectdateStr?.let { "\n入账 $it" } ?: EMPTY_STRING)) },
            leadingContent = { BillsIcons(name) },
            modifier = Modifier.clickable {
                onClick()
            }
        )
    }
}