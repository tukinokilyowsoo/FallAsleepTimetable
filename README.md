<div align="center">
  <img src="docs/logo.png" width="220" alt="FallAsleep 课程表" />
</div>

<h1 align="center">FallAsleep 课程表</h1>

<p align="center">
  离线、无广告、完全免费的 Material You 课程表。
</p>

<p align="center">
  🌐&nbsp;
  <a href="README.md"><kbd>🇨🇳 简体中文 ✓</kbd></a>&nbsp;
  <a href="README.en.md"><kbd>🇬🇧 English</kbd></a>&nbsp;
  <a href="README.ja.md"><kbd>🇯🇵 日本語</kbd></a>
</p>

---

## Tomo 受够了走在路上看课表结果跳转各种APP的生活！！！

受够了开屏广告！受够了摇一摇跳转！受够了花里胡哨的界面！受够了臭不要脸的会员！！！

于是乎就有了这个完全离线、超轻量、无广告、完全免费、长期维护的 Material You 课程表！

> 当前版本：**v1.2.5** · Android 8.0+ · arm64-v8a

## Tomo 推荐使用 FallAsleep 课程表！

- **无广告，完全免费**：没有广告位、订阅和账号，也没有自建后端。
- **完全离线**：课表、设置、备份全部保存在本机。
- **Material 3 设计规范**：Android 12+ 跟随壁纸取色，也支持固定主题色与深色模式。
- **手机与平板自适应**：手机底部导航，平板侧栏 + 双栏课表与今日课程。
- **原生 Kotlin**：Jetpack Compose 构建，轻量、干净。

## 功能

### 课表

- 多课表：主课表、实验课、考研课表分开管理，随时切换。
- 课表名称：点击标题栏的课表名即可重命名当前课表。
- 周次：当前周自动定位、上一周 / 下一周、左右滑动切换周次，点击「本周」回到当前周；点「第 N 周」可快速跳转到任意周。
- 课程格：起止周、单双周、连节、颜色、教师、教室、备注。
- 时间栏：每节同时显示上课、下课时间（可在「设置 → 外观」关闭），总览页无需切到今日页。
- 上课时间随课表独立保存：每张课表可设置各自的节数与上下课时间，也可一键同步到全部课表。

### 导入

- **教务导入**：内置 WebView 手动登录，抓取当前课表页后在本地解析。
  - 支持新版正方（jwglxt）、老正方、强智三套模板，自动识别。
  - 可切换电脑版 / 手机版 UA，适配只给电脑端完整课表的教务系统。
  - 可记住教务账号密码，仅在本机加密保存，下次自动填入登录页。
  - 可选择覆盖当前课表，沿用该表已有的上课时间配置。
- **文件导入**：JSON 备份、ICS 日历、CSV 表格、旧版 `.wakeup_schedule`。
- JSON 备份包含学期设置时，可选择一并恢复开学日期、周数和上课时间。

### 分享与导出

主页右上角「分享与导出」集中提供：

- 分享课表长图：本周或整学期，支持主题、显示教师 / 教室开关。
- 导出 JSON 备份、导出 CSV 表格。

设置 → 数据：

- 导出日历（.ics）。
- 导入到日历：写入系统日历，由系统负责提前提醒。

### 桌面小组件

- 今日课程：按组件宽度显示今天 / 今天+明天 / 三天。
- 今日时间轴：按时间顺序显示今天剩余课程，当前课程高亮。
- 周课表：固定当前周，重叠课程分栏，今天列加粗；时间栏显示每节上下课时间（可在组件设置关闭）。
- 每个组件可单独选择课表、显示教师 / 教室、显示后续日期。
- 下课后 1 分钟内刷新（需授予「闹钟和提醒」权限）。
- Android 12+ 莫奈取色。

### 动效与系统

- 预测式返回：今日 / 设置滑开时露出下层课表。
- 轻触感。


### 其他

- 检查更新：默认 GitHub 源，提供国内镜像（gh-proxy 加速 API 与 APK 下载）；有可用版本时在主页弹出提醒，可拒收 / 恢复更新提醒，也可加入 Beta 计划接收测试版。
- 深色模式（跟随系统 / 浅色 / 深色，小组件同步）、自定义主题色（Material 调色板预设 + 色环取色）、字体缩放、TalkBack 课程描述。

## 下载与安装

正式版发布于 [Releases](https://github.com/tukinokilyowsoo/FallAsleepTimetable/releases/latest)：

- 文件：`FallAsleepTimetable_arm64_v1.2.5.apk`
- 架构：arm64-v8a（绝大多数近年的手机与平板）
- 大小：约 10.5 MB
- SHA-256：`45fca0c6d19e3416a888d24ba3369a3cd1c5de98292a343754c90185dd83899d`

后续测试版会标记为 Pre-release；在设置 → 关于 →「检查更新」中可加入 Beta 计划接收。

说明：

- 使用独立 release 签名。此前安装过 **debug** 版的用户需要先导出 JSON 再卸载重装；安装过 release 版旧测试版的用户可直接覆盖升级。
- 包名：`io.github.tukinokilyowsoo.fallasleeptimetable`。从 beta2 起更换了包名，可与更早版本并存；数据不互通，需要导出 JSON 再导入。

## 系统要求

- Android 8.0（API 26）及以上
- 无网络也可使用课表与小组件；教务导入需要网络

## 已知问题

- 教务页面改版可能导致解析失效；可通过「导出日志」反馈页面 HTML 片段。
- 解析模板目前覆盖正方（新 / 旧）与强智，其他教务系统暂不支持。
- 小组件的下课精准刷新依赖「闹钟和提醒」权限；未授权时最长约 30 分钟刷新一次。
- 预测式返回的完整手势动画需要 Android 13+。

## 隐私

- 无账号、无后端、无统计 SDK。
- 教务登录只在应用内 WebView 会话中进行，不保存学号密码。
- 部分学校教务站点仅提供 http，导入 WebView 需要允许明文连接；课表、设置与更新检查不使用明文传输。
- 详细说明见 [PRIVACY.md](PRIVACY.md)。

## 技术栈

- Kotlin + Jetpack Compose + Material 3
- `material3-adaptive-navigation-suite`（NavigationBar / Rail / Drawer 自适应）
- Room + DataStore 本地存储
- Glance 桌面小组件
- jsoup 解析教务页面
- minSdk 26，targetSdk / compileSdk 36
- 动态取色（Android 12+）与内置浅色 / 深色配色回退

## 项目结构

```
app/src/main/java/io/github/fallasleeptimetable/
├── MainActivity.kt
├── data/            # Room、导入解析、日历、分享、更新检查
├── domain/          # 课表模型与周次/布局逻辑
├── ui/              # Compose 导航、课表 / 今日 / 设置、主题
└── widget/          # Glance 桌面小组件
```

## 开发与文档

- [M0 记录](docs/M0-记录.md) / [M1 记录](docs/M1-记录.md) / [M2 记录](docs/M2-记录.md) / [M3 记录](docs/M3-记录.md)
- [v1.2.5 正式版说明](docs/RELEASE-NOTES-v1.2.5.md)
- [v1.2.4 正式版说明](docs/RELEASE-NOTES-v1.2.4.md)
- [v1.2.3 正式版说明](docs/RELEASE-NOTES-v1.2.3.md)
- [v1.2.2 正式版说明](docs/RELEASE-NOTES-v1.2.2.md)
- [v1.2.1 正式版说明](docs/RELEASE-NOTES-v1.2.1.md)
- [v1.2.0 正式版说明](docs/RELEASE-NOTES-v1.2.0.md)
- [v1.1.0 正式版说明](docs/RELEASE-NOTES-v1.1.0.md)
- [v1.0.0 正式版说明](docs/RELEASE-NOTES-v1.0.0.md)
- [第三方依赖声明](THIRD-PARTY-NOTICES.md)
- [隐私政策](PRIVACY.md)

## 许可证

本项目采用 [PolyForm Noncommercial License 1.0.0](LICENSE)：

- 允许个人学习、研究、测试、业余项目等**非商业用途**；
- 允许非商业性的修改与分发，但分发时必须附带许可证文本与 Required Notice；

> 这不是 OSI 认可的开源许可证

## 反馈

- 问题与建议：[GitHub Issues](https://github.com/tukinokilyowsoo/FallAsleepTimetable/issues)
- 也可以在小红书留言。

---

© 2026 槻ノ木 響子 · Lyowsoo
