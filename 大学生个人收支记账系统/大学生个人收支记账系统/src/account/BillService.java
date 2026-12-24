/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件：网页版（B/S）业务层 —— 【附加演示，不计入九项功能分工】
 * 说明：作业要求的九项功能由命令行版（account.Main）实现，分工为
 *       功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学；
 *       本文件只是把同一套业务能力抽成"返回数据、不打印内容"的方法，供网页端组装 JSON，
 *       复用 Bill / SortMode / BillFileDao，数据文件同为项目根目录的 bill.txt，
 *       因此命令行版与网页版看到的是同一份账单。
 * ==========================================================================
 */
package account;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BillService {

    /** 内存账本：与命令行版一致，List<Bill> 里混合存放收入 / 支出子类对象（多态容器） */
    private final List<Bill> bills = new ArrayList<>();

    /** 文件读写工具（复用功能 8 的持久化实现，未改动一行） */
    private final BillFileDao dao = new BillFileDao();

    /*更新 2026-12-24：网页的类别下拉框需要清单，这里复制两份常量。
      没有把 BillManager 里的 private 常量改成 public，是为了不动徐同学负责的代码块*/
    private static final String[] EXPENSE_CATEGORIES = {"餐饮", "购物", "学习", "交通", "娱乐", "其他"};
    private static final String[] INCOME_CATEGORIES = {"生活费", "兼职", "奖学金", "红包", "其他"};

    public BillService() {
        bills.addAll(dao.loadFromFile());   // 启动即加载历史账单
    }

    public String[] getExpenseCategories() {
        return EXPENSE_CATEGORIES.clone();   // 返回副本，避免外部改到常量数组
    }

    public String[] getIncomeCategories() {
        return INCOME_CATEGORIES.clone();
    }

    /** 按指定排序方式生成显示副本（不动 bills 本身） */
    public List<Bill> viewOf(SortMode mode) {
        List<Bill> view = new ArrayList<>(bills);
        view.sort(mode.comparator());
        return view;
    }

    /**
     * 按「显示序号」取账单对象（序号从 1 开始）。
     *
     * @return 越界返回 null
     */
    public Bill byNo(int no, SortMode mode) {
        List<Bill> view = viewOf(mode);
        if (no < 1 || no > view.size()) {
            return null;
        }
        return view.get(no - 1);
    }

    /**
     * 新增一笔账单。金额的合法性由 setAmount 的业务规则统一把关（<=0 抛自定义异常）。
     *
     * @return 新建的账单对象
     */
    public Bill add(String type, String category, double amount, LocalDate date, String remark)
            throws InvalidAmountException {
        // 复用父类的校验规则：先构造再校验，避免出现「负数账单」进内存
        Bill bill = "收入".equals(type)
                ? new IncomeBill(category, amount, date, remark)
                : new ExpenseBill(category, amount, date, remark);
        bill.setAmount(amount);       // 金额 <= 0 会抛 InvalidAmountException（多态调用父类方法）
        bills.add(bill);
        dao.saveToFile(bills);        // 立即持久化，网页刷新不丢数据
        return bill;
    }

    /**
     * 修改「显示序号」对应的账单。
     *
     * @return 修改后的账单；序号越界返回 null
     */
    public Bill update(int no, SortMode mode, String category, double amount, LocalDate date, String remark)
            throws InvalidAmountException {
        Bill bill = byNo(no, mode);
        if (bill == null) {
            return null;
        }
        bill.setAmount(amount);       // 带业务校验，非法金额不会写入
        bill.setCategory(category);
        bill.setDate(date);
        bill.setRemark(remark);
        dao.saveToFile(bills);
        return bill;
    }

    /**
     * 删除「显示序号」对应的账单。
     *
     * @return 成功 true；序号越界 false
     */
    public boolean delete(int no, SortMode mode) {
        Bill bill = byNo(no, mode);
        if (bill == null) {
            return false;
        }
        bills.remove(bill);           // Bill 未重写 equals，按引用删除，安全
        dao.saveToFile(bills);
        return true;
    }

    public int count() {
        return bills.size();
    }
}
