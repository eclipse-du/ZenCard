# ZenCard 禅意知识闪卡 - Android App

![ZenCard Icon](./app/src/main/res/mipmap-xxxhdpi/ic_launcher.png)

ZenCard 是一款基于 [Jetpack Compose](https://developer.android.com/jetpack/compose) 构建的单机知识管理与背诵 Android 应用。它采用了优雅的**新拟态（Neumorphism）**设计风格，并结合**艾宾浩斯遗忘曲线（Ebbinghaus Forgetting Curve）**智能调度算法，为你提供极简沉浸的记忆体验。

## ✨ 核心特性

- **新拟态沉浸设计（Neumorphic UI）**：精心调校的阴影与高光，结合 MutedCoral（珊瑚红）、WarmGold（暖金色）、Sage（低饱和绿）以及 Oatmeal（燕麦白）色系，提供护眼、有质感的全屏单卡片沉浸交互。
- **智能遗忘曲线算法**：借鉴艾宾浩斯遗忘原理，以 `P = 1 - e^(-t/τ)` 概率函数计算卡片复习权重。每次选择“认识”或“不认识”，系统会自动调整该词条下一次出现的几率（τ值衰减），越久未见或记错的卡片，越容易被抽中。
- **高级手势引擎（Swipe UX）**：
  - **👉 左侧短扫（🗑️删除）**：将当前卡片移入回收站
  - **👈 右侧短扫（💤隐藏7天）**：暂时停止推送该概念
  - **👆 纵向短扫（»跳过本卡）**：无视记忆进度直接跳过
  - *交互细节*：底层固定三图标，滑动时只有位移最大的一侧会被染色/放大激活，并触发背景泛光效果，拒绝斜角误触。B 面采用静态页眉页脚与核心区域分离设计，在查看超长答案滚动时，手指在边缘依旧可以触发上滑跳过。
- **40秒防发呆自动播放**：
  - 无任何触摸操作 10 秒后，底部出现 MutedCoral 色进度条提醒您。
  - 进度条再走 30 秒（总计 40 秒空闲）后，当前卡片会触发 PPT 般丝滑的溶解（缩小+淡出）动效，自动进入下一张，助你维持心流节奏。
- **强大的卡组管理（Library Hub）**：
  - 支持 CSV 纯文本文件（以 `/` 分隔）一键导入外部词库。
  - 动态标签搜索，收藏喜欢/难点卡片，7天自动清理回收站机制。
- **极致的动画效果**：基于真 3D 构建的 Y轴/Z轴 卡片翻转效果。

## 🛠️ 技术栈与架构

本项目采用最新的现代 Android 技术栈进行重构与开发：

*   **UI层**: Jetpack Compose (Material 3)
*   **架构**: MVVM (Model-View-ViewModel) + StateFlow 单向数据流 (UDF)
*   **本地数据库**: Room Database + KSP
*   **动画框架**: Compose Animation APIs (`animateFloatAsState`, `tween`, 3D `graphicsLayer`)
*   **依赖管理**: Kotlin DSL (`build.gradle.kts`)
*   **手势检测**: `pointerInput` (`detectDragGestures`)

项目主要分为两端：
1. **Flow 端 (`DeckFlowScreen`)**: 主体抽卡界面，承载所有的 3D 翻面、抛掷逻辑、计时器与学习调度算法。
2. **Hub 端 (`LibraryHubScreen`, `CardListScreen`)**: 知识库管理端，承载 CSV 导入、CRUD 操作以及垃圾桶/收藏夹。

## 📝 内部结构说明

请查阅 `docs/` 目录下的系统生成文档以获取完整设计与实施路径：
*   [`docs/implementation_plan_zh.md`](./docs/implementation_plan_zh.md) : 架构与组件实施计划
*   [`docs/task_zh.md`](./docs/task_zh.md) : 功能点任务列表打卡追踪
*   [`docs/walkthrough_zh.md`](./docs/walkthrough_zh.md) : 代码实现总结与细节拆解

---
*Built with ❤️ via AI Pair Programming.*
