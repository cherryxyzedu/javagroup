/**
 * ==========================================================
 * 所属区块：功能 7-9（最后一个区块：消费统计 / 数据持久化 / 输入异常捕获）｜负责人：师同学
 * 文件作用：功能 7 的「按类别统计」实现类，用 HashMap 汇总各分类支出。
 * 涉及功能：7 消费统计（各分类花费、支出总计、花钱最多的类别）；由 Main case 6 经 BillManager.showStatistics 调用。
 * ==========================================================
 */
package account;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 按类别统计（接口实现类一：HashMap 的应用）
 *
 * 实现思路：
 * 1. 用 HashMap<String, Double> 建立类别 -> 支出总额 的映射；
 * 2. 遍历所有账单，只统计"支出"类型（instanceof 判断运行时类型）；
 * 3. 按类别累加金额：map.getOrDefault(cat, 0.0) + 金额；
 * 4. 最后按金额从大到小排序输出，找出"花钱最多的类别"。
 */
public class CategoryStatistics implements Statistics {

    /**
     * 【功能 7｜消费统计：报表名称】负责人：师同学
     * 功能：返回本实现类对应的报表标题。
     * 关键逻辑：实现 Statistics 接口的 getName()，返回固定中文名称。
     * 主要变量/参数：无参数；返回 "按消费类别统计"。
     */
    @Override
    public String getName() {
        return "按消费类别统计";
    }

    /**
     * 【功能 7｜消费统计：各分类花费报表】负责人：师同学
     * 功能：按类别汇总支出金额，降序输出，并给出支出总计与花钱最多的类别。
     * 关键逻辑：先判空 bills；用 instanceof ExpenseBill 只挑支出账单；
     *          HashMap 的 getOrDefault(cat, 0.0) + 金额 完成按类累加；
     *          entrySet().stream().sorted(Double.compare 降序) 输出各类花费；
     *          values().stream().mapToDouble().sum() 求支出总计，max(comparingByValue) 找最大类别。
     * 主要变量/参数：bills 全部账单；categoryMap 类别→该类别支出总额；cat 当前账单类别；
     *              total 支出总计；topCategory 花钱最多的类别；e 流中的 Map.Entry 元素。
     */
    @Override
    public void showReport(List<Bill> bills) {
        System.out.println("\n========== 按消费类别统计（仅支出） ==========");

        // 情况一：没有任何账单，直接提示并返回
        if (bills.isEmpty()) {
            System.out.println("暂无账单记录，请先添加！");
            return;
        }

        // 类别 -> 该类别的支出总额
        Map<String, Double> categoryMap = new HashMap<>();

        for (Bill bill : bills) {
            // instanceof 判断真实类型：只统计支出账单
            if (bill instanceof ExpenseBill) {
                String cat = bill.getCategory();
                // getOrDefault：类别第一次出现时默认从 0.0 开始累加
                categoryMap.put(cat, categoryMap.getOrDefault(cat, 0.0) + bill.getAmount());
            }
        }

        if (categoryMap.isEmpty()) {
            System.out.println("当前没有支出记录！");
            return;
        }

        // 用 Stream + Comparator 按金额降序排序（也可用 List + sort 实现）
        categoryMap.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .forEach(e -> System.out.printf("%-8s ￥%-10.2f%n", e.getKey(), e.getValue()));

        double total = categoryMap.values().stream().mapToDouble(Double::doubleValue).sum();
        String topCategory = categoryMap.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("无");

        System.out.println("--------------------------------------------");
        System.out.printf("支出总计：￥%.2f%n", total);
        System.out.println("花钱最多的类别：" + topCategory);
        System.out.println("============================================");
    }
}
