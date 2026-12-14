/**
 * ==========================================================
 * 所属区块：功能 1-3（冻结契约：收入账单实体）｜负责人：徐同学
 * 文件作用：收入账单子类，是功能 2「添加账单」中收入分支的具体实体。
 * 涉及功能：2 添加收入、3 列表显示类型列、7 统计判别收入、8 文件行写入类型字段。
 * ==========================================================
 */
package account;

/**
 * 收入账单（继承 + 多态）
 *
 * 继承 Bill 抽象类，只需实现 getType() 返回 "收入"。
 * 父类引用指向子类对象（Bill b = new IncomeBill(...)）时，
 * 调用 getType() 会自动执行子类版本 —— 这就是运行时多态。
 */
public class IncomeBill extends Bill {

    /**
     * 【功能 2｜添加账单：收入实体构造】负责人：徐同学
     * 功能：创建一条收入账单。
     * 关键逻辑：super(...) 调用父类构造方法完成五个公共属性初始化与自动编号，本类不新增字段。
     * 主要变量/参数：category 收入类别（生活费/兼职/奖学金/红包/其他）；amount 金额；
     *              date 日期；remark 备注。
     */
    public IncomeBill(String category, double amount, java.time.LocalDate date, String remark) {
        // super(...) 调用父类构造方法，完成公共属性初始化
        super(category, amount, date, remark);
    }

    /**
     * 【功能 7/8｜多态类型标识：收入】负责人：师同学
     * 功能：重写父类抽象方法，固定返回 "收入"。
     * 关键逻辑：运行时多态——统计用 getType() 区分收支，文件用 getType() 写入类型字段，均无需 instanceof。
     * 主要变量/参数：无参数；返回常量字符串 "收入"。
     */
    /** 多态：重写父类的抽象方法 */
    @Override
    public String getType() {
        return "收入";
    }
}
