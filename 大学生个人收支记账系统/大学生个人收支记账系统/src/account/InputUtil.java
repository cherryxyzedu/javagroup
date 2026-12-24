/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件所属区块：【师同学】功能 7-9（消费统计 / 数据持久化 / 输入异常捕获）
 * 本文件涉及的功能与负责人：
 *   · 功能9 输入异常捕获 —— 本文件就是功能9 的核心实现（师同学）
 *       ① 该输数字却输入字母   → 捕获 NumberFormatException
 *       ② 金额输入 0 或负数     → 捕获自定义异常 InvalidAmountException
 *       ③ 日期格式不合法       → 捕获 DateTimeParseException
 *       ④ 序号超出范围/空输入   → 条件判断后提示重输
 *     全部采用"循环直到输入正确"的写法，程序不会因为手误而崩溃。
 *   · 功能1 主菜单、功能2 添加账单、功能4 类别筛选、功能5/6 编号定位 都通过本类读键盘输入
 *   · 功能8 数据持久化 —— 坏数据行容错（见 BillFileDao）
 * --------------------------------------------------------------------------
 * 分组分工：功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学
 * ==========================================================================
 */
package account;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * 键盘输入工具类（功能9 的主阵地：异常处理）
 *
 * 统一处理三类最常见的非法输入，并统一提示文案：
 * 1. 该输数字时输入了字母 —— NumberFormatException；
 * 2. 金额小于等于 0      —— 自定义业务异常 InvalidAmountException；
 * 3. 日期格式不合法      —— DateTimeParseException。
 *
 * 所有方法都是"循环直到输入正确为止"，因此任何一处手误都不会让程序退出。
 */
public class InputUtil {

    /* ======================================================================
     * 区块① ｜ 负责人：师同学 ｜ 功能 9：统一输入通道
     * ====================================================================== */

    /**
     * 【功能9】全局唯一的键盘扫描器。
     * 多个 Scanner 包装 System.in 时关闭其中一个会导致后续读不到输入，
     * 所以这里用静态常量、全程不关闭，并统一用 nextLine() 读整行再解析，
     * 避免 nextInt() 残留换行符造成"跳过输入"。
     */
    private static final Scanner SCANNER = new Scanner(System.in);

    /**
     * 【功能9｜整数输入】负责人：师同学
     * 读取 [min, max] 范围内的整数，用于菜单序号、类别序号、账单编号。
     * 输入字母/符号 → 捕获 NumberFormatException 提示重输；
     * 输入数字但越界 → 提示取值范围后重输。
     */
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value < min || value > max) {
                    System.out.println("[提示] 请输入 " + min + " ~ " + max + " 之间的整数！");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("[提示] \"" + input + "\" 不是合法数字，请重新输入！");
            }
        }
    }

    /**
     * 【功能9｜金额输入：字母 / 负数 / 零】负责人：师同学
     * 读取一个大于 0 的金额，是"用字母代替数字""输入负数金额"两类异常的主处理点：
     * 非数字 → NumberFormatException；0 或负数 → 主动 throw 自定义异常后立即 catch 提示。
     * 合法金额四舍五入保留两位小数返回。
     */
    public static double readAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value <= 0) {
                    throw new InvalidAmountException("金额必须大于 0，请重新输入！");
                }
                return Math.round(value * 100) / 100.0;
            } catch (NumberFormatException e) {
                System.out.println("[提示] 金额请输入数字（例如 25.5），当前输入：\"" + input + "\"");
            } catch (InvalidAmountException e) {
                System.out.println("[提示] " + e.getMessage());
            }
        }
    }

    /**
     * 【功能9｜非空文本输入】负责人：师同学
     * 读取不允许为空的字符串（如功能4 手动输入的类别名），空串提示重输。
     */
    public static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("[提示] 输入不能为空，请重新输入！");
        }
    }

    /**
     * 【功能9｜可空文本输入】负责人：师同学
     * 读取一行文本并允许为空（用于备注这类可省略字段）。
     * 注意：返回值可能是空字符串，功能6"回车保持原值"就是靠它判断的。
     */
    public static String readLine(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    /**
     * 【功能9｜日期输入】负责人：师同学
     * 读取 yyyy-MM-dd 日期，直接回车默认今天；
     * 格式错误时捕获 DateTimeParseException，提示正确格式后重输。
     */
    public static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt + "（yyyy-MM-dd，直接回车 = 今天）：");
            String input = SCANNER.nextLine().trim();
            if (input.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("[提示] 日期格式应为 yyyy-MM-dd（如 2026-03-01），请重新输入！");
            }
        }
    }
}
