/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件：网页版（B/S）业务层 —— 【附加演示，不计入九项功能分工】
 * 说明：作业要求的九项功能由命令行版（account.Main）实现，分工为
 *       功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学；
 *       本文件只是把同一套业务能力抽成"返回数据、不打印内容"的方法，供网页端组装 JSON，
 *       复用 Bill / SortMode / BillFileDao，数据文件同为项目根目录的 bill.txt，
 *       因此命令行版与网页版看到的是同一份账单。
 *
 * 本文件知识点：①封装 ③多态（父类容器、同编号换子类对象） ⑥集合框架（ArrayList / List.sort）
 *              ⑦异常处理（InvalidAmountException / IllegalArgumentException） ⑧IO流（经 DAO 保存）
 *              ⑨枚举+Comparator（SortMode）
 * ==========================================================================
 */
package account;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BillService {

    // 【知识点①封装｜⑥集合框架】private final：外部不能替换列表；List<Bill> 泛型容器混合存收入/支出对象
    /** 内存账本：与命令行版一致，List<Bill> 里混合存放收入 / 支出子类对象（多态容器） */
    private final List<Bill> bills = new ArrayList<>();

    /** 文件读写工具（复用功能 8 的持久化实现，未改动一行） */
    private final BillFileDao dao = new BillFileDao();

    /*更新 2026-12-24：网页的类别下拉框需要清单，这里复制两份常量。
      没有把 BillManager 里的 private 常量改成 public，是为了不动徐同学负责的代码块*/
    private static final String[] EXPENSE_CATEGORIES = {"餐饮", "购物", "学习", "交通", "娱乐", "其他"};
    private static final String[] INCOME_CATEGORIES = {"生活费", "兼职", "奖学金", "红包", "其他"};

    public BillService() {
        // 【知识点⑧IO流】启动即通过 DAO 加载 bill.txt 中的历史账单
        bills.addAll(dao.loadFromFile());
    }

    public String[] getExpenseCategories() {
        // 【知识点⑥集合框架】clone 返回副本，避免外部修改到常量数组
        return EXPENSE_CATEGORIES.clone();
    }

    public String[] getIncomeCategories() {
        return INCOME_CATEGORIES.clone();
    }

    /** 按指定排序方式生成显示副本（不动 bills 本身） */
    public List<Bill> viewOf(SortMode mode) {
        // 【知识点⑥集合框架】拷贝构造 + List.sort；【知识点⑨枚举+Comparator】SortMode.comparator() 提供比较器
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
     * 新增一笔账单。金额的合法性由 setAmount 的业务规则统一把关（<=0 / NaN / Infinity 抛自定义异常）。
     *
     * @return 新建的账单对象
     */
    public Bill add(String type, String category, double amount, LocalDate date, String remark)
            throws InvalidAmountException {
        if (type == null || type.trim().isEmpty()) {
            type = "支出";
        }
        if (!"收入".equals(type) && !"支出".equals(type)) {
            throw new IllegalArgumentException("账单类型只能是“收入”或“支出”");
        }
        String cat = cleanCategory(category);
        if (cat.isEmpty()) {
            throw new IllegalArgumentException("类别不能为空");
        }
        // 【知识点③多态｜④抽象类】父类引用 Bill 指向不同子类对象；【知识点②继承】子类 super(...) 复用父类构造
        Bill bill = "收入".equals(type)
                ? new IncomeBill(cat, amount, date, cleanRemark(remark))
                : new ExpenseBill(cat, amount, date, cleanRemark(remark));
        // 【知识点⑦异常处理】put 前先校验：NaN / Infinity / <=0 都会抛 InvalidAmountException，非法金额不进内存
        bill.setAmount(amount);
        bills.add(bill);
        dao.saveToFile(bills);        // 【知识点⑧IO流】立即持久化，网页刷新不丢数据
        return bill;
    }

    /**
     * 修改「显示序号」对应的账单（网页版支持连同类型一起修改）。
     * 类型没变：就地调用 setter；类型变了：用同一个编号新建另一个子类对象再原位替换。
     *
     * @param type 新类型（"收入" / "支出"）；为空时保持原类型
     * @return 修改后的账单；序号越界返回 null
     */
    public Bill update(int no, SortMode mode, String type, String category,
                       double amount, LocalDate date, String remark)
            throws InvalidAmountException {
        Bill bill = byNo(no, mode);
        if (bill == null) {
            return null;
        }
        String cat = cleanCategory(category);
        if (cat.isEmpty()) {
            throw new IllegalArgumentException("类别不能为空");
        }
        String safeRemark = cleanRemark(remark);
        String newType = ("收入".equals(type) || "支出".equals(type)) ? type : bill.getType();

        if (newType.equals(bill.getType())) {
            // 【知识点③多态】bill 是父类引用，getType() 动态绑定到子类；类型没变，就地修改同一对象
            bill.setAmount(amount);       // 【知识点⑦异常处理】带业务校验，非法金额不会写入
            bill.setCategory(cat);
            bill.setDate(date);
            bill.setRemark(safeRemark);
            dao.saveToFile(bills);
            return bill;
        }

        // 【新增｜网页版支持改类型】类型变了：用原编号创建另一个子类对象，再替换集合中的旧对象
        // 【知识点②继承】protected 构造方法传入原 id 保持编号不变；【知识点③多态】bills.set 原位换成另一子类
        Bill fresh = "收入".equals(newType)
                ? new IncomeBill(bill.getId(), cat, amount, date, safeRemark)
                : new ExpenseBill(bill.getId(), cat, amount, date, safeRemark);
        fresh.setAmount(amount);          // 先校验，抛异常时原列表尚未被改动
        bills.set(bills.indexOf(bill), fresh);
        dao.saveToFile(bills);
        return fresh;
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
        // 【知识点⑥集合框架】按引用删除（Bill 未重写 equals）；【知识点⑧IO流】删除后立即写回文件
        bills.remove(bill);
        dao.saveToFile(bills);
        return true;
    }

    public int count() {
        return bills.size();
    }

    /** 类别清洗：去掉首尾空格、换行与英文逗号（英文逗号会破坏 bill.txt 的列结构，统一转中文逗号） */
    private static String cleanCategory(String category) {
        return category == null ? ""
                : category.replace(",", "，").replaceAll("[\\r\\n]+", " ").trim();
    }

    /** 备注清洗：换行压成空格；英文逗号保留（读取端 split(",", 5) 会把最后一个字段完整当作备注） */
    private static String cleanRemark(String remark) {
        return remark == null ? "" : remark.replaceAll("[\\r\\n]+", " ").trim();
    }
}
