package com.example.ratewidget

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

/**
 * 设置界面：
 * ① 选基准货币（默认 CNY）
 * ② 勾选 1~2 种关注货币
 * 保存后安排每日自动更新，并可手动立即更新。
 * 界面用代码构建，不依赖任何布局文件，方便复制。
 */
class MainActivity : Activity() {

    private lateinit var prefs: RatePrefs
    private lateinit var statusText: TextView
    private val boxes = mutableMapOf<String, CheckBox>()

    private val currencies = listOf(
        "USD" to "美元", "EUR" to "欧元", "JPY" to "日元", "GBP" to "英镑",
        "HKD" to "港币", "KRW" to "韩元", "AUD" to "澳元", "CAD" to "加元",
        "SGD" to "新元", "CHF" to "瑞郎", "NZD" to "纽元", "CNY" to "人民币"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = RatePrefs(this)

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 40, 48, 48)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        scroll.addView(root)
        setContentView(scroll)

        root.addView(TextView(this).apply {
            text = "汇率小组件"
            textSize = 22f
            setPadding(0, 0, 0, 20)
        })
        root.addView(TextView(this).apply {
            text = "设置每天自动更新，并在桌面显示你关注的 1–2 种汇率。"
            textSize = 14f
            setPadding(0, 0, 0, 24)
        })

        // ① 基准货币
        root.addView(label("① 基准货币（显示「1 外币 = ? 基准货币」）"))
        val labels = currencies.map { "${it.first} ${it.second}" }
        val baseSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                labels
            )
        }
        val baseIndex = currencies.indexOfFirst { it.first == prefs.baseCurrency }
        if (baseIndex >= 0) baseSpinner.setSelection(baseIndex)
        root.addView(baseSpinner)

        // ② 关注货币（最多 2 种）
        root.addView(label("② 关注货币（勾选 1–2 种）", top = 24))
        val savedWatched = prefs.watchedCurrencies
        for ((code, name) in currencies) {
            val cb = CheckBox(this).apply {
                text = "$code $name"
                isChecked = code in savedWatched
                setOnCheckedChangeListener { _, checked ->
                    if (checked && boxes.values.count { it.isChecked } > 2) {
                        isChecked = false
                        Toast.makeText(
                            this@MainActivity,
                            "最多只能选 2 种货币",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            boxes[code] = cb
            root.addView(cb)
        }

        root.addView(Button(this).apply {
            text = "保存设置并开始更新"
            setOnClickListener {
                val base = currencies[baseSpinner.selectedItemPosition].first
                val watched = boxes.filter { it.value.isChecked }.keys.toList()
                if (watched.isEmpty()) {
                    Toast.makeText(
                        this@MainActivity, "请至少勾选 1 种货币", Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
                prefs.baseCurrency = base
                prefs.watchedCurrencies = watched.toSet()
                RateWorker.schedule(this@MainActivity)
                RateWorker.runOnce(this@MainActivity)
                Toast.makeText(
                    this@MainActivity, "已保存，正在更新汇率…", Toast.LENGTH_SHORT
                ).show()
            }
        })

        root.addView(Button(this).apply {
            text = "立即更新汇率"
            setOnClickListener {
                RateWorker.runOnce(this@MainActivity)
                Toast.makeText(this@MainActivity, "已开始更新", Toast.LENGTH_SHORT).show()
            }
        })

        statusText = TextView(this).apply {
            textSize = 14f
            setPadding(0, 24, 0, 0)
        }
        root.addView(statusText)

        // 打开 App 时确保每日任务已安排
        RateWorker.schedule(this)
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::statusText.isInitialized) refreshStatus()
    }

    private fun label(text: String, top: Int = 0) = TextView(this).apply {
        this.text = text
        textSize = 15f
        setPadding(0, top, 0, 8)
    }

    private fun refreshStatus() {
        val date = prefs.updateDate.ifEmpty { "尚未更新（点「立即更新汇率」试试）" }
        val base = prefs.baseCurrency
        val sb = StringBuilder()
        sb.append("上次更新：$date\n")
        sb.append("基准货币：$base\n")
        sb.append("关注货币：${prefs.watchedCurrencies.joinToString(", ")}\n\n")
        sb.append("当前显示值：\n")
        val map = prefs.rates
        if (map.isEmpty()) {
            sb.append("（暂无缓存数据）")
        } else {
            for ((code, value) in map) {
                sb.append("1 $code = ${"%.4f".format(Locale.US, value)} $base\n")
            }
        }
        statusText.text = sb.toString()
    }
}
