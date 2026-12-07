package com.hfut.schedule.network.api.model.response.json.huixin

data class HuiXinSecureCodeResponse(
    val data : HuiXinSecureCode
)

data class HuiXinSecureCode(
    val uuid : String,
    val numberKeyboard : String
)