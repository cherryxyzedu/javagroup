/**
 * ==========================================================
 * 所属区块：功能 4-6（按类别筛选 / 删除 / 修改）｜负责人：金同学
 * 文件作用：账本业务逻辑核心，用 ArrayList<Bill> 作为内存「数据库」，每个菜单功能对应一个方法。
 * 涉及功能：4 findByCategory、5 deleteBillById、6 修改（当前版本尚未接入，仅父类 setter 预留）；
 *          另含功能 2 chooseCategory/addBill（徐同学）、功能 3 showAllBills/printTableHeader（徐同学）、
 *          功能 7 showStatistics 与功能 8 init/saveBills（师同学）的委托实现。
 * ==========================================================
 */
package account;

import java.util.ArrayList;
import java.util.List;

/**
 * 账本管理类（核心业务逻辑：集合 + 每个功能一个方法）
 *
 * 设计说明：
 * 1. 内存数据结构：ArrayList<Bill> 保存全部账单。由于 Bill 是抽象类，
 *    列表中实际混合存放 IncomeBill / ExpenseBill 对象（多态容器）。
 * 2. 文件持久化：启动时 loadFromFile() 读入历史数据，退出时 saveToFile() 写回。
 * 3. 每个菜单功能都对应一个独立方法，Main 类只负责"调度"，不写业务细节。
 */
public class BillManager {

    /**
     * 【功能 2｜添加账单：类别快捷选择数据源】负责人：徐同学
     * 功能：两套常量数组，分别提供支出与收入的常用类别清单。
     * 关键逻辑：private static final 保证全局唯一、不可修改；chooseCategory 按 isExpense 二选一；
     *          功能 4 按类别筛选时，用户输入的类别名需与此处 equals 精确匹配。
     * 主要变量/参数：EXPENSE_CATEGORIES 支出类别（餐饮/购物/学习/交通/娱乐/其他）；
     *              INCOME_CATEGORIES 收入类别（生活费/兼职/奖学金/红包/其他）。
     */
    /** 支出的常用类别，供添加时快捷选择 */
    private static final String[] EXPENSE_CATEGORIES = {"餐饮", "购物", "学习", "交通", "娱乐", "其他"};
    /** 收入的常用类别 */
    private static final String[] INCOME_CATEGORIES = {"生活费", "兼职", "奖学金", "红包", "其他"};

    /**
     * 【功能 3/4/5/7/8｜账本核心数据】负责人：金同学
     * 功能：bills 是全部账单的内存容器；dao 是文件读写工具。
     * 关键逻辑：List<Bill> 接口引用指向 ArrayList（多态容器），混合存放收入/支出子类对象；
     *          所有查询、删除、统计、保存都以 bills 为唯一数据源。
     * 主要变量/参数：bills 账单列表；dao 文件 DAO 实例，仅负责 bill.txt 的读写。
     */
    /** 全部账单（内存中的"数据库"） */
    private List<Bill> bills = new ArrayList<>();

    /** 文件读写工具 */
    private BillFileDao dao = new BillFileDao();

    /**
     * 【功能 8｜数据持久化：启动自动加载】负责人：师同学
     * 功能：程序启动时由 Main 调用，把历史账单从文件读入内存账本。
     * 关键逻辑：整体替换 bills 引用（bills = dao.loadFromFile()），再打印加载条数；
     *          文件不存在时 DAO 返回空列表，以空白账本启动。
     * 主要变量/参数：无参数；内部依赖 dao.loadFromFile() 的返回值 List<Bill>。
     */
    /**
     * 程序启动时调用：从文件加载历史账单。
     * 读取后要把编号计数器同步到最大编号，避免新增账单编号重复。
     */
    public void init() {
        bills = dao.loadFromFile();
        System.out.println("[系统] 已加载 " + bills.size() + " 条历史账单。");
    }

    /**
     * 【功能 2｜添加账单：统一入账入口】负责人：徐同学
     * 功能：把一条新账单加入内存账本并打印成功提示。
     * 关键逻辑：ArrayList.add 追加；编号已在 Bill 构造方法中自动生成；
     *          bill.getType() 为多态调用，自动显示"收入记录"或"支出记录"。
     * 主要变量/参数：bill 待添加账单（父类引用，可接收 IncomeBill / ExpenseBill）。
     */
    /**
     * 添加账单（收入/支出共用）。
     * 编号在 Bill 构造方法中自动生成。
     */
    public void addBill(Bill bill) {
        bills.add(bill);
        System.out.println("[成功] 已添加" + bill.getType() + "记录："
                + bill.getCategory() + " ￥" + bill.getAmount());
    }

    /**
     * 【功能 3｜查看全部账单列表】负责人：徐同学
     * 功能：以表格形式打印账本中的全部账单。
     * 关键逻辑：先判空（bills.isEmpty() 给出友好提示并 return），再打印表头；
     *          增强 for 遍历，逐条调用 bill.getDetailLine()（多态）输出明细行。
     * 主要变量/参数：无参数；bill 循环变量，代表当前遍历到的账单；bills.size() 用于标题中的总条数。
     */
    /** 功能 3：查询全部账单，以表格形式输出 */
    public void showAllBills() {
        System.out.println("\n===================== 全部账单（共 " + bills.size() + " 条）=====================");
        if (bills.isEmpty()) {
            System.out.println("（空）还没有任何账单，快去添加一条吧！");
            return;
        }
        printTableHeader();
        for (Bill bill : bills) {          // 多态调用 getDetailLine()
            System.out.println(bill.getDetailLine());
        }
        System.out.println("==========================================================");
    }

    /**
     * 【功能 4｜按类别筛选账单】负责人：金同学
     * 功能：找出类别等于指定名称的全部账单，列出明细并计算小计。
     * 关键逻辑：增强 for 遍历 bills，用 getCategory().equals(category) 精确匹配（中文不做大小写处理）；
     *          命中项存入 result 临时列表；再遍历 result 打印明细并累加 sum；
     *          result 为空时提示「没有找到该类别的记录」并提前返回。
     * 主要变量/参数：category 待筛选类别名（如 餐饮、购物、学习、娱乐、兼职）；
     *              result 筛选结果列表；sum 该类别金额小计；bill 遍历变量。
     */
    /** 功能 4：按类别查询账单并小计 */
    public void findByCategory(String category) {
        List<Bill> result = new ArrayList<>();
        // 增强 for 循环遍历集合，筛选类别匹配的账单（忽略大小写没必要，中文按 equals）
        for (Bill bill : bills) {
            if (bill.getCategory().equals(category)) {
                result.add(bill);
            }
        }

        System.out.println("\n========== 类别【" + category + "】的账单（共 " + result.size() + " 条）==========");
        if (result.isEmpty()) {
            System.out.println("没有找到该类别的记录。");
            return;
        }

        printTableHeader();
        double sum = 0;
        for (Bill bill : result) {
            System.out.println(bill.getDetailLine());
            sum += bill.getAmount();
        }
        System.out.println("------------------------------------------------------");
        System.out.printf("小计：￥%.2f%n", sum);
        System.out.println("=======================================================");
    }

    /**
     * 【功能 5｜删除指定账单】负责人：金同学
     * 功能：按编号在账本中查找并删除对应账单，返回是否成功。
     * 关键逻辑：遍历 bills，getId()==id 时调用 bills.remove(bill) 后立即 return（成功 true）；
     *          遍历结束仍未命中则打印失败提示并返回 false，由调用方给出友好反馈。
     *          注：在增强 for 中 remove 后立即 return，未继续迭代，故不会触发并发修改异常。
     * 主要变量/参数：id 待删除的账单编号；返回值 true=删除成功、false=编号不存在；bill 遍历变量。
     */
    /**
     * 功能 5：按编号删除账单。
     *
     * @return 删除成功返回 true；编号不存在返回 false
     */
    public boolean deleteBillById(int id) {
        // 用迭代器思想：遍历找到编号匹配的账单即删除
        for (Bill bill : bills) {
            if (bill.getId() == id) {
                bills.remove(bill);
                System.out.println("[成功] 已删除编号为 " + id + " 的账单。");
                return true;
            }
        }
        System.out.println("[失败] 未找到编号为 " + id + " 的账单，请核对后重试。");
        return false;
    }

    /**
     * 【功能 7｜消费统计：报表调度（面向接口）】负责人：师同学
     * 功能：把当前账本数据交给指定的统计实现类输出报表。
     * 关键逻辑：参数类型是 Statistics 接口，Main 传入 CategoryStatistics 或 MonthlyStatistics；
     *          statistics.showReport(bills) 是接口回调，运行时执行具体实现，本类不关心统计细节。
     * 主要变量/参数：statistics 统计策略对象；bills 作为实参传入 showReport（可能为空列表）。
     */
    /**
     * 功能 6/7：执行统计报表（面向接口编程）。
     * Main 不关心具体是哪种统计，传入不同的 Statistics 实现即可。
     */
    public void showStatistics(Statistics statistics) {
        statistics.showReport(bills);   // 接口回调：运行时执行具体实现类的方法
    }

    /**
     * 【功能 8｜数据持久化：保存到文件】负责人：师同学
     * 功能：把内存账本一次性写回文件（覆盖式保存）。
     * 关键逻辑：直接委托 dao.saveToFile(bills)，本方法不处理 IO 细节；返回 boolean 表示成败。
     * 主要变量/参数：无参数；返回 true=保存成功、false=IO 失败（错误提示由 DAO 打印）。
     */
    /** 功能 8：手动保存到文件 */
    public boolean saveBills() {
        return dao.saveToFile(bills);
    }

    /**
     * 【功能 5｜删除账单：空账本判断】负责人：金同学
     * 功能：返回当前账单总条数，供 Main 在删除前判断是否需要读编号。
     * 关键逻辑：直接返回 bills.size()，只读、无副作用。
     * 主要变量/参数：无参数；返回账单条数。
     */
    /** 获取账单数量（供 Main 做提示） */
    public int getBillCount() {
        return bills.size();
    }

    /**
     * 【功能 3｜查看全部 / 功能 4｜类别筛选：表格表头】负责人：徐同学
     * 功能：打印列表的列名与分隔线，供 showAllBills 与 findByCategory 共用。
     * 关键逻辑：printf 用 %-4s 等左对齐宽度占位符输出 6 列，与 Bill.getDetailLine() 的列宽严格对应。
     * 主要变量/参数：无参数；无局部变量，全部为表头文案常量。
     */
    /** 打印表格表头 */
    private void printTableHeader() {
        System.out.printf("%-4s %-4s %-6s %-10s %-12s %s%n",
                "编号", "类型", "类别", "金额(￥)", "日期", "备注");
        System.out.println("------------------------------------------------------");
    }

    /**
     * 【功能 2｜添加账单：类别快捷选择】负责人：徐同学
     * 功能：输出类别编号菜单，读取用户序号并返回对应类别名。
     * 关键逻辑：isExpense 三元表达式选择两套常量数组之一；循环打印 "序号. 类别"；
     *          readInt 把输入限制在 1~categories.length；返回 categories[choice-1]（序号从 1 起、数组从 0 起）。
     * 主要变量/参数：isExpense 为 true 取支出类别、false 取收入类别；
     *              categories 当前类别数组；choice 用户选择的序号；返回选中的类别名。
     */
    /** 输出类别选择菜单，返回用户选中的类别名 */
    public String chooseCategory(boolean isExpense) {
        String[] categories = isExpense ? EXPENSE_CATEGORIES : INCOME_CATEGORIES;
        System.out.println("请选择类别：");
        for (int i = 0; i < categories.length; i++) {
            System.out.println("  " + (i + 1) + ". " + categories[i]);
        }
        int choice = InputUtil.readInt("请输入序号：", 1, categories.length);
        return categories[choice - 1];
    }
}
