/**
 * ==========================================================
 * 所属区块：功能 1-3（冻结契约：账单实体模型）｜负责人：徐同学
 * 文件作用：账单抽象父类，定义收入/支出共用的属性、编号规则、格式化输出与文件行格式。
 * 涉及功能：2 添加账单（实体构造）、3 查看全部（getDetailLine）；
 *          并为功能 6 修改账单预留 setter / setAmount（负责人：金同学）、
 *          为功能 8 持久化提供 toFileLine（负责人：师同学）、
 *          为功能 9 异常捕获提供 setAmount 校验（负责人：师同学）。
 * ==========================================================
 */
package account;

import java.time.LocalDate;

/**
 * 账单抽象父类（抽象类 + 封装）
 *
 * 设计说明：
 * 1. 封装：所有成员变量均为 private，外界只能通过 getter/setter 访问，
 *    保证金额等关键数据不会被随意改成非法值（例如负数）。
 * 2. 抽象类：收入和支出是两类不同的账单，公共属性（编号、类别、金额、
 *    日期、备注）抽到父类，各自不同的行为由子类实现（体现"模板"思想）。
 * 3. 编号采用静态变量自增，保证每条账单的编号唯一。
 */
public abstract class Bill {

    /**
     * 【功能 2｜添加账单：自动编号】负责人：徐同学
     * 功能：静态计数器，每 new 一条账单就分配一个唯一且递增的编号。
     * 关键逻辑：static 成员被所有实例共享，构造方法中执行 this.id = nextId++（先取值再自增）。
     * 主要变量/参数：nextId 下一个可用编号，属于类而非对象；程序重启后从 1 重新计数。
     */
    /** 静态计数器：记录已创建账单总数，用于自动编号 */
    private static int nextId = 1;

    /**
     * 【功能 2｜添加账单：账单核心字段】负责人：徐同学
     * 功能：五个 private 字段构成一条完整账单，外界只能通过 getter/setter 访问（封装）。
     * 关键逻辑：date 用 LocalDate 而非字符串，便于按月统计；amount 业务上要求 >0。
     * 主要变量/参数：id 唯一编号；category 类别；amount 金额；date 日期（yyyy-MM-dd）；remark 备注。
     */
    // ---------- 私有成员变量（封装） ----------
    private int id;             // 账单编号（自动生成，唯一）
    private String category;    // 类别：支出如 餐饮/购物/学习/交通；收入如 生活费/兼职/奖学金
    private double amount;      // 金额（必须大于 0）
    private LocalDate date;     // 日期（使用 LocalDate 类型，格式 yyyy-MM-dd）
    private String remark;      // 备注

    /**
     * 【功能 2｜添加账单：实体构造】负责人：徐同学
     * 功能：由子类通过 super(...) 调用，一次性初始化公共属性并分配编号。
     * 关键逻辑：先自增取号，再逐字段赋值；子类只需额外实现 getType() 即可区分收入/支出。
     * 主要变量/参数：category 类别；amount 金额；date 日期；remark 备注（均可由 getter/setter 后续访问）。
     */
    /** 子类共用的构造方法：完成公共属性的初始化 */
    public Bill(String category, double amount, LocalDate date, String remark) {
        this.id = nextId++;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.remark = remark;
    }

    // ---------- getter / setter（封装对外提供的访问入口） ----------

    /**
     * 【功能 5/6｜删除与修改账单：按编号定位】负责人：金同学
     * 功能：返回账单唯一编号，供按编号查找、删除、修改使用。
     * 关键逻辑：只读 getter，无副作用；编号在构造时确定，不提供 setter。
     * 主要变量/参数：无参数；返回 id 编号。
     */
    public int getId() {
        return id;
    }

    /**
     * 【功能 4/7｜筛选与统计：读取类别】负责人：金同学（筛选）/ 师同学（统计）
     * 功能：返回账单类别，用于类别匹配与分类汇总。
     * 关键逻辑：只读 getter；中文类别按 equals 精确匹配。
     * 主要变量/参数：无参数；返回 category 类别字符串。
     */
    public String getCategory() {
        return category;
    }

    /**
     * 【功能 6｜修改账单：改类别（预留接口）】负责人：金同学
     * 功能：修改账单类别，当前版本菜单尚未接入修改功能。
     * 关键逻辑：直接覆盖字段，无校验（类别由快捷菜单限定，风险低）。
     * 主要变量/参数：category 新的类别名。
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * 【功能 7/8｜统计与持久化：读取金额】负责人：师同学
     * 功能：返回账单金额，供累计收支、分类汇总、写入文件使用。
     * 关键逻辑：只读 getter；double 类型，输出时用 printf("%.2f") 控制两位小数。
     * 主要变量/参数：无参数；返回 amount 金额。
     */
    public double getAmount() {
        return amount;
    }

    /**
     * 【功能 9｜输入异常捕获 + 功能 6 修改账单（预留接口）】负责人：师同学 / 金同学
     * 功能：修改金额并做业务规则校验，金额 <= 0 时抛自定义异常。
     * 关键逻辑：if (amount <= 0) 主动 throw InvalidAmountException（受检异常，强制调用方 catch）；
     *          合法才赋值；当前版本为死代码，供功能 6 修改金额时复用。
     * 主要变量/参数：amount 新金额；throws InvalidAmountException 供调用方给出友好提示。
     */
    /**
     * 修改金额时做合法性校验：金额必须大于 0。
     * 不合法时抛出自定义异常，由调用方捕获处理。
     */
    public void setAmount(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("金额必须大于 0，收到：" + amount);
        }
        this.amount = amount;
    }

    /**
     * 【功能 6｜修改账单 + 功能 7｜月度统计】负责人：金同学 / 师同学
     * 功能：getDate 读取日期、setDate 修改日期。
     * 关键逻辑：LocalDate 类型，月度统计用 withDayOfMonth(1) 取年月；修改功能可直接覆盖。
     * 主要变量/参数：date 新的日期；getDate 返回当前日期。
     */
    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    /**
     * 【功能 6｜修改账单（预留接口）】负责人：金同学
     * 功能：getRemark 读取备注、setRemark 修改备注。
     * 关键逻辑：简单封装读写；备注允许为空字符串，不做非空校验。
     * 主要变量/参数：remark 新的备注文本；getRemark 返回当前备注。
     */
    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 【功能 2/7/8｜多态类型标识】负责人：徐同学
     * 功能：抽象方法，由子类返回「收入」或「支出」，是全套多态逻辑的基础。
     * 关键逻辑：父类只声明不实现；文件写入（toFileLine）、统计判别、控制台显示都调用它，运行时自动绑定子类版本。
     * 主要变量/参数：无参数；返回类型字符串 "收入" / "支出"。
     */
    /**
     * 抽象方法：由子类返回账单类型（"收入" / "支出"）。
     * 父类只声明行为，不关心具体实现 —— 这是多态的基础。
     */
    public abstract String getType();

    /**
     * 【功能 3｜查看全部账单列表：表格行格式化】负责人：徐同学
     * 功能：把一条账单格式化为控制台表格中的一行文本。
     * 关键逻辑：String.format 用 %-4d、%-4s、%-10.2f 等宽度占位符左对齐各列；
     *          getType() 为多态调用，自动显示正确的收入/支出。
     * 主要变量/参数：无参数；内部使用 id、category、amount、date、remark 五个字段拼装。
     */
    /**
     * 控制台表格中显示的一行明细。
     * String.format 用于对齐输出，%5s 表示宽度 5 的字符串。
     */
    public String getDetailLine() {
        return String.format("%-4d %-4s %-6s %-10.2f %-12s %s",
                id, getType(), category, amount, date, remark);
    }

    /*更新 2026-12-23：新增带「显示序号」的重载。编号不再取 id 字段，而是由调用方按当前排序顺序传入 1..N，
      这样切换排序方式、增删、重启都不会出现编号前后不一致；id 退化为「内部添加顺序」，只用于排序兜底。
      原 getDetailLine() 保留，供修改功能回显「内部编号」时使用。*/
    /**
     * 按指定序号输出一行明细（编号 = 当前显示顺序，而不是对象内部的 id）。
     *
     * @param no 该账单在当前显示列表中的序号，从 1 开始
     * @return 与表头列宽严格对齐的一行文本
     */
    public String getDetailLine(int no) {
        return String.format("%-4d %-4s %-6s %-10.2f %-12s %s",
                no, getType(), category, amount, date, remark);
    }

    /**
     * 【功能 8｜数据持久化：写出格式】负责人：师同学
     * 功能：把一条账单序列化为 CSV 格式的一行文本，供 BillFileDao 写入文件。
     * 关键逻辑：字段顺序固定为「类型,类别,金额,日期,备注」，用英文逗号分隔；
     *          getType() 多态地写入收入/支出，读取时据此决定实例化哪个子类。
     * 主要变量/参数：无参数；返回拼装好的文件行字符串。
     */
    /**
     * 保存到文件时使用的一行文本（自定义格式：用逗号分隔各字段）。
     * 子类通过 getType() 多态地写入自己的类型，读取时据此区分收入/支出。
     */
    public String toFileLine() {
        return getType() + "," + category + "," + amount + "," + date + "," + remark;
    }
}
