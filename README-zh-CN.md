# Smart Island 简体中文版（SmartIsland-zh-CN）

这是 [agupta07505/SmartIsland](https://github.com/agupta07505/SmartIsland) 的简体中文本地化分支，
基于上游 **v7.6.0**（tag `v7.6.0`，commit `149efd1`）。

上游原版的 `values-zh-rCN/strings.xml` 是机器翻译，错误较多（例如 Tap→「磁带」、
Stopwatch→「停止监视」、Shizuku→「静音」、collapsed→「崩溃的」、portrait/landscape→「图像/景观」）。
本分支把界面文案重译了一遍，并补上了 Kotlin 代码里硬编码的英文。

## 改动内容

### 1. 资源表重译（1056 条）
`app/src/main/res/values-zh-rCN/strings.xml` 全量重译，统一术语：

| 英文 | 原机翻 | 本分支 |
|---|---|---|
| Tap | 磁带 | 点按 |
| Swipe | 刷卡 / 刷号 | 滑动 |
| Stopwatch | 停止监视 | 秒表 |
| Shizuku | 静音 / 静静 | Shizuku |
| collapsed | 崩溃的 | 收起的 |
| camera cutout | 摄影机切开 / 剪切 | 摄像头挖孔 |
| notch | 标记 / Notch | 刘海 |
| portrait / landscape | 图像 / 景观 | 竖屏 / 横屏 |
| drop shadow | 丢弃阴影 | 投影 |
| Grant | 赠款 | 授予 |
| Snappy | 抓图 | 轻快 |
| Glyph | 格莱弗 / 格氏 / 甘油 | 字形 |
| Utilities | 公用事业 | 实用工具 |
| Data Saver | 数据保存器 | 流量节省程序 |
| MB/s、KB/s | 甲基溴 / 克朗 | MB/s、KB/s |

同时删掉了原译文里凭空出现的括号字母标记（如「设置备份( R)」）。

### 2. Kotlin 硬编码文案提取为资源（486 条 + 70 条）
上游有不少界面文案直接写在代码里（`"Plugged in"`、`"Quick presets"` 等），
不走资源表，所以只改 `strings.xml` 翻译不到。本分支把这些字面量提取成
`stringResource(R.string.xx_xxx)`，并补上中文翻译。

改造涉及 64 个文件，主要包括：
- `model/IslandEvent.kt` — 事件分组标题与 32 个事件的长/短标签
- `ui/sections/GestureGuide.kt` — 手势说明页与新手引导
- `ui/expanded/*` — 展开卡片的各类状态文案
- `ui/IdleWidgets.kt` — 闲置小组件
- `ui/sections/*` — 权限、关于、通知历史、主题配色、字体、计时、位置等设置页

### 3. 结构性改动说明
- `IslandEvent` 枚举新增 `labelRes` / `shortRes` / `groupRes` 字段（资源 ID）。
  原来的 `id` 与 `group` 字段**保持英文不变**——它们用于持久化 key
  `event.<group>.<id>`，翻译会导致老用户的开关设置丢失。
- `LabRotation` / `LabIdle` / `LabPill` / `OrientationTab` / `IslandFontOption`
  同样改为存资源 ID，UI 层用 `stringResource(...)` 取值。
- 日志 tag、调试标签、多语言语音关键词表（`PAUSE_WORDS` 等）、日期格式串、
  命令行、品牌名（GitHub / Shizuku / Open-Meteo）**保持原文**。


## 字符串资源命名规范

见 [`docs/STRING_RESOURCE_CONVENTION.md`](docs/STRING_RESOURCE_CONVENTION.md)。
新增或本地化文案时按该规范命名，避免再出现 `u_001` 这类无语义编号。

本分支包含：中文本地化 + 布局预设的屏宽自适应。


### 4. 布局预设按屏幕宽度自适应
上游所有布局预设的宽度都是写死的 dp（居中挖孔 112、宽岛 150、iPhone 刘海 175、角落 105），
换个屏幕宽度观感就不一致。改为按屏幕宽度换算（`ui/sections/PresetGeometry.kt`）：

| 预设 | 原值 | 现在 |
|---|---|---|
| 居中挖孔 | 112f | 屏宽 × 27.3% |
| 宽岛 | 150f | 屏宽 × 36.5% |
| 左/右上角 | 105f | 屏宽 × 25.5% |
| iPhone 刘海 | 175f | 屏宽 × 42.6% |

比例以 411 dp 为基准（最常见的竖屏逻辑宽度），因此基准机型上算出的值与原来完全一致，
观感不变；窄屏与宽屏才看得出差别。结果会夹进设置项允许的宽度范围（76–180 dp）。

顺带修掉角落预设偏移的一个问题：原来是「屏宽/2 − 40 dp」的固定边距，而 xOffset 的上限是
140 dp，360 dp 以上的机型一律顶到上限，等于完全没适配。现在优先让药丸真正贴到屏幕边缘
（偏移 = 屏宽/2 − 药丸宽/2），超上限才退回边距方案。

## 构建

```bash
./gradlew :app:assembleRelease
```

构建产物在 `app/build/outputs/apk/release/`。release 构建开启 R8 与资源压缩，
未被引用的字符串资源会被剔除。

## 说明

- 本分支只做本地化，未改动任何功能逻辑。
- 上游采用 **GNU GPL v3** 许可，本分支同样遵循。
- 原始作者：Animesh Gupta — [github.com/agupta07505](https://github.com/agupta07505)
- 本分支由 [SurplusFate](https://github.com/SurplusFate) 维护。
