package com.hfut.schedule.ui.screen.shower.bill

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hfut.schedule.R
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.CardListItem
import com.hfut.schedule.ui.component.network.CommonNetworkScreen
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.xah.common.logic.state.NetworkUiState
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.padding.InnerPaddingHeight

@Composable
fun GuaguaBills(innerPadding: PaddingValues, vm: NetWorkViewModel) {
    val uiState by vm.guaGuaBillsResp.state.collectAsState()
    val refreshNetwork: suspend () -> Unit = {
        vm.guaGuaBillsResp.clear()
        vm.getGuaGuaBills()
    }
    LaunchedEffect(Unit) {
        refreshNetwork()
    }

    CommonNetworkScreen(uiState, onReload = refreshNetwork) {
        val response = (uiState as NetworkUiState.Success).data
        val list = response.data
        LazyColumn {
            item { InnerPaddingHeight(innerPadding,true) }
            item { Spacer(modifier = Modifier.height(CARD_NORMAL_DP*2)) }
            items(list.size) {item ->
                val info = list[item].description
                CardListItem(
                    headlineContent = {
                        ScrollText(text =
                            if(info.contains("热水表: ")) info.substringAfter(": ")
                            else info
                        )
                    },
                    supportingContent = {
                        val t = if(info.contains("热水")) {
                            "-￥${list[item].xfMoney}"
                        } else if(info.contains("充值")) {
                            "+￥${list[item].dealMoney}"
                        } else {
                            "处理 ￥${list[item].dealMoney} 扣费 ￥${list[item].xfMoney}"
                        }
                        Text(text = t)
                    },
                    overlineContent = {
                        Text(text = list[item].dealDate +  " " + list[item].dealMark)
                    },
                    leadingContent = {
                        Icon(
                            painterResource(id =
                                if(info.contains("热水")) {
                                    R.drawable.bathtub
                                } else if(info.contains("充值")) {
                                    R.drawable.add_circle
                                } else {
                                    R.drawable.paid
                                }
                            ), contentDescription = EMPTY_STRING)
                    },
                )
            }
            item { InnerPaddingHeight(innerPadding,false) }
        }
    }
}
