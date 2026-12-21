/**
 * ==========================================================
 * 所属区块：功能 7-9（最后一个区块：消费统计 / 数据持久化 / 输入异常捕获）｜负责人：师同学
 * 文件作用：功能 7 的「按月度统计」实现类，用 HashMap 汇总每月收入、支出与结余。
 * 涉及功能：7 消费统计（总收入/总支出/结余的按月版本、超支预警）；由 Main case 7 经 BillManager.showStatistics 调用。
 * ==========================================================
 */
package account;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 按月度统计（接口实现类二：HashMap 嵌套 / 多态的另一种用法）
 *
 * 实现思路：
 * 1. 用 HashMap<String, double[2]> 建立月份 -> [收入总额, 支出总额] 的映射；
 * 2. 遍历账单，通过 getType() 多态方法区分收入/支出，分别累加；
 * 3. 逐月输出：收入、支出、结余（结余 = 收入 - 支出）；
 * 4. 结余为负时给出"超支"提示，贴近大学生"月光"场景。
 */
public class MonthlyStatistics implements Statistics {

    /**
     * 【功能 7｜消费统计：报表名称】负责人：师同学
     * 功能：返回本实现类对应的报表标题。
     * 关键逻辑：实现 Statistics 接口的 getName()，返回固定中文名称。
     * 主要变量/参数：无参数；返回 "按月度收支统计"。
     */
    @Override
    public String getName() {
        return "按月度收支统计";
    }

    /**
     * 【功能 7｜消费统计：月度收支结余报表】负责人：师同学
     * 功能：按月份汇总收入、支出、结余并逐月打印，超支月份给出警示。
     * 关键逻辑：先判空 bills；用 date.withDayOfMonth(1).toString().substring(0,7) 取 "yyyy-MM" 作 key；
     *          computeIfAbsent 在月份首次出现时创建 [0.0, 0.0] 数组，下标 0 存收入、1 存支出；
     *          getType() 多态判别收支；按 key 升序（即时间顺序）输出，balance=收入-支出，负数加 "<< 本月超支！"。
     * 主要变量/参数：bills 全部账单；monthMap 月份→[收入,支出]；month 年月字符串；
     *              sum 当前月份累加数组；income/expense/balance 每行的收入、支出、结余；warn 超支标记。
     */
    @Override
    public void showReport(List<Bill> bills) {
        System.out.println("\n============ 按月度收支统计 ============");

        if (bills.isEmpty()) {
            System.out.println("暂无账单记录，请先添加！");
            return;
        }

        // key = "2026-03" 这样的年月字符串，value = 长度 2 的数组 [收入, 支出]
        Map<String, double[]> monthMap = new HashMap<>();

        for (Bill bill : bills) {
            // LocalDate 自带的格式化方法： yyyy-MM-dd -> yyyy-MM
            String month = bill.getDate().withDayOfMonth(1).toString().substring(0, 7);

            // computeIfAbsent：该月份第一次出现时创建 [0.0, 0.0] 数组
            double[] sum = monthMap.computeIfAbsent(month, k -> new double[2]);

            // 多态调用：收入账单加到下标 0，支出账单加到下标 1
            if ("收入".equals(bill.getType())) {
                sum[0] += bill.getAmount();
            } else {
                sum[1] += bill.getAmount();
            }
        }

        System.out.printf("%-10s %-12s %-12s %-10s%n", "月份", "收入(￥)", "支出(￥)", "结余(￥)");
        System.out.println("---------------------------------------");

        // 按月份先后顺序输出（字符串排序即时间顺序）
        monthMap.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> {
                    double income = e.getValue()[0];
                    double expense = e.getValue()[1];
                    double balance = income - expense;
                    String warn = balance < 0 ? "  << 本月超支！" : "";
                    System.out.printf("%-10s %-12.2f %-12.2f %-10.2f%s%n",
                            e.getKey(), income, expense, balance, warn);
                });

        System.out.println("=======================================");
    }
}
