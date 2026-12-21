/**
 * ==========================================================
 * 所属区块：功能 7-9（最后一个区块：消费统计 / 数据持久化 / 输入异常捕获）｜负责人：师同学
 * 文件作用：功能 9 的自定义业务异常，用于表达「金额必须大于 0」这一业务规则错误。
 * 涉及功能：9 输入异常捕获（InputUtil.readAmount 抛出并捕获）；并为功能 6 修改账单的 Bill.setAmount() 复用。
 * ==========================================================
 */
package account;

/**
 * 自定义异常：非法金额异常（异常处理 + 抛出机制）
 *
 * Java 内置的异常（如 NumberFormatException）描述的是"语法/格式"错误，
 * 而"金额必须大于 0"是我们的业务规则。为业务规则单独定义异常类，
 * 可以让调用方通过 catch (InvalidAmountException e) 精确捕获业务错误，
 * 并用 getMessage() 得到友好的中文提示。
 *
 * 继承 Exception（受检异常）：强制调用方处理，不允许悄悄忽略。
 */
public class InvalidAmountException extends Exception {

    /**
     * 【功能 9｜输入异常捕获：异常序列化版本】负责人：师同学
     * 功能：声明序列化版本号，避免警告。
     * 关键逻辑：private static final long，异常类也继承自 Object，规范上建议声明。
     * 主要变量/参数：serialVersionUID = 1L。
     */
    /** 序列化版本号：异常类也继承自 Object，规范上建议声明 */
    private static final long serialVersionUID = 1L;

    /**
     * 【功能 9｜输入异常捕获：错误信息传递】负责人：师同学
     * 功能：构造带中文描述的非法金额异常。
     * 关键逻辑：super(message) 把描述交给父类 Exception，调用方可用 getMessage() 取出并打印 [提示]。
     * 主要变量/参数：message 错误的详细描述（如"金额必须大于 0，请重新输入！"）。
     */
    /** 构造时传入错误的详细描述，可由 getMessage() 读出 */
    public InvalidAmountException(String message) {
        super(message);
    }
}
