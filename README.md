# 柠檬的护考小屋 LemonNurseCabin

<p align="center">
  <a href="#"><img src="https://img.shields.io/badge/platform-Android%20%7C%20Windows-3DDC84?logo=android&logoColor=white" alt="Android & Windows" /></a>
  <a href="#"><img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" /></a>
  <a href="#"><img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" /></a>
  <a href="#"><img src="https://img.shields.io/badge/Compose%20Multiplatform-1.7.3-4285F4?logo=kotlin&logoColor=white" alt="Compose Multiplatform" /></a>
  <a href="#"><img src="https://img.shields.io/badge/minSdk-26-FF8A00" alt="minSdk 26" /></a>
  <a href="#"><img src="https://img.shields.io/badge/%E9%A2%98%E5%BA%93-4600%20%E9%A2%98-22c55e" alt="4600 题" /></a>
</p>

> 把护考考点，一题一题刷进脑子。

柠檬的护考小屋是一款面向**护理学专升本 / 护考备考**的刷题应用，提供 **Android App** 与 **Windows 桌面版**（基于 Compose Multiplatform，双端共用同一套界面与业务代码），内置 4600 道高频考点题，
覆盖护理学基础、内科护理学、外科护理学三科 62 章。像考驾照刷科一那样：顺序过一遍、随机反复刷、
错题单独练、按真实考试结构组卷模考，题目刷熟为止。

> 题库、答题记录、错题本**全部只保存在本机**，不依赖任何云服务；仅当用户主动点击「检查更新」时才联网查询最新版本。
> 内置题库随安装包打包，日常刷题完全离线可用；卸载或清除数据后记录会丢失，备考期间请不要清理应用数据。
> 手机与电脑的数据各自独立保存、互不同步（双端都没有联网同步功能）。

---

## 功能特点

**刷题**

- 📚 **三科独立入口**：护理学基础、内科护理学、外科护理学按科目分别练习，也可选「全部科目」混合刷。
- 🔁 **顺序练习 / 随机练习**：顺序巩固按章节推进，随机自测打乱题序避免机械记忆，可随时切换。
- 🎯 **按题型筛选**：单选题、多选题、判断题分别练习，也可「全部题型」，与正式考试题型完全一致。
- 📝 **即时判分与解析**：单选、判断点选即判并展开解析；多选题可反复勾选、点「确认答案」一次性判分。
- 👆 **手势翻题**：答题区支持**左滑下一题、右滑上一题**（与常见翻页手势一致），未作答也可自由翻看；底部按钮同样保留。
  Android 用手指滑动，Windows 桌面版用鼠标按住左右拖动即可（触摸屏同样支持）。
- 👀 **回看不清空已答**：往回翻只改变当前查看的题目，已选选项、判分与解析都保留，不会要求重新作答；
  进度条按「本轮已答」推进，不会因回看倒退；多选题未提交的勾选在翻走再翻回、甚至重启后也保留。
- 💾 **断点续练**：练习进度与每题作答反馈一起自动保存，退出或重启后回到首页点「继续刷题」，
  仍停留在本轮推进到的题目，往回翻看过的旧题解析不会丢失；设置页也可在有需要时主动「放弃上次练习」（需二次确认）。
- 🛡 **完成本轮不误跳未答题**：在最后一题点「完成本轮」时若还有未答题，会提示未答数量并提供「去补答未答」，
  断点与已答记录仍保留；确认结束本轮后才清空断点。
- 🧭 **进度一目了然**：顶部显示当前题号、本轮已答 / 总题数与答对题数；回看已答题目时会提示「仅查看解析，不重新计分」。
- 🎛 **筛选快捷重置**：选过科目、题型或练习方式后，可一键「重置筛选」回到全部。

**错题本**

- 📕 **自动收录**：答错的题自动进入错题本，答对不会重复收录。
- 🗂 **分类筛选**：按科目、题型筛选错题，也可以一键「查看全部科目」。
- 🔂 **错题重练**：从错题本直接发起重练；点「标记已掌握」会先二次确认，再移出错题本（作答记录仍保留，以后答错会重新收进来）。

**模拟考试**

- 🧾 **标准考试蓝图**：每科单选 50×1 分、多选 10×2 分、判断 30×1 分，三科合计 270 题 300 分，时长 150 分钟，合格线 70%（210 分）。
- 🎲 **按考点均衡组卷**：各题型内按科目轮转、章节轮转抽题，尽量覆盖三科各章，同一题不重复。
- ✅ **三类题型全部进入模拟考试**，与正式考试一致：无简答题、无案例分析题。
- ⏱ **倒计时与自动交卷**：倒计时基于截止时间计算，可靠不漂移；剩余 10 分钟提醒，超时自动交卷。
- ⏸ **随时暂停与断点续考**：点顶部暂停按钮或切到后台/锁屏都会自动暂停计时（锁屏离开不扣时间），答案、当前题号与剩余秒数保存在本机；首页会提示「有未完成的模拟考试」，点进去先停在暂停页，等点「继续考试」才开始扣时间。
- 🛡 **防误操作**：答题页进度条按「已答 / 总题数」推进，答题卡跳题或回看不会倒退；「放弃本次考试」与「放弃这份试卷」都需要二次确认；系统返回键会先关闭弹层，成绩页返回同样走待自评确认流程。
- ✅ **全自动判分**：交卷后系统按标准答案直接给分，无需人工自评，成绩即时生成。
- 📊 **成绩与错题联动**：汇总总分、各题型得分与合格判定；答错的题自动收进错题本；答题区支持左滑下一题、右滑上一题与答题卡跳题。
- ⚠️ **题量不足自动降级**：可用题量不够时按实际能抽到的题数组卷，并按实际满分重新计算合格线（`70%` 向上取整）。

**首页与学习状态**

- 🎯 **每日目标**：默认每天 30 题（可在首页一键调整为 10~200 题档位），刷题、错题重练、模考交卷都计入进度；
  首页「今日目标」卡片用环形进度展示今日完成情况，答完即涨，今天首次达标会弹出庆祝提示。
- 🔥 **连续打卡与走势**：自动统计连续打卡天数（今天还没刷不“断签”，从昨天连续回数）、最长连续与累计达标天数，
  并用「最近 7 天」迷你柱状图回顾一周节奏；今天没达标也不会惩罚，继续保持就好。
- 🏠 **学习概览**：已刷题数、当前错题总数、三科各自进度一屏掌握。
- ▶️ **继续入口**：未完成的练习与暂停的模拟考试在首页都有提醒并可一键继续；模考页顶部「未完成的模拟考试」卡片同样可继续或放弃并重新组卷（需二次确认）。
- 📥 **手动检查更新**：首页右上角「检查更新」按需查询 GitHub Releases（不自动检查、不后台下载、不静默安装）；发现新版本时按当前平台列出 APK / MSI / 便携版，下载统一经 `https://gh-proxy.org/` 代理并跳转系统浏览器完成，另附「复制链接」备用。应用未上架应用商店，弹窗内说明 Android「允许安装未知应用」与 Windows SmartScreen 放行步骤。
- 🧩 **学习进度落库**：Android 端作答记录、错题、会话快照保存在本地 Room 数据库与 SharedPreferences；
  Windows 桌面版保存在 `%APPDATA%\LemonNurseCabin` 下的本地 JSON 文件，统计口径与手机端完全一致。

---

## Windows 桌面版

Windows 版基于 **Compose Multiplatform 1.7.3（Compose for Desktop，JVM）** 实现，与 Android 端共用 `shared/` 下的同一份界面与业务源码（首页、刷题、错题本、模拟考试、暂停续考、错题重练等完全一致），不是另起炉灶的简化版。

| 项目 | 说明 |
| --- | --- |
| 系统要求 | Windows 10 / 11 64 位（x64），无需另装 Java 或 Android 模拟器 |
| 推荐安装包 | `lemon-nurse-cabin-<版本>-windows-x64.msi`：双击安装，自带精简 JRE，按当前用户安装无需管理员权限，带开始菜单与桌面快捷方式（安装包元数据与快捷方式名为 ASCII `LemonNurseCabin`，应用界面为中文） |
| 免安装版 | `lemon-nurse-cabin-<版本>-windows-x64-portable.zip`：解压后运行 `LemonNurseCabin\LemonNurseCabin.exe` |
| 学习数据 | `%APPDATA%\LemonNurseCabin\`：`progress.json`（作答进度与错题）、`sessions.json`（练习/考试断点） |
| 窗口 | 默认 1200×820 的宽屏窗口，可自由缩放（最小 440×640）；关闭时会记住窗口大小，下次按上次尺寸打开 |
| 自适应布局 | 窗口宽度 ≥ 900dp 时切换为左侧导航 + 首页/刷题设置/模考设置双列 + 错题本两列 + 答题页居中限宽；600–900dp 侧边导航单列居中；窄于 600dp（或把窗口拖窄）自动回到手机版的底部导航与单列排版 |
| 离线 | 与 Android 端一致，内置 4600 题，刷题全程离线；仅手动点「检查更新」时联网查询版本并经代理打开浏览器下载 |

> 卸载或删除 `%APPDATA%\LemonNurseCabin` 会清空学习记录，备考期间请保留该目录；覆盖安装新版本会保留数据。
> 模考进行中直接关闭窗口不会丢进度：关闭时会按当前剩余时间自动暂停并写入断点，下次打开到「模拟考试」页点「继续」即可接着作答。
> 桌面版与手机端数据各自保存在本机、互不同步（双端均无联网同步功能）。

---

## 题库说明

题库是一份打包在 `app/src/main/assets/questions.json` 里的结构化 JSON，首次启动（或题库版本变化）时
由 `QuestionBankValidator` 校验后写入 Room；应用后续所有练习、模考、错题本都从本地数据库读取。

### 大纲依据与题量分布

题库按广东药科大学继续教育学院《[2026 年医药卫生人员专业能力提升培训班（第三期）培训大纲](https://jxjy.gdpu.edu.cn/info/1089/1988.htm)》中的
《护理学基础》《内科护理学》《外科护理学》三份大纲编排（参考教材：《基础护理学》第 7 版、《内科护理学》第 7 版、《外科护理学》第 7 版），
三科共 4600 题 / 62 章 / 2433 个知识点。

| 科目 | 章节数 | 题量 | 大纲对照 |
| --- | ---: | ---: | --- |
| 护理学基础 | 16 | 1840 | 大纲 16 章，含「疼痛患者的护理」 |
| 内科护理学 | 8 | 1380 | 大纲 8 章，含「风湿性疾病病人的护理」 |
| 外科护理学 | 38 | 1380 | 大纲 38 章（编号 1～39，原大纲缺第 37 章） |
| **合计** | **62** | **4600** | — |

**题型构成**：单选题 1943、多选题 696、判断题 1961，**全部为客观题（100%）**，无简答题与案例分析题，
便于像考驾照那样反复快速刷题，也完全贴合正式考试只有单选、多选、判断的题型结构。

### 章节配额

**护理学基础（16 章，1840 题）**

| 章节 | 题量 | 章节 | 题量 |
| --- | ---: | --- | ---: |
| 预防与控制医院感染 | 171 | 休息与活动 | 75 |
| 饮食与营养 | 113 | 标本采集 | 79 |
| 患者入院和出院的护理 | 93 | 医疗与护理文件 | 88 |
| 排泄 | 142 | 疼痛患者的护理 | 58 |
| 患者的安全与护士的职业防护 | 104 | 生命体征的评估与护理 | 165 |
| 给药 | 187 | 病情观察及危重患者的管理 | 113 |
| 患者的清洁卫生 | 122 | 冷、热疗法 | 93 |
| 静脉输液与输血 | 157 | 临终护理 | 80 |

**内科护理学（8 章，1380 题）**

| 章节 | 题量 | 章节 | 题量 |
| --- | ---: | --- | ---: |
| 呼吸系统疾病病人的护理 | 248 | 消化系统疾病病人的护理 | 226 |
| 血液系统疾病病人的护理 | 129 | 风湿性疾病病人的护理 | 97 |
| 循环系统疾病病人的护理 | 225 | 泌尿系统疾病病人的护理 | 162 |
| 内分泌与代谢性疾病病人的护理 | 162 | 神经系统疾病病人的护理 | 131 |

**外科护理学（38 章，1380 题）**

| 章节 | 题量 | 章节 | 题量 |
| --- | ---: | --- | ---: |
| 绪论 | 12 | 周围血管疾病病人的护理 | 34 |
| 腹外疝病人的护理 | 35 | 颅内压增高病人的护理 | 32 |
| 水、电解质、酸碱平衡失调病人的护理 | 63 | 泌尿系统损伤病人的护理 | 25 |
| 胃十二指肠疾病病人的护理 | 40 | 颅脑损伤病人的护理 | 42 |
| 外科休克病人的护理 | 61 | 良性前列腺增生病人的护理 | 23 |
| 小肠疾病病人的护理 | 31 | 颈部疾病病人的护理 | 46 |
| 营养支持病人的护理 | 41 | 泌尿系结石病人的护理 | 22 |
| 阑尾炎病人的护理 | 30 | 乳房疾病病人的护理 | 41 |
| 手术室管理和工作 | 30 | 泌尿、男生殖系统肿瘤病人的护理 | 25 |
| 大肠和肛管疾病病人的护理 | 37 | 胸部损伤病人的护理 | 50 |
| 麻醉病人的护理 | 44 | 骨折病人的护理 | 67 |
| 肝疾病病人的护理 | 30 | 肺癌病人的护理 | 27 |
| 手术前后病人的护理 | 70 | 关节脱位病人的护理 | 22 |
| 门静脉高压症病人的护理 | 24 | 食管疾病病人的护理 | 26 |
| 外科感染病人的护理 | 59 | 椎间盘突出症病人的护理 | 23 |
| 胆道疾病病人的护理 | 40 | 急性化脓性腹膜炎病人的护理 | 28 |
| 损伤病人的护理 | 70 | 断肢（指）再植病人的护理 | 18 |
| 胰腺疾病病人的护理 | 30 | 腹部损伤病人的护理 | 34 |
| 肿瘤病人的护理 | 30 | 骨肿瘤病人的护理 | 18 |

### 题目数据契约

题库 JSON 是 `QuestionDto` 的序列化结果，字段与校验规则由 `QuestionBankSource.kt` 定义：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | String | 全局唯一，如 `JC-001`、`NK-100`、`WK-530` |
| `subject` | String | 只能是 `护理学基础` / `内科护理学` / `外科护理学` |
| `chapter` | String | 所属章节，必须是上表章节之一 |
| `knowledge_point` | String | 知识点名称，用于按考点归类与查重 |
| `type` | String | `single` 单选 / `multiple` 多选 / `judge` 判断（题库不含简答与案例） |
| `difficulty` | String | `基础` / `中等` / `难` |
| `cognitive_level` | String | `记忆` / `理解` / `应用` / `分析` |
| `question` | String | 题干（判断题的题干即待判断的陈述） |
| `options` | List\<String\> | 单选题与多选题均为 4 个选项，必须以 `A. ` ~ `D. ` 开头；判断题为空 |
| `answer` | String | 单选 `A`~`D`；多选 2～4 个不重复且按字母序排列的大写字母（如 `ABD`）；判断 `正确` / `错误` |
| `explanation` | String | 解析，每道题必填 |
| `scoring_points` | List\<String\> | 历史字段，当前题库均为空列表 |
| `source` | String | 来源说明 |
| `needs_review` | Boolean | 历史遗留的复核标记，当前 4600 题全部为 false |

示例：

```json
{
  "id": "JC-001",
  "subject": "护理学基础",
  "chapter": "生命体征的评估与护理",
  "knowledge_point": "体温的正常范围",
  "type": "single",
  "difficulty": "基础",
  "cognitive_level": "记忆",
  "question": "成人腋下体温的正常范围是",
  "options": [
    "A. 36.0～37.0℃",
    "B. 36.3～37.2℃",
    "C. 36.5～37.7℃",
    "D. 37.0～38.0℃"
  ],
  "answer": "A",
  "explanation": "成人正常体温参考范围：腋温 36.0～37.0℃，口温 36.3～37.2℃，肛温 36.5～37.7℃。测量腋温前应擦干腋窝汗液，将体温计水银端置于腋窝深处并夹紧，测量约 10 分钟。",
  "scoring_points": [],
  "source": "内置样题 · 2026 护考大纲核心考点",
  "needs_review": false
}
```

### 题库版本与重新导入

`QuestionBankConfig.VERSION`（当前 `2.0.0`）与 Room 中记录的已入库版本比对：首次启动、或版本不一致时，
重新解析并校验 `questions.json` 后入库；校验不通过会停留在启动错误页并给出缺失/错误说明。
**替换题库文件后必须同步提升该版本号**，否则已安装的 App 不会重新导入。

### 更新题库的三步

1. 替换 `app/src/main/assets/questions.json`；
2. 把 `app/src/main/java/.../data/source/QuestionBankSource.kt` 里 `QuestionBankConfig.VERSION` 递增；
3. 同步更新 `app/src/test/java/.../QuestionBankContractTest.kt` 中硬编码的题量/题型断言（总题数、分科题数、
   题型数、章节数），运行 `./gradlew :app:testDebugUnitTest` 确认通过。

---

## 考点覆盖与达标训练

### 覆盖审计

以三份培训大纲逐条拆解出的考查条目为基准，对全库文本（知识点、题干、选项、解析）做词项覆盖比对，
并针对大纲明确列出的操作、数值、鉴别与并发症类考点逐条核查命中题数。
本轮依据审计结果补入 400 道**考点补遗与高区分度**题：

| 审计项 | 补遗前 | 补遗后 |
| --- | --- | --- |
| 大纲考查条目零覆盖 | 33 项 | 0 项（余 2 项仅为词形差异，内容已覆盖） |
| 知识点总数 | 2188 | **2433** |
| 「难」题 / 「分析」层次题 | 49 / 3 | **98 / 44** |
| 「应用」层次题 | 548 | **626** |
| 62 章新增题覆盖 | — | 全部 62 章 |

补遗重点包括：隔离与无菌操作、各类药物过敏试验、雾化吸入装置、导尿与灌肠、输液滴速与补液计算、
试验饮食、洗胃与吸痰、死亡分期、社区/医院获得性肺炎、胸痛鉴别、抗结核化疗、上下运动神经元瘫痪鉴别、
管型尿与尿标本、酮症酸中毒补钾、烧伤九分法与补液公式、骨筋膜室综合征、脂肪栓塞、
断肢再植血运观察、T 管与三腔二囊管、甲亢术后并发症等，以及临床情境、首优措施与计算类高区分度题。

### 组卷的考点均衡

`assembleExam()` 采用「科目 → 章节 → 知识点」三级轮转抽题：
每个章节内先按知识点分组，小题量知识点先抽、知识点间轮转交错，再按章节与科目轮转。
因此同一考点不会在卷内反复出现，单套模考可覆盖尽可能多的独立考点；科目与题型的配额仍严格对齐正式考试。

### 达标自查标准（不作通过保证）

正式考试为三科，每科 50 单选×1 分 + 10 多选×2 分 + 30 判断×1 分 = 100 分，三科合计 270 题 / 300 分，
合格线 210 分（70%），时长 150 分钟（平均约 33 秒/题）。建议按以下可量化指标自查，把"稳过"变成可验证的准备度：

| 指标 | 建议达标线 | 说明 |
| --- | --- | --- |
| 模考成绩 | 连续 3 次 ≥ **240 分**（80%） | 相对 210 分留 30 分余量，抵消临场波动 |
| 多选题得分 | ≥ 45 / 60 分 | 多选 2 分/题、共 30 题 60 分，是最大失分点，须专项刷 |
| 错题本 | 同一错题连续 2 次答对后清除 | 错题本清零后再进入下一轮模考 |
| 章节覆盖 | 62 章每章至少 1 轮专项练习 | 配合「章节 / 科目 / 题型」筛选逐章过关 |
| 时间控制 | 模考提前 15 分钟交卷且正确率不降 | 练速度与检查习惯，避免正式考试做不完 |

> 题库与模考是备考辅助工具，**不能保证考试结果**；考试范围、题型与合格线以学校最新官方文件为准。

---

## 应用图标

采用「柠檬切面徽章 + 护理十字 + 绿叶」的组合：柠檬黄内盘呼应"柠檬的护考小屋"品牌，
8 道果肉放射纹形成柠檬横切面的辨识度，中央白色圆角十字点明护理/健康属性，右上绿叶与深绿描边收束配色。

| 资源 | 作用 |
| --- | --- |
| `res/drawable/ic_launcher_background.xml` | 暖柠檬奶黄底 + 柔和光晕，作为自适应图标背景层 |
| `res/drawable/ic_launcher_foreground.xml` | 徽章、十字、叶片、高光与暗部，作为前景层 |
| `res/drawable/ic_launcher_monochrome.xml` | 单色圆盘 + 镂空十字，供 Android 13+ 主题图标取色 |
| `res/mipmap-anydpi/ic_launcher*.xml` | 自适应图标装配（background / foreground / monochrome） |
| `desktop/src/main/resources/icon.ico` | Windows 安装包 / exe / 快捷方式图标（含 16～256 多尺寸） |
| `desktop/src/main/resources/app-icon.png` | 桌面版窗口标题栏与任务栏图标 |

前景所有关键图形都落在以 (54,54) 为圆心、半径 33 的**安全区**内，
在圆形、圆角方形、方形、超椭圆等系统遮罩下都不会被裁切；品牌色为柠檬黄 `#FFCF3F`、深金边 `#D89000`、
护理绿 `#2E6B4E`、奶黄底 `#FFE9A8`。`minSdk = 26`，故只需自适应图标，无需额外提供旧版 PNG 回退。

---

## 技术栈

- Kotlin 2.0.21 + Coroutines / Flow
- Jetpack Compose（BOM 2024.10.01，Material 3）+ Navigation Compose（Android）
- Compose Multiplatform 1.7.3（Windows 桌面版）：Material 3 1.7.3、Lifecycle 2.8.4、Navigation 2.8.0-alpha11、kotlinx-coroutines-swing
- Room 2.6.1（Android，含 KSP 与 schema 导出）
- kotlinx.serialization（题库 JSON 解析、会话快照与桌面端本地存储）
- KSP 2.0.21-1.0.28
- Android Gradle Plugin 8.7.3 / Gradle 8.9
- Windows 打包：Compose Desktop `jpackage`（MSI / 便携版 exe，Windows 主机上构建）
- 单元测试：JUnit 4 + 自定义校验器测试（`QuestionBankValidatorTest`、题库契约测试、判分与模考测试、`PracticeSessionFlowTest`、`ExamAndUsabilityFlowTest`、`DesktopRepositoryTest`、`DailyGoalCalculatorTest`、`DailyGoalRepositoryTest`、`UpdateCheckerTest`）

---

## 项目结构

```text
.
├─ shared/src/main/kotlin/io/github/goodyaoshi/lemonnursecabin/
│  ├─ data/model/                       # QuestionDto、科目/题型枚举、统计与作答模型（双端共享）
│  ├─ data/repository/SavedSessions.kt  # 练习/考试断点数据类（双端共享）
│  ├─ data/source/QuestionBankSource.kt # 题库来源接口、配置与校验器（双端共享）
│  ├─ domain/                           # 判分、考试规则与组卷算法（ExamModels、Grading）
│  └─ ui/
│     ├─ adaptive/Adaptive.kt           # 窗口宽度档位与居中限宽容器（双端共用）
│     ├─ CabinViewModel.kt / CabinUiState.kt   # 共享 ViewModel 与界面状态
│     ├─ components/                    # 通用组件、滑动翻题手势、返回键封装
│     ├─ navigation/                    # 路由、底部导航与宽屏侧边导航
│     ├─ screens/                       # 首页、刷题设置/答题、错题本、模考设置/答题/结果、启动页
│     └─ theme/                         # 柠檬系配色与字体
├─ app/                                 # Android 端
│  ├─ src/main/
│  │  ├─ assets/questions.json          # 内置题库（4600 题）
│  │  ├─ java/io/github/goodyaoshi/lemonnursecabin/
│  │  │  ├─ data/local/                 # Room 实体、DAO、数据库与类型转换
│  │  │  ├─ data/repository/            # CabinRepository（Room 版）、SessionStore（SharedPreferences 版）
│  │  │  ├─ data/source/AssetQuestionBankSource.kt
│  │  │  ├─ di/AppContainer.kt          # 手动依赖容器
│  │  │  ├─ ui/components/PlatformBackHandler.kt  # 系统返回键（Android 实现）
│  │  │  ├─ ui/CabinViewModelFactory.kt
│  │  │  ├─ MainActivity.kt
│  │  │  └─ NurseCabinApplication.kt
│  │  └─ res/                           # 图标、主题、字符串
│  └─ src/test/                         # 题库契约、校验器、判分、模考与练习会话测试
├─ desktop/                             # Windows 桌面端（Compose Multiplatform）
│  ├─ src/main/kotlin/.../
│  │  ├─ Main.kt                        # 桌面窗口入口（默认宽屏，关闭时记住窗口大小）
│  │  ├─ DesktopWindowPrefs.kt          # 窗口尺寸记忆（window.properties）
│  │  ├─ data/local/Models.kt           # 无 Room 注解的题目/进度模型
│  │  ├─ data/repository/               # CabinRepository（内存 + JSON 文件）、SessionStore
│  │  ├─ data/source/ClasspathQuestionBankSource.kt
│  │  ├─ di/AppContainer.kt             # 数据目录定位（%APPDATA%\LemonNurseCabin）
│  │  └─ ui/components/PlatformBackHandler.kt  # 空实现（桌面无系统返回键）
│  ├─ src/main/resources/               # icon.ico、app-icon.png
│  └─ src/test/                         # 题库加载、统计、错题本、断点持久化（含每题作答恢复）、自适应档位与窗口尺寸记忆测试
├─ gradle/libs.versions.toml            # 版本目录
├─ .github/workflows/release.yml        # 推送 tag 自动构建并发布 APK + Windows 安装包
└─ .gitlab-ci.yml                       # 已有的 GitLab CI（单测 + lint + debug 包）
```

架构采用 MVVM，双端只有数据层实现不同：

```text
UI（shared Compose Screen） -> ViewModel（shared CabinViewModel） -> Repository
   ├─ Android：Room + SharedPreferences
   └─ Windows：内存状态 + 本地 JSON 文件（progress.json / sessions.json）
```

---

## 安装方法

### 环境要求

- Android Studio 最新稳定版（或命令行 Gradle）
- JDK 17 及以上（CI 使用 21）
- Android SDK 35（`compileSdk 35`，`minSdk 26`，`targetSdk 34`）
- 仅构建 Windows 安装包时另需：Windows 10/11 64 位 + WiX Toolset 3.x（`jpackage` 生成 MSI 所需）

### 克隆与构建

```bash
git clone https://github.com/Goodyaoshi/lemon-nurse-cabin.git
cd lemon-nurse-cabin

# 指定本机 Android SDK 路径（仓库内也随带了一份 android-sdk，可写 sdk.dir=.../android-sdk）
echo "sdk.dir=$ANDROID_HOME" > local.properties

./gradlew assembleDebug
```

Windows：

```powershell
.\gradlew.bat assembleDebug
```

安装到设备：

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

运行单元测试（Android 35 项 + 桌面端 31 项）：

```bash
./gradlew :app:testDebugUnitTest :desktop:test
```

### 构建与运行 Windows 桌面版

桌面版入口在 `desktop/` 模块，直接复用 `shared/` 下的共享源码。开发时可直接用 Gradle 启动预览：

```bash
./gradlew :desktop:run
```

打包 Windows 安装包（**必须在 Windows 主机上执行**，`jpackage` 不支持交叉编译）：

```powershell
# 需要 JDK 17+ 与 WiX Toolset 3.x（jpackage 生成 MSI 用，安装 WiX 3.14 并确保 candle.exe 在 PATH 中）
.\gradlew.bat :desktop:createReleaseDistributable :desktop:packageReleaseMsi -PnurseVersionName=1.10.0
```

产物位置：

- 免安装应用镜像：`desktop\build\compose\binaries\main-release\app\LemonNurseCabin\`
- MSI 安装包：`desktop\build\compose\binaries\main-release\msi\LemonNurseCabin-<版本>.msi`

本地调试时可用 `-Dlemonnursecabin.dataDir=<目录>` 覆盖学习数据目录（默认 `%APPDATA%\LemonNurseCabin`）。

### 自动构建 APK 与 Windows 安装包（GitHub Actions）

推送形如 `v1.0.0` 的 tag 时，`.github/workflows/release.yml` 会自动：

1. 运行单元测试（Android 端 + 桌面端）；
2. 在 `ubuntu-24.04` 上构建 release APK：仓库配置了 `NURSE_KEYSTORE_BASE64` / `NURSE_KEYSTORE_PASSWORD` / `NURSE_KEY_ALIAS` / `NURSE_KEY_PASSWORD`
   四个 Secrets 时使用正式签名，否则回退 debug 签名（仅适合内部试用）；
3. 在 `windows-latest` 上构建 Windows 桌面版：`createReleaseDistributable` 生成免安装版并压缩为 zip，`packageReleaseMsi` 生成 MSI（未预装 WiX 3 时自动下载 WiX 3.14.1）；
4. 汇总两端产物，生成 SHA-256 校验文件，并创建 GitHub Release：
   - `lemon-nurse-cabin-<版本>.apk` / `.apk.sha256`
   - `lemon-nurse-cabin-<版本>-windows-x64.msi` / `.msi.sha256`
   - `lemon-nurse-cabin-<版本>-windows-x64-portable.zip` / `.zip.sha256`

```bash
git tag v1.6.0
git push origin v1.6.0
```

版本号由 tag 推导（`versionName` = tag 去掉前缀 `v`，`versionCode` = `major*1000000 + minor*10000 + patch*100`），Android 与 Windows 两端共用同一版本号。

---

## 配置说明

| 配置项 | 位置 | 说明 |
| --- | --- | --- |
| `applicationId` | `app/build.gradle.kts` | `io.github.goodyaoshi.lemonnursecabin` |
| `minSdk` / `targetSdk` / `compileSdk` | `app/build.gradle.kts` | `26 / 34 / 35` |
| 内置题库 | `app/src/main/assets/questions.json` | 4600 题，随 APK 打包 |
| 题库版本 | `QuestionBankSource.kt` → `QuestionBankConfig.VERSION` | 当前 `2.0.0`；变更才触发重新入库 |
| 本地数据库 | Android：Room（`lemon_nurse_cabin.db`） | 题目、作答记录、错题、会话快照 |
| 练习会话 | Android：SharedPreferences（`SessionStore`） | 未完成的练习/考试状态，用于断点续练 |
| 桌面端数据目录 | `desktop/src/main/kotlin/.../di/AppContainer.kt` | 默认 `%APPDATA%\LemonNurseCabin`，可用 `-Dlemonnursecabin.dataDir` 覆盖 |
| 桌面端安装包 | `desktop/build.gradle.kts` | `packageName = LemonNurseCabin`，`upgradeUuid` 固定以支持覆盖升级 |
| 网络权限 | 无 | 双端均不联网，纯离线 |
| 应用版本 | `app/build.gradle.kts` / `desktop/build.gradle.kts` / tag | 当前 `1.10.0`（tag `v1.10.0`）；CI 构建时由 tag 覆盖 |

---

## 免责声明与使用建议

- 题库按广东药科大学继续教育学院《2026 年医药卫生人员专业能力提升培训班（第三期）培训大纲》的三份护理大纲编排，
  题目与解析依据通用护理教材知识整理，用于**复习刷题**，不能替代学校指定教材与课堂教学。
- 题库已取消 `needs_review` 人工复核标记（4600 题全部为 false）；内容按大纲逐条核对编写，
  考试仍以学校最新大纲与指定教材为准。
- 外科大纲共有 39 个章号，原文缺第 37 章，题库按 38 章组织（编号 1～39，跳过第 37 章）。
- 模拟考试按每科 50 单选 + 10 多选 + 30 判断组卷，题库中三类题量均充足，模考可满配 270 题 / 300 分，
  不再出现题量不足降级提示。
