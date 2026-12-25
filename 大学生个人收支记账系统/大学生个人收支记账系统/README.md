# 大学生个人收支记账系统（CampusBill）

《Java 程序设计》分组大作业 —— 命令行（字符界面）记账系统，另附一个网页版（B/S）演示入口。

命令行版入口：`account.Main`；网页版入口：`account.WebServer`（附加演示，不计入九项功能分工）。

## 一、九项功能与分工（一一对应）

| 菜单序号 | 功能 | 负责人 | 主要实现位置 |
|---|---|---|---|
| 1 | **主菜单**：显示功能导航、循环选择操作、提供退出入口 | 徐同学 | `Main.main()` 的 while 循环 + `Main.showMenu()` + `Main.printBanner()` |
| 2 | **添加账单记录**：类型（收入/支出）、金额、分类、日期、备注 | 徐同学 | `Main.addBillRecord()`、`Main.readType()`；`BillManager.addBill()`、`chooseCategory()`；`Bill` / `IncomeBill` / `ExpenseBill` |
| 3 | **查看全部账单列表**（表格化，支持选显示顺序） | 徐同学 | `Main.viewAllBills()`、`chooseSortMode()`；`BillManager.showAllBills()`、`sortedView()`、`printTableHeader()`；`SortMode` |
| 4 | **按类别筛选账单**（餐饮、购物、学习、娱乐、兼职…… + 手动输入类别名） | 金同学 | `Main.queryByCategory()`；`BillManager.getAllCategories()`、`findByCategory()` |
| 5 | **按编号定位并删除指定账单**（删除前二次确认） | 金同学 | `Main.deleteBill()`；`BillManager.getBillCount()`、`deleteBillByNo()` |
| 6 | **按编号定位并修改已有账单**（类型、金额、分类、日期、备注 五项全可改） | 金同学 | `Main.modifyBill()` 与 4 个 `read*OrKeep()`；`BillManager.updateBillByNo()` |
| 7 | **消费统计**：总收入、总支出、结余、各类别花费（含占比、按月明细） | 师同学 | `Main.showStatistics()`；`BillManager.showStatistics()`；`Statistics`、`CategoryStatistics`、`MonthlyStatistics` |
| 8 | **数据持久化**：启动自动读取 `bill.txt`、退出自动保存（并可手动保存） | 师同学 | `Main.main()`（启动 `init()`、退出 `saveBills()`）、`Main.saveBills()`；`BillManager.init()`、`saveBills()`；`BillFileDao` |
| 9 | **输入异常捕获**：字母代替数字、负数金额、日期/序号非法等提示并重输，程序不崩溃 | 师同学 | `InputUtil`（`readInt`/`readAmount`/`readDate`/`readNonEmptyString`/`readLine`）、`InvalidAmountException`、`BillFileDao` 坏行容错 |
| 0 | 退出系统（退出前自动保存） | 徐同学（退出）/ 师同学（保存） | `Main.main()` |

> **注释约定**：每个文件头部都写明「本文件所属区块 + 涉及功能 + 负责人 + 本文件知识点」；
> 文件内部再用 `区块①/②/③ … 负责人：X同学 ｜ 功能 N：…` 分段，
> 每个方法上方都有 `【功能N｜…】负责人：X同学` 的标注，因此九项功能与三位负责人完全一一对应。
>
> **课程知识点标注**：在对应代码行用统一标签 `【知识点X·名称】` 注释（如 `【知识点③多态】`），
> 一行涉及多个知识点时用 `｜` 并列（如 `【知识点③多态｜④抽象类】`），全项目共 126 处行内标签（一行并列多个知识点时按项计共 140 项），
> 标签名称与下文「六、核心知识点」的 ①–⑩ 完全一致，可直接用于答辩讲解与 PPT 对照。

## 二、运行方法

**必须在项目根目录（本 README 所在目录，即含 `bill.txt` 的那一层）执行**，`bill.txt` 是相对工作目录的路径。

### 命令行版（作业主体）

```bash
# 编译（JDK 8 及以上均可，无任何第三方依赖；已在 JDK 21 编译运行，并用 javac --release 8 验证通过）
javac -encoding UTF-8 -d out/production/CampusBill src/account/*.java

# 运行
java -cp out/production/CampusBill account.Main
```

在 IntelliJ IDEA 中：**File → Open** 打开本目录（已附带 `.idea` 与 `CampusBill.iml`，`src` 为唯一 Sources Root、编码 UTF-8），
直接运行 `account.Main` 即可。

### 菜单界面

```
-------------------- 【功能1】主菜单 --------------------
  —— 徐同学：功能 1-3 ——
    1. 返回主菜单（刷新导航）
    2. 添加账单记录（收入 / 支出）
    3. 查看全部账单列表
  —— 金同学：功能 4-6 ——
    4. 按类别筛选账单
    5. 删除指定账单
    6. 修改已有账单
  —— 师同学：功能 7-9 ——
    7. 消费统计
    8. 保存数据到 bill.txt
    9. 输入异常捕获说明
    0. 退出系统（自动保存）
```

菜单序号就是作业里九项功能的序号（1 主菜单 … 9 输入异常捕获），0 为退出入口。

### 网页版（附加演示，可选）

```bash
java -cp out/production/CampusBill account.WebServer    # 浏览器打开 http://localhost:8080
# 端口被占用时可指定端口，例如：java -Dport=9090 -cp out/production/CampusBill account.WebServer
```

- 访问 `http://localhost:8080/` 即自动返回 `web/index.html`，纯原生 HTML/CSS/JS，**无任何第三方库、无 CDN、无需联网**；
- 网页版与命令行版**共用同一个项目根目录 `bill.txt`**，但两套业务层各自持有内存账本，
  所以不要同时运行 `Main` 与 `WebServer`（后写者会覆盖先写者）；
- 启动后终端会打印前端目录、数据文件路径与接口清单，按 `Ctrl + C` 结束服务。

#### 网页版功能一览（黄绿主题）

| 页签 | 功能 |
|---|---|
| 🏠 总览 | 顶部问候与账本摘要、4 张 KPI 卡（总收入 / 总支出 / 结余 / 本月支出，数字滚动动画）、支出分类环形图（内联 SVG，带分类 emoji 图例与金额占比）、最近 6 个月收支柱状图（超支月份标红）、最近 5 笔账单、本月预算卡片 |
| 📝 记一笔 | 支出/收入分段切换（emoji 图标）、类别下拉 + 自定义类别、金额校验与快捷金额按钮（5/10/20/50/100/200）、日期快捷「今天/昨天」、备注、按 `Ctrl+Enter` 提交；修改模式下可改类型并保留自定义类别 |
| 🧾 账单明细 | 5 种排序、类型筛选、类别筛选、关键词搜索（类别/备注）、起止日期筛选、筛选后**收入小计 / 支出小计 / 净额**、分页（每页 8 条）、当前筛选结果导出 CSV（UTF-8 BOM，Excel 直接打开不乱码）、修改/删除（删除有确认弹窗） |
| 📈 统计分析 | 6 张洞察卡（总收入、总支出、结余、平均每笔支出、花钱最多的类别、超支月份数）、分类支出明细（前三名奖牌图标 + 占比进度条）、月度收支统计表（超支/结余徽章） |
| 🎯 预算设置 | 月度总预算 + 各支出类别预算（仅保存在本机 `localStorage`，不上传服务器、不写入 `bill.txt`），使用率进度条：`<80%` 绿色、`80%~100%` 黄色提醒、`≥100%` 红色超支告警；总览页同步显示 |

#### 网页版交互与健壮性

- **主题**：默认黄绿色浅色主题，右上角 🌙/☀️ 一键切换暗色主题，选择保存在 `localStorage`（键 `campusbill_theme_v1`），刷新后保持；
- **图标**：页签、KPI、按钮、分类、奖牌、警告等均使用 emoji / 内联 SVG / 内联 SVG favicon，无外部图片资源；
- **响应式**：980px 断点单列化图表，640px 断点适配手机（页签自动换行 3+2、环形图图例折行完整显示、表格容器横向滑动并给出提示）；
- **状态反馈**：右上角连接状态灯（已连接/未连接）、成功/提示/错误 Toast、按钮提交期间禁用、空数据占位、表单字段级错误提示；
- **离线容错**：后端不可用时展示「无法连接后端服务」错误面板（含启动命令提示），点击「重试连接」可恢复；筛选/刷新失败有明确提示；
- **键盘**：`Esc` 取消修改或关闭弹窗，`Ctrl+Enter` 提交表单；
- **安全**：静态文件路径经 `normalize()` 后校验必须位于 `web/` 目录内，防止 `../` 目录穿越；接口对非法规格返回 400 JSON，方法不允许返回 405 + `Allow` 头；前端统一 `esc()` 转义输出防 XSS。

#### 接口清单

| 方法与路径 | 参数 | 说明 |
|---|---|---|
| `GET /api/meta` | — | 返回支出/收入类别清单、排序方式清单（供下拉框渲染） |
| `GET /api/bills` | `sort`（`DATE_DESC` / `DATE_ASC` / `AMOUNT_DESC` / `AMOUNT_ASC` / `ADDED_DESC`） | 按指定排序返回账单列表，每项含显示序号 `no`、`type`、`category`、`amount`、`date`、`remark` |
| `POST /api/bills` | `type`（可省略，默认 `支出`）、`category`、`amount`、`date`、`remark` | 新增账单，立即写回 `bill.txt` |
| `POST /api/bills/update` | `sort`、`no`、`type`（可省略则保持原类型）、`category`、`amount`、`date`、`remark` | 按当前排序下的显示序号修改；**支持同时修改收入/支出类型**；序号不存在返回 400 |
| `POST /api/bills/delete` | `sort`、`no` | 按当前排序下的显示序号删除；序号不存在返回 400 |
| `GET /api/stats` | `mode=category`（默认）或 `mode=month` | 分类模式返回 `totalIncome`、`totalExpense`、`balance`、`incomeCount`、`expenseCount`、`averageExpense`、`total`、`top`、`items[{name,amount,percent}]`；月度模式返回 `items[{month,income,expense,balance}]`（月份升序） |

统一返回 JSON：成功 `{"ok":true,...}`；失败为 HTTP 400 + `{"ok":false,"message":"中文原因"}`。
支持 `OPTIONS` 预检（204 + CORS 头），便于前端跨源调试；`/api/` 下的未知路径返回 404 JSON。

## 三、数据持久化（功能 8 / 功能 9）

- 数据文件：项目根目录 `bill.txt`（UTF-8，每行一条账单，字段用英文逗号分隔）：

```
支出,学习,25.0,2026-12-24,笔记本
收入,奖学金,1000.0,2026-12-24,自强之星
支出,餐饮,25.5,2026-12-24,注释回归
```

- 写入格式固定为「类型,类别,金额,日期,备注」，由 `Bill.toFileLine()` 提供（多态写入收入/支出）；
  类别中的英文逗号统一转中文逗号、类别/备注中的换行压成空格，保证“一行一条”结构不被破坏；
- 读取时使用 `split(",", 5)`，只切前 4 个逗号，**备注中再出现英文逗号也能完整保留**；
- 兼容 Windows 记事本保存的 **UTF-8 BOM**：文件首行自动去除 `\uFEFF` 再解析；
- **启动时**自动读取 `bill.txt`（文件不存在则以空白账本启动）；选 `8` 手动保存，选 `0` 退出时**自动保存**；
- **原子保存**：先写 `bill.txt.tmp`，再 `Files.move(..., REPLACE_EXISTING, ATOMIC_MOVE)` 原子替换正式文件
  （极端文件系统不支持原子移动时退化为普通替换）；写入中途异常不会留下“半截账单”；
- **坏行容错**：字段不足、类别为空、金额非数字/NaN/Infinity/≤0、日期格式错、未知类型（非“收入/支出”）时，
  只打印 `[警告] 跳过损坏的数据行：…（原因：…）`，其余账单照常加载；不再静默丢弃未知类型数据。

> 说明：`data/bills.txt` 是旧版目录结构遗留的备份文件（内容与根目录示例数据相同），**程序不读取也不写入它**，
> 提交时保留或删除均可；README、PPT 与演示中请统一口称为项目根目录的 `bill.txt`。

## 四、几个交互细节

1. **功能 3 查看全部**：先选显示顺序（日期升降序 / 金额升降序 / 添加顺序，选 `0` 沿用当前排序），
   列表里的"编号"就是当前显示顺序的 1..N；功能 5、6 也按这个编号定位，看到几号就操作几号。
2. **功能 4 按类别筛选**：类别清单是支出类别 + 收入类别合并去重（餐饮/购物/学习/交通/娱乐/其他/生活费/兼职/奖学金/红包），
   输 `0` 可手动输入清单外的自定义类别；结果区给出收入小计、支出小计、净额三行。
3. **功能 5 删除**：先展示列表与待删除账单详情，再询问 `确认删除？输入 y 确认，其他任意键取消：`，避免误删。
4. **功能 6 修改**：五项信息都支持"直接回车 = 保持原值"；备注输入 `-` 表示清空；
   类型可以从收入改成支出（或反过来），此时会新建同编号的另一种子类对象替换原对象，编号保持不变；
   **修改完成后按“修改后的对象”在新排序视图中重新定位编号并显示**，即使改了日期或金额导致排序位置变化，显示的编号也正确。
5. **功能 9 输入异常**：所有键盘输入都走 `InputUtil` 的"循环直到输入合法"，常见提示如下：

| 手误 | 提示 |
|---|---|
| 该输数字却输字母 | `[提示] "abc" 不是合法数字，请重新输入！` |
| 金额输入 0 或负数 | `[提示] 金额必须大于 0，请重新输入！` |
| 金额输入 NaN / Infinity | `[提示] 金额必须是有效数字（不能是 NaN / Infinity），请重新输入！` |
| 日期格式错误 | `[提示] 日期格式应为 yyyy-MM-dd（如 2026-03-01），请重新输入！` |
| 序号超出范围 | `[提示] 请输入 x ~ y 之间的整数！` |
| 必填项为空 | `[提示] 输入不能为空，请重新输入！` |
| 输入流提前结束（EOF / Ctrl+Z / 管道关闭） | `[提示] 检测到输入流结束（EOF），已跳过未完成的操作并自动保存。`（不打印堆栈，已完成修改照常落盘） |

## 五、2026-12-24 修复与升级记录

### 1. 代码 Bug 修复

| # | 原问题 | 修复方式 |
|---|---|---|
| 1 | 备注含英文逗号时，重新加载后备注被截断；备注/类别含换行会破坏文件行结构 | `BillFileDao.parseLine` 改为 `split(",", 5)`；`Bill.toFileLine`、`BillService.cleanCategory/cleanRemark` 统一清洗换行与类别逗号 |
| 2 | 修改日期/金额后排序位置变化，`modifyBill` 仍用旧编号查询并显示，导致“修改后（编号 X）”指错账单 | `BillManager.updateBillByNo` 返回修改后的 `Bill`；`Main.modifyBill` 用 `sortedView().indexOf(updated)` 重新定位显示编号 |
| 3 | Windows 记事本保存的 UTF-8 BOM 使首行类型变成 `\uFEFF支出`，整行被跳过 | `BillFileDao.loadFromFile` 读取首行时去除 `\uFEFF` |
| 4 | `NaN`、`Infinity` 使 `amount <= 0` 为 false，绕过金额校验（命令行、网页、文件加载均有风险） | 三处入口（`Bill.setAmount`、`InputUtil.readAmount`、`WebServer.parseAmount`）以及 DAO 解析统一增加 `Double.isFinite` 校验 |
| 5 | 文件行类型未知时 `parseLine` 返回 `null` 被静默忽略；加载时不校验类别、金额 ≤0 等 | `parseLine` 改为抛异常并打印带原因的 `[警告]`，同时校验类别非空、金额有限且 >0、日期格式、类型合法 |
| 6 | 输入流 EOF 时 `NoSuchElementException` 未捕获，直接打印堆栈且跳过退出自动保存 | `InputUtil.nextLine` 抛出带中文说明的 `NoSuchElementException`；`Main.main` 用 try-catch 包住主循环，提示后照常执行退出自动保存 |
| 7 | 网页编辑自定义类别账单时，下拉框找不到该类别导致显示被重置为第一项 | `fillCategorySelect` 保留未知的当前选中类别并动态补一个选项 |
| 8 | 网页新增账单后表单重置把类型/日期也重置，连续记账时类型回到“支出” | 新增成功后恢复 `keepType` 与 `keepDate`，只清空类别/金额/备注 |
| 9 | （加固）保存直接覆盖 `bill.txt`，写到一半失败会损坏原文件 | 先写 `bill.txt.tmp`，再 `Files.move` 原子替换，异常时清理临时文件（`BillFileDao.saveToFile`） |
| 10 | （体验）命令行删除无确认；网页不支持改收/支类型；网页序号不存在返回 HTTP 200 | 命令行增加 `y` 二次确认；`BillService.update` 与 `/api/bills/update` 支持 `type`；网页不存在序号返回 HTTP 400 JSON |

### 2. 网页版升级（黄绿系 + emoji/SVG 图标）

- 由原来的单页表单升级为 **5 个页签**：🏠 总览 / 📝 记一笔 / 🧾 账单明细 / 📈 统计分析 / 🎯 预算设置；
- 新增 KPI 卡片、SVG 分类环形图、近 6 月收支柱状图、最近账单、6 张统计洞察卡、筛选小计、分页、CSV 导出、删除确认弹窗、预算进度条与三级告警、暗色主题、离线错误面板与重试；
- 全站黄绿色系（`#f5f8ec` 底、`#558b2f` / `#9ccc65` 主色、`#fdd835` 点缀），分类与账目全部配 emoji 图标；
- 修复错误面板不显示（缺少 `active` 类）、手机端页签/环形图图例被裁剪、分页按钮换行等问题；
- 前端零依赖、零构建、零外链，打开 `http://localhost:8080` 即用。

## 六、源码结构

```
src/account/
├── Bill.java                   账单抽象父类（封装 + 抽象类 + 自动编号 + 表格行 + 文件行 + 换行/逗号清洗）
├── IncomeBill.java             收入账单（继承 + 多态）
├── ExpenseBill.java            支出账单（继承 + 多态）
├── SortMode.java               显示顺序枚举 + 比较器（功能3）
├── Statistics.java             统计行为接口（功能7）
├── CategoryStatistics.java     报表一：收支总览 + 各类别花费（功能7）
├── MonthlyStatistics.java      报表二：按月收支结余（功能7）
├── InvalidAmountException.java 自定义受检异常：金额必须大于 0 且有限（功能9）
├── InputUtil.java              键盘输入与异常捕获（功能9）
├── BillFileDao.java            bill.txt 读写（功能8）+ BOM/坏行容错（功能9）+ 原子保存
├── BillManager.java            业务层核心：功能 2/3（徐）、4/5/6（金）、7/8（师）
├── Main.java                   命令行入口：功能 1/2/3（徐）、4/5/6（金）、7/8/9（师）
├── BillService.java            网页版业务层（附加演示）
└── WebServer.java              网页版入口：JDK 内置 HttpServer + JSON 接口（附加演示）
```

项目根目录另有 `web/index.html`（网页版前端，单文件含 CSS/JS/内联 SVG）、`bill.txt`（数据文件）、
`data/bills.txt`（旧版备份，程序不读写）、`.idea/` + `CampusBill.iml`（IDEA 配置）。

## 七、涉及的核心知识点（与代码行标签 ①–⑩ 一一对应）

| 编号 | 知识点 | 在本项目中的体现 | 涉及文件（行内标签数） |
|---|---|---|---|
| ① | **封装** | `Bill` 五个属性全部 `private` + getter/setter；`id` 只读无 setter；`protected` 构造仅供子类；`InputUtil` 私有扫描器；业务层 `private final List<Bill>` | `Bill`(4)、`BillManager`(1)、`BillService`(1)、`InputUtil`(1) |
| ② | **继承** | `IncomeBill` / `ExpenseBill` `extends Bill`，`super(...)` 复用父类构造；网页改类型时用 `protected` 构造保持原编号 | `Bill`(1)、`IncomeBill`(2)、`ExpenseBill`(2)、`BillManager`(1)、`BillService`(2) |
| ③ | **多态** | 父类引用 `Bill` 指向不同子类对象，`getType()` / `toFileLine()` 动态绑定；接口引用 `Statistics` 指向 `CategoryStatistics` / `MonthlyStatistics` | `Bill`(3)、`BillFileDao`(3)、`BillManager`(7)、`BillService`(3)、`CategoryStatistics`(1)、`ExpenseBill`(2)、`IncomeBill`(2)、`Main`(2)、`MonthlyStatistics`(1)、`WebServer`(3) |
| ④ | **抽象类** | `Bill` 为 `abstract` 类，声明抽象方法 `getType()`，公共字段与模板方法（`getDetailLine` / `toFileLine`）只写一份 | `Bill`(2)、`IncomeBill`(1)、`ExpenseBill`(1)、`BillFileDao`(1)、`BillManager`(1)、`Main`(1)、`BillService`(1) |
| ⑤ | **接口** | `Statistics` 只约定 `getName()` / `showReport()`，`BillManager.showStatistics` 面向接口编程，新增统计报表无需改调用方 | `Statistics`(2)、`CategoryStatistics`(1)、`MonthlyStatistics`(1)、`BillManager`(1)、`Main`(1) |
| ⑥ | **集合框架**（含泛型 / Lambda / Stream） | `ArrayList`、`LinkedHashSet` 去重、`LinkedHashMap` / `HashMap` 汇总、`Map.merge`、`computeIfAbsent`、`List.sort`、增强 for、Stream + Comparator、`clone()` 保护常量数组 | `BillFileDao`(1)、`BillManager`(8)、`BillService`(4)、`CategoryStatistics`(4)、`Main`(1)、`MonthlyStatistics`(4)、`SortMode`(1)、`Statistics`(1)、`WebServer`(4) |
| ⑦ | **异常处理** | 自定义受检异常 `InvalidAmountException`；`NumberFormatException`、`DateTimeParseException`、`IOException`、`NoSuchElementException`、`IllegalArgumentException`；坏行容错与 Web 统一 JSON 错误 | `Bill`(1)、`InputUtil`(6)、`InvalidAmountException`(2)、`BillFileDao`(6)、`BillManager`(1)、`Main`(5)、`BillService`(2)、`WebServer`(4) |
| ⑧ | **IO 流** | 字节流 → 字符流（UTF-8）→ 缓冲流读写 `bill.txt`；try-with-resources 自动关流；NIO.2 `Files.move` 原子替换、`Files.readAllBytes` 读静态文件 | `Bill`(1)、`BillFileDao`(3)、`BillManager`(2)、`BillService`(3)、`WebServer`(2) |
| ⑨ | **枚举 + Comparator** | `SortMode` 把“排序方式”与比较器封装成枚举常量，`comparator()` 返回 `Comparator<Bill>`，`fromKey()` 供网页字符串转枚举；`List.sort(mode.comparator())` | `SortMode`(2)、`BillManager`(1)、`BillService`(1)、`Main`(1)、`MonthlyStatistics`(1)、`WebServer`(2) |
| ⑩ | **网络编程**（附加演示） | JDK 内置 `HttpServer` / `HttpExchange`；HTTP 方法分发、状态码 200/204/400/404/405、`Allow` 与 `Content-Type` 响应头、CORS、`URLDecoder` UTF-8 解码、手工 JSON 序列化、静态资源目录穿越防护 | `WebServer`(10) |

> 标签使用说明：在 IDEA 中全局搜索 `【知识点` 即可逐条跳转；每个文件头部还有「本文件知识点：…」汇总。
> 原 README 列出的第 10 项“按编号定位 + 就地修改”属于业务实现技巧，已并入功能 6 说明与 `BillManager.updateBillByNo` 注释中，
> 不占用 ①–⑩ 编号，保证代码标签、README 与答辩 PPT 口径一致。

## 八、提交须知

- 交付物统一以组号命名：`<组号>.zip`（作品源码+数据+网页）、`<组号>.docx`（报告）、`<组号>.mp4`（演示视频）、`<组号>.pptx`（答辩 PPT）；
- 压缩包内保持项目根目录结构（含 `src/`、`web/`、`bill.txt`、`README.md`），不要包含 `out/` 下临时编译产物以外的无关大文件；
- 提交前建议双击运行一次 `account.Main` 与 `account.WebServer`，确认根目录 `bill.txt` 干净、网页截图与 PPT 为最新黄绿版；
- 数据库说明：本项目为文件持久化（`bill.txt` 文本表结构：类型 / 类别 / 金额 / 日期 / 备注），未使用关系型数据库；
  PPT/报告中的“数据表结构”可直接按这 5 个字段 + 含义 + 示例说明。
