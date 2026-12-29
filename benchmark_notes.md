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
