/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件所属区块：【师同学】功能 7-9（消费统计 / 数据持久化 / 输入异常捕获）
 * 本文件涉及的功能与负责人：
 *   · 功能9 输入异常捕获 —— 本文件就是功能9 的核心实现（师同学）
 *       ① 该输数字却输入字母   → 捕获 NumberFormatException
 *       ② 金额输入 0 / 负数 / NaN / Infinity → 捕获自定义异常 InvalidAmountException
 *       ③ 日期格式不合法       → 捕获 DateTimeParseException
 *       ④ 序号超出范围/空输入   → 条件判断后提示重输
 *       ⑤ 输入流提前结束(EOF)  → 抛出 NoSuchElementException，由 Main 捕获并自动保存后退出
 *     全部采用"循环直到输入正确"的写法，程序不会因为手误而崩溃。
 *   · 功能1 主菜单、功能2 添加账单、功能4 类别筛选、功能5/6 编号定位 都通过本类读键盘输入
 *   · 功能8 数据持久化 —— 坏数据行容错（见 BillFileDao）
 * --------------------------------------------------------------------------
 * 分组分工：功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学
 *
 * 本文件知识点：⑦异常处理（try-catch / throw / 自定义受检异常 / NumberFormatException /
 *              DateTimeParseException / NoSuchElementException） ①封装（静态输入工具类）
 * ==========================================================================
 */
package account;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * 键盘输入工具类（功能9 的主阵地：异常处理）
 *
 * 统一处理四类最常见的非法输入（外加输入流提前结束），并统一提示文案：
 * 1. 该输数字时输入了字母 —— NumberFormatException；
 * 2. 金额非法（<= 0 / NaN / Infinity）—— 自定义业务异常 InvalidAmountException；
 * 3. 日期格式不合法      —— DateTimeParseException；
 * 4. 输入流提前结束      —— NoSuchElementException（交给 Main 捕获后自动保存退出）。
 *
 * 所有输入方法都是"循环直到输入正确为止"，因此任何一处手误都不会让程序退出。
 */
public class InputUtil {

    /* ======================================================================
     * 区块① ｜ 负责人：师同学 ｜ 功能 9：统一输入通道
     * ====================================================================== */

    // 【知识点①封装】private static final：扫描器只在类内部使用，外部统一调用本类的静态方法
    /**
     * 【功能9】全局唯一的键盘扫描器。
     * 多个 Scanner 包装 System.in 时关闭其中一个会导致后续读不到输入，
     * 所以这里用静态常量、全程不关闭，并统一用 nextLine() 读整行再解析，
     * 避免 nextInt() 残留换行符造成"跳过输入"。
     */
    private static final Scanner SCANNER = new Scanner(System.in);

    /**
     * 【功能9｜统一读取下一行】负责人：师同学
     * 【Bug修复】原先各处直接调用 SCANNER.nextLine()，当输入流提前结束
     * （Ctrl+D / Ctrl+Z / 管道关闭 / 评测脚本输入用完）时，Scanner 会抛出 NoSuchElementException，
     * 主循环来不及执行"退出自动保存"。这里统一先判断 hasNextLine()，
     * 没有下一行就主动抛出 NoSuchElementException，由 Main.main 捕获后照样保存数据。
     */
    private static String nextLine() {
        // 【知识点⑦异常处理】主动 throw 异常，交给调用链最外层 Main.main 统一处理
        if (!SCANNER.hasNextLine()) {
            throw new NoSuchElementException("输入流已结束");
        }
        return SCANNER.nextLine();
    }

    /**
     * 【功能9｜整数输入】负责人：师同学
     * 读取 [min, max] 范围内的整数，用于菜单序号、类别序号、账单编号。
     * 输入字母/符号 → 捕获 NumberFormatException 提示重输；
     * 输入数字但越界 → 提示取值范围后重输。
     */
    public static int readInt(String prompt, int min, int max) {
        while (true) {                              // 【知识点⑦异常处理】循环直到输入合法
            System.out.print(prompt);
            String input = nextLine().trim();       // EOF 时由 nextLine() 抛出异常交给 Main
            try {
                int value = Integer.parseInt(input);
                if (value < min || value > max) {
                    System.out.println("[提示] 请输入 " + min + " ~ " + max + " 之间的整数！");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                // 【知识点⑦异常处理】捕获 NumberFormatException：输入了字母 / 符号 / 空串
                System.out.println("[提示] \"" + input + "\" 不是合法数字，请重新输入！");
            }
        }
    }

    /**
     * 【功能9｜金额输入：字母 / 负数 / 零 / NaN / Infinity】负责人：师同学
     * 读取一个大于 0 的金额，是"用字母代替数字""输入负数金额"两类异常的主处理点：
     * 非数字 → NumberFormatException；0、负数、NaN、Infinity → 主动 throw 自定义异常后立即 catch 提示。
     * 合法金额四舍五入保留两位小数返回。
     */
    public static double readAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                // 【Bug修复｜知识点⑦异常处理】先拦截 NaN / Infinity：
                // 否则 NaN <= 0 结果为 false，会被当成 0 元账单写入文件
                if (!Double.isFinite(value)) {
                    throw new InvalidAmountException("金额必须是有效数字（不能是 NaN / Infinity），请重新输入！");
                }
                // 【知识点⑦异常处理】业务规则校验：主动 throw 自定义受检异常，下面 catch 后提示重输
                if (value <= 0) {
                    throw new InvalidAmountException("金额必须大于 0，请重新输入！");
                }
                return Math.round(value * 100) / 100.0;
            } catch (NumberFormatException e) {
                System.out.println("[提示] 金额请输入数字（例如 25.5），当前输入：\"" + input + "\"");
            } catch (InvalidAmountException e) {
                // 【知识点⑦异常处理】捕获自定义受检异常，getMessage() 取出中文提示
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
            String input = nextLine().trim();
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
        return nextLine().trim();
    }

    /**
     * 【功能9｜日期输入】负责人：师同学
     * 读取 yyyy-MM-dd 日期，直接回车默认今天；
     * 格式错误时捕获 DateTimeParseException，提示正确格式后重输。
     */
    public static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt + "（yyyy-MM-dd，直接回车 = 今天）：");
            String input = nextLine().trim();
            if (input.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                // 【知识点⑦异常处理】捕获日期解析异常：LocalDate.parse 格式不匹配时抛出
                System.out.println("[提示] 日期格式应为 yyyy-MM-dd（如 2026-03-01），请重新输入！");
            }
        }
    }
}
