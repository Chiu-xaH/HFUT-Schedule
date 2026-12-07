package com.hfut.schedule.network.api.model.response.json.huixin

enum class HuiXinFeeType(
    val code : Int,
    val payTypeId : Int
) {
    NET_XUANCHENG(code = 417, payTypeId = 1),
    ELECTRIC_XUANCHENG(code = 414, payTypeId = 101),
    SHOWER_XUANCHENG(code = 445, payTypeId = 101),
    NET_HEFEI(code = 413, payTypeId = -1),// PAYTYPEID待定
    SHOWER_HEFEI(code = 410, payTypeId = -1) ,// PAYTYPEID待定
    WASHING_HEFEI(code = 416, payTypeId = -1), // PAYTYPEID待定
    ELECTRIC_HEFEI_UNDERGRADUATE(code = 408, payTypeId = -1) ,// PAYTYPEID待定
    ELECTRIC_HEFEI_GRADUATE(code = 415, payTypeId = -1) // PAYTYPEID待定
}