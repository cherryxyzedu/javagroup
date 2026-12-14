# 大学生个人收支记账系统（CampusBill）

《Java 程序设计》期末大作业 —— 字符界面记账软件。

## 功能清单

| 序号 | 功能 | 说明 |
|---|---|---|
| 1 | 添加支出记录 | 类别快捷选择 + 金额校验 + 日期（回车默认今天）+ 备注 |
| 2 | 添加收入记录 | 生活费 / 兼职 / 奖学金 / 红包等 |
| 3 | 查看全部账单 | 表格化输出全部记录 |
| 4 | 按类别查询 | 输入类别名，列出记录并小计 |
| 5 | 删除账单 | 按编号删除，编号不存在时友好提示 |
| 6 | 分类统计报表 | 按类别汇总支出，找出花钱最多的类别 |
| 7 | 月度收支统计 | 按月汇总收入 / 支出 / 结余，超支预警 |
| 8 | 保存到文件 | 写入 `data/bills.txt`（退出时也会自动保存） |
| 0 | 退出系统 | 退出前自动持久化 |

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

## 涉及的核心知识点

1. **封装**：`Bill` 实体类全部属性私有 + getter/setter，`setAmount()` 中做合法性校验
2. **继承**：`IncomeBill` / `ExpenseBill` 继承抽象类 `Bill`
3. **多态**：父类引用指向子类对象（`Bill b = new ExpenseBill(...)`）；接口引用指向实现类（`Statistics s = new CategoryStatistics()`）
4. **抽象类**：`Bill` 定义公共属性与抽象方法 `getType()`
5. **接口**：`Statistics` 统计接口，两个实现类分别做分类 / 月度统计
6. **集合框架**：`ArrayList<Bill>` 存储账单；`HashMap` 做分类 / 月度汇总
7. **IO 流**：`BufferedReader` / `BufferedWriter`（UTF-8 字符流）读写 `data/bills.txt`
8. **异常处理**：自定义异常 `InvalidAmountException`；捕获 `NumberFormatException`、`DateTimeParseException`、`IOException`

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
├── BillManager.java           业务逻辑核心（ArrayList）
└── Main.java                  程序入口（菜单交互）
```

## 提交须知

按老师要求，提交时把整个文件夹压缩打包，压缩包以**组号**命名（如第 3 组 → `3.zip`），上传 FTP。
