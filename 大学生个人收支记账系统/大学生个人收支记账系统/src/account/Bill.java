/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件所属区块：【徐同学】功能 1-3（主菜单 / 添加账单 / 查看全部账单）
 * 本文件涉及的功能与负责人：
 *   · 功能2 添加账单记录 —— 账单实体、私有属性、静态编号自增      （徐同学）
 *   · 功能3 查看全部账单 —— getDetailLine() 输出一行对齐的表格文本（徐同学）
 *   · 功能6 修改已有账单 —— setCategory/setDate/setRemark +
 *                          同编号重建构造（换收入/支出类型时用）    （金同学调用）
 *   · 功能8 数据持久化   —— toFileLine() 决定写入 bill.txt 的行格式（师同学调用）
 *   · 功能9 输入异常捕获 —— setAmount() 对"金额 <= 0"抛自定义异常  （师同学规则）
 * --------------------------------------------------------------------------
 * 分组分工：功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学
 *
 * 本文件知识点：①封装 ②继承 ③多态 ④抽象类 ⑦异常处理 ⑧IO流（文件行格式）
 *   注释约定：代码行前的【知识点X·名称】标签与 README「核心知识点」表一一对应
 * ==========================================================================
 */
package account;

import java.time.LocalDate;

/**
 * 账单抽象父类（封装 + 抽象类 + 多态）
 *
 * 设计说明：
 * 1. 封装：五个成员变量全部 private，外界只能通过 getter/setter 访问，
 *    金额这类关键数据不允许被随意改成非法值（setAmount 会校验）。
 * 2. 抽象类：收入与支出共有的属性（编号、类别、金额、日期、备注）抽到父类，
 *    各自不同的行为（getType）留给子类实现，体现"模板"思想。
 * 3. 编号：静态计数器自增，保证每条账单编号唯一。
 */
// 【知识点④抽象类】abstract 父类不能直接 new，只能被收入/支出子类继承后实例化
public abstract class Bill {

    /* ======================================================================
     * 区块① ｜ 负责人：徐同学 ｜ 功能 2：添加账单记录 —— 实体模型与自动编号
     * ====================================================================== */

    // 【知识点①封装】五个属性全部 private，外界只能通过 getter/setter 访问，不能随意篡改
    /** 【功能2】静态计数器：记录下一个可用编号，被所有账单对象共享 */
    private static int nextId = 1;

    /** 【功能2】账单编号（构造时自动生成，不提供 setter） */
    private int id;

    /** 【功能2】类别：支出 餐饮/购物/学习/交通/娱乐/其他；收入 生活费/兼职/奖学金/红包 */
    private String category;

    /** 【功能2】金额（业务规则：必须大于 0） */
    private double amount;

    /** 【功能2】日期（LocalDate 类型，格式 yyyy-MM-dd，便于按年月统计） */
    private LocalDate date;

    /** 【功能2】备注（允许为空字符串） */
    private String remark;

    /**
     * 【功能2｜添加账单：实体构造】负责人：徐同学
     * 子类通过 super(...) 调用，一次完成公共属性初始化并自动分配编号。
     */
    public Bill(String category, double amount, LocalDate date, String remark) {
        // 【知识点②继承】子类构造方法里的 super(...) 即调用本构造，公共属性只写一份
        this.id = nextId++;          // 【知识点①封装】编号只读：自动生成、不提供 setter
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.remark = remark;
    }

    /**
     * 【功能2/5｜按编号定位】负责人：徐同学
     * 返回账单编号，供功能5 删除、功能6 修改按编号查找。
     */
    public int getId() {
        return id;
    }

    /**
     * 【功能2/4｜读取类别】负责人：徐同学
     * 供功能3 列表显示、功能4 按类别筛选、功能7 分类汇总使用。
     */
    public String getCategory() {
        return category;
    }

    /**
     * 【功能2｜多态类型标识】负责人：徐同学
     * 抽象方法：由子类返回"收入"或"支出"。列表显示、统计判别、文件写入都调用它，
     * 运行时自动绑定到子类版本 —— 这是全项目多态逻辑的基础。
     */
    // 【知识点③多态｜④抽象类】只声明不实现，运行时动态绑定到子类的 getType()
    public abstract String getType();

    /* ======================================================================
     * 区块② ｜ 负责人：金同学 ｜ 功能 6：修改已有账单
     * ====================================================================== */

    /**
     * 【功能6｜换类型时保持编号】负责人：金同学
     * 把"支出"改成"收入"（或反过来）时类型变了，只能新建另一个子类对象；
     * 为了让编号不变（列表里的编号前后一致），提供这个可指定编号的构造方法。
     * 建档后同步 nextId，保证之后新增的账单不会与已有编号重复。
     */
    protected Bill(int id, String category, double amount, LocalDate date, String remark) {
        // 【知识点①封装】protected：只允许本类与子类（IncomeBill / ExpenseBill）调用
        this.id = id;
        if (id >= nextId) {          // 【知识点①封装】同步静态计数器，保证后续新增不重号
            nextId = id + 1;
        }
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.remark = remark;
    }

    /**
     * 【功能6｜修改类别】负责人：金同学
     * 直接覆盖字段；类别候选项由菜单限定，风险低，因此不做额外校验。
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * 【功能6｜读取/修改日期】负责人：金同学
     * 月度统计用 withDayOfMonth(1) 取年月；修改时直接覆盖为新日期。
     */
    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    /**
     * 【功能6｜读取/修改备注】负责人：金同学
     * 备注允许为空字符串（输入 "-" 表示清空），因此不做非空校验。
     */
    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    /* ======================================================================
     * 区块③ ｜ 负责人：徐同学 ｜ 功能 3：查看全部账单 —— 表格行格式化
     * ====================================================================== */

    /**
     * 【功能3｜列表行格式化】负责人：徐同学
     * 把一条账单格式化为控制台表格中的一行。
     *
     * @param no 该账单在当前显示列表中的编号（1 开始，由调用方按排序顺序传入）
     * @return 与表头列宽严格对齐的一行文本
     */
    public String getDetailLine(int no) {
        // 【知识点③多态】getType() 运行时绑定到子类实现，同一行代码对收入/支出打印出不同"类型"
        return String.format("%-4d %-4s %-6s %-10.2f %-12s %s",
                no, getType(), category, amount, date, remark);
    }

    /* ======================================================================
     * 区块④ ｜ 负责人：师同学 ｜ 功能 8 持久化 + 功能 9 金额校验
     * ====================================================================== */

    /**
     * 【功能8｜写入文件的一行】负责人：师同学
     * 序列化格式固定为「类型,类别,金额,日期,备注」，用英文逗号分隔；
     * getType() 多态地写入"收入/支出"，读取时据此决定 new 哪个子类。
     */
    public String toFileLine() {
        // 【知识点③多态】getType() 由子类实现，写入文件时自动带上"收入"/"支出"
        // 【知识点⑧IO流】行格式：类型,类别,金额,日期,备注（UTF-8 文本文件）
        // 【Bug修复】类别中的英文逗号替换为中文逗号、换行符压成空格，防止一行的列结构被破坏；
        //            备注是最后一列，读取端用 split(",", 5) 可原样保留备注里的英文逗号
        String safeCategory = category == null ? ""
                : category.replace(",", "，").replaceAll("[\\r\\n]+", " ").trim();
        String safeRemark = remark == null ? ""
                : remark.replaceAll("[\\r\\n]+", " ").trim();
        return getType() + "," + safeCategory + "," + amount + "," + date + "," + safeRemark;
    }

    /**
     * 【功能8/9｜读取金额】负责人：师同学
     * 供统计汇总、写文件、修改对比使用。
     */
    public double getAmount() {
        return amount;
    }

    /**
     * 【功能9｜金额业务校验】负责人：师同学（功能6 修改金额时复用）
     * 金额 <= 0 时主动抛出自定义受检异常 InvalidAmountException，
     * 强制调用方 catch 并给出中文提示，从源头上避免出现负数账单。
     */
    public void setAmount(double amount) throws InvalidAmountException {
        // 【知识点⑦异常处理】主动 throw 自定义受检异常，调用方必须 try-catch 或继续向上声明
        if (!Double.isFinite(amount)) {      // 【Bug修复】拦截 NaN / Infinity 等特殊浮点值
            throw new InvalidAmountException("金额必须是有效数字，收到：" + amount);
        }
        if (amount <= 0) {
            throw new InvalidAmountException("金额必须大于 0，收到：" + amount);
        }
        this.amount = amount;
    }
}
