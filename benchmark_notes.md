# Fakegram 同类客户端对标笔记

对照对象：Nekogram（`Nekogram/Nekogram`，4170★，default_branch `main`，最近 push 2026-12-12，同为 Telegram 13.x 系第三方客户端）、NekoX（`NekoX-Dev/NekoX`，master，2026-02-21，Telegram 11.x 系）。
取数方式：本机 github.com 直连不通，用 `https://raw.githubusercontent.com/<owner>/<repo>/<branch>/<path>`（raw.githubusercontent.com 本机可达）逐个拉单文件；行号均指对方仓库当前 `main`/`master` HEAD 的原始文件行号。
说明：不引入对方任何资源文件、不做换内核或大重构；每轮只在证据闭合时落地一处，做不到的写成待办。

| 对照项 | 对方做法与证据（仓库:文件:行） | 本项目现状 | 差距 | 是否落地 |
|---|---|---|---|---|
| 会话列表进入后「一次刷新预取多少个 peer 的故事预览」 | Nekogram `StoriesController.java:505/516/792` —— `processAllStoriesResponse` 的三条路径（DB 加载、首屏、每个 `hasMore` 分页）各自直接 `preloadUserStories(...)`，**没有任何 peer 预算**；全文件 grep `preloadPeerBudget|resetPreloadBudget` 无命中。NekoX（11.x 系）`StoriesController.java:498/509/739` 同样无预算 | 我方 `StoriesController.java:610-615` 有 `MAX_PRELOAD_PEERS = 12` 与 `resetPreloadBudget()`，第 47 轮又把它收紧为「只在非 fromCache 且非分页页才回填」（`StoriesController.java:473-478`） | **我方更严**：同一份分页响应里，对方会把 N 页 × 全部 peer 的预览都排进下载队列，我方封顶 12 peer/次刷新 | 无需落地。明确「不做」：不把预算放宽成对方那种无上限，也不把 `resetPreloadBudget()` 改回无条件调用 |
| 故事条（DialogStoriesCell）每帧是否整块 `saveLayer` | Nekogram `Stories/DialogStoriesCell.java:923-927` + `:969` —— 折叠/展开过渡用 `progress != 0 && clipRightPadding > 0` 作条件才 `saveLayer`；`:387` 单头像也有一处 `saveLayerAlpha`（限 `dp(50)` 小区域） | 我方同文件 `:963-967`、`:1009`、`:395` 与对方**逐行同构**（同一上游实现，条件写法一致） | 无差距（都是上游代码，对方也没优化到第 46 轮设想的「折叠态收窄」） | 不落地。第 46 轮遗留的「折叠态 saveLayer 收窄」现在缺少同类客户端佐证，等真机 Profile GPU rendering 的 layer 计数实测再决定 |
| 会话列表分组标签（DialogCellTags）门控与每帧开销 | Nekogram `Components/DialogCellTags.java:110` —— 门控是 `controller.folderTags && account.getUserConfig().isPremium()`（服务器同步的 premium 标签）；`:94-102` 每个标签每帧 `Theme.getColor(colorKey)` + `drawRoundRect`；`:106-188` `update()` 对每个 filter 跑 `includesDialog()` | 我方 `Components/DialogCellTags.java:111` 门控是 `NekoConfig.showFolderTags.Bool() \|\| (controller.folderTags && isPremiumOrLocal())`（本地开关，默认开，用户要求保留）；`:94-103` 绘制与 `:106-188` 更新逻辑与对方一致 | 无差距（实现同构）。差异只在门控：我方让非 premium 账号也显示标签，因此 `update()` 里的 `includesDialog()` 扫描对**所有**用户都要跑一遍，对方只对 premium 跑 | 不落地为代码改动：门控是用户拍板保留的默认开功能。只把它记为「已知的额外 bind 成本」，若后续卡顿轮要动，方向是给 `includesDialog` 结果做按 dialogId 的缓存，而不是取消标签 |
| 故事预览下载门控（省电/流量） | Nekogram `DownloadController.java:1745-1765` —— `canPreloadStories()` 只按当前网络类型取 preset，看 `preset.preloadStories` | 我方 `DownloadController.java:1805-1829` = 对方同一套逻辑 **多一层** `if (LiteMode.isPowerSavingActive()) return false;`（`:1806-1808`），省电模式直接不预取 | 我方更严（省电时零预取） | 无需落地 |

## 本轮结论（可执行）

1. 故事预取预算、故事条绘制、故事预览网络门控三处，我方均**严格或等于**活跃同类客户端 Nekogram；后续轮次不要把这三处「优化回上游写法」，也不要以「同类软件都这样」为由放宽预算。
2. 分组标签是唯一我方比对方多付成本的点（非 premium 也跑 `includesDialog`），但这是用户保留的默认开功能；将来若要优化，只允许做「按 dialogId 缓存 includesDialog 结果」这类降频手段，不得关闭或删除标签。
3. `DialogStoriesCell` 折叠态 `saveLayer` 收窄缺同类佐证，转为「待真机实测」的待办，不再作为「对标已证明的优化」反复重开。

## 待办（未落地）

- [ ] `Components/DialogCellTags.java:106-188` `update()` 里 `filter.includesDialog(account, dialogId)` 对所有账号生效的每 bind 扫描：可考虑按 `(account, dialogId)` 缓存结果，失效时机为 `dialogFilters` 变更 / 登录切换；需先量真实耗时占比，避免引入另一份缓存一致性问题。
- [ ] `Stories/DialogStoriesCell.java:963-967` 折叠态 `saveLayer` 收窄：需真机 `adb shell dumpsys gfxinfo` / Profile GPU rendering 的 layer 计数作为证据。

## 第 53 轮（2026-12-29）：下载落盘命名与下载完成回调

取回文件：官方 `TelegramMessenger/Telegram-Android` `master` 的 `TMessagesProj/src/main/java/org/telegram/messenger/FileLoader.java`（1974 行）、Nekogram `main` 同名文件（1985 行）；我方 2171 行。三点差异用 difflib 全量比对（19 个 hunk、约 233 行改动）。

| 对照项 | 对方做法与证据（仓库:文件:行） | 本项目现状 | 差距 | 是否落地 |
|---|---|---|---|---|
| FileLoader 落盘出口是否做可读改名 | 官方 `FileLoader.java` 与 Nekogram `FileLoader.java` 全文均**没有** `getStorageSaveName` / `sanitizeSaveName` / `renameLegacyInternalName` / `isCacheLikeName` 的任何调用点；官方 `:955` 起落盘只做 `storeFileName = getDocumentFileName(document)`，公共目录判定是 `type == MEDIA_DIR_IMAGE \|\| type == MEDIA_DIR_VIDEO` 与 `canSaveToPublicStorage(parentObject)`，没有任何「只有显式下载才改名」的门控 | 我方 `FileLoader.java:935-939` `explicitDownload = cacheType == 0 && putInDownloadsStore` 门控、`:951` 与 `:1073` 两处 `renameLegacyInternalName`（第 49 轮已把撞名改成 100 次探测）、`:970` `getStorageSaveName`、`:996` `sanitizeSaveName(getDocumentFileName)`、`:1028` 与 `:1425` 两处探测循环 | **我方独有**：同类客户端根本不在 FileLoader 层做可读命名，全部落盘都停在 `dcId_documentId` 内部名。这块没有可抄的做法 | 无需落地。执行结论：下载改名方向不再消耗对标轮资源，改按用户实际反馈逐个落盘出口自查（第 49 轮已做完整出口审计） |
| 下载完成回调 `onDownloadComplete` 的门控条件 | 官方 `FileLoader.java:1013-1017` —— `if (parentObject instanceof MessageObject) { ... if (document != null && messageObject.putInDownloadsStore) getDownloadController().onDownloadComplete(...) }`，即「只有用户放进下载列表的消息才标记完成」 | 我方 `:1079-1086` —— `if (!operation.isPreloadVideoOperation() && document != null && parentObject instanceof MessageObject)`，注释记录了为什么不按 `cacheType == 0` 判（显式下载 join 到运行中的视频预加载时 cacheType 是 10、受保护媒体是 1/2，都会被漏标） | 口径不同但都安全：`onDownloadComplete` 内部按 document id 匹配、未排队过的直接忽略，多送一次只是多一次查表 | **不落地**。官方写法更简洁但收益为零（省一次查表），改它等于重碰第 49 轮同一段热路径，回归风险大于收益；我方注释已把取舍理由写清，保留现状 |
| 我方 FileLoader 与上游的差异总量 | 官方 1974 行 / Nekogram 1985 行 / 我方 2171 行，19 个 hunk、约 233 行 | 差异集中在三类：可读改名（约 110 行，`renameLegacyInternalName` 整个方法 + 显式下载门控 + 两处探测循环）、AyuGram `AyuFileLocation` hook（约 10 行）、`getClosestVideoSizeWithSize` 的 `side > 160 → 1080` 本地 hack | 可读改名是我们主动分叉，合上游时这段必然冲突 | 结论：后续跟进上游 FileLoader 改动时，改名那 110 行要当作「本地保留块」单独处理，不能整文件覆盖上游版本 |

## 第 53 轮结论（可执行）

1. 可读命名能力是我方相对官方与 Nekogram 的**独有强项**，不是差距；下载改名方向后续只按用户反馈自查，不再排对标轮。
2. `onDownloadComplete` 门控差异属等价取舍，不落地；但记下：将来若有人把它改成官方写法，必须同时确认「显式下载 join 预加载、受保护媒体」两条路径仍会标记完成（这正是我方注释记录的坑）。
3. 我方 `FileLoader.java` 与上游只差 233 行，其中约 110 行是改名块，跟进上游时按块合并而不是整文件覆盖。

## 第 58 轮：会话列表滚动/绑定路径逐项对标（官方 master + Nekogram main）

取数：`https://gh-proxy.com/https://raw.githubusercontent.com/...`（本轮 github.com 与 raw.githubusercontent.com 直连仍不通，gh-proxy 可通）。对照文件：官方 `TelegramMessenger/Telegram-Android` master 的 `DialogsActivity.java`（14,656 行）、`Adapters/DialogsAdapter.java`（1,898 行）、`Cells/DialogCell.java`（6,623 行）；Nekogram `Nekogram/Nekogram` main 的同名文件（14,798 / 1,900 / 6,685 行）；我方对应 15,860 / 1,930 / 6,913 行。

| 对照项 | 对方做法与证据（仓库:文件:行） | 本项目现状 | 差距 | 是否落地 |
|---|---|---|---|---|
| 会话列表 diff 的空结果快路径 | 官方 `Adapters/DialogsAdapter.java:552-620` `updateList` 每次都以 `new ArrayList<>` 拷两份列表 + `updateItemList()` + `DiffUtil.calculateDiff`（Myers），`areContentsTheSame` 只比 `viewType`；Nekogram 同（与官方 19 hunk 全为 import/功能，无 diff 逻辑差异） | 我方 `Adapters/DialogsAdapter.java:564-575` + `:628-647`：`isSameLayout` 先做 O(n) 扫描（ids/顺序/viewType 全同即直接 `return`，不跑 Myers） | 我方领先（未读/日期/末条消息这类「id 不变」更新在对方每次都要付一次 Myers 与两份列表分配） | 不落地对方写法 |
| 滚动/惯性中暂缓 diff 分发 | 官方 `DialogsActivity.java` 全文 grep `getScrollState()`、`isFlinging`、`SCROLL_STATE_IDLE` 均 0 命中：`notifyDialogsUpdated` 直接 `updateList` + `dispatchUpdatesTo` | 我方 `DialogsActivity.java:527-533`（列表非 IDLE 时挂 `updateListWhenIdle = true`，settle 后由 `onScrollStateChanged` 补跑）、`:465-473`（36ms 内落手势就放弃本次 diff，改走 `updateDialogsOnNextDraw`） | 我方领先 | 不落地 |
| fling 期毛玻璃冻结 | 官方 `DialogsActivity.java` 无 fling 门控：`iBlur3SourceGlassFrosted` 只在 `!chatBlurEnabled() || 源为空` 时跳过，列表在惯性滚动时每帧重截图重模糊 | 我方 `DialogsActivity.java:1127-1167`：`isFlingingWithGlassFrozen()` 在 fling 期间冻结截图、settle 后恢复（`:520-536` 的 IDLE 回调 invalidate） | 我方领先（自定义能力，对方没有对应实现可抄） | 不落地 |
| 会话头像 TTL 圆点的取色 | 官方 `Cells/DialogCell.java:5165-5166`：`timerPaint.setColor(AndroidUtilities.getDominantColor(avatarImage.getBitmap()))`，位置在 onDraw 的 TTL 绘制段，每帧都会重算主导色（该函数内部要缩图并逐像素采样） | 我方 `Cells/DialogCell.java:5419-5427`：按 bitmap 身份缓存 `timerDominantBitmap` / `timerDominantColor`，同一头像只算一次 | 我方领先（对方正是我们第 56 轮排查时定性为「每帧取色」的那类写法） | 不落地 |
| RecyclerView 基本设置与编辑态动画器切换 | 官方 `DialogsActivity.java:480` / `:489`，Nekogram `:490` / `:499`：进编辑态 `setItemAnimator(dialogsItemAnimator)`、退出 `setItemAnimator(null)`；三方均未用 `setItemViewCacheSize` / `setHasFixedSize` / `setHasStableIds` | 我方 `DialogsActivity.java:520` / `:536` 同构；`DialogsAdapter.java:166` 只有一行注释掉的 `setHasStableIds(true)` | 无差距 | 不落地 |
| 会话列表媒体预览开关 | Nekogram `Cells/DialogCell.java:5822`：`if (message == null \|\| !NekoConfig.mediaPreview)` 时才走纯文本预览分支 | 我方 `Cells/DialogCell.java:6040`：`if (!NekoConfig.mediaPreview.Bool())`，同能力、默认同样开启 | 无差距（此前担心对方有而我们缺，实测两边都有） | 不落地 |

## 第 58 轮结论（可执行）

1. **会话列表这条轴对方已没有可抄项**：diff 快路径、滚动中挂起下发、fling 期冻结毛玻璃、TTL 圆点取色缓存四项我方都领先，动画器设置与预览开关两项同构。后续对标轮不再把会话列表当主攻方向，避免重复核查。
2. 对方在这条轴上唯一「更重」的地方是 Nekogram 的每 bind 额外成本：`AvatarSpan` 每行构造与 `setDialogId`（`DialogCell.java:216-217`、`:787-788`、`:1874`、`:3060-3073`）以及 `MessageFilterHelper.checkBlockedEntities` 参与 `addTextStyleRuns`（`:1980`、`:6116`），属功能带来的开销，**不引入**。
3. 下一步对标轴改为两条尚未比过的线：①消息列表 `ChatMessageCell` 的 bind 与复用（含 `updateText`、`onMeasure` 缓存）；②设置页组织与默认值（重点看对方把哪些性能相关开关默认关掉）。卡顿轮在此之前先补一次真机 `dumpsys gfxinfo` / `Profile GPU` 采样，因为代码侧已查不出对方领先项，需要真实帧数据定位下一处热点。
