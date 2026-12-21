/**
 * ==========================================================
 * 所属区块：功能 7-9（最后一个区块：消费统计 / 数据持久化 / 输入异常捕获）｜负责人：师同学
 * 文件作用：功能 9 的核心，统一键盘输入与异常捕获，保证程序不因用户手误崩溃。
 * 涉及功能：9 字母代替数字 / 负数金额 / 日期格式错误等异常提示；
 *          同时为功能 1（菜单序号）、2（金额/日期/备注）、4（类别名）、5（编号）提供输入入口。
 * ==========================================================
 */
package account;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * 键盘输入工具类（异常处理的核心阵地）
 *
 * 统一处理三类常见的非法输入：
 * 1. 该输数字时输入了字母 —— NumberFormatException；
 * 2. 金额小于等于 0 —— 自定义 InvalidAmountException（业务规则）；
 * 3. 日期格式不合法 —— DateTimeParseException。
 *
 * 设计成"循环直到输入正确为止"：程序永远不会因为用户手误而崩溃。
 */
public class InputUtil {

    /**
     * 【功能 9｜输入异常捕获：全局输入通道】负责人：师同学
     * 功能：全局唯一的键盘扫描器，所有读取方法共用。
     * 关键逻辑：private static final 单例；多个 Scanner 包装 System.in 时，关闭其中一个会导致后续读不到输入，
     *          因此本类全程不关闭 SCANNER；统一用 nextLine() 读整行再解析，避免 nextInt() 残留换行符。
     * 主要变量/参数：SCANNER 基于 System.in 的 Scanner 实例。
     */
    /** 全局唯一的键盘扫描器（多个 Scanner 关闭 System.in 会导致后续读不到输入） */
    private static final Scanner SCANNER = new Scanner(System.in);

    /**
     * 【功能 9｜输入异常捕获：整数输入】负责人：师同学
     * 功能：读取一个 [min, max] 范围内的整数，用于菜单选择、类别序号、账单编号。
     * 关键逻辑：while(true) 循环直到合法；Integer.parseInt 捕获 NumberFormatException 处理字母/符号；
     *          范围越界打印提示后继续循环；合法才 return。
     * 主要变量/参数：prompt 提示语；min/max 允许的整数上下界（如菜单 0~8、编号 1~Integer.MAX_VALUE）；
     *              input 用户原始输入（trim 去空格）；value 解析后的整数；返回合法整数。
     */
    /**
     * 读取一个正整数（用于菜单选择、账单编号）。
     * 输入非数字或不在 [1, max] 范围时会提示重新输入。
     */
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            try {
                int value = Integer.parseInt(input);   // 非数字会抛 NumberFormatException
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
     * 【功能 9｜输入异常捕获：金额输入（字母 / 负数 / 零）】负责人：师同学
     * 功能：读取一个大于 0 的金额，是「字母代替数字」「负数金额」两类异常的主处理点。
     * 关键逻辑：while(true) + try 多 catch；Double.parseDouble 抛 NumberFormatException 时提示"请输入数字"；
     *          value<=0 时主动 throw new InvalidAmountException 并在紧随的 catch 中提示"金额必须大于 0"；
     *          合法金额用 Math.round(value*100)/100.0 四舍五入保留两位小数后返回。
     * 主要变量/参数：prompt 提示语；input 原始输入；value 解析后的金额；
     *              返回大于 0 且保留两位小数的 double 金额。
     */
    /**
     * 读取一个大于 0 的金额。
     * 非数字、负数、0 都会被拦截，是自定义异常 InvalidAmountException 的主要使用场景。
     */
    public static double readAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value <= 0) {
                    // 业务规则错误：抛出并捕获自定义异常
                    throw new InvalidAmountException("金额必须大于 0，请重新输入！");
                }
                // 金额保留两位小数（四舍五入）
                return Math.round(value * 100) / 100.0;
            } catch (NumberFormatException e) {
                System.out.println("[提示] 金额请输入数字（例如 25.5），当前输入：\"" + input + "\"");
            } catch (InvalidAmountException e) {
                System.out.println("[提示] " + e.getMessage());
            }
        }
    }

    /**
     * 【功能 9｜输入异常捕获：非空字符串】负责人：师同学
     * 功能：读取不允许为空的字符串，用于功能 4 的类别名等必填项。
     * 关键逻辑：while(true) 循环，trim 后 isEmpty() 则提示重输；不抛异常，用条件判断实现容错。
     * 主要变量/参数：prompt 提示语；input 去空格后的输入；返回非空字符串。
     */
    /**
     * 读取一个非空字符串（用于类别、备注）。
     * 空字符串不合法，其余任何内容都接受。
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
     * 【功能 2｜添加账单：可空文本输入】负责人：徐同学（由功能 9 的输入通道提供）
     * 功能：读取一行文本，允许为空，用于备注这类可省略字段。
     * 关键逻辑：单次读取、无循环、无校验，直接 nextLine().trim() 返回。
     * 主要变量/参数：prompt 提示语；返回用户输入（可能为空字符串）。
     */
    /**
     * 读取一行文本，允许为空（用于备注这类可省略的字段）。
     */
    public static String readLine(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    /**
     * 【功能 9｜输入异常捕获：日期格式】负责人：师同学
     * 功能：读取 yyyy-MM-dd 日期，直接回车则默认今天。
     * 关键逻辑：while(true) 循环；input 为空返回 LocalDate.now()；
     *          LocalDate.parse 抛 DateTimeParseException 时提示正确格式并重输。
     * 主要变量/参数：prompt 提示语；input 原始输入；返回 LocalDate 日期对象。
     */
    /**
     * 读取日期（格式 yyyy-MM-dd）。
     * 直接回车表示使用今天（最常用的场景），格式错误则重新输入。
     */
    public static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt + "（直接回车 = 今天）：");
            String input = SCANNER.nextLine().trim();
            if (input.isEmpty()) {
                return LocalDate.now();     // 默认今天
            }
            try {
                return LocalDate.parse(input);   // 格式不对会抛 DateTimeParseException
            } catch (DateTimeParseException e) {
                System.out.println("[提示] 日期格式应为 yyyy-MM-dd（如 2026-03-01），请重新输入！");
            }
        }
    }
}
