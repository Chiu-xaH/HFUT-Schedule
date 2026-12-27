package com.hfut.schedule.ui.screen.home.search.function.huiXin.washing

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hfut.schedule.R
import com.xah.common.logic.model.CampusRegion
import com.hfut.schedule.logic.util.helper.getCampusRegion
import com.hfut.schedule.network.api.model.response.json.huixin.HuiXinFeeType
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs.prefs
import com.hfut.schedule.logic.util.sys.Starter
import com.hfut.schedule.network.api.model.Constant
import com.hfut.schedule.ui.component.button.NoPadding
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.CardListItem
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.screen.pager.CustomTabRow
import com.hfut.schedule.ui.component.status.EmptyIcon
import com.hfut.schedule.ui.component.text.HazeBottomSheetTopBar
import com.hfut.schedule.ui.nav.destination.HaiLeWashingDestination
import com.hfut.schedule.ui.screen.card.bill.main.getHuiXinAuth
import com.hfut.schedule.ui.screen.home.search.QuickButtonForSearchScreen

import com.hfut.schedule.ui.style.special.HazeBottomSheet
import com.xah.container.component.base.SharedContainer
import com.xah.navigation.util.LocalNavController
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.sharednav.common.helper.NoneRoundShape
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.ui.style.padding.NavigationBarPaddingSpacer
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun Washing(
    hazeState: HazeState,
) {
    val navController = LocalNavController.current
    var showBottomSheet by remember { mutableStateOf(false) }

    if (showBottomSheet) {
        HazeBottomSheet(
            onDismissRequest = { showBottomSheet = false },
//            isFullScreen = false,
            showBottomSheet = showBottomSheet,
        ) {
            WashingUI()
        }
    }

    TransplantListItem(
        headlineContent = { ScrollText(text = stringResource(R.string.navigation_label_laundry)) },
        leadingContent = {
            Icon(painterResource(id = R.drawable.local_laundry_service), contentDescription = EMPTY_STRING)
        },
        trailingContent = {
            SharedContainer(
                key = HaiLeWashingDestination.key,
                shape = CircleShape,
                containerColor = IconButtonDefaults.filledTonalIconButtonColors().containerColor
            ) {
                QuickButtonForSearchScreen(
                    shape = NoneRoundShape,
                    onClick = {
                        navController.push(HaiLeWashingDestination)
                    }
                ) {
                    Icon(
                        painterResource(R.drawable.search),
                        contentDescription = null,
                        modifier = Modifier.size(CARD_NORMAL_DP*8)
                    )
                }
            }
        },
        modifier = Modifier.clickable {
            showBottomSheet = true
        }
    )
}


private const val HEFEI_TAB = 0
private const val XUANCHENG_TAB = 1
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WashingUI() {
    val titles = remember { listOf("合肥","宣城") }
    val pagerState = rememberPagerState(pageCount = { titles.size }, initialPage =
        when(getCampusRegion()) {
            CampusRegion.XUANCHENG -> XUANCHENG_TAB
            CampusRegion.HEFEI -> HEFEI_TAB
        }
    )
    val auth = remember { getHuiXinAuth() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val navController = LocalNavController.current


    //布局///////////////////////////////////////////////////////////////////////////
    Column() {
        HazeBottomSheetTopBar("洗衣机", isPaddingStatusBar = false) {
            FilledTonalButton(onClick = {
                navController.push(HaiLeWashingDestination)
            }) {
                Text(HaiLeWashingDestination.title.asString())
            }
        }
        CustomTabRow(pagerState,titles)
        HorizontalPager(state = pagerState) { page ->
            Column() {
                when(page) {
                    HEFEI_TAB -> {
                        CardListItem(
                            headlineContent = { Text("官方充值查询入口") },
                            modifier = Modifier.clickable {
                               scope.launch {
                                   Starter.startWebUrlInner(context,url = Constant.HUI_XIN_URL + "charge-app/?name=pays&appsourse=ydfwpt&id=${HuiXinFeeType.WASHING_HEFEI.code}&name=pays&paymentUrl=${Constant.HUI_XIN_URL}plat&token=" + auth, title = "慧新易校")
                               }
                            },
                            trailingContent = {
                                Icon(painterResource(R.drawable.arrow_forward),null)
                            },
                            leadingContent = {
                                Icon(painterResource(R.drawable.search),null)
                            },
                            color = MaterialTheme.colorScheme.secondaryContainer
                        )
                    }
                    XUANCHENG_TAB -> {
                        EmptyIcon("请使用${HaiLeWashingDestination.title.asString()}")
                    }
                }
                NavigationBarPaddingSpacer()
            }
        }
    }
}



