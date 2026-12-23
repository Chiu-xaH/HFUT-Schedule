package com.hfut.schedule.network.api.model.response.json.github

data class GithubTipArticle(
    val title : String,
    val id : Int,// 用id做网络请求，拿到具体内容，即List<TipDetail>
    val coverUrl : String?
)

data class GithubTipDetail(
    val id : String,
    val title : String,
    val desc : String?,
    val media : GithubTipMedia?,
    val deepLink : String?, // 去试试 （点击后如果没找到指定页面，则显示需要升级，App曾处理即可）
)

enum class GithubTipMediaType {
    IMAGE,
    VIDEO
}

data class GithubTipMedia(
    val type : String,// image video
    val url : String
)