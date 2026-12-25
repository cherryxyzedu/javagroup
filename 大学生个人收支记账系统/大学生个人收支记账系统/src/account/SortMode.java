/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件所属区块：【徐同学】功能 1-3（查看全部账单的显示排序规则）
 * 本文件涉及的功能与负责人：
 *   · 功能3 查看全部账单 —— 列表显示顺序（排序策略，枚举 + 比较器）  徐同学
 *   · 功能5 删除 / 功能6 修改 —— 沿用同一排序展示，保证"看到的编号"就是
 *                                "被删/被改的那一条"（金同学复用）
 *   · 网页版（附加演示）—— /api/bills?sort=XXX 复用同一套枚举与比较器
 * --------------------------------------------------------------------------
 * 分组分工：功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学
 *
 * 本文件知识点：⑨枚举 + Comparator 比较器（策略模式） ⑥集合框架（List.sort 配合比较器）
 * ==========================================================================
 */
package account;

import java.util.Comparator;

/**
 * 排序方式枚举（枚举 + 比较器 = 简化版策略模式）
 *
 * 设计说明：
 * 1. 每个枚举常量带一个中文标签，菜单直接打印 getLabel()；
 * 2. comparator() 用 switch 返回比较器，调用方只写 view.sort(mode.comparator())，
 *    排序"方式"与排序"动作"解耦；以后加一种排序只需加一个常量 + 一个 case；
 * 3. 每个比较器都用 thenComparingInt(Bill::getId) 兜底，金额/日期相同时顺序固定，
 *    避免两次刷新顺序不一致（否则 reversed() 会翻转相等元素的相对顺序）。
 */
// 【知识点⑨枚举+Comparator】enum 定义有限个排序常量，每个常量自带中文标签与比较器行为
public enum SortMode {

    /** 【功能3】日期降序（新→旧）—— 命令行版默认排序 */
    DATE_DESC("日期降序（新→旧）"),
    /** 【功能3】日期升序（旧→新） */
    DATE_ASC("日期升序（旧→新）"),
    /** 【功能3】金额降序（高→低） */
    AMOUNT_DESC("金额降序（高→低）"),
    /** 【功能3】金额升序（低→高） */
    AMOUNT_ASC("金额升序（低→高）"),
    /** 【功能3】添加顺序（最新添加的在前） */
    ADDED_DESC("添加顺序（最新在前）");

    /** 菜单 / 网页下拉框中显示的中文名称 */
    private final String label;

    SortMode(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** 【功能3】稳定的英文标识，用于网页 URL 参数与默认值判断 */
    public String key() {
        return name();
    }

    /**
     * 把前端传过来的字符串还原成枚举；无法识别时退回默认"日期降序"，
     * 这样非法参数不会让服务端抛异常。
     */
    public static SortMode fromKey(String key) {
        if (key == null) {
            return DATE_DESC;
        }
        for (SortMode mode : values()) {
            if (mode.name().equalsIgnoreCase(key.trim())) {
                return mode;
            }
        }
        return DATE_DESC;
    }

    /**
     * 【功能3｜比较器】返回本排序方式对应的 Comparator<Bill>。
     * 用 switch 而不是每个常量写类体，是为了让读者一眼看清"哪种方式对应哪种比较"。
     */
    public Comparator<Bill> comparator() {
        // 【知识点⑨枚举+Comparator】枚举 switch 返回不同比较器 —— 把"排序策略"封装成对象
        // 【知识点⑥集合框架】Comparator.comparing + 方法引用 Bill::getDate / Bill::getAmount
        switch (this) {
            case DATE_ASC:
                return Comparator.comparing(Bill::getDate).thenComparingInt(Bill::getId);
            case DATE_DESC:
                return Comparator.comparing(Bill::getDate).thenComparingInt(Bill::getId).reversed();
            case AMOUNT_ASC:
                return Comparator.comparingDouble(Bill::getAmount).thenComparingInt(Bill::getId);
            case AMOUNT_DESC:
                return Comparator.comparingDouble(Bill::getAmount).thenComparingInt(Bill::getId).reversed();
            default:
                // ADDED_DESC：id 递增即添加顺序，倒过来就是"最新添加的在前"
                return Comparator.comparingInt(Bill::getId).reversed();
        }
    }
}
