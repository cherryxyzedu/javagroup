/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件所属区块：【徐同学】功能 1-3（主菜单 / 添加账单 / 查看全部账单）
 * 本文件涉及的功能与负责人：
 *   · 功能2 添加账单记录 —— 支出账单实体（支出分支的 new ExpenseBill）  徐同学
 *   · 功能3 查看全部账单 —— 列表"类型"列显示"支出"（多态调用 getType）  徐同学
 *   · 功能4 按类别筛选   —— 支出的类别清单（餐饮/购物/学习/交通/娱乐）   金同学
 *   · 功能7 消费统计     —— 各类别花费只统计支出账单                     师同学
 *   · 功能8 数据持久化   —— 写文件时类型字段写入"支出"                   师同学
 * --------------------------------------------------------------------------
 * 分组分工：功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学
 *
 * 本文件知识点：②继承 ③多态 ④抽象类（重写抽象方法）
 * ==========================================================================
 */
package account;

import java.time.LocalDate;

/**
 * 支出账单（继承 + 多态）
 *
 * 与 IncomeBill 完全对称：同一套父类属性，不同的类型标识。
 * 收入/支出分开建类的意义：后续扩展（如给支出加预算提醒）互不影响。
 */
// 【知识点②继承】extends：支出账单继承抽象父类 Bill，与 IncomeBill 完全对称
public class ExpenseBill extends Bill {

    /** 【功能2｜支出账单构造】负责人：徐同学 —— 复用父类构造完成属性初始化与自动编号 */
    public ExpenseBill(String category, double amount, LocalDate date, String remark) {
        super(category, amount, date, remark);   // 【知识点②继承】super(...) 调用父类构造
    }

    /**
     * 【功能6｜换类型时保持编号】负责人：金同学
     * 供 BillManager.updateBillByNo() 把一条收入账单改成支出账单时使用（编号不变）。
     */
    protected ExpenseBill(int id, String category, double amount, LocalDate date, String remark) {
        super(id, category, amount, date, remark);
    }

    /** 【功能2/7/8｜多态类型标识】负责人：徐同学 —— 固定返回"支出" */
    @Override                                     // 【知识点③多态】@Override 重写父类抽象方法
    public String getType() {
        // 【知识点③多态｜④抽象类】父类引用 Bill 调用 getType() 时，运行时执行本方法（动态绑定）
        return "支出";
    }
}
