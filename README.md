# 每日汇率桌面小组件（Android）
# Daily Exchange Rate Widget for Android

[![Android](https://img.shields.io/badge/platform-Android-green.svg)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/language-Kotlin-purple.svg)](https://kotlinlang.org/)

**EN:** A minimal Android app that lets you pick 1-2 currencies and shows their daily exchange rates
right on your home-screen widget. Rates are auto-updated every day via WorkManager using free
European Central Bank (ECB) data — no registration, no API key required. Works offline with cached data.

**中文：** 一个极简的安卓 App：用户在设置页选择关注的 1~2 种货币，App 每天联网自动更新汇率，
并在手机桌面小组件上显示结果。数据源为欧洲央行（ECB）的公开汇率，免费、无需注册、无需 API Key。

**Keywords / 关键词:** exchange rate, currency converter, home screen widget, appwidget, daily update,
Android, Kotlin, WorkManager, ECB, 汇率, 货币换算, 桌面小组件, 每日更新

## 界面预览 / Screenshots

![汇率小组件界面预览：App 设置页与桌面小组件](preview.png)

> 上图由工程内真实布局代码还原，数字取自欧洲央行真实汇率（2026-12-17）。

---

## 它是怎么工作的

1. **设置页**：选一个「基准货币」（默认人民币 CNY），再勾选 1~2 种你关心的货币（如美元 USD、欧元 EUR）。
2. **每天自动更新**：用安卓官方的 WorkManager 安排一个「每天一次、仅在联网时执行」的后台任务。
3. **桌面小组件**：显示 `1 美元 = 6.7051 人民币` 这样的结果和更新日期；点一下小组件可打开设置页。
4. **离线可用**：汇率存在手机本地，断网时小组件仍显示上一次的结果。

目录结构：

```
RateWidgetApp/
└── app/src/main/
    ├── AndroidManifest.xml
    ├── java/com/example/ratewidget/
    │   ├── MainActivity.kt          设置页（选货币）
    │   ├── RatePrefs.kt             本地存储
    │   ├── RateRepository.kt        联网抓取汇率
    │   ├── RateWorker.kt            每日后台任务
    │   └── RateWidgetProvider.kt    桌面小组件
    └── res/
        ├── layout/widget_layout.xml 小组件布局
        ├── xml/widget_info.xml      小组件配置
        ├── drawable/widget_bg.xml   小组件背景
        └── values/strings.xml       应用名称
```

---

## 一步一步来（面向没有编程经验的用户）

### 第 1 步：准备电脑和手机

- 一台 Windows / Mac / Linux 电脑。
- 一部安卓手机（Android 8.0 及以上）。
- 一根数据线（也可以用安卓模拟器，但真机更直观）。

### 第 2 步：安装 Android Studio

1. 打开官网 https://developer.android.com/studio 下载安装包。
2. 一路点「Next」安装（安装向导会自动下载 Android SDK，需要联网，可能要 10~30 分钟）。
3. 安装完成后打开 Android Studio，首次启动会提示导入设置，选「Do not import settings」→ OK。

### 第 3 步：直接用 Android Studio 打开工程

代码已经全部写好并**编译验证通过**，你不需要新建项目，也不用复制文件：

1. 打开 Android Studio，点 **File → Open**。
2. 选中 `RateWidgetApp` 这个文件夹（就是包含 `build.gradle.kts` 的那一层），点 OK。
3. 如果是第一次打开，Android Studio 会自动 Sync（同步依赖），等底部进度条走完。
   - 若弹出「Gradle JDK」提示，选 Android Studio 自带的 JBR（Java 25）即可。
4. 同步完成后，点菜单 **Build → Make Project**（或工具栏锤子图标）确认，
   底部 Build 窗口显示 `BUILD SUCCESSFUL` 即正常。

> 说明：本工程已针对你电脑的环境配置好（AGP 9.5.3 + 内置 Kotlin + Gradle 9.6.0 + SDK 37），
> `local.properties` 已指向 `C:\Users\user\AppData\Local\Android\Sdk`。换电脑时需要改这个文件里的 SDK 路径。

### 第 6 步：装到手机上

1. 手机开启「开发者选项」和「USB 调试」：
   设置 → 关于手机 → 连点「版本号」7 次 → 返回 → 系统/其他设置 → 开发者选项 → 打开 USB 调试。
2. 用数据线连接电脑，手机上点「允许 USB 调试」。
3. Android Studio 顶部设备下拉框选中你的手机，点绿色的 **Run ▶**。
4. 几秒后手机上会出现「汇率小组件」App。

### 第 7 步：使用

1. 打开 App：
   - 「基准货币」保持默认 CNY（人民币）。
   - 勾选你想每天看的货币，比如 USD（美元）、EUR（欧元），最多 2 种。
   - 点「保存设置并开始更新」，等几秒，下方会显示抓到的汇率和更新日期。
2. 添加桌面小组件：
   - 回到手机主屏幕，长按空白处 → 「小组件 / Widgets」。
   - 找到「汇率小组件」→ 拖到桌面。
   - 桌面上就会显示你关注的两条汇率和更新日期。
3. 以后每天只要有网络，App 会在后台自动抓一次新汇率并刷新桌面小组件。
   想立刻更新，就打开 App 点「立即更新汇率」。

---

## 常见问题

- **小组件一直显示「等待更新」**：先打开 App 点「立即更新汇率」，抓到数据后小组件就会显示。
- **桌面找不到小组件**：不同手机桌面入口不同，一般在「长按桌面空白处 → 小组件」里；有些手机需要把 App 从抽屉拖到桌面后才在组件列表出现。
- **不自动更新**：国产手机的省电策略可能冻结后台任务。把 App 加入「电池优化白名单 / 自启动允许 / 后台锁定」即可。WorkManager 在绝大多数系统上可靠，但在深度省电模式下会被延迟。
- **汇率数据源**：用的是 `https://api.frankfurter.app`，基于欧洲央行参考汇率，每个工作日更新。它支持的货币有限（约 30 种，主要是常见货币）。如果你要的货币不在列表里（比如一些东南亚小币种），可以换数据源，我可以帮你改。
- **想上架应用商店给别人下载**：在 Android Studio 点 **Build → Generate Signed Bundle / APK** 生成签名 APK，即可上传到应用市场或直接发给别人安装。

---

## 需要注意的点

- 这是学习/自用级别的实现：数据来自欧洲央行参考汇率，**不能用于真实交易结算**。
- APK 已经在本机编译成功，位置：`app/build/outputs/apk/debug/app-debug.apk`（可直接传到手机安装）。
- 我没有检测到已连接的手机，所以无法替你完成安装；把手机连上电脑并开启 USB 调试后，
  可用 Android Studio 的 Run ▶，或执行 `adb install app/build/outputs/apk/debug/app-debug.apk`。
  遇到任何报错，把报错文字发给我即可。
