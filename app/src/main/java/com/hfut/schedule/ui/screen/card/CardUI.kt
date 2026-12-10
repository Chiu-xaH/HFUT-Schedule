package com.hfut.schedule.ui.screen.card

import android.annotation.SuppressLint
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hfut.schedule.R
import com.hfut.schedule.logic.model.enumeration.CardBarItems
import com.hfut.schedule.ui.component.button.BUTTON_END_PADDING
import com.hfut.schedule.ui.component.button.BUTTON_PADDING
import com.hfut.schedule.ui.component.button.HazeBottomBarV2
import com.hfut.schedule.ui.component.button.LiquidButton
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.screen.pager.CustomTabRow
import com.hfut.schedule.ui.model.NavigationBarItemData
import com.hfut.schedule.ui.nav.destination.SearchBillsDestination
import com.hfut.schedule.ui.screen.card.bill.main.BillScreen
import com.hfut.schedule.ui.screen.card.count.BillAnalysisScreen
import com.hfut.schedule.ui.screen.card.function.main.CardHomeScreen
import com.hfut.schedule.ui.screen.home.focus.funiction.initCardNetwork
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.ui.util.nav2Composable
import com.hfut.schedule.ui.util.navigation.AppAnimationManager
import com.hfut.schedule.ui.util.navigation.currentRouteWithoutArgs
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.navigation.anim.effect.RollTransitionEffect
import com.xah.navigation.util.LocalNavController
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

private val items = listOf(
    NavigationBarItemData(
        CardBarItems.HOME.name,"卡包", R.drawable.credit_card,  R.drawable.credit_card_filled
    ),
    NavigationBarItemData(
        CardBarItems.BILLS.name,"账单", R.drawable.receipt_long, R.drawable.receipt_long_filled
    ),
    NavigationBarItemData(
        CardBarItems.COUNT.name,"统计",R.drawable.leaderboard,R.drawable.leaderboard_filled
    )
)
//private fun BillItem(vm : NetWorkViewModel) :List<records> {
//    val billjson = vm.BillsData.value
//    try {
//        if(billjson?.contains("操作成功") == true){
//            val bill = GsonInstance.fromJson(billjson, HuiXinBillResponse::class.java)
//            val data = bill.data.records
//            val msg = bill.data.msg
//            val totalpage = bill.data.pages
//            SharedPrefs.saveString("totalpage",totalpage.toString())
//            if (msg != null) {
//                if (msg.contains("成功")) {
//                    val cardAccount = bill.data.records[0].fromAccount
//                    SharedPrefs.saveString("cardAccount", cardAccount)
//                } else { Toast.makeText(MyApplication.context,msg, Toast.LENGTH_SHORT).show() }
//            }
//            return data
//        } else {
//            return emptyList()
//        }
//    } catch (e:Exception) {
//        return emptyList()
//    }
//}

@SuppressLint("SuspiciousIndentation", "UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardUI(vm : NetWorkViewModel) {
    val hazeState = rememberHazeBlur()
    val navController = rememberNavController()
    val bottomBarItems = when(navController.currentRouteWithoutArgs()) {
        CardBarItems.HOME.name ->CardBarItems.HOME
        CardBarItems.COUNT.name->CardBarItems.COUNT
        CardBarItems.BILLS.name->CardBarItems.BILLS
        else ->CardBarItems.HOME
    }
    val titles = remember { listOf("概况", "日", "月","年") }

    val pagerState = rememberPagerState(pageCount = { titles.size })

    var refresh by remember { mutableStateOf(false) }

    LaunchedEffect(refresh) {
        if(!refresh) {
            async { initCardNetwork(vm) }.await()
            launch { refresh = true }
        }
    }
    var sorted by remember { mutableStateOf(true) }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val backdrop = rememberLayerBackdrop()
    val context = LocalActivity.current
    val navTopController = LocalNavController.current
    Scaffold(
//        modifier = Modifier.fillMaxSize(),
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column(modifier = Modifier.topBarBlur(hazeState, MaterialTheme.colorScheme.surfaceContainer)) {
                MediumTopAppBar(
                    scrollBehavior = scrollBehavior,
                    colors = topBarTransplantColor(),
                    title = { Text("一卡通", style = topBarTitleStyle(MaterialTheme.colorScheme.surfaceContainer)) },
                    navigationIcon = {
                        TopBarNavigationIcon()
                    },
                    actions = {
                        if(bottomBarItems == CardBarItems.BILLS) {
                            Row (
                                modifier = Modifier.padding(end = BUTTON_END_PADDING)
                            ){
                                LiquidButton(
                                    onClick = {
                                        navTopController.push(SearchBillsDestination, effect = RollTransitionEffect())
                                    },
                                    backdrop = backdrop,
                                    hazeState = hazeState,
                                    isCircle = true,
                                ) {
                                    Icon(painterResource(R.drawable.search),null)
                                }
                                /*
                                Spacer(Modifier.width(BUTTON_PADDING))
                                LiquidButton(
                                    onClick = {
                                        sorted = !sorted
                                    },
                                    backdrop = backdrop,
                                ) {
                                    Text(if(sorted)"按交易时间" else "按入账时间")
                                }
                                 */
                            }
                        }
                    }
                )
                if(bottomBarItems == CardBarItems.COUNT) {
                    CustomTabRow(pagerState, titles)
                }
            }
        },
        bottomBar = {
            HazeBottomBarV2(hazeState,backdrop,items,navController, color = MaterialTheme.colorScheme.surfaceContainer)
        }
    ) {innerPadding ->
        NavHost(navController = navController,
            startDestination = CardBarItems.HOME.name,
            enterTransition = {
                AppAnimationManager.centerAnimation.enter
            },
            exitTransition = {
                AppAnimationManager.centerAnimation.exit
            },
            modifier = Modifier
                .backDropSource(backdrop)
                .hazeSource(hazeState)
        ) {
            nav2Composable(CardBarItems.HOME.name) {
                Scaffold(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    CardHomeScreen(innerPadding,vm,navController,hazeState)
                }
            }
            nav2Composable(CardBarItems.BILLS.name) {
                Scaffold {
                    BillScreen(vm,innerPadding, hazeState)
                }
            }
            nav2Composable(CardBarItems.COUNT.name) {
                Scaffold {
                    BillAnalysisScreen(innerPadding,vm,pagerState,hazeState)
                }
            }
        }
    }
}

