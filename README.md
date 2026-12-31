# Fakegram

自用的轻量 Telegram Android 客户端，fork 自 [NagramXF](https://github.com/shinnaluo/NagramXF)（NagramX + exteraGram / AyuGram 特性），基线上游 Telegram 13.4.7。只给自己用，不发布、不推广、不向上游提 PR。

- 包名 `fork.risin42.nagramx`，只打 `arm64-v8a`，`minSdk 30` / `targetSdk 36`
- 当前版本号 `verCode = 1297`（`TMessagesProj/build.gradle`，每出一包 +1）
- 分支 `nxf-neko-interaction`，签名使用本机固定 keystore（不在仓库内）
- 体积基线约 38.06MB：dex 20.5MB + lib 6.8MB + res 6.0MB + assets 2.3MB + arsc 1.6MB。突然涨到 60MB 以上只可能是 dex legacy 打包或 `androidResources.localeFilters` 被破坏，先查这两处

## 保留的功能

Stories、语音消息、下载与缓存（含可读文件命名）、会话内关键词过滤、消息列表左右滑切分组、会话列表分组标签（默认开）、深色主题。

## 相对上游去掉的功能

支付 / 钱包 / 礼物 / TON / 3D 星标 / Paint / mlkit / firebase / Chromecast / 通话（VoIP）入口 / 应用内代理 / 飘雪动效 / 标题居中 / AI 聊天入口 / 锁定码设置页 / 发送消息 Pangu 化 / 亮色主题 / 云同步。这些已删，不要重新加回来。

## 本 fork 额外做的

### 功能（入口在 N 设置，按 常用 / 聊天 / 通知 / 外观 / 存储 / 高级 分组，常用前置）

| 功能 | 位置 | 说明 |
| --- | --- | --- |
| 本地标签（按会话 emoji） | 资料页右上角「其他」菜单；N 设置「会话」段有总开关 | 给单个会话在本机加 emoji 标签，会话列表与聊天标题都显示；只写本机 nkmrcfg（`LocalPeerEmoji_<dialogId>`），不上传服务器 |
| Liquid Glass | N 设置「外观」段首位 | 气泡填充半透明（alpha 210），透出聊天背景；形状、颜色、圆角都不变。切换后重进任一会话生效 |
| 隐藏置顶栏 | N 设置「聊天」段 | 聊天页顶部置顶消息条，隐藏后仍保留 header 的置顶入口 |
| 频道 / 资料页禁止侧滑返回 | N 设置「聊天」段 | 只对频道与资料页生效，不影响会话列表侧滑 |
| 相册显示文件大小 | N 设置「聊天」段 | 媒体查看器副标题追加尺寸 |
| 允许截屏 | N 设置「聊天」段 | 反向门控 `FLAG_SECURE`（SecretVoicePlayer / FloatingHost） |
| 隐藏提示气泡 | N 设置「聊天」段 | `HintView` 两个入口早退 |
| 账号年龄 / 估算注册时间 | N 设置「聊天」段 | 由 user id 位段估算 yyyy-MM 与约 N 年 |
| 本地最后活跃 | N 设置「聊天」段 | 全部 Activity 退到后台时记时间戳，资料页显示本机记录 |
| 下载 FLOOD_WAIT 退避 | 无开关 | `FileLoadOperation` 遇 FLOOD_WAIT 后 60s 内不再提请求 |

### 性能与功耗

- 未读角标一致性：被会话内关键词过滤器或“已加入群组/频道”提示过滤掉的消息，不在会话列表留未读（整批隐藏且原本无未读时直接标已读），打开聊天也不残留角标；这类提示不响通知，预览行回退到上一条可见消息。全量刷新与快速刷新共用同一套判定，避免角标清零后被服务端未读数回填导致灰点闪烁
- 诊断采样默认关闭：`LitePerf` 改为 opt-in（只有 `liteperf_on=true` 或存在 `liteperf.on` 标记文件才跑；`liteperf_off` 优先）。此前默认开启会在每次冷启动后 5 分钟内以 1s 间隔跑 300 次主线程 ticker，本身就是卡顿源
- 罗盘采样率从 `SENSOR_DELAY_GAME`(20ms) 降到 `SENSOR_DELAY_UI`(60ms)，只服务定位器方向箭头
- 已读时间刷新按 `showReadTime` 开关门控，开关关闭时不再每发一条消息排两个延迟任务
- `DialogCell` 未读角标用 `Integer.toString`，去掉每格一次 `String.format`

### 体积

R8 开启（`minifyEnabled = true` + `shrinkResources = true`），但 proguard 保留 `-dontoptimize` / `-dontobfuscate`，所以只做裁剪不做混淆与优化；arsc 只保留简中与英文（`localeFilters`），dex 用 legacy 打包（`useLegacyPackaging = true`，两处）以控体积。这两处不要动，一动体积就会崩。

## 记录

- 优化与对标结论：`benchmark_notes.md`
- 逐轮改动记录：`jank_1227.log`（早期）、`selfcheck_1230.log`（当前自审轮次，UTF-8 无 BOM、纯 LF）
- 上游比对结论：`origin/dev` 剩余提交属 13.5+/Material3 新 UI 世系，63 条 fix 实测 `git apply --check` 全部不适用（本地基线已含），不再逐条 cherry-pick

## 本机构建

需要 JDK 21、Android SDK（platform 36 / build-tools 36.0.0）、NDK 27.0.12077973，子模块用 `git submodule update --init --recursive --depth=1` 拉全。

Windows 本机（PowerShell）出包：

```powershell
$env:JAVA_HOME='D:\code\jdk21\jdk-21.0.2'
$env:ANDROID_HOME='D:\arm64_v8a\android-sdk'
$env:ANDROID_SDK_ROOT='D:\arm64_v8a\android-sdk'
$env:GRADLE_USER_HOME='D:\arm64_v8a\gradle-home'
$env:NATIVE_TARGET='arm64-v8a'
& 'D:\code\gradle-dist\gradle-9.9.2\bin\gradle.bat' --console=plain -p D:\code\Fakegram :TMessagesProj:assembleNormalStaging
```

快验只编 Java：`:TMessagesProj:compileNormalStagingJavaWithJavac`。

`local.properties` 里自备 `TELEGRAM_APP_ID` / `TELEGRAM_APP_HASH` 与签名口令（`KEYSTORE_PASS` / `ALIAS_NAME` / `ALIAS_PASS`），不要提交。报 `Keystore file not found` 时把 `D:\keys\nxf-release.keystore` 复制成 `TMessagesProj\release.keystore`。

出包后校验口径：

- `aapt2 dump badging`：versionCode / minSdk 30 / targetSdk 36 / `native-code: 'arm64-v8a'`
- `apksigner verify --print-certs`：证书 SHA-256 应为 `efb144762fe1408a8cf535570132c3f6a387604468bc2cc746434c9d0cb76572`
- `Get-FileHash` 取包 SHA256，体积应约 38.06MB

改文件一律 UTF-8 无 BOM 读写（`[IO.File]::ReadAllText/WriteAllText` + `UTF8Encoding($false)`），PowerShell 的 `Set-Content -Encoding UTF8` 会写 BOM，别用。

## 署名

基于 [Telegram Android](https://github.com/TelegramMessenger/Telegram-Android)（GPL v3）、[NagramX](https://github.com/risin42/NagramX)、[NagramXF](https://github.com/shinnaluo/NagramXF)，并沿用 [AyuGram](https://github.com/AyuGram/AyuGram4A)、[exteraGram](https://github.com/exteraSquad/exteraGram)、[Cherrygram](https://github.com/arsLan4k1390/Cherrygram)、[OctoGram](https://github.com/OctoGramApp/OctoGram) 的部分代码，原作者署名保留。许可证随上游 GPL v3。
