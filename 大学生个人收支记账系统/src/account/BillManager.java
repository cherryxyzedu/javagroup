/**
 * ==========================================================
 * 所属区块：功能 4-6（按类别筛选 / 删除 / 修改）｜负责人：金同学
 * 文件作用：账本业务逻辑核心，用 ArrayList<Bill> 作为内存「数据库」，每个菜单功能对应一个方法。
 * 涉及功能：4 findByCategory、5 deleteBillById、6 修改（已实现：findBillById / updateBillById）；
 *          另含功能 2 chooseCategory/addBill（徐同学）、功能 3 showAllBills/printTableHeader（徐同学）、
 *          功能 7 showStatistics 与功能 8 init/saveBills（师同学）的委托实现。
 * ==========================================================
 * ★★★ 本次修改范围标注（只在「金同学」负责区块内改动）★★★
 *  【改动 A】文件头：把「功能 6 尚未接入」更新为已实现（本处）
 *  【改动 B】新增 getAllCategories()                 —— 功能 4 类别清单数据源
 *  【改动 C】增强 findByCategory()                   —— 功能 4 收入/支出分列小计
 *  【改动 D】新增 findBillById()                     —— 功能 5/6 按编号定位
 *  【改动 E】新增 updateBillById()                   —— 功能 6 修改账单（核心新增）
 *  未改动：徐同学的 EXPENSE_CATEGORIES / INCOME_CATEGORIES 常量、addBill、
 *          showAllBills、chooseCategory、printTableHeader；师同学的 init、
 *          showStatistics、saveBills；以及公共 import 区（故日期参数统一写完全限定名）。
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

    /*更新 2026-12-23：新增「当前排序方式」状态。默认日期新→旧，所以刚添加的账单天然显示在最上面；
      重启后回到默认值 = 按时间排序。记在对象里，功能 3 展示、功能 5 删除、功能 6 修改看到的顺序完全一致。*/
    /** 当前列表排序方式（功能 3 的显示规则） */
    private SortMode sortMode = SortMode.DATE_DESC;

    /*更新 2026-12-23：新增 排序方式读写 + 显示副本 + 按显示序号取账单 三个方法*/
    public void setSortMode(SortMode mode) {
        if (mode != null) {
            this.sortMode = mode;
        }
    }

    public SortMode getSortMode() {
        return sortMode;
    }

    /**
     * 生成按当前排序方式排好的「显示副本」。
     * 注意：排序只作用于副本，bills 本身仍是添加顺序 —— 这样功能 8 写文件的顺序保持稳定，
     * 功能 6/7 的统计也不受影响（它们有自己的排序规则）。
     */
    public List<Bill> sortedView() {
        List<Bill> view = new ArrayList<>(bills);
        view.sort(sortMode.comparator());
        return view;
    }

    /**
     * 按「当前显示的序号」取出账单对象（序号从 1 开始）。
     * 删除、修改都用它把用户看到的序号翻译成真实对象，避免「看到的 3 号」和「改掉的 3 号」不是同一条。
     *
     * @param no 显示序号，1..size
     * @return 命中的账单对象；越界返回 null
     */
    public Bill getBillByNo(int no) {
        List<Bill> view = sortedView();
        if (no < 1 || no > view.size()) {
            return null;
        }
        return view.get(no - 1);
    }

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
    /*更新 2026-12-23：改为遍历「按当前排序方式排好的副本」，编号由循环下标 i+1 生成（= 显示行号）*/
    public void showAllBills() {
        List<Bill> view = sortedView();     // 排序只看副本，不动 bills
        System.out.println("\n===================== 全部账单（共 " + view.size()
                + " 条｜排序：" + sortMode.getLabel() + "）=====================");
        if (view.isEmpty()) {
            System.out.println("（空）还没有任何账单，快去添加一条吧！");
            return;
        }
        printTableHeader();
        for (int i = 0; i < view.size(); i++) {
            // getDetailLine(i + 1)：传入显示序号，多态带出收入/支出类型
            System.out.println(view.get(i).getDetailLine(i + 1));
        }
        System.out.println("==========================================================");
    }

    /**
     * ★【本次新增 B｜功能 4｜类别清单数据源】负责人：金同学
     * 功能：把支出/收入两套常用类别合并成一张不重复的清单，供功能 4 的序号选择菜单使用。
     * 关键逻辑：只「读」徐同学定义的两个 private static final 数组（同类内可见，不修改其定义）；
     *          用 ArrayList.contains 去重并按「先支出、后收入」的固定顺序保留（如 餐饮/购物/学习/
     *          交通/娱乐/其他/生活费/兼职/奖学金/红包），最后 toArray 成 String[] 返回；
     *          返回数组而非 List，是为了让 Main 侧无需新增 import，严格不碰公共 import 区。
     * 主要变量/参数：all 去重后的类别清单；返回 String[] 全部可选类别名。
     */
    /** 功能 4：返回可选的类别清单（支出类别 + 收入类别，去重） */
    public String[] getAllCategories() {
        List<String> all = new ArrayList<>();
        for (String c : EXPENSE_CATEGORIES) {
            if (!all.contains(c)) {
                all.add(c);
            }
        }
        for (String c : INCOME_CATEGORIES) {
            if (!all.contains(c)) {
                all.add(c);
            }
        }
        return all.toArray(new String[0]);
    }

    /**
     * 【功能 4｜按类别筛选账单】负责人：金同学
     * ★【本次修改 C】在原有「列出明细 + 总计小计」基础上，增加收入/支出分列小计。
     * 功能：找出类别等于指定名称的全部账单，列出明细并计算小计。
     * 关键逻辑：增强 for 遍历 bills，用 getCategory().equals(category) 精确匹配（中文不做大小写处理）；
     *          命中项存入 result 临时列表；再遍历 result 打印明细，同时用 getType() 多态判别收支
     *          分别累加 incomeSum / expenseSum，最后输出「收入小计 / 支出小计 / 合计」三行；
     *          result 为空时提示「没有找到该类别的记录」并提前返回。
     * 主要变量/参数：category 待筛选类别名（如 餐饮、购物、学习、娱乐、兼职）；
     *              result 筛选结果列表；sum 合计；incomeSum 收入小计；expenseSum 支出小计；bill 遍历变量。
     */
    /** 功能 4：按类别查询账单并小计 */
    public void findByCategory(String category) {
        List<Bill> result = new ArrayList<>();
        // 增强 for 循环遍历集合，筛选类别匹配的账单（忽略大小写没必要，中文按 equals）
        /*更新 2026-12-23：改为遍历排序副本，使类别查询的明细顺序与「查看全部」一致*/
        for (Bill bill : sortedView()) {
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
        // ★【本次修改 C】新增：收入 / 支出分别累计
        double incomeSum = 0;
        double expenseSum = 0;
        /*更新 2026-12-23：改用下标循环，明细编号 = 本结果列表中的序号（1..N），与表头口径统一*/
        for (int i = 0; i < result.size(); i++) {
            Bill bill = result.get(i);
            System.out.println(bill.getDetailLine(i + 1));
            sum += bill.getAmount();
            // getType() 多态调用：收入账单返回"收入"，支出账单返回"支出"
            if ("收入".equals(bill.getType())) {
                incomeSum += bill.getAmount();
            } else {
                expenseSum += bill.getAmount();
            }
        }
        System.out.println("------------------------------------------------------");
        // ★【本次修改 C】新增三行小计输出（合计￥%.2f 为原有输出，保留）
        System.out.printf("收入小计：￥%.2f%n", incomeSum);
        System.out.printf("支出小计：￥%.2f%n", expenseSum);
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

    /*更新 2026-12-23：新增「按显示序号删除」。菜单现在显示的是序号（随排序方式变化），
      所以删除必须按序号定位，否则用户按屏幕上看到的 3 号删除，删掉的可能是另一条。
      原 deleteBillById(内部编号) 保留：测内部编号 / 答辩演示「身份 id」时可用。*/
    /**
     * 功能 5：按「当前显示的序号」删除账单。
     *
     * @param no 显示序号（1 开始，对应列表里的编号列）
     * @return 删除成功返回 true；序号越界返回 false
     */
    public boolean deleteBillByNo(int no) {
        Bill target = getBillByNo(no);
        if (target == null) {
            System.out.println("[失败] 未找到序号为 " + no + " 的账单，请核对后重试。");
            return false;
        }
        bills.remove(target);       // 没重写 equals，这里是按引用删除，安全
        System.out.println("[成功] 已删除序号为 " + no + " 的账单（" + target.getCategory()
                + " ￥" + target.getAmount() + "）。");
        return true;
    }

    /**
     * ★【本次新增 D｜功能 5/6｜按编号定位账单】负责人：金同学
     * 功能：按编号在账本中查找账单对象并返回，供「修改」时读取原值、也供删除逻辑复用思路。
     * 关键逻辑：增强 for 遍历 bills，getId()==id 立即返回该 Bill 引用（父类引用指向子类对象，多态）；
     *          找到的是「对象引用」而非副本，因此调用方拿到后可直接用 setter 修改内存中的真实账单；
     *          遍历结束未命中返回 null，由调用方给出友好提示（保持与 deleteBillById 一致的风格）。
     * 主要变量/参数：id 待查找的账单编号；返回命中的 Bill 对象，未找到返回 null；bill 遍历变量。
     */
    /** 功能 6：按编号找到账单对象（找不到返回 null） */
    public Bill findBillById(int id) {
        for (Bill bill : bills) {
            if (bill.getId() == id) {
                return bill;
            }
        }
        return null;
    }

    /**
     * ★【本次新增 E｜功能 6｜修改已有账单信息】负责人：金同学（本次核心新增功能）
     * 功能：按编号定位账单，一次性更新「类别、金额、日期、备注」四项并打印修改后的明细。
     * 关键逻辑：
     *  1. 先 findBillById(id) 按编号定位，未找到打印失败提示并返回 false；
     *  2. 金额单独用父类预留的 setAmount() 赋值 —— 它带业务校验且声明抛出受检异常
     *     InvalidAmountException，这里用 try-catch 捕获并转成友好提示（复用而不是绕过校验）；
     *  3. 类别/日期/备注分别用 setCategory / setDate / setRemark 覆盖（均为主负责的预留 setter，无需改 Bill 类）；
     *  4. 「回车保持原值」由 Main 交互层负责：传进来的已经是最终值，本方法只做落库；
     *  5. 修改的是 ArrayList 中已存在的对象引用，不涉及增删元素，因此不会触发并发修改异常，
     *     也不需要改动师同学的持久化代码（退出/功能 8 时 toFileLine() 会自动写出新值）。
     * 主要变量/参数：id 待修改账单编号；category 新类别；newAmount 新金额（必须 >0）；
     *              newDate 新日期；remark 新备注；bill 命中的账单对象；返回 true=修改成功、false=失败。
     */
    /** 功能 6：修改指定编号账单的全部可编辑字段 */
    public boolean updateBillById(int id, String category, double newAmount,
                                  java.time.LocalDate newDate, String remark) {
        Bill bill = findBillById(id);
        if (bill == null) {
            System.out.println("[失败] 未找到编号为 " + id + " 的账单，请核对后重试。");
            return false;
        }
        try {
            bill.setAmount(newAmount);   // 复用预留 setter：金额 <= 0 会抛 InvalidAmountException
        } catch (InvalidAmountException e) {
            System.out.println("[失败] " + e.getMessage());
            return false;
        }
        bill.setCategory(category);
        bill.setDate(newDate);
        bill.setRemark(remark);

        /*更新 2026-12-23：成功提示不再打印「内部编号」。菜单里用的是显示序号，
          两套编号同时出现会让用户困惑，回显交给 Main 用序号打印*/
        System.out.println("[成功] 已修改账单。");
        return true;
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
