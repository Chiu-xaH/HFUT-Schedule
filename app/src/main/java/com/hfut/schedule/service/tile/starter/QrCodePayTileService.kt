package com.hfut.schedule.service.tile.starter

import com.hfut.schedule.R
import com.hfut.schedule.network.api.model.Constant
import com.hfut.schedule.service.tile.base.BaseWebViewTileService
import com.hfut.schedule.ui.screen.card.bill.main.getHuiXinAuth

class QrCodePayTileService : BaseWebViewTileService(
    url = Constant.HUI_XIN_URL + "plat/pay" + "?synjones-auth=" + getHuiXinAuth(),
    title = "付款码",
    icon = R.drawable.barcode
)