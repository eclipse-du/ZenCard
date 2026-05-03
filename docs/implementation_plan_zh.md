# ZenCard 知识闪卡 Android App 实现计划

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**语言规则：** 本计划以中文编写。

**目标：** 构建一个极简风格的知识闪卡 Android App，采用 Neumorphic Zen 设计语言，核心交互为单卡翻转 + 左/右滑操作，搭配基于遗忘曲线的智能复现算法。

**架构：** MVVM + Single Activity + Navigation Compose。数据层使用 Room Database 持久化卡片、标签和操作记录。UI 使用 Jetpack Compose + Material3，自定义 Neumorphic 主题。参照 [PikeBrainHouse](file:///d:/du/code/ai_generated/PikeBrainHouse) 项目架构。

**技术栈：** Kotlin 1.9.22, Jetpack Compose, Material3, Room DB + KSP, Navigation Compose, DataStore, Gson

---

## 设计参考

以下为 Stitch 设计稿截图（7张）：

````carousel
![01 Deck Flow 首页 - 单卡展示](C:\Users\adooa\.gemini\antigravity\brain\8baa076e-7811-45ce-8dac-c8c579ebda3d\prd_01_deck_flow.png)
<!-- slide -->
![02 Card Edit 编辑模态框](C:\Users\adooa\.gemini\antigravity\brain\8baa076e-7811-45ce-8dac-c8c579ebda3d\prd_02_card_edit.png)
<!-- slide -->
![03 Library Hub 管理中心](C:\Users\adooa\.gemini\antigravity\brain\8baa076e-7811-45ce-8dac-c8c579ebda3d\prd_03_library_hub.png)
<!-- slide -->
![04 CSV Import 导入页面](C:\Users\adooa\.gemini\antigravity\brain\8baa076e-7811-45ce-8dac-c8c579ebda3d\prd_04_csv_import.png)
<!-- slide -->
![05 Trash Bin 回收站](C:\Users\adooa\.gemini\antigravity\brain\8baa076e-7811-45ce-8dac-c8c579ebda3d\prd_05_trash_bin.png)
<!-- slide -->
![06 Card Answer 翻转后答案面](C:\Users\adooa\.gemini\antigravity\brain\8baa076e-7811-45ce-8dac-c8c579ebda3d\prd_06_card_answer.png)
<!-- slide -->
![07 All Cards 全部词条列表](C:\Users\adooa\.gemini\antigravity\brain\8baa076e-7811-45ce-8dac-c8c579ebda3d\prd_07_all_cards.png)
````

**App 图标：**

![ZenCard App Icon](C:\Users\adooa\.gemini\antigravity\brain\8baa076e-7811-45ce-8dac-c8c579ebda3d\zencard_app_icon_1772038586052.png)

---

## 核心业务规则

| 规则 | 说明 |
|------|------|
| A面字数限制 | ≤ 15 个字符（中英文均算1字符） |
| B面字数限制 | ≤ 200 个字符 |
| 左滑操作 | 移入回收站（软删除），7天后自动永久删除 |
| 右滑操作 | 隐藏 7 天（含收藏卡片），到期后重新进入卡池 |
| 点击翻转 | 3D Y轴旋转展示答案面，记录本次翻看时间 |
| Again 按钮 | 缩短遗忘衰减常数 τ，使其更快重现 |
| 收藏按钮 | 心形按钮切换收藏状态，收藏卡自动显示（但仍可被右滑隐藏） |
| CSV 格式 | `A面/B面/标签1,标签2,标签3`（`/` 分列，`,` 分标签） |
| 标签筛选 | 首页左上角全局/标签切换，仅在选中标签的卡池中轮转 |
| 卡片排序 | 基于遗忘曲线指数衰减概率：`P = 1 - e^(-t/τ)`，其中 `t` = 距上次翻看时间 |

---

## 遗忘曲线算法设计

```kotlin
/**
 * 指数衰减概率模型
 * - τ (tau): 衰减常数（秒），初始值 86400（1天）
 * - 每次 "Again" 操作：τ *= 0.5（加速重现）
 * - 每次正常翻看（未点Again）：τ *= 1.5（减缓重现）
 * - t: 距上次翻看的时间（秒）
 * - P = 1 - e^(-t/τ)
 * 
 * 选卡逻辑：
 * 1. 过滤掉已删除、已隐藏（右滑未到期）的卡片
 * 2. 如有标签筛选，仅保留匹配标签的卡片
 * 3. 计算每张卡的 P 值
 * 4. 按 P 值加权随机选取下一张（P 越高越容易被选中）
 * 5. 从未翻看过的卡片 P = 1.0（最高优先）
 */
fun calculateProbability(lastSeenMs: Long, tauSeconds: Double): Double {
    val elapsedSeconds = (System.currentTimeMillis() - lastSeenMs) / 1000.0
    return 1.0 - Math.exp(-elapsedSeconds / tauSeconds)
}
```

---

## 提议的更改

### 组件 1：项目骨架与构建配置

#### [NEW] [build.gradle.kts](file:///d:/du/code/ai_generated/ZenCard/build.gradle.kts)
- 根项目 Gradle 配置，与 PikeBrainHouse 一致
- AGP 8.2.2, Kotlin 1.9.22, KSP 1.9.22-1.0.17

#### [NEW] [settings.gradle.kts](file:///d:/du/code/ai_generated/ZenCard/settings.gradle.kts)
- 包含阿里云 Maven 镜像源

#### [NEW] [app/build.gradle.kts](file:///d:/du/code/ai_generated/ZenCard/app/build.gradle.kts)
- `namespace = "com.zencard.app"`
- compileSdk 34, minSdk 24, targetSdk 34
- 依赖：Compose UI, Material3, Navigation Compose, Room + KSP, DataStore, Gson

#### [NEW] [gradle.properties](file:///d:/du/code/ai_generated/ZenCard/gradle.properties)
#### [NEW] [gradlew.bat](file:///d:/du/code/ai_generated/ZenCard/gradlew.bat)
#### [NEW] [gradle/wrapper/](file:///d:/du/code/ai_generated/ZenCard/gradle/wrapper/)

> 直接从 PikeBrainHouse 复制 Gradle Wrapper 文件。

---

### 组件 2：数据层 (Room DB)

包路径：`com.zencard.app.data`

#### [NEW] [CardEntity.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/data/CardEntity.kt)

```kotlin
@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val front: String,           // A面，≤15字符
    val back: String,            // B面，≤200字符
    val tags: String,            // 逗号分隔的标签，如 "语言,哲学"
    val isFavorite: Boolean = false,
    val isDeleted: Boolean = false,       // 软删除（回收站）
    val deletedAt: Long? = null,          // 删除时间戳
    val isHidden: Boolean = false,        // 右滑隐藏
    val hiddenUntil: Long? = null,        // 隐藏到期时间
    val lastSeenAt: Long? = null,         // 上次翻看时间
    val tauSeconds: Double = 86400.0,     // 遗忘衰减常数（初始1天）
    val createdAt: Long = System.currentTimeMillis()
)
```

#### [NEW] [CardDao.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/data/CardDao.kt)

核心查询：
- `getActiveCards()` — 过滤已删除、未到期隐藏的卡片
- `getActiveCardsByTag(tag)` — 按标签筛选活跃卡片
- `getFavoriteCards()` / `getFavoriteCardsByTag(tag)`
- `getDeletedCards()` — 回收站卡片
- `getAllCards()` / `getAllCardsByTag(tag)`
- `getAllTags()` — 提取所有唯一标签
- `insertCards(cards)` / `updateCard(card)` / `deleteCard(id)`
- `permanentlyDeleteExpired(cutoffTime)` — 清理7天过期的已删除卡片

#### [NEW] [AppDatabase.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/data/AppDatabase.kt)

Room Database，单例模式，与 PikeBrainHouse 模式一致。

#### [NEW] [CardRepository.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/data/CardRepository.kt)

Repository 层封装 DAO 操作 + 遗忘曲线选卡逻辑：
- `getNextCard(tagFilter)` — 基于概率加权选卡
- `flipCard(cardId)` — 更新 lastSeenAt，τ *= 1.5
- `againCard(cardId)` — 更新 lastSeenAt，τ *= 0.5
- `swipeLeft(cardId)` — 标记软删除 + 记录删除时间
- `swipeRight(cardId)` — 设置 hiddenUntil = now + 7天
- `toggleFavorite(cardId)`
- `importCsv(content)` — 解析 `/` 分隔的 CSV
- `cleanupExpiredTrash()` — 删除超过7天的回收站卡片
- `restoreCard(cardId)` — 从回收站恢复

#### [NEW] [CsvParser.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/data/CsvParser.kt)

```kotlin
data class CsvParseResult(
    val success: List<CardEntity>,
    val errors: List<Pair<Int, String>>  // 行号 + 错误原因
)

fun parseCsv(content: String): CsvParseResult {
    // 每行按 "/" 分割为 3 列：front / back / tags
    // 验证：front ≤ 15 字符，back ≤ 200 字符
    // 失败行记录错误，不影响其他行
}
```

---

### 组件 3：设计系统与主题

包路径：`com.zencard.app.ui.theme`

#### [NEW] [Color.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/ui/theme/Color.kt)

```kotlin
// Neumorphic Zen 色板
val Sage = Color(0xFF7C9082)         // 主色
val Oatmeal = Color(0xFFF2F0E9)      // 背景
val Clay = Color(0xFFF9F8F4)         // 卡面/模态
val SurfaceDark = Color(0xFFE8E6DE)  // 按压态
val Charcoal = Color(0xFF4A4843)     // 主文字
val Stone = Color(0xFF9C9A93)        // 辅助文字
val WarmGold = Color(0xFFD4A373)     // 收藏
val MutedCoral = Color(0xFFD48C8C)   // 删除/Again
// Dark Mode
val DarkSlate = Color(0xFF2C2C2C)
val DarkSurface = Color(0xFF3A3A3A)
```

#### [NEW] [Type.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/ui/theme/Type.kt)

- Heading: Nunito, 700, 28sp（Google Fonts）
- Body: Quicksand, 500, 18sp
- Small: Quicksand, 600, 13sp
- Button: Nunito, 700, 16sp

#### [NEW] [Theme.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/ui/theme/Theme.kt)

- Light / Dark color scheme 切换
- 自定义 Neumorphic 阴影 Modifier 扩展函数：
  - `Modifier.neumorphicRaised()` — 凸起效果
  - `Modifier.neumorphicPressed()` — 凹陷效果
- 统一圆角：卡片 32dp，按钮 16dp

---

### 组件 4：ViewModel

包路径：`com.zencard.app.ui`

#### [NEW] [ZenCardViewModel.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/ui/ZenCardViewModel.kt)

核心状态管理：
```kotlin
data class DeckFlowState(
    val currentCard: CardEntity? = null,
    val isFlipped: Boolean = false,
    val selectedTag: String? = null,    // null = ALL
    val allTags: List<String> = emptyList(),
    val isEmpty: Boolean = false
)
```

暴露方法：
- `loadNextCard()` / `flipCard()` / `againCard()`
- `swipeLeft()` / `swipeRight()` / `toggleFavorite()`
- `setTagFilter(tag)` / `clearTagFilter()`

#### [NEW] [LibraryViewModel.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/ui/LibraryViewModel.kt)

管理列表页状态（收藏、回收站、全部词条）：
- 搜索/筛选功能
- 增删改单条词条
- CSV 导入

#### [NEW] [ThemeViewModel.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/ui/ThemeViewModel.kt)

Day/Night 主题状态，使用 DataStore 持久化。

---

### 组件 5：UI 页面

包路径：`com.zencard.app.ui.screens`

#### [NEW] [DeckFlowScreen.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/ui/screens/DeckFlowScreen.kt)

**首页 - 单卡展示**

布局：
- 顶部 64dp：左侧 "ALL ∨" 标签下拉 / 右侧汉堡菜单按钮
- 中央：单张闪卡 (300x420dp)，Neumorphic raised 风格
- 卡片底部：心形收藏按钮 + "Last seen: X ago" 文字

交互：
- **点击卡片** → 3D Y轴翻转动画（`graphicsLayer { rotationY }`），显示 B 面答案
- **翻转后** → 卡片下方出现两个按钮："↻ Again" (Coral) 和 "✎ Edit" (Sage)
- **左滑** → 卡片逆时针微旋(-5°) + Coral 背景脉冲，释放后飞出
- **右滑** → 卡片顺时针微旋(5°) + Gold 背景脉冲，释放后飞出
- **空状态** → 虚线边框卡片 + "All clear. Add a thought?"

关键 Compose API：
- `Modifier.pointerInput()` + `detectDragGestures` 处理滑动
- `animateFloatAsState` 处理翻转/飞出动画
- `graphicsLayer { rotationY, translationX }` 处理 3D 变换

#### [NEW] [CardEditSheet.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/ui/screens/CardEditSheet.kt)

**编辑/新增卡片模态框**

- 底部弹出 Sheet（ModalBottomSheet），覆盖 90% 屏幕
- Front Side 输入框 + `12/15` 字数计数器
- Back Side 输入框 + 字数计数器
- 标签区域：已有标签 Chip + "+" 新增按钮（支持自由输入新标签）
- "SAVE THOUGHT" 按钮 + "CANCEL" 文字按钮

#### [NEW] [LibraryHubScreen.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/ui/screens/LibraryHubScreen.kt)

**管理中心 - 2x2 网格**

- Header: 返回箭头 + "Library"
- 四个 Neumorphic 方块 (160dp)：
  - ⭐ Favorites (N Cards)
  - 🗑 Trash (Clears in 7d)
  - 🃏 All Cards (N Total)
  - ☁ Import (.CSV File)
- 底部：`➕ Add New Entry` 大按钮（替代原 Create New Deck）
- 最底部：Day / Night 主题切换 toggle

#### [NEW] [CardListScreen.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/ui/screens/CardListScreen.kt)

**通用词条列表**（Favorites、All Cards 共用，通过参数区分）

- Header: 返回 + 标题（"Favorites" / "The Ledger"）
- 搜索框："Find a thought..."
- 标签筛选栏（横向滚动 Chip 列表）
- 词条列表：每行显示 Front + Back 预览 + 标签 pills + 编辑图标
- 点击任意词条 → 打开该词条的闪卡视图（复用 DeckFlow 的卡片 UI）
- 右下角 FAB "+" 新增词条
- 总数统计："TOTAL CARDS: 52"

#### [NEW] [TrashScreen.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/ui/screens/TrashScreen.kt)

**回收站**

- Header: "The Bin" + "ITEMS AUTO-DELETE IN 7 DAYS"
- 列表：每行显示 Front + "Deleted Xd ago" + 恢复图标(↺)
- 底部："🗑 EMPTY BIN" 按钮（手动清空全部）
- 空状态："That's all the waste."

#### [NEW] [CsvImportScreen.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/ui/screens/CsvImportScreen.kt)

**CSV 批量导入**

- Header: "CSV Import" + "ADD BULK THOUGHTS"
- 虚线上传区 → 调用 `Intent.ACTION_OPEN_DOCUMENT` 选择 CSV 文件
- 格式说明："Format: Front / Back / Tag1,Tag2"
- 解析后预览列表：编号 + Front + Back 预览，失败行标红
- "✔ COMPLETE IMPORT" 底部按钮
- 导入成功后自动跳回 Deck Flow

---

### 组件 6：导航

#### [NEW] [MainActivity.kt](file:///d:/du/code/ai_generated/ZenCard/app/src/main/java/com/zencard/app/MainActivity.kt)

Single Activity + NavHost：
```
navHost routes:
  "deck_flow"      → DeckFlowScreen    (startDestination)
  "library"        → LibraryHubScreen
  "favorites"      → CardListScreen(mode=FAVORITES)
  "all_cards"      → CardListScreen(mode=ALL)
  "trash"          → TrashScreen
  "csv_import"     → CsvImportScreen
  "card_detail/{id}" → 单卡闪卡视图
```

---

### 组件 7：App 图标与资源

#### [NEW] App Icon
- 使用生成的 ZenCard 图标，放置到 `app/src/main/res/mipmap-*` 目录
- 配置 `AndroidManifest.xml` 的 `android:icon` 和 `android:roundIcon`

#### [NEW] [AndroidManifest.xml](file:///d:/du/code/ai_generated/ZenCard/app/src/main/AndroidManifest.xml)

#### [NEW] Google Fonts
- 下载 Nunito + Quicksand 字体文件到 `res/font/`
- 或通过 `@font-face` 方式引用（Compose Font API）

---

## 文件结构总览

```
ZenCard/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradle/wrapper/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── res/
│       │   ├── mipmap-*/     (App Icon)
│       │   ├── font/         (Nunito, Quicksand)
│       │   └── values/       (strings, themes)
│       └── java/com/zencard/app/
│           ├── MainActivity.kt
│           ├── data/
│           │   ├── CardEntity.kt
│           │   ├── CardDao.kt
│           │   ├── AppDatabase.kt
│           │   ├── CardRepository.kt
│           │   └── CsvParser.kt
│           └── ui/
│               ├── ZenCardViewModel.kt
│               ├── LibraryViewModel.kt
│               ├── ThemeViewModel.kt
│               ├── theme/
│               │   ├── Color.kt
│               │   ├── Type.kt
│               │   └── Theme.kt
│               └── screens/
│                   ├── DeckFlowScreen.kt
│                   ├── CardEditSheet.kt
│                   ├── LibraryHubScreen.kt
│                   ├── CardListScreen.kt
│                   ├── TrashScreen.kt
│                   └── CsvImportScreen.kt
├── docs/
│   └── plans/
│       └── 2026-02-26-zencard-android.md
└── prd/
    ├── soft_flow_mode_prd.html
    └── stitch_zen_focus_mode_prd/
```

---

## 验证计划

### 自动化验证

**Step 1: 编译构建**
```bash
cd d:\du\code\ai_generated\ZenCard
gradlew.bat assembleDebug
```
预期：BUILD SUCCESSFUL，生成 APK 到 `app/build/outputs/apk/debug/`

**Step 2: Lint 检查**
```bash
gradlew.bat lint
```
预期：无严重错误

### 手动验证（用户在设备/模拟器上测试）

> [!IMPORTANT]
> 由于此为 Android 原生应用，无法通过浏览器测试。需要用户在 Android 设备或模拟器上安装 APK 后手动验证。

**测试清单：**

| # | 测试项 | 操作步骤 | 预期结果 |
|---|--------|----------|----------|
| 1 | 空状态首页 | 安装后首次打开 App | 显示虚线卡片 "All clear. Add a thought?" |
| 2 | 新增词条 | Library → Add New Entry → 填写 A/B 面 + 标签 → Save | 返回首页显示该卡片 |
| 3 | A面字数限制 | 编辑时输入 16 个字符 | 计数器变红，无法保存 |
| 4 | 翻转卡片 | 点击卡片 | 3D 翻转动画，显示 B 面 + Again/Edit 按钮 |
| 5 | Again 操作 | 翻转后点 Again | 卡片消失，很快再次出现（τ 缩小） |
| 6 | Edit 操作 | 翻转后点 Edit | 弹出编辑模态框，预填当前内容 |
| 7 | 左滑删除 | 向左滑动卡片 | Coral 背景脉冲，卡片飞出，进入回收站 |
| 8 | 右滑隐藏 | 向右滑动卡片 | Gold 背景脉冲，卡片飞出，7天不再显示 |
| 9 | 收藏切换 | 点击心形按钮 | 心形变红/变灰，收藏状态切换 |
| 10 | 标签筛选 | 左上角 ALL → 选某标签 | 仅该标签的卡片出现 |
| 11 | CSV 导入 | Library → Import → 选 CSV 文件 | 预览列表，失败行标红提示 |
| 12 | 回收站恢复 | Trash → 点恢复图标 | 卡片恢复到卡池 |
| 13 | Day/Night 切换 | Library → Day/Night toggle | 主题切换，颜色变化 |
| 14 | 词条列表编辑 | All Cards → 点编辑图标 | 弹出编辑模态框 |
| 15 | 词条列表点击 | All Cards → 点击某词条 | 打开该词条的闪卡视图 |

---

## 执行建议

计划保存在 `docs/plans/2026-02-26-zencard-android.md`。两种执行方式：

**1. Subagent-Driven (当前会话)** — 每个 Task 由子 Agent 执行，任务间 Review

**2. Parallel Session (新会话)** — 在新会话中使用 executing-plans 批量执行

**推荐哪种方式？**
