# WordMemo 单词记忆 App

基于艾宾浩斯遗忘曲线的 Android 原生单词记忆应用，对应课程题目 **B4**。

## 技术栈

- 语言：Kotlin
- UI：Jetpack Compose + Material3（单 Activity + Navigation Compose）
- 架构：MVVM（Compose → ViewModel（StateFlow）→ Repository → Room）
- 持久化：Room 2.6.1
- 后台任务：WorkManager 2.9.0（每日学习提醒）
- 偏好存储：DataStore Preferences
- 异步：Kotlin 协程 + ViewModel
- 构建：Gradle 8.7 + AGP 8.5.0，compileSdk 35，minSdk 26

## 功能模块

| 模块 | 说明 |
|---|---|
| 首页 | 今日待复习数、可学新词、已掌握、每日目标；学习/测试入口；提醒开关 |
| 单词本 | 全部单词列表、搜索、状态标签，点击进入详情 |
| 单词详情 | 单词、音标、释义、例句及完整学习进度，可删除 |
| 学习 | 闪卡正反面翻转，四档评分（忘记/模糊/认识/简单）驱动艾宾浩斯算法 |
| 测试 | 英译中 / 中译英选择题，自动判分并给出正确率 |
| 统计 | 学习状态分布、近 14 天复习柱状图 |
| 词库导入 | 从 CSV 文件或粘贴文本导入，含格式校验与错误提示 |

## 运行步骤

### 方式一：Android Studio（推荐）

1. 打开 Android Studio，选择 `File → Open`，定位到本 `WordMemo` 目录。
2. 等待 Gradle 同步完成（首次会自动下载依赖）。
3. 选择设备，点击运行。

### 方式二：命令行构建

```powershell
# JAVA_HOME 指向 Android Studio 自带 JBR（JDK 17）
$env:JAVA_HOME = "D:\Android Studio\jbr"
# 构建 Debug APK
.\gradlew.bat assembleDebug
# 运行单元测试
.\gradlew.bat testDebugUnitTest
```

产物路径：`app\build\outputs\apk\debug\app-debug.apk`

### 方式三：安装到 MuMu 模拟器

```powershell
# 1. 启动 MuMu 实例（实例 index 为 0）
& "D:\Program Files\Netease\MuMu\nx_main\MuMuManager.exe" control -v 0 launch
# 2. 建立 adb 连接（MuMu 会返回 adb 端口，本机为 16384）
& "D:\Program Files\Netease\MuMu\nx_main\MuMuManager.exe" adb -v 0 -c connect
# 3. 安装 APK
& "E:\SDK\platform-tools\adb.exe" -s 127.0.0.1:16384 install -r .\app\build\outputs\apk\debug\app-debug.apk
# 4. 启动应用
& "E:\SDK\platform-tools\adb.exe" -s 127.0.0.1:16384 shell am start -n com.example.wordmemo/.MainActivity
```

## 词库导入 CSV 格式

```
word,phonetic,meaning,example
apple,/ˈæpl/,苹果,I like apples.
```

- 首行可为表头；含逗号的字段用双引号包裹，引号内 `""` 表示一个字面引号。
- 应用首次启动会自动写入内置的 30 个四级核心词。

## 目录结构

```
app/src/main/java/com/example/wordmemo/
├── core/algorithm/   # 艾宾浩斯调度算法（纯 Kotlin，可单测）
├── data/local/       # Room 实体、DAO、数据库
├── data/repository/  # 仓库与 DataStore 设置
├── work/             # WorkManager 通知
├── ui/               # 主题、导航、各屏幕、通用组件
├── di/               # 手动依赖注入容器与 ViewModel 工厂
└── util/             # CSV、时间工具
```
