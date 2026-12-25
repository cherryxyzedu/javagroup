/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件所属区块：【师同学】功能 7-9（消费统计 / 数据持久化 / 输入异常捕获）
 * 本文件涉及的功能与负责人：
 *   · 功能7 消费统计 —— 报表二：按月汇总收入 / 支出 / 结余，超支月份给出预警
 *                        由 Main 的 case 7 经 BillManager.showStatistics 调用  师同学
 * --------------------------------------------------------------------------
 * 分组分工：功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学
 *
 * 本文件知识点：⑤接口实现 ③多态 ⑥集合框架（HashMap / computeIfAbsent / Stream / Comparator）
 * ==========================================================================
 */
package account;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 按月度统计（Statistics 实现类二：HashMap + 数组的应用）
 *
 * 实现思路：
 * 1. 用 HashMap<String, double[]> 建立「月份 -> [收入总额, 支出总额]」的映射；
 * 2. 遍历账单，用 getType() 多态区分收入/支出，分别累加到下标 0 / 1；
 * 3. 按月份先后顺序输出收入、支出、结余（结余 = 收入 - 支出）；
 * 4. 结余为负的月份给出"本月超支"提示，贴近大学生"月光"场景。
 */
// 【知识点⑤接口】implements：第二个统计实现类，调用方无需修改 —— 面向接口编程的好处
public class MonthlyStatistics implements Statistics {

    /** 【功能7】报表名称 */
    @Override
    public String getName() {
        return "按月度收支统计";
    }

    /**
     * 【功能7｜按月收支结余】负责人：师同学
     * 逐月打印收入、支出、结余，超支月份追加提示。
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

        // 【知识点⑥集合框架】HashMap + 泛型 + 数组：key = "2026-12"，value = 长度 2 的数组 [收入, 支出]
        Map<String, double[]> monthMap = new HashMap<>();

        for (Bill bill : bills) {
            // 【知识点⑥集合框架】LocalDate 的链式调用 + substring：yyyy-MM-dd -> yyyy-MM
            String month = bill.getDate().withDayOfMonth(1).toString().substring(0, 7);
            // 【知识点⑥集合框架】computeIfAbsent + Lambda：该月份第一次出现时才创建 [0.0, 0.0]
            double[] sum = monthMap.computeIfAbsent(month, k -> new double[2]);
            // 【知识点③多态】父类引用 bill 调用 getType()，运行时区分收入/支出子类
            if ("收入".equals(bill.getType())) {
                sum[0] += bill.getAmount();
            } else {
                sum[1] += bill.getAmount();
            }
        }

        System.out.printf("%-10s %-12s %-12s %-12s%n", "月份", "收入(￥)", "支出(￥)", "结余(￥)");
        System.out.println("-------------------------------------------------");

        // 【知识点⑥集合框架】entrySet().stream() 流式处理 + sorted(Comparator) + Lambda forEach
        // 【知识点⑨枚举+Comparator】Map.Entry.comparingByKey() 按月份字符串升序（即时间顺序）
        monthMap.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> {
                    double income = e.getValue()[0];
                    double expense = e.getValue()[1];
                    double balance = income - expense;
                    String warn = balance < 0 ? "  << 本月超支！" : "";
                    System.out.printf("%-10s %-12.2f %-12.2f %-12.2f%s%n",
                            e.getKey(), income, expense, balance, warn);
                });

        System.out.println("=================================================");
    }
}
