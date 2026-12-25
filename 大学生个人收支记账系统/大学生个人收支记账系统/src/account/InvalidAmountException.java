/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件所属区块：【师同学】功能 7-9（消费统计 / 数据持久化 / 输入异常捕获）
 * 本文件涉及的功能与负责人：
 *   · 功能9 输入异常捕获 —— 表达"金额必须大于 0"这一业务规则的自定义异常
 *                          （InputUtil.readAmount 抛出并捕获）        师同学
 *   · 功能6 修改已有账单 —— Bill.setAmount / BillManager.updateBillByNo 复用该异常 金同学调用
 * --------------------------------------------------------------------------
 * 分组分工：功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学
 *
 * 本文件知识点：⑦异常处理（自定义受检异常 extends Exception、throw / catch、getMessage）
 * ==========================================================================
 */
package account;

/**
 * 自定义异常：非法金额异常（自定义异常 + 抛出与捕获机制）
 *
 * Java 内置的 NumberFormatException 描述的是"格式"错误，
 * 而"金额必须大于 0"是业务规则错误。为业务规则单独定义异常类，
 * 调用方就能用 catch (InvalidAmountException e) 精确捕获，
 * 再用 getMessage() 拿到友好的中文提示。
 *
 * 继承 Exception（受检异常）：强制调用方处理，不允许悄悄忽略。
 */
// 【知识点⑦异常处理】自定义受检异常：继承 Exception，编译期强制调用方处理
public class InvalidAmountException extends Exception {

    /** 【功能9】序列化版本号（异常类也继承自 Object，规范上建议声明） */
    private static final long serialVersionUID = 1L;

    /**
     * 【功能9｜异常信息传递】负责人：师同学
     * super(message) 把中文描述交给父类 Exception，调用方用 getMessage() 取出打印。
     *
     * @param message 错误描述，如"金额必须大于 0，收到：-5.0"
     */
    public InvalidAmountException(String message) {
        super(message);     // 【知识点⑦异常处理】把中文提示交给父类 Exception，catch 时用 getMessage() 取出
    }
}
