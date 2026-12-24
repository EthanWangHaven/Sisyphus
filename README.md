<p align="center">
  <img src="app/src/main/res/ic_launcher.svg" width="120" height="120" alt="Sisyphus App Icon"/>
</p>

# Sisyphus / Lumi

一款个人生活管理 Android 应用：把待办、笔记、瞬间、专注、运动、习惯、音乐和期待收进一套更克制、更完整的 iOS 风格界面里。项目使用 Kotlin + Jetpack Compose 构建，采用本地优先的数据设计，并保留可选的 GitHub 音乐上传能力。

## 本次重构方向

这不是一次只换配色的改版，而是对信息架构、功能入口、组件语言和页面动效的一次整体整理：

- **五个一级分区**，按使用场景而不是旧页面堆叠来组织：
  - **今日**：今天要做什么
  - **记录**：笔记与瞬间
  - **专注**：计时、统计与互动场景
  - **健康**：运动与习惯
  - **更多**：音乐、期待与偏好设置
- **视觉系统**：冷白 / 夜空氛围背景、半透明玻璃卡片、连续圆角（squircle）、细描边和镜面高光；浅色与深色主题分别调校。
- **液态玻璃**：底部导航栏和部分浮层使用真实背景模糊、边缘折射与色彩边缘；API 33+ 支持 AGSL 液态折射，低版本自动回退到兼容实现。
- **系统栏沉浸**：内容延伸到状态栏与手势导航栏下方，背景与图标明暗随主题同步；修复了 Activity 重建后系统栏 inset 回退的问题。
- **动效原则**：按压快速收敛、松开轻回弹；页面/分段控件使用错峰淡入与短距离上浮；大面板切换沉稳、小控件反馈轻快；避免夸张果冻感。
- **单 Activity 导航**：一级 Tab 使用柔和上浮淡入，二级页面使用接近 iOS 的横向推入/返回；语言切换与深色模式重建后保持布局稳定。

## 功能地图

### 今日

- 问候语、日期周历、实时天气与未来几小时天气。
- 进度环 Hero 卡：今日完成数、总数、鼓励标签一目了然。
- 待办列表：搜索、完成切换、优先级、编辑与删除。
- 空态按钮与右下角 FAB 都直接打开新建待办，不再把用户绕到其他页面。

### 记录

- **笔记 / 回忆** 分段工作台。
- 笔记：搜索、标签筛选、瀑布流卡片、新建与编辑、图片插入、自动保存。
- 瞬间：时间线、图片与位置记录、沉浸式详情页、编辑与预览。
- 原「备忘录」入口收敛为「记录」，避免笔记和瞬间两个相似入口分散在底部导航。

### 专注

- 工作、阅读、学习、运动、冥想等预设分类，支持自定义分类与增删。
- 全局计时会话：开始、暂停、继续、完成、放弃；后台继续计时并支持通知栏遥控。
- 专注统计与专注小票打印。
- 赛博撸宠、赛博吸烟等 3D 互动场景；计时与详情页联动。

### 健康

- **概览 / 统计 / 习惯** 三个工作台分段。
- 运动：月历、当日记录、记录锻炼、时长/强度、周/月/年统计与分类占比。
- 习惯：每日打卡、连续天数、月历视图、软删除与自定义习惯。
- 把运动和习惯放在同一个「健康」分区，减少底部导航的层级数量。

### 更多

- 音乐：治愈歌单 Hero 卡、曲库播放、进度、循环、睡眠定时、同步与上传。
- 期待：值得等待的日期卡片与编辑器。
- 设置：浅色/深色/跟随系统、字体粗细、字体大小、应用语言、作者链接、版本信息。

### 音乐权限与上传

- Android 13+ 的通知权限改为**首次播放/切换播放时询问**，打开音乐页不会自动弹出权限框。
- 音乐上传支持网易云歌曲解析或本地文件上传，歌词与封面自动补全，通过 GitHub Contents API 提交到个人网站仓库。

## 技术栈

- **语言**：Kotlin 2.0.21
- **UI**：Jetpack Compose + Material 3 + 自定义玻璃组件
- **架构**：MVVM + Hilt
- **本地存储**：Room + DataStore Preferences + SharedPreferences（语言/主题同步镜像）
- **导航**：Navigation Compose
- **3D 渲染**：SceneView 2.3.0（Google Filament）
- **网络**：Open-Meteo 天气、音乐上传与歌词/封面接口
- **后端**：Python FastAPI（`backend/`）
- **构建**：Android Gradle Plugin 8.7.3，compileSdk / targetSdk 35，minSdk 26

## 项目结构

```text
Sisyphus/
├── app/
│   └── src/
│       ├── main/java/cn/wangce/lumi/
│       │   ├── ui/
│       │   │   ├── tasks/      # 今日：仪表盘、天气、待办
│       │   │   ├── journal/    # 记录：笔记与瞬间工作台
│       │   │   ├── notes/      # 笔记编辑与管理
│       │   │   ├── moments/    # 瞬间时间线与详情
│       │   │   ├── focus/      # 专注、统计、打印、赛博撸宠/吸烟
│       │   │   ├── health/     # 运动 + 习惯工作台
│       │   │   ├── workout/    # 运动记录与统计
│       │   │   ├── habits/     # 习惯打卡
│       │   │   ├── more/       # 更多：音乐/期待/设置入口
│       │   │   ├── music/      # 音乐播放与曲库
│       │   │   ├── expects/    # 期待卡片
│       │   │   ├── settings/   # 外观、字体、语言
│       │   │   └── components/ # 氛围背景、玻璃卡片、液态玻璃、按钮、分段控件等
│       │   ├── data/           # Room 数据库、DataStore、设置存储
│       │   ├── music/          # 全局播放器、通知服务、上传器
│       │   ├── navigation/     # 路由与转场
│       │   └── di/             # Hilt 模块
│       └── test/               # JVM 单元测试
├── backend/                    # Python FastAPI 后端
├── build-counter.properties    # 自动构建编号与版本号来源
└── build.gradle.kts
```

## 本地构建与测试

准备 JDK 17 和 Android SDK 35，并确保 `local.properties` 指向本机 SDK：

```properties
sdk.dir=/path/to/Android/Sdk
```

执行完整检查与调试包：

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

构建 Release：

```bash
./gradlew assembleRelease
```

产物位置：

```text
app/build/outputs/apk/debug/Sisyphus-<versionName>-debug.apk
app/build/outputs/apk/release/Sisyphus-<versionName>.apk
```

版本号由 `build-counter.properties` 自增生成：每次执行 `assemble*` / `bundle*` 时构建编号 +1，patch 每满 100 进位到 minor。发布前请确认 `build-counter.properties` 与最终 APK 文件名一致。

## Release 签名

`app/build.gradle.kts` 会读取项目根目录的 `keystore.properties`。该文件和密钥文件已被 `.gitignore` 排除，不应提交到仓库：

```properties
storeFile=/absolute/path/to/sisyphus-release.jks
storePassword=your-store-password
keyAlias=your-key-alias
keyPassword=your-key-password
```

存在有效的 `keystore.properties` 时，Release 构建会自动签名；否则会生成未签名包。发布 APK 前请用 `apksigner verify --print-certs` 确认签名信息。

> 如果更换或无法取得旧版签名密钥，新 APK 不能覆盖安装旧签名版本，需要先卸载旧版本再安装；后续版本请固定使用同一份发布密钥。

## 音乐上传 Token 配置

音乐上传通过 GitHub Contents API 把音源和歌单提交到个人网站仓库，需要一个有 `repo` 权限的 GitHub Personal Access Token。

> **安全提示**：Token 绝不应硬编码在源码中。项目通过 Gradle 属性读取并注入 `BuildConfig.GH_TOKEN`，不要把真实 token 提交到 Git。

1. 在 GitHub Settings → Developer settings → Personal access tokens 创建 classic token，勾选 `repo` 权限。
2. 在项目根目录的 `gradle.properties` 或 `~/.gradle/gradle.properties` 中添加：

   ```properties
   GH_TOKEN=ghp_你的实际token
   ```

3. 确认 `gradle.properties` 已包含在 `.gitignore` 中。
4. 构建安装后进入音乐页，使用添加/上传功能验证；未配置 token 时会明确提示，不会静默失败。

## 质量验证

当前改动包含：

- JVM 单元测试：`HabitsLogicTest`，覆盖今天已打卡、连续打卡、断签和空历史场景。
- `./gradlew testDebugUnitTest lintDebug`：测试通过、Lint 0 error。
- Debug APK 真机/模拟器回归：首页仪表盘、直接新建待办、笔记与瞬间、运动与习惯、专注开始/运行、音乐首次播放权限、更多入口、浅色/深色主题、语言切换重建后系统栏与布局保持正常。