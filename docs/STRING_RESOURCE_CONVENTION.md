# 字符串资源命名规范（Smart Island 中文本地化）

上游原有的 key 是历史遗留（`btn_ok`、`mode_music_player` 之类），不必强行改名。
本规范只约束**新增/本地化提取**的 key，避免继续产生 `u_001` 这类无语义编号。

## 一、命名前缀按「所属领域」分

| 前缀 | 领域 | 例子 |
|---|---|---|
| `wx_` | 天气 | `wx_rainy`、`wx_stat_humidity`、`wx_aqi_good` |
| `dnd_` | 勿扰模式 / 通知策略 | `dnd_bedtime`、`dnd_detail_priority_only` |
| `tr_` | 传输（下载/上传/备份/复制/删除/安装）与计时器 | `tr_downloading`、`tr_time_up` |
| `unlock_` | 解锁方式 | `unlock_fingerprint` |
| `ev_` | 事件（IslandEvent 的分组与标签） | `ev_grp_power`、`ev_001_short` |
| `preset_` | 布局预设 | `preset_center_hole` |
| `demo_` | 演示事件与演示页 | `demo_action_show`、`demo_wifi_status_connected` |
| `history_` | 通知历史 | `history_action_clear_search` |
| `land_` | 横屏设置 | `land_option_left` |
| `home_` | 首页 | `home_action_back` |
| `about_` | 关于页 | `about_link_github` |
| `perm_` | 权限页 | `perm_action_open` |
| `update_` | 更新与下载 | `update_action_check` |
| `service_` | 服务层提示（Toast 等） | `service_app_unavailable` |
| `idle_` | 闲置小组件 | `idle_widget_clock_title` |
| `gesture_` | 手势 | `gesture_1_tap_title` |
| `swipe_` | 滑动动作 | `swipe_action_dismiss_all_title` |
| `weather_cfg_` | 天气设置页 | `weather_cfg_refresh_title` |
| `net_cfg_` | 网速设置页 | `net_cfg_threshold_title` |

## 二、禁止无语义编号

`u_001`、`gg_042`、`rest_017` 这类**不允许**出现在最终代码里。
批量提取时可以用临时编号，但合并进 `strings.xml` 前必须改成有语义的 key。

例外：事件标签（`IslandEvent`）有 32 个 × 长/短两套，共 64 个，
用 `ev_<序号>_<label|short>` 编号，可接受——因为它们是枚举驱动的，
语义由枚举本身承载。改成 `ev_plugged_in_short` 这种更清楚，
但要同步改枚举源码，收益不抵改动量。

## 二·五、同名英文合并为同一条资源

同一句英文在全项目只保留**一条**资源，多处引用同一个 key。

例：`"Cannot open link"` 原本在「关于」页出现 6 次 → 合并为 `about_link_cannot_open`，
6 处代码都引用它。合并后资源表里只有一条，不需要在代码里区分语境。

如果两处英文相同但**含义不同**（例如 `u_` 里 "Active" 既是"事件激活"又是"热点已开"），
那就按语境拆成不同 key，但**必须带上区分性的中间层**：
`island_status_active` 与 `exp_hotspot_active`，不要都叫 `active`。

## 三、命名规则

1. 全小写 + 下划线。
2. 领域前缀 `_` 语义描述。
3. 描述部分用名词或名词短语，不用动词。
   - ✅ `wx_stat_rain_chance`（读数行：降雨概率）
   - ❌ `wx_show_rain_chance`（动作）
4. 同一概念全文只有一种说法：
   - 值（数值+单位）→ `_stat_`
   - 标签（名字）→ `_label_` 或直接语义
   - 开关 → `_title_` / `_desc_`
   - 按钮 → `_btn_`
5. 英文原文与中文译文必须成对出现在 `values/` 和 `values-zh-rCN/`。

## 四、提取硬编码文案的流程

1. **定位**：字面量出现在 UI 位置（`Text(`、`title=`、`label=`、`contentDescription=`、
   `Toast`、枚举的显示字段、`when` 分支的返回值）。
2. **排除**：以下一律不动
   - 持久化 id / 枚举 key（`"DismissCurrent"`、`"battery_plugged_in"`）
   - 分组键（`"Power"`、`"Connectivity"`——它们拼在持久化 key 里）
   - 日志 tag / 调试标签（`AppLogRecorder.i(TAG, ...)`、`label = "..."`）
   - 正则、URL、命令行、格式串
   - 多语言匹配表（`PAUSE_WORDS` 这类语音/文本关键词）
   - 品牌名、日期格式
3. **改造**：
   - 纯函数（model/util 层）返回**资源 ID**（`Int`），命名以 `...Res` 结尾；
     英文版本另存为 `...` 方法，供非 Compose 场景使用。
   - 有 `Context` 的地方用 `context.getString(R.string.x)`。
   - Composable 里用 `stringResource(R.string.x)`。
   - 枚举显示字段改成 `labelRes: Int`；持久化字段（`id`、`group`）保持原样。
4. **校验**：
   - 占位符 `%1$s` 数量与顺序不变。
   - Android 资源里的引号要转义：撇号写 `\'`；含双引号时整串用 `"` 包裹。
   - `\n` 换行符不能被二次转义成 `\\n`。

## 五、已知注意事项

- `IslandEvent.group` 和 `IslandEvent.id` **必须保持英文**：它们用于持久化 key
  `event.<group>.<id>`，翻译会导致老用户的开关设置失效。本地化用新增的 `groupRes`。
- `ModeStatus.name` 是系统返回的模式名（厂商自定义），保持原样；
  内置模式名通过新增的 `nameRes` 提供本地化版本。
- `WeatherStat.label` 改为资源 id 后，`valueSuffixRes` 用来放 UV/空气质量等级词。
