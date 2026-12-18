package com.example.ratewidget

import android.content.Context

/**
 * 负责把用户设置和最新汇率存到本地（SharedPreferences），
 * 这样没有网络时小组件仍能显示上一次的数据。
 */
class RatePrefs(context: Context) {
    private val sp = context.applicationContext
        .getSharedPreferences("rate_prefs", Context.MODE_PRIVATE)

    /** 基准货币，例如 CNY。界面显示 "1 外币 = 多少 基准货币" */
    var baseCurrency: String
        get() = sp.getString(KEY_BASE, "CNY") ?: "CNY"
        set(value) = sp.edit().putString(KEY_BASE, value).apply()

    /** 用户关注的货币（1~2 种），例如 {"USD", "EUR"} */
    var watchedCurrencies: Set<String>
        get() = sp.getStringSet(KEY_WATCHED, setOf("USD")) ?: setOf("USD")
        set(value) = sp.edit().putStringSet(KEY_WATCHED, value).apply()

    /** 最新汇率，key 是货币代码，value 是 "1 该货币 = 多少基准货币" */
    var rates: Map<String, Double>
        get() {
            val raw = sp.getString(KEY_RATES, "") ?: ""
            if (raw.isEmpty()) return emptyMap()
            return raw.split(",").mapNotNull { entry ->
                val parts = entry.split("=")
                if (parts.size == 2) {
                    val value = parts[1].toDoubleOrNull()
                    if (value != null) parts[0] to value else null
                } else null
            }.toMap()
        }
        set(value) {
            val raw = value.map { "${it.key}=${it.value}" }.joinToString(",")
            sp.edit().putString(KEY_RATES, raw).apply()
        }

    /** 最近一次成功更新的日期，来自数据源 */
    var updateDate: String
        get() = sp.getString(KEY_DATE, "") ?: ""
        set(value) = sp.edit().putString(KEY_DATE, value).apply()

    companion object {
        private const val KEY_BASE = "base_currency"
        private const val KEY_WATCHED = "watched_currencies"
        private const val KEY_RATES = "rates"
        private const val KEY_DATE = "update_date"
    }
}
