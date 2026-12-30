# Fakegram

自用的轻量 Telegram Android 客户端，fork 自 [NagramXF](https://github.com/shinnaluo/NagramXF)（NagramX + exteraGram / AyuGram 特性），基线上游 Telegram 13.4.7。只为自己用，不发布、不推广。

- 包名 `fork.risin42.nagramx`，只打 `arm64-v8a`，`minSdk 30` / `targetSdk 36`；arsc 只保留简中与英文，dex 用 legacy 打包以控体积
- 分支 `nxf-neko-interaction`，签名使用本机固定 keystore（不在仓库内）

## 保留的功能

Stories、语音消息、下载与缓存（含可读文件命名）、会话内关键词过滤、消息列表左右滑切分组、会话列表分组标签（默认开）、深色主题。

## 相对上游去掉的功能

支付 / 钱包 / 礼物 / TON / 3D 星标 / Paint / mlkit / firebase / Chromecast / 通话入口 / 应用内代理 / 飘雪动效 / 标题居中 / AI 聊天入口 / 锁定码设置页 / 发送消息 Pangu 化 / 亮色主题。proguard 保持 `-dontoptimize`，不启用 R8。

## 额外做的事

在保持上述取舍的前提下做流畅度、功耗、体积的长期优化，并对照同类第三方客户端（Nekogram、NekoX、Telegram 官方）核查做法：

- 优化与对标结论：`benchmark_notes.md`
- 逐轮改动记录：`jank_1227.log`

未读角标不做数：被会话内关键词过滤器或“加入群组/频道”提示过滤掉的消息，不会在会话列表留下未读（整批被隐藏且原本无未读时直接标记已读），打开聊天时也不再残留角标；同时这类提示不响通知，会话列表的预览行也回退到上一条可见消息，不再显示“X 已加入群组”。全量刷新与快速刷新两条路径用同一套判定，避免角标清零后又被服务端未读数回填，出现左侧灰点反复闪烁。

## 本机构建

需要 JDK 21、Android SDK（platform 36 / build-tools 36.0.0）、NDK 27.0.12077973，子模块用 `git submodule update --init --recursive --depth=1` 拉全：

```bash
gradle :TMessagesProj:assembleNormalStaging
```

`local.properties` 里自备 `TELEGRAM_APP_ID` / `TELEGRAM_APP_HASH` 与签名口令（`KEYSTORE_PASS` / `ALIAS_NAME` / `ALIAS_PASS`），不要提交。

## 署名

基于 [Telegram Android](https://github.com/TelegramMessenger/Telegram-Android)（GPL v3）、[NagramX](https://github.com/risin42/NagramX)、[NagramXF](https://github.com/shinnaluo/NagramXF)，并沿用 [AyuGram](https://github.com/AyuGram/AyuGram4A)、[exteraGram](https://github.com/exteraSquad/exteraGram)、[Cherrygram](https://github.com/arsLan4k1390/Cherrygram)、[OctoGram](https://github.com/OctoGramApp/OctoGram) 的部分代码，原作者署名保留。许可证随上游 GPL v3。
