# 应用上架指南

本文档说明如何把「汇率小组件」发布到 Google Play 和国内安卓应用商店。
代码本身已达标：`targetSdk=37`（Google Play 要求 API 36+，华为要求 30+），并已生成正式签名包。

---

## 一、已准备好的材料（都在本工程内）

| 材料 | 路径 | 用途 |
|------|------|------|
| 签名 AAB | `app/build/outputs/bundle/release/app-release.aab` | Google Play 上传 |
| 签名 APK | `app/build/outputs/apk/release/app-release.apk` | 国内商店 / 直接分发 |
| 应用图标 512×512 | `docs/icon-512.png` | 商店图标 |
| 商店截图 | `docs/store-screenshots.png` | 商店展示图 |
| 隐私政策（公开链接） | https://januanry.github.io/RateWidget/privacy.html | 所有商店必填 |
| 签名密钥 | `keystore/ratewidget.jks` + `keystore/keystore.properties` | **仅本地，绝不能上传/丢失** |

包名：`com.example.ratewidget` · 版本：1.0（versionCode 1）

> ⚠️ **签名密钥极其重要**：以后每次更新应用都必须用同一个密钥签名，否则无法覆盖更新，只能换包名重新上架。
> `keystore/` 已加入 `.gitignore` 不会上传，但请你**手动把整个 keystore 文件夹备份到至少两个安全位置**（如网盘 + U 盘）。
> 当前密码（也在 keystore.properties 中）：store 密码/key 密码均为 `RateWidget@2026`，别名 `ratewidget`。

---

## 二、Google Play 上架步骤（个人可操作，推荐先做）

### 1. 注册开发者账号（$25 一次性）
- 打开 https://play.google.com/console ，用你的 Google 账号登录，支付一次性 $25 注册费（不接受预付卡）。
- 完成身份验证：可能需要上传身份证件，并用手机安装「Play Console」App 做设备验证。
- 选账号类型：个人账号需做封闭测试（见第 5 步）；企业账号（需 D-U-N-S 编码）可跳过。

### 2. 创建应用
- Play Console → 创建应用 → 名称填「Daily Exchange Rate Widget」→ 默认语言中文(简体) → 应用/游戏选「应用」→ 免费。
- 包名锁定为 `com.example.ratewidget`（上传首个包后不可更改）。

### 3. 填写「应用内容」（App content）
逐项完成，缺一不可：
- **隐私政策**：填 `https://januanry.github.io/RateWidget/privacy.html`
- **数据安全表单（Data safety）**：如实填写——不收集任何数据、不共享数据；网络仅用于获取汇率。
- **内容分级**：完成 IARC 问卷（选「无暴力、无成人内容」即可）。
- **目标受众**：勾选相应年龄段。
- **广告声明**：选「无广告」。
- **应用访问权限**：选「无需登录」。

### 4. 准备商店素材（Store listing）
- 应用名称：Daily Exchange Rate Widget
- 简短描述（80 字内）：Pick 1-2 currencies, see their daily exchange rates on your home screen widget.
- 完整描述：说明功能、欧洲央行数据源、每天自动更新、离线可用。
- 图标：`docs/icon-512.png`（512×512，32 位 PNG）
- 截图：至少 2 张（用 `docs/store-screenshots.png` 中的两个界面分别导出）
- 功能图片（Feature graphic）：1024×500，可选但建议做

### 5. 封闭测试（新个人账号强制）
- 在 Play Console 创建「封闭测试」版本，上传 `app-release.aab`。
- 招募至少 **12 名测试者**，通过测试链接安装并保持加入**连续 14 天**（中途退出会重新计时）。建议招募 15–20 人留余量。
- 测试者要真实使用 App。
- 14 天后在控制台点「申请生产权限」，Google 通常 7 天内审核。

### 6. 发布
- 通过生产权限后，创建正式版本，附加同一个 AAB，填版本说明，逐步发布即可。

---

## 三、国内应用商店上架步骤（门槛较高）

国内联网 App 普遍强制 **软件著作权 + 工信部 APP 备案**，这是主要工作量，账号本身免费。

### 必备资质
1. **软件著作权**（多数商店强制，vivo 个人常规类可免）
   - 官方免费申请：中国版权保护中心 https://www.ccopyright.com.cn ，全流程线上，20–40 个工作日。
   - 需材料：源代码文档（前 30 页 + 后 30 页 PDF，每页≥50 行）、软件说明书（15–20 页，含界面截图说明）、身份证。
   - 急用可找代理加急（约 300–2000 元，3–15 天）。
2. **APP 备案**（工信部强制，联网应用必须有）
   - 通过服务器/域名接入商（如阿里云、腾讯云）提交备案，需域名、主办者身份信息等。
   - 备案信息中的包名 `com.example.ratewidget` 与签名信息要和安装包一致。
3. **隐私政策**：用 https://januanry.github.io/RateWidget/privacy.html

### 各商店个人可上架情况
| 商店 | 个人 | 软著 | 备注 |
|------|------|------|------|
| vivo | 支持 | 常规类可免 | 个人最友好 |
| 华为 | 基础工具可 | 建议备证 | 联网仍需备案，签名核验细 |
| 小米 | 部分类目 | 强制 | 截图不能有竞品水印 |
| OPPO | 有限 | 强制 | 包名规范严格 |
| 应用宝 | 多要求企业 | 强制 | 建议先跑通手机厂商商店 |

### 提交流程（以 vivo/华为为例）
1. 注册开发者账号并实名认证（个人用身份证）。
2. 创建应用，上传 `app-release.apk`。
3. 填写应用信息（名称、分类、简介、图标 `icon-512.png`、截图）。
4. 提交软著/备案等资质文件。
5. 等待审核（首次 3–7 个工作日）。
6. 审核通过后上架。

> 建议：先申请软著和 APP 备案（耗时最长），期间可以同时走 Google Play 的封闭测试。

---

## 四、后续更新须知

- 每次更新要把 `versionCode` 加 1（在 `app/build.gradle.kts`），`versionName` 可改成 1.1 等。
- 必须用**同一个 keystore** 重新签名，否则无法覆盖更新。
- 重新构建命令（在本工程目录）：
  ```bash
  ./gradlew assembleRelease   # 生成 APK
  ./gradlew bundleRelease     # 生成 AAB
  ```
- Google Play 每年会提高 target API 要求，需每年检查并按需升级 `targetSdk`。

---

## 五、重新生成签名包的完整命令

```bash
# 设环境（本机）
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
export ANDROID_HOME="/c/Users/user/AppData/Local/Android/Sdk"

# 构建
cd RateWidgetApp
./gradlew bundleRelease assembleRelease

# 验证签名
/c/Users/user/AppData/Local/Android/Sdk/build-tools/36.0.0/apksigner.bat verify \
  app/build/outputs/apk/release/app-release.apk
```
