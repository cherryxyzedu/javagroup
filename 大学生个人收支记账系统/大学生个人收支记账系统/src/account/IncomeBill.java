/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件所属区块：【徐同学】功能 1-3（主菜单 / 添加账单 / 查看全部账单）
 * 本文件涉及的功能与负责人：
 *   · 功能2 添加账单记录 —— 收入账单实体（收入分支的 new IncomeBill）  徐同学
 *   · 功能3 查看全部账单 —— 列表"类型"列显示"收入"（多态调用 getType） 徐同学
 *   · 功能7 消费统计     —— 统计按 getType() 区分收支                    师同学
 *   · 功能8 数据持久化   —— 写文件时类型字段写入"收入"                  师同学
 * --------------------------------------------------------------------------
 * 分组分工：功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学
 *
 * 本文件知识点：②继承 ③多态 ④抽象类（重写抽象方法）
 * ==========================================================================
 */
package account;

import java.time.LocalDate;

/**
 * 收入账单（继承 + 多态）
 *
 * 继承 Bill 抽象类，只实现 getType() 返回"收入"，其余全部复用父类：
 * 父类引用指向子类对象（Bill b = new IncomeBill(...)）时调用 getType()，
 * 运行时执行子类版本 —— 这就是运行时多态。
 */
// 【知识点②继承】extends：收入账单继承抽象父类 Bill，自动拥有编号/类别/金额/日期/备注
public class IncomeBill extends Bill {

    /** 【功能2｜收入账单构造】负责人：徐同学 —— 复用父类构造完成属性初始化与自动编号 */
    public IncomeBill(String category, double amount, LocalDate date, String remark) {
        super(category, amount, date, remark);   // 【知识点②继承】super(...) 调用父类构造
    }

    /**
     * 【功能6｜换类型时保持编号】负责人：金同学
     * 供 BillManager.updateBillByNo() 把一条支出账单改成收入账单时使用（编号不变）。
     */
    protected IncomeBill(int id, String category, double amount, LocalDate date, String remark) {
        super(id, category, amount, date, remark);
    }

    /** 【功能2/7/8｜多态类型标识】负责人：徐同学 —— 固定返回"收入" */
    @Override                                     // 【知识点③多态】@Override 重写父类抽象方法
    public String getType() {
        // 【知识点③多态｜④抽象类】父类引用 Bill 调用 getType() 时，运行时执行本方法（动态绑定）
        return "收入";
    }
}
