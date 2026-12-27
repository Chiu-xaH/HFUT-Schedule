package com.hfut.schedule.network.api.inf

import com.hfut.schedule.network.api.model.Constant
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path

interface GithubRawService {
    // 获取某年的节假日
    @GET("${Constant.GITHUB_DEVELOPER_NAME}/holiday-cn/master/{year}.json")
    fun getYearHoliday(
        @Path("year") year : String
    ) : Call<ResponseBody>

    @GET("${Constant.GITHUB_RAW_RESOURCES}building/list.json")
    fun getBuildingMaps() : Call<ResponseBody>

    @GET("${Constant.GITHUB_RAW_RESOURCES}building/detail/{filename}")
    fun getFloorXml(
        @Path("filename") filename : String
    ) : Call<ResponseBody>
}