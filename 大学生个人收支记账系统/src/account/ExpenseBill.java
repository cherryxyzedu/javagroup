/**
 * ==========================================================
 * 所属区块：功能 1-3（冻结契约：支出账单实体）｜负责人：徐同学
 * 文件作用：支出账单子类，是功能 2「添加账单」中支出分支的具体实体。
 * 涉及功能：2 添加支出、4 类别筛选、7 分类统计（CategoryStatistics 用 instanceof 判定）、8 文件行写入类型字段。
 * ==========================================================
 */
package account;

/**
 * 支出账单（继承 + 多态）
 *
 * 与 IncomeBill 对称：同一套父类属性，不同的类型标识。
 * 收入/支出分开建类的意义在于：后续扩展（如支出可加"预算提醒"）互不影响。
 */
public class ExpenseBill extends Bill {

    /**
     * 【功能 2｜添加账单：支出实体构造】负责人：徐同学
     * 功能：创建一条支出账单。
     * 关键逻辑：super(...) 复用父类构造完成属性初始化与自动编号，与 IncomeBill 结构完全对称。
     * 主要变量/参数：category 支出类别（餐饮/购物/学习/交通/娱乐/其他）；amount 金额；
     *              date 日期；remark 备注。
     */
    public ExpenseBill(String category, double amount, java.time.LocalDate date, String remark) {
        super(category, amount, date, remark);
    }

    /**
     * 【功能 7/8｜多态类型标识：支出】负责人：师同学
     * 功能：重写父类抽象方法，固定返回 "支出"。
     * 关键逻辑：运行时多态；分类统计另用 instanceof ExpenseBill 只汇总支出账单。
     * 主要变量/参数：无参数；返回常量字符串 "支出"。
     */
    @Override
    public String getType() {
        return "支出";
    }
}
