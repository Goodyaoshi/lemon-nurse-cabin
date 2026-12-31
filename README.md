# 柠檬的护考小屋 LemonNurseCabin

<p align="center">
  <a href="#"><img src="https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white" alt="Android" /></a>
  <a href="#"><img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" /></a>
  <a href="#"><img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" /></a>
  <a href="#"><img src="https://img.shields.io/badge/minSdk-26-FF8A00" alt="minSdk 26" /></a>
  <a href="#"><img src="https://img.shields.io/badge/%E9%A2%98%E5%BA%93-4200%20%E9%A2%98-22c55e" alt="4200 题" /></a>
</p>

> 把护考考点，一题一题刷进脑子。

柠檬的护考小屋是一款面向**护理学专升本 / 护考备考**的 Android 刷题 App，内置 4200 道高频考点题，
覆盖护理学基础、内科护理学、外科护理学三科 62 章。像考驾照刷科一那样：顺序过一遍、随机反复刷、
错题单独练、按真实考试结构组卷模考，题目刷熟为止。

> 题库、答题记录、错题本**全部只保存在手机本机**，应用不申请网络权限、不依赖任何云服务。
> 内置题库随 APK 打包，离线可用；卸载或清除数据后记录会丢失，备考期间请不要清理应用数据。

---

## 功能特点

**刷题**

- 📚 **三科独立入口**：护理学基础、内科护理学、外科护理学按科目分别练习，也可选「全部科目」混合刷。
- 🔁 **顺序练习 / 随机练习**：顺序巩固按章节推进，随机自测打乱题序避免机械记忆，可随时切换。
- 🎯 **按题型筛选**：单选题、多选题、判断题分别练习，也可「全部题型」，与正式考试题型完全一致。
- 📝 **即时判分与解析**：单选、判断点选即判；多选题可反复勾选、手动提交后一次性判分，全部作答立即给出解析。
- 💾 **断点续练**：练习进度自动保存，退出后回到首页点「继续刷题」接着上次的题继续。
- 🃏 **答题卡**：随时查看本轮作答情况，跳题回到任意一题。

**错题本**

- 📕 **自动收录**：答错的题自动进入错题本，答对不会重复收录。
- 🗂 **分类筛选**：按科目、题型筛选错题，也可以看全部错题。
- 🔂 **错题重练**：从错题本直接发起重练；确认掌握后可移出错题本。

**模拟考试**

- 🧾 **标准考试蓝图**：每科单选 50×1 分、多选 10×2 分、判断 30×1 分，三科合计 270 题 300 分，时长 150 分钟，合格线 70%（210 分）。
- 🎲 **按考点均衡组卷**：各题型内按科目轮转、章节轮转抽题，尽量覆盖三科各章，同一题不重复。
- ✅ **三类题型全部进入模拟考试**，与正式考试一致：无简答题、无案例分析题。
- ⏱ **倒计时与自动交卷**：倒计时基于截止时间计算，可靠不漂移；剩余 10 分钟提醒，超时自动交卷。
- ✅ **全自动判分**：交卷后系统按标准答案直接给分，无需人工自评，成绩即时生成。
- 📊 **成绩与错题联动**：汇总总分、各题型得分与合格判定；答错的题自动收进错题本。
- ⚠️ **题量不足自动降级**：可用题量不够时按实际能抽到的题数组卷，并按实际满分重新计算合格线（`70%` 向上取整）。

**首页与学习状态**

- 🏠 **学习概览**：已刷题数、当前错题总数、三科各自进度一屏掌握。
- ▶️ **继续入口**：未完成的练习、考试与成绩结果都可在首页一键继续。
- 🧩 **学习进度落库**：作答记录、错题、会话快照全部保存在本地 Room 数据库与 SharedPreferences。

---

## 题库说明

题库是一份打包在 `app/src/main/assets/questions.json` 里的结构化 JSON，首次启动（或题库版本变化）时
由 `QuestionBankValidator` 校验后写入 Room；应用后续所有练习、模考、错题本都从本地数据库读取。

### 大纲依据与题量分布

题库按广东药科大学继续教育学院《[2026 年医药卫生人员专业能力提升培训班（第三期）培训大纲](https://jxjy.gdpu.edu.cn/info/1089/1988.htm)》中的
《护理学基础》《内科护理学》《外科护理学》三份大纲编排（参考教材：《基础护理学》第 7 版、《内科护理学》第 7 版、《外科护理学》第 7 版），
三科共 4200 题 / 62 章 / 2188 个知识点。

| 科目 | 章节数 | 题量 | 大纲对照 |
| --- | ---: | ---: | --- |
| 护理学基础 | 16 | 1680 | 大纲 16 章，含「疼痛患者的护理」 |
| 内科护理学 | 8 | 1260 | 大纲 8 章，含「风湿性疾病病人的护理」 |
| 外科护理学 | 38 | 1260 | 大纲 38 章（编号 1～39，原大纲缺第 37 章） |
| **合计** | **62** | **4200** | — |

**题型构成**：单选题 1669、多选题 666、判断题 1865，**全部为客观题（100%）**，无简答题与案例分析题，
便于像考驾照那样反复快速刷题，也完全贴合正式考试只有单选、多选、判断的题型结构。

### 章节配额

**护理学基础（16 章，1680 题）**

| 章节 | 题量 | 章节 | 题量 |
| --- | ---: | --- | ---: |
| 预防与控制医院感染 | 145 | 休息与活动 | 72 |
| 饮食与营养 | 107 | 标本采集 | 76 |
| 患者入院和出院的护理 | 82 | 医疗与护理文件 | 82 |
| 排泄 | 128 | 疼痛患者的护理 | 55 |
| 患者的安全与护士的职业防护 | 99 | 生命体征的评估与护理 | 159 |
| 给药 | 157 | 病情观察及危重患者的管理 | 97 |
| 患者的清洁卫生 | 116 | 冷、热疗法 | 86 |
| 静脉输液与输血 | 144 | 临终护理 | 75 |

**内科护理学（8 章，1260 题）**

| 章节 | 题量 | 章节 | 题量 |
| --- | ---: | --- | ---: |
| 呼吸系统疾病病人的护理 | 204 | 消化系统疾病病人的护理 | 204 |
| 血液系统疾病病人的护理 | 121 | 风湿性疾病病人的护理 | 95 |
| 循环系统疾病病人的护理 | 221 | 泌尿系统疾病病人的护理 | 146 |
| 内分泌与代谢性疾病病人的护理 | 147 | 神经系统疾病病人的护理 | 122 |

**外科护理学（38 章，1260 题）**

| 章节 | 题量 | 章节 | 题量 |
| --- | ---: | --- | ---: |
| 绪论 | 9 | 周围血管疾病病人的护理 | 29 |
| 腹外疝病人的护理 | 33 | 颅内压增高病人的护理 | 29 |
| 水、电解质、酸碱平衡失调病人的护理 | 58 | 泌尿系统损伤病人的护理 | 22 |
| 胃十二指肠疾病病人的护理 | 35 | 颅脑损伤病人的护理 | 39 |
| 外科休克病人的护理 | 57 | 良性前列腺增生病人的护理 | 22 |
| 小肠疾病病人的护理 | 28 | 颈部疾病病人的护理 | 41 |
| 营养支持病人的护理 | 39 | 泌尿系结石病人的护理 | 21 |
| 阑尾炎病人的护理 | 29 | 乳房疾病病人的护理 | 39 |
| 手术室管理和工作 | 28 | 泌尿、男生殖系统肿瘤病人的护理 | 21 |
| 大肠和肛管疾病病人的护理 | 35 | 胸部损伤病人的护理 | 39 |
| 麻醉病人的护理 | 41 | 骨折病人的护理 | 58 |
| 肝疾病病人的护理 | 29 | 肺癌病人的护理 | 26 |
| 手术前后病人的护理 | 62 | 关节脱位病人的护理 | 21 |
| 门静脉高压症病人的护理 | 23 | 食管疾病病人的护理 | 24 |
| 外科感染病人的护理 | 56 | 椎间盘突出症病人的护理 | 23 |
| 胆道疾病病人的护理 | 33 | 急性化脓性腹膜炎病人的护理 | 26 |
| 损伤病人的护理 | 65 | 断肢（指）再植病人的护理 | 15 |
| 胰腺疾病病人的护理 | 29 | 腹部损伤病人的护理 | 31 |
| 肿瘤病人的护理 | 28 | 骨肿瘤病人的护理 | 17 |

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
| `needs_review` | Boolean | 历史遗留的复核标记，当前 4200 题全部为 false |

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

`QuestionBankConfig.VERSION`（当前 `1.9.0`）与 Room 中记录的已入库版本比对：首次启动、或版本不一致时，
重新解析并校验 `questions.json` 后入库；校验不通过会停留在启动错误页并给出缺失/错误说明。
**替换题库文件后必须同步提升该版本号**，否则已安装的 App 不会重新导入。

### 更新题库的三步

1. 替换 `app/src/main/assets/questions.json`；
2. 把 `app/src/main/java/.../data/source/QuestionBankSource.kt` 里 `QuestionBankConfig.VERSION` 递增；
3. 同步更新 `app/src/test/java/.../QuestionBankContractTest.kt` 中硬编码的题量/题型断言（总题数、分科题数、
   题型数、章节数），运行 `./gradlew :app:testDebugUnitTest` 确认通过。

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

前景所有关键图形都落在以 (54,54) 为圆心、半径 33 的**安全区**内，
在圆形、圆角方形、方形、超椭圆等系统遮罩下都不会被裁切；品牌色为柠檬黄 `#FFCF3F`、深金边 `#D89000`、
护理绿 `#2E6B4E`、奶黄底 `#FFE9A8`。`minSdk = 26`，故只需自适应图标，无需额外提供旧版 PNG 回退。

---

## 技术栈

- Kotlin 2.0.21 + Coroutines / Flow
- Jetpack Compose（BOM 2024.10.01，Material 3）+ Navigation Compose
- Room 2.6.1（含 KSP 与 schema 导出）
- kotlinx.serialization（题库 JSON 解析与会话快照）
- KSP 2.0.21-1.0.28
- Android Gradle Plugin 8.7.3 / Gradle 8.9
- 单元测试：JUnit 4 + 自定义校验器测试（`QuestionBankValidatorTest`、题库契约测试、判分与模考测试）

---

## 项目结构

```text
.
├─ app/
│  ├─ src/main/
│  │  ├─ assets/questions.json          # 内置题库（4200 题）
│  │  ├─ java/io/github/goodyaoshi/lemonnursecabin/
│  │  │  ├─ data/
│  │  │  │  ├─ local/                   # Room 实体、DAO、数据库与类型转换
│  │  │  │  ├─ model/                   # QuestionDto、科目/题型枚举、统计模型
│  │  │  │  ├─ repository/              # CabinRepository（入库、作答、错题、统计）、SessionStore
│  │  │  │  └─ source/                  # QuestionBankConfig / QuestionBankValidator
│  │  │  ├─ di/AppContainer.kt          # 手动依赖容器
│  │  │  ├─ domain/                     # 判分、考试规则与组卷算法（ExamModels、Grading）
│  │  │  ├─ ui/
│  │  │  │  ├─ components/              # 通用组件
│  │  │  │  ├─ navigation/              # 路由与底部导航
│  │  │  │  ├─ screens/                 # 首页、刷题设置/答题、错题本、模考设置/答题/结果、启动页
│  │  │  │  └─ theme/                   # 柠檬系配色与字体
│  │  │  ├─ MainActivity.kt
│  │  │  └─ NurseCabinApplication.kt
│  │  └─ res/                           # 图标、主题、字符串
│  └─ src/test/                         # 题库契约、校验器、判分、模考与练习会话测试
├─ gradle/libs.versions.toml            # 版本目录
├─ .github/workflows/release.yml        # 推送 tag 自动构建并发布 APK
└─ .gitlab-ci.yml                       # 已有的 GitLab CI（单测 + lint + debug 包）
```

架构采用 MVVM：

```text
UI（Compose Screen） -> ViewModel（CabinViewModel） -> Repository（CabinRepository） -> Room DB
```

---

## 安装方法

### 环境要求

- Android Studio 最新稳定版（或命令行 Gradle）
- JDK 17 及以上（CI 使用 21）
- Android SDK 35（`compileSdk 35`，`minSdk 26`，`targetSdk 34`）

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

运行单元测试：

```bash
./gradlew :app:testDebugUnitTest
```

### 自动构建 APK（GitHub Actions）

推送形如 `v1.0.0` 的 tag 时，`.github/workflows/release.yml` 会自动：

1. 运行单元测试；
2. 构建 release APK：仓库配置了 `NURSE_KEYSTORE_BASE64` / `NURSE_KEYSTORE_PASSWORD` / `NURSE_KEY_ALIAS` / `NURSE_KEY_PASSWORD`
   四个 Secrets 时使用正式签名，否则回退 debug 签名（仅适合内部试用）；
3. 创建 GitHub Release 并附上 `lemon-nurse-cabin-<版本>.apk` 与 `.sha256` 校验文件。

```bash
git tag v1.0.0
git push origin v1.0.0
```

版本号由 tag 推导（`versionName` = tag 去掉前缀 `v`，`versionCode` = `major*1000000 + minor*10000 + patch*100`）。

---

## 配置说明

| 配置项 | 位置 | 说明 |
| --- | --- | --- |
| `applicationId` | `app/build.gradle.kts` | `io.github.goodyaoshi.lemonnursecabin` |
| `minSdk` / `targetSdk` / `compileSdk` | `app/build.gradle.kts` | `26 / 34 / 35` |
| 内置题库 | `app/src/main/assets/questions.json` | 4200 题，随 APK 打包 |
| 题库版本 | `QuestionBankSource.kt` → `QuestionBankConfig.VERSION` | 当前 `1.9.0`；变更才触发重新入库 |
| 本地数据库 | Room（`lemon_nurse_cabin.db`） | 题目、作答记录、错题、会话快照 |
| 练习会话 | SharedPreferences（`SessionStore`） | 未完成的练习/考试状态，用于断点续练 |
| 网络权限 | 无 | 应用不申请任何网络权限，纯离线 |
| 应用版本 | `app/build.gradle.kts` / tag | 当前 `1.3.0`（tag `v1.3.0`）；CI 构建时由 tag 覆盖 |

---

## 免责声明与使用建议

- 题库按广东药科大学继续教育学院《2026 年医药卫生人员专业能力提升培训班（第三期）培训大纲》的三份护理大纲编排，
  题目与解析依据通用护理教材知识整理，用于**复习刷题**，不能替代学校指定教材与课堂教学。
- 题库已取消 `needs_review` 人工复核标记（4200 题全部为 false）；内容按大纲逐条核对编写，
  考试仍以学校最新大纲与指定教材为准。
- 外科大纲共有 39 个章号，原文缺第 37 章，题库按 38 章组织（编号 1～39，跳过第 37 章）。
- 模拟考试按每科 50 单选 + 10 多选 + 30 判断组卷，题库中三类题量均充足，模考可满配 270 题 / 300 分，
  不再出现题量不足降级提示。
