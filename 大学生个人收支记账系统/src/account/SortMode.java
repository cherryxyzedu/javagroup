/*更新 2026-12-23：新增文件。把「排序方式」抽成枚举 + 比较器（策略），供功能 3 的选择排序交互使用*/
/*更新 2026-12-24：标签改为「升序 / 降序」口径；新增 key() / fromKey() 供网页参数与命令行菜单共用*/
/**
 * ==========================================================
 * 所属区块：功能 3（查看全部账单：显示排序规则）
 * 文件作用：定义可选的排序方式，每种方式返回一个 Comparator<Bill>。
 * 涉及功能：3 查看全部（用户选排序方式）；5 删除 / 6 修改（沿用同一排序展示，保证「序号」前后一致）。
 * ==========================================================
 */
package account;

import java.util.Comparator;

/**
 * 排序方式枚举（枚举 + 比较器 = 简化版策略模式）
 *
 * 设计说明：
 * 1. 每个枚举常量带一个中文标签（升序 / 降序），菜单和网页下拉框都直接打印 getLabel()；
 * 2. comparator() 用 switch 返回比较器，BillManager / BillService 只需 view.sort(mode.comparator())，
 *    排序「方式」与排序「动作」解耦，以后加「按类别排序」只加一个常量 + 一个 case；
 * 3. 每个比较器都用 thenComparingInt(Bill::getId) 兜底，保证金额/日期相同时顺序固定
 *    （否则 reversed() 会翻转相等元素的相对顺序，两次刷新可能不一样）。
 */
public enum SortMode {

    /*更新 2026-12-23：以下 5 个枚举常量 + label + comparator() 全部为新增*/
    /*更新 2026-12-24：标签统一成「升序 / 降序」说法*/
    DATE_DESC("日期降序（新→旧）"),
    DATE_ASC("日期升序（旧→新）"),
    AMOUNT_DESC("金额降序（高→低）"),
    AMOUNT_ASC("金额升序（低→高）"),
    ADDED_DESC("添加顺序（最新在前）");

    /** 菜单里显示的中文名称 */
    private final String label;

    SortMode(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /*更新 2026-12-24：新增 key()，网页/前端传参、默认值判断都用它，避免硬编码字符串*/
    /** 稳定的英文标识，用于网页 URL 参数与默认值判断 */
    public String key() {
        return name();
    }

    /**
     * 把前端传来的字符串还原成枚举；无法识别时退回默认「日期降序」。
     * 这样网页传 DATE_ASC / AMOUNT_DESC 等 key 即可，非法值不会让服务端抛异常。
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
     * 返回本排序方式对应的比较器。
     * 用 switch 而不是每常量写类体，是为了让初学者一眼看明白「哪种方式对应哪种比较」。
     */
    public Comparator<Bill> comparator() {
        switch (this) {
            case DATE_ASC:
                return Comparator.comparing(Bill::getDate).thenComparingInt(Bill::getId);
            case DATE_DESC:
                return Comparator.comparing(Bill::getDate).thenComparingInt(Bill::getId).reversed();
            case AMOUNT_ASC:
                return Comparator.comparingDouble(Bill::getAmount).thenComparingInt(Bill::getId);
            case AMOUNT_DESC:
                return Comparator.comparingDouble(Bill::getAmount).thenComparingInt(Bill::getId).reversed();
            default:   // ADDED_DESC：id 递增即添加顺序，倒过来就是「最新添加在前」
                return Comparator.comparingInt(Bill::getId).reversed();
        }
    }
}
