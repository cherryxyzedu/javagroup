# 大学生个人收支记账系统（CampusBill）

《Java 程序设计》期末大作业 —— 字符界面记账软件。

## 功能清单

| 序号 | 功能 | 说明 |
|---|---|---|
| 1 | 添加支出记录 | 类别快捷选择 + 金额校验 + 日期（回车默认今天）+ 备注 |
| 2 | 添加收入记录 | 生活费 / 兼职 / 奖学金 / 红包等 |
| 3 | 查看全部账单 | 表格化输出全部记录 |
| 4 | 按类别筛选账单 | 类别清单按序号选（餐饮、购物、学习、娱乐、兼职等）或手动输入类别名；列出明细并给出收入 / 支出分列小计 |
| 5 | 账单管理（子菜单） | 进入后选 `1` 删除账单、`2` 修改账单、`0` 返回；删除按编号定位，编号不存在时友好提示 |
| 5 → 2 | 修改已有账单信息 | 按编号修改类别、金额、日期、备注；每项直接回车保持原值，金额 / 日期带异常校验，输入 `-` 可清空备注 |
| 6 | 分类统计报表 | 按类别汇总支出，找出花钱最多的类别 |
| 7 | 月度收支统计 | 按月汇总收入 / 支出 / 结余，超支预警 |
| 8 | 保存到文件 | 写入 `data/bills.txt`（退出时也会自动保存） |
| 0 | 退出系统 | 退出前自动持久化 |

> 说明：功能 4、5 及修改账单均属**金同学**负责区块；本次在这两个功能上做了补全（详见下方「本次修改说明」）。
> 修改账单没有占用新的主菜单序号，而是挂在功能 5 的子菜单下，因此 `showMenu()` / `switch` 等冻结契约无需改动。

## 运行方法

在项目根目录（本 README 所在目录）执行：

```bash
# 编译（Windows 把冒号换成分号）
javac -encoding UTF-8 -d out src/account/*.java

# 运行
java -cp out account.Main        # Linux / macOS
java -cp out; account.Main       # Windows
```

> 也可直接把 `src/account` 下的 `.java` 文件导入 IDEA / Eclipse 运行 `Main`。
> 首次运行会自动创建 `data` 目录；历史数据在每次启动时自动加载。

## 新增功能使用说明

### 一、按类别筛选账单（主菜单 `4`）

进入后先显示一张合并去重后的类别清单，输入序号即可筛选；输入 `0` 则手动输入类别名（兼容清单外的自定义类别）。

```
请选择要查询的类别：
  1. 餐饮        2. 购物        3. 学习        4. 交通        5. 娱乐
  6. 其他        7. 生活费      8. 兼职        9. 奖学金      10. 红包
  0. 手动输入类别名
请输入序号：8
========== 类别【兼职】的账单（共 1 条）==========
编号   类型   类别     金额(￥)      日期           备注
------------------------------------------------------
6    收入   兼职     800.00     2026-03-05   周末家教
------------------------------------------------------
收入小计：￥800.00
支出小计：￥0.00
小计：￥800.00
```

- 序号 `1~10` 覆盖支出类别（餐饮、购物、学习、交通、娱乐、其他）与收入类别（生活费、兼职、奖学金、红包）。
- 结果区除明细外，新增**收入小计 / 支出小计 / 小计**三行；筛"餐饮"只出支出，筛"兼职"只出收入。
- 类别不存在时提示「没有找到该类别的记录。」

### 二、修改已有账单信息（主菜单 `5` → 子菜单 `2`）

主菜单选 `5` 进入账单管理子菜单：

```
--------------- 账单管理 ---------------
  1. 删除账单        2. 修改账单
  0. 返回上级菜单
----------------------------------------
```

选 `2` 后：先展示全部账单 → 输入要修改的编号 → 显示当前账单 → 依次输入 4 项新值 → 提交并打印修改后的明细。

**四项输入规则（关键：直接回车 = 保持原值）**

| 项目 | 可输入内容 | 非法输入处理 |
|---|---|---|
| 新类别 | 回车保持；清单序号；或直接写类别名 | 序号越界提示后重输 |
| 新金额 | 回车保持；大于 0 的数字（自动保留两位小数） | 非数字抓 `NumberFormatException`、`<=0` 提示后重输 |
| 新日期 | 回车保持；`yyyy-MM-dd` | 格式错误抓 `DateTimeParseException` 后重输 |
| 新备注 | 回车保持；任意文本；输入 `-` 表示清空备注 | 无 |

**操作示例**（把编号 1 的金额 25.5 改为 38.8、备注改为"食堂午饭加鸡腿"，其余回车保持）：

```
请输入要修改的账单编号：1
当前账单：1    支出   餐饮     25.50      2026-03-01   食堂午饭
[提示] 以下各项直接回车 = 保持原值
新类别（回车 = 保持【餐饮】，可输序号或类别名）：
新金额（￥，回车 = 保持 25.5）：38.8
新日期（yyyy-MM-dd，回车 = 保持 2026-03-01）：
新备注（回车 = 保持【食堂午饭】，输入 - 清空）：食堂午饭加鸡腿
[成功] 已修改编号为 1 的账单，最新信息：
1    支出   餐饮     38.80      2026-03-01   食堂午饭加鸡腿
[提示] 修改已写入内存账本，选择 8 或退出系统时会自动保存到文件。
```

> 修改只作用于内存账本，选 `8` 或选 `0` 退出时由原有持久化逻辑统一写入 `data/bills.txt`。
> 不提供修改"收入/支出"类型：类型由 `getType()` 决定文件行格式与统计口径，父类未预留 setter。

### 三、删除账单（主菜单 `5` → 子菜单 `1`）

流程与原来完全一致：展示全部账单 → 输入编号 → `deleteBillById` 删除并提示；编号不存在时提示「未找到编号为 … 的账单」。该功能本次**未改动逻辑**，只是被收进子菜单。

## 本次修改说明（负责人：金同学）

### 改动范围

**只修改了 2 个文件的「金同学」负责区块**，代码里每处改动都用 `★【本次新增/修改 …】` 标注：

| 标注 | 文件 | 位置 | 内容 |
|---|---|---|---|
| A | `BillManager.java` | 文件头 | 更新"功能 6 尚未接入"为已实现，并列出全部改动范围 |
| B | `BillManager.java` | 新增 `getAllCategories()` | 功能 4 类别清单数据源 |
| C | `BillManager.java` | 增强 `findByCategory()` | 收入 / 支出分列小计 |
| D | `BillManager.java` | 新增 `findBillById(int)` | 按编号定位账单对象 |
| E | `BillManager.java` | 新增 `updateBillById(...)` | 功能 6 修改账单核心方法 |
| F | `Main.java` | 改 `queryByCategory()` | 类别清单按序号选 + 手动输入兜底 |
| G | `Main.java` | 改 `deleteBill()` | case 5 扩展为「删除 / 修改」子菜单 |
| H | `Main.java` | 新增 `deleteBillById()` | 原删除方法体原样抽出，逻辑零改动 |
| I | `Main.java` | 新增 `modifyBill()` | 修改功能交互主流程 |
| J-1~J-4 | `Main.java` | 新增 4 个输入辅助方法 | 类别 / 金额 / 日期 / 备注「回车保持原值」+ 异常捕获 |

**未改动**：徐同学的 `showMenu()`、`switch`、两套类别常量、`chooseCategory`、`showAllBills`、`printTableHeader`；师同学的 `InputUtil`、`BillFileDao`、`init/saveBills`、两个统计实现类；`Bill.java`（直接复用预留 setter）；公共 `import` 区（新代码中的日期与日期异常统一用完全限定名 `java.time.LocalDate` / `java.time.format.DateTimeParseException`）。

### 功能 4「按类别筛选」怎么实现的

1. **类别清单**：`getAllCategories()` 只读徐同学定义的 `EXPENSE_CATEGORIES` 与 `INCOME_CATEGORIES`（同类内 `private` 可见，不修改其定义），用 `ArrayList.contains` 去重、按「先支出后收入」固定顺序合并，最后 `toArray(new String[0])` 返回 `String[]`。返回数组而非 `List`，使 `Main` 侧无需新增 import。
2. **交互**：`queryByCategory()` 逐条打印编号，`InputUtil.readInt` 把序号限制在 `0~categories.length`；选 `0` 时仍用 `readNonEmptyString` 保证类别非空，兼容清单外的自定义类别。
3. **业务**：`findByCategory()` 保留原有 `getCategory().equals(category)` 精确匹配与明细打印，遍历结果时用 `getType()` 多态判别收支，分别累加 `incomeSum` / `expenseSum`，最后与原有合计 `sum` 一起输出三行小计。

### 功能 6「修改账单」怎么实现的

1. **入口设计**：主菜单 `0~8` 已满且 `showMenu()`/`switch` 属于冻结契约，因此把修改挂在**金同学负责的 case 5** 下做子菜单分发，不新增也不改动任何菜单项。
2. **定位**：`showAllBills()` + `getBillCount()==0` 判空 → `readInt` 读编号 → `findBillById(id)` 返回 `ArrayList` 中真实对象的 `Bill` 父类引用（多态，实际可能是 `IncomeBill`/`ExpenseBill`）→ 打印当前明细。
3. **采集**：四项新值各由一个「回车保持原值」辅助方法读取，避免误改不想动的字段；金额用 `Double.parseDouble` + `catch(NumberFormatException)` + `<=0` 判断循环重输并四舍五入两位小数；日期用 `LocalDate.parse` + `catch(DateTimeParseException)` 循环重输；因 `InputUtil.readLine` 会 `trim` 且允许空串，约定 `-` 为备注清空标记。
4. **落库**：`updateBillById` 先 `findBillById` 定位，再用父类预留的 `setAmount()` 赋值并捕获受检异常 `InvalidAmountException`（**复用而不是绕过**原有业务校验，形成双保险），其余用 `setCategory` / `setDate` / `setRemark` 覆盖，最后 `getDetailLine()` 打印新明细。
5. **为何不用改持久化**：修改的是集合中已存在的对象引用，不增删元素，不会触发并发修改异常；退出或功能 8 时师同学的 `toFileLine()` 会自动写出新值，故 IO 层零改动。

### 涉及的新知识点

- **受检异常的复用**：`setAmount()` 原本是"死代码"，本次接入后被真正调用并 `catch (InvalidAmountException e)` 转成中文提示。
- **多态引用就地修改**：拿到 `Bill` 父类引用后调 setter，运行时仍是原来的子类对象，类型标识 `getType()` 不受影响。
- **集合遍历安全**：修改只改字段、不改 `ArrayList` 结构，与删除（增强 for 中 `remove` 后立即 `return`）同样避免并发修改异常。
- **输入容错的一致性**：新增辅助方法沿用 `InputUtil` 的「循环直到输入正确」思路，但不修改师同学的工具类。

## 涉及的核心知识点

1. **封装**：`Bill` 实体类全部属性私有 + getter/setter，`setAmount()` 中做合法性校验
2. **继承**：`IncomeBill` / `ExpenseBill` 继承抽象类 `Bill`
3. **多态**：父类引用指向子类对象（`Bill b = new ExpenseBill(...)`）；接口引用指向实现类（`Statistics s = new CategoryStatistics()`）
4. **抽象类**：`Bill` 定义公共属性与抽象方法 `getType()`
5. **接口**：`Statistics` 统计接口，两个实现类分别做分类 / 月度统计
6. **集合框架**：`ArrayList<Bill>` 存储账单；`HashMap` 做分类 / 月度汇总
7. **IO 流**：`BufferedReader` / `BufferedWriter`（UTF-8 字符流）读写 `data/bills.txt`
8. **异常处理**：自定义异常 `InvalidAmountException`；捕获 `NumberFormatException`、`DateTimeParseException`、`IOException`
9. **受检异常复用**：功能 6 调用预留的 `setAmount()` 并捕获 `InvalidAmountException`，让原本的"死代码"真正生效
10. **按编号定位 + 就地修改**：`findBillById()` 返回集合中的对象引用，直接调 setter 更新字段，不增删元素（避免并发修改异常）

## 源码结构

```
src/account/
├── Bill.java                  账单抽象父类（封装 + 抽象类）
├── IncomeBill.java            收入账单（继承）
├── ExpenseBill.java           支出账单（继承）
├── Statistics.java            统计行为接口
├── CategoryStatistics.java    分类统计（接口实现类，HashMap）
├── MonthlyStatistics.java     月度统计（接口实现类，HashMap）
├── InvalidAmountException.java 自定义异常
├── BillFileDao.java           文件读写（IO 流 + 异常处理）
├── InputUtil.java             键盘输入工具（异常统一处理）
├── BillManager.java           业务逻辑核心（ArrayList）★本次改动：类别清单 / 分列小计 / 按编号定位与修改
└── Main.java                  程序入口（菜单交互）★本次改动：类别序号筛选 / 账单管理子菜单 / 修改交互
```

## 提交须知

按老师要求，提交时把整个文件夹压缩打包，压缩包以**组号**命名（如第 3 组 → `3.zip`），上传 FTP。
