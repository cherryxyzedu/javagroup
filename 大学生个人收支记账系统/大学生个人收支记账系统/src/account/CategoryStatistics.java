/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件所属区块：【师同学】功能 7-9（消费统计 / 数据持久化 / 输入异常捕获）
 * 本文件涉及的功能与负责人：
 *   · 功能7 消费统计 —— 报表一：总收入 / 总支出 / 结余 / 各类别花费（降序 + 占比）
 *                        由 Main 的 case 7 经 BillManager.showStatistics 调用  师同学
 * --------------------------------------------------------------------------
 * 分组分工：功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学
 *
 * 本文件知识点：⑤接口实现 ③多态 ⑥集合框架（LinkedHashMap / Map.merge / Lambda 排序 / 增强 for）
 * ==========================================================================
 */
package account;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 按类别统计（Statistics 实现类一：LinkedHashMap 的应用）
 *
 * 实现思路：
 * 1. 一趟遍历同时累计"总收入""总支出"，结余 = 总收入 - 总支出；
 * 2. 用 LinkedHashMap 建立「类别 -> 该类别支出总额」，只统计支出账单（保持类别首次出现顺序）；
 * 3. 按金额降序输出各分类花费，并算出各自占总支出的比例；
 * 4. 最后给出"花钱最多的类别"，贴近大学生记账的真实需求。
 */
// 【知识点⑤接口】implements：实现 Statistics 接口，必须提供 getName() 与 showReport()
public class CategoryStatistics implements Statistics {

    /** 【功能7】报表名称 */
    @Override
    public String getName() {
        return "收支总览与各类别花费";
    }

    /**
     * 【功能7｜收支总览 + 各类别花费】负责人：师同学
     * 输出总支出、总收入、结余（作业功能7 的硬性要求）以及各分类花费明细。
     *
     * @param bills 全部账单（可能为空列表）
     */
    @Override
    public void showReport(List<Bill> bills) {
        System.out.println("\n========== 【功能7】" + getName() + " ==========");

        if (bills.isEmpty()) {
            System.out.println("暂无账单记录，请先添加！");
            return;
        }

        double totalIncome = 0;      // 总收入
        double totalExpense = 0;     // 总支出
        int incomeCount = 0;         // 收入笔数
        int expenseCount = 0;        // 支出笔数
        // 【知识点⑥集合框架】LinkedHashMap + 泛型 <String, Double>；LinkedHashMap 保留插入顺序
        Map<String, Double> categoryMap = new LinkedHashMap<>();   // 类别 -> 支出合计

        for (Bill bill : bills) {              // 【知识点⑥集合框架】增强 for 遍历集合
            // 【知识点③多态】bill 是父类引用，getType() 运行时调用子类实现（收入账单/支出账单）
            if ("收入".equals(bill.getType())) {
                totalIncome += bill.getAmount();
                incomeCount++;
            } else {
                totalExpense += bill.getAmount();
                expenseCount++;
                // 【知识点⑥集合框架】Map.merge + 方法引用 Double::sum（Lambda 简化写法）：
                // 类别第一次出现时以 0 为底，之后不断累加
                categoryMap.merge(bill.getCategory(), bill.getAmount(), Double::sum);
            }
        }

        double balance = totalIncome - totalExpense;

        System.out.printf("总收入：￥%.2f（%d 笔）%n", totalIncome, incomeCount);
        System.out.printf("总支出：￥%.2f（%d 笔）%n", totalExpense, expenseCount);
        System.out.printf("结余：  ￥%.2f%s%n", balance, balance < 0 ? "    << 已超支！" : "");
        System.out.println("--------------------------------------------");

        if (categoryMap.isEmpty()) {
            System.out.println("当前没有支出记录，无法统计各类别花费。");
            System.out.println("============================================");
            return;
        }

        // 【知识点⑥集合框架】按金额从大到小排序（Lambda 表达式作为 Comparator），一眼看出钱花在哪儿
        List<Map.Entry<String, Double>> list = new ArrayList<>(categoryMap.entrySet());
        list.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        System.out.println("各类别花费（按金额降序）：");
        for (Map.Entry<String, Double> e : list) {
            double percent = totalExpense == 0 ? 0 : e.getValue() / totalExpense * 100;
            System.out.printf("  %-8s ￥%-10.2f 占比 %5.1f%%%n", e.getKey(), e.getValue(), percent);
        }
        System.out.println("--------------------------------------------");
        System.out.printf("花钱最多的类别：%s（￥%.2f）%n", list.get(0).getKey(), list.get(0).getValue());
        System.out.printf("平均每笔支出：￥%.2f%n", totalExpense / expenseCount);
        System.out.println("============================================");
    }
}
