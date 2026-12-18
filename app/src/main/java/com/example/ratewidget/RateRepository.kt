package com.example.ratewidget

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * 从免费公开接口抓取汇率。
 * 数据源：Frankfurter（基于欧洲央行 ECB 的参考汇率），无需注册、无需 API Key。
 * 接口示例：https://api.frankfurter.app/latest?from=USD&to=CNY,EUR
 * 返回示例：{"amount":1.0,"base":"USD","date":"2026-12-17",
 *           "rates":{"CNY":6.7051,"EUR":0.93362}}
 */
object RateRepository {

    data class Result(val rates: Map<String, Double>, val date: String)

    fun fetchRates(base: String, targets: List<String>): Result {
        val to = targets.joinToString(",") { URLEncoder.encode(it, "UTF-8") }
        val urlString =
            "https://api.frankfurter.app/latest?from=${URLEncoder.encode(base, "UTF-8")}&to=$to"

        val connection = URL(urlString).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 15_000
        connection.requestMethod = "GET"
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw RuntimeException("网络请求失败：HTTP $code")
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val date = json.optString("date", "")
            val ratesObj = json.getJSONObject("rates")

            val map = HashMap<String, Double>()
            val keys = ratesObj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                // 接口返回的是「1 基准货币 = value 目标货币」，例如 from=CNY&to=USD 时
                // value=0.149 表示 1 元 = 0.149 美元。界面要显示「1 美元 = X 元」，
                // 因此这里取倒数，得到 1 美元 = 6.7051 元。
                val value = ratesObj.getDouble(key)
                map[key] = if (value != 0.0) 1.0 / value else 0.0
            }
            // 基准货币兑换自己永远是 1
            map[base] = 1.0
            return Result(map, date)
        } finally {
            connection.disconnect()
        }
    }
}
