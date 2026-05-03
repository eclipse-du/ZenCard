# ZenCard Android App - 开发任务清单

## 阶段一：规划
- [x] 研究 PikeBrainHouse 参考项目架构
- [x] 确认需求与设计规范
- [x] 生成 App 图标
- [x] 编写实现计划
- [x] 用户审批实现计划

## 阶段二：项目基础
- [x] 创建 Android 项目骨架 (Gradle, package)
- [x] 配置 Room DB + KSP + Navigation Compose
- [x] 实现设计系统 (Color, Typography, Neumorphic Theme)
- [x] 实现 Day/Night 主题切换

## 阶段三：数据层
- [x] Card Entity + DAO + Repository
- [x] Tag 管理 (动态标签)
- [x] 遗忘曲线概率算法
- [x] CSV 导入解析器 (分隔符 `/`)

## 阶段四：核心界面
- [x] Deck Flow 首页 (单卡展示 + 标签筛选)
- [x] 卡片翻转动画 (3D Y轴旋转)
- [x] 智能手势系统: 左滑删除 / 右滑隐藏 / 上滑跳过
- [x] 动态 3 图标交互底座高亮设计
- [x] B 面静态首尾部 + 中间区域滚动边界触底滑动
- [x] 40秒无操作自动跳转机制 (10秒提醒+30秒进度+PPT溶解动效)
- [x] 翻转后 Again / Edit 按钮
- [x] 收藏心形按钮

## 阶段五：管理界面
- [x] Library Hub 主页 (2x2 网格)
- [x] Favorites 收藏列表 (带标签筛选)
- [x] Trash 回收站 (7天自动清理 + 恢复)
- [x] All Cards 全部词条列表 (搜索 + 编辑)
- [x] Card Detail/Edit 弹出模态框
- [x] CSV Import 导入页面

## 阶段六：验证与收尾
- [x] 编译构建验证 ✅ BUILD SUCCESSFUL
- [x] 编写 walkthrough 文档
- [x] 将 plan + walkthrough 复制到项目 docs/ 文件夹

## 阶段七：Details 面板与重构
- [x] 废弃 A 面 `MAX_FRONT_LENGTH` 15 字限制
- [x] DeckFlowScreen B 面移除翻页，Edit 改为 Details 触发按钮
- [x] 新增 `CardDetailSheet` 全屏模态框与继承倒计时逻辑
- [x] 提升 Database Version 销毁旧数据读入 `theories.csv`
