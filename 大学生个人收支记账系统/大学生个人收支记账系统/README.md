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
| 5 | **按编号定位并删除指定账单** | 金同学 | `Main.deleteBill()`；`BillManager.getBillCount()`、`deleteBillByNo()` |
| 6 | **按编号定位并修改已有账单**（类型、金额、分类、日期、备注 五项全可改） | 金同学 | `Main.modifyBill()` 与 4 个 `read*OrKeep()`；`BillManager.updateBillByNo()` |
| 7 | **消费统计**：总收入、总支出、结余、各类别花费（含占比、按月明细） | 师同学 | `Main.showStatistics()`；`BillManager.showStatistics()`；`Statistics`、`CategoryStatistics`、`MonthlyStatistics` |
| 8 | **数据持久化**：启动自动读取 `bill.txt`、退出自动保存（并可手动保存） | 师同学 | `Main.main()`（启动 `init()`、退出 `saveBills()`）、`Main.saveBills()`；`BillManager.init()`、`saveBills()`；`BillFileDao` |
| 9 | **输入异常捕获**：字母代替数字、负数金额、日期/序号非法等提示并重输，程序不崩溃 | 师同学 | `InputUtil`（`readInt`/`readAmount`/`readDate`/`readNonEmptyString`/`readLine`）、`InvalidAmountException`、`BillFileDao` 坏行容错 |
| 0 | 退出系统（退出前自动保存） | 徐同学（退出）/ 师同学（保存） | `Main.main()` |

> **注释约定**：每个文件头部都写明「本文件所属区块 + 涉及功能 + 负责人」；
> 文件内部再用 `区块①/②/③ … 负责人：X同学 ｜ 功能 N：…` 分段，
> 每个方法上方都有 `【功能N｜…】负责人：X同学` 的标注，因此九项功能与三位负责人完全一一对应。

## 二、运行方法

**必须在项目根目录（本 README 所在目录，即含 `bill.txt` 的那一层）执行**，`bill.txt` 是相对工作目录的路径。

### 命令行版（作业主体）

```bash
# 编译（JDK 17+，无任何第三方依赖）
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
```

接口：`/api/meta`、`/api/bills`(GET/POST)、`/api/bills/update`、`/api/bills/delete`、`/api/stats`。
网页版与命令行版**共用同一个 `bill.txt`**，但两套业务层各自持有内存账本，
所以不要同时运行 `Main` 与 `WebServer`（后写者会覆盖先写者）。

## 三、数据持久化（功能 8）

- 数据文件：项目根目录 `bill.txt`（UTF-8，每行一条账单，字段用英文逗号分隔）：

```
支出,学习,25.0,2026-12-24,笔记本
收入,奖学金,1000.0,2026-12-24,自强之星
支出,餐饮,25.5,2026-12-24,注释回归
```

- 写入格式固定为「类型,类别,金额,日期,备注」，由 `Bill.toFileLine()` 提供（多态写入收入/支出）；
- 程序**启动时**自动读取 `bill.txt`（文件不存在则以空白账本启动）；
- 选 `8` 手动保存，选 `0` 退出时**自动保存**；
- 文件某行损坏时只打印"跳过损坏的数据行"，其余账单照常加载（功能 9 的容错）。

> 说明：`data/bills.txt` 是旧版数据文件，内容已迁移到根目录 `bill.txt`，保留仅作备份，程序不再读写它。

## 四、几个交互细节

1. **功能 3 查看全部**：先选显示顺序（日期升降序 / 金额升降序 / 添加顺序，选 `0` 沿用当前排序），
   列表里的"编号"就是当前显示顺序的 1..N；功能 5、6 也按这个编号定位，看到几号就操作几号。
2. **功能 4 按类别筛选**：类别清单是支出类别 + 收入类别合并去重（餐饮/购物/学习/交通/娱乐/其他/生活费/兼职/奖学金/红包），
   输 `0` 可手动输入清单外的自定义类别；结果区给出收入小计、支出小计、小计三行。
3. **功能 6 修改**：五项信息都支持"直接回车 = 保持原值"；
   类型可以从收入改成支出（或反过来），此时会新建同编号的另一种子类对象替换原对象，编号保持不变；
   备注输入 `-` 表示清空。
4. **功能 9 输入异常**：所有键盘输入都走 `InputUtil` 的"循环直到输入合法"，常见提示如下：

| 手误 | 提示 |
|---|---|
| 该输数字却输字母 | `[提示] "abc" 不是合法数字，请重新输入！` |
| 金额输入 0 或负数 | `[提示] 金额必须大于 0，请重新输入！` |
| 日期格式错误 | `[提示] 日期格式应为 yyyy-MM-dd（如 2026-03-01），请重新输入！` |
| 序号超出范围 | `[提示] 请输入 x ~ y 之间的整数！` |
| 必填项为空 | `[提示] 输入不能为空，请重新输入！` |

## 五、源码结构

```
src/account/
├── Bill.java                   账单抽象父类（封装 + 抽象类 + 自动编号 + 表格行 + 文件行）
├── IncomeBill.java             收入账单（继承 + 多态）
├── ExpenseBill.java            支出账单（继承 + 多态）
├── SortMode.java               显示顺序枚举 + 比较器（功能3）
├── Statistics.java             统计行为接口（功能7）
├── CategoryStatistics.java     报表一：收支总览 + 各类别花费（功能7）
├── MonthlyStatistics.java      报表二：按月收支结余（功能7）
├── InvalidAmountException.java 自定义异常：金额必须大于 0（功能9）
├── InputUtil.java              键盘输入与异常捕获（功能9）
├── BillFileDao.java            bill.txt 读写（功能8）+ 坏行容错（功能9）
├── BillManager.java            业务层核心：功能 2/3（徐）、4/5/6（金）、7/8（师）
├── Main.java                   命令行入口：功能 1/2/3（徐）、4/5/6（金）、7/8/9（师）
├── BillService.java            网页版业务层（附加演示）
└── WebServer.java              网页版入口：JDK 内置 HttpServer + JSON 接口（附加演示）
```

项目根目录另有 `web/index.html`（网页版前端）、`bill.txt`（数据文件）、`.idea/` + `CampusBill.iml`（IDEA 配置）。

## 六、涉及的核心知识点

1. **封装**：`Bill` 全部属性私有 + getter/setter，`setAmount()` 校验金额必须大于 0
2. **继承**：`IncomeBill` / `ExpenseBill` 继承抽象类 `Bill`
3. **多态**：父类引用指向子类对象（`Bill b = new ExpenseBill(...)`）、接口引用指向实现类（`Statistics s = new CategoryStatistics()`）
4. **抽象类**：`Bill` 定义公共属性与抽象方法 `getType()`
5. **接口**：`Statistics` 统计接口，两个实现类分别做总览/类别与月度统计
6. **集合框架**：`ArrayList<Bill>` 存账单，`HashMap` 做类别/月度汇总，`LinkedHashSet` 做类别去重
7. **IO 流**：`BufferedReader` / `BufferedWriter`（UTF-8 字符流）读写 `bill.txt`，try-with-resources 自动关流
8. **异常处理**：自定义受检异常 `InvalidAmountException`；捕获 `NumberFormatException`、`DateTimeParseException`、`IOException`
9. **枚举 + 比较器**：`SortMode` 把"排序方式"与"排序动作"解耦
10. **按编号定位 + 就地修改**：`getBillByNo()` 返回集合中的对象引用，直接改字段不增删元素（避免并发修改异常）

## 七、提交须知

按老师要求，提交时把整个文件夹压缩打包，压缩包以**组号**命名（如第 3 组 → `3.zip`），上传 FTP。
