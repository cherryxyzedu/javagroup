/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件是业务层核心，按负责人分成三段（与方法内注释一一对应）：
 *
 *   【第一段】负责人：徐同学 —— 功能 2、功能 3
 *     · 功能2 添加账单记录：类别常量、chooseCategory()、addBill()
 *     · 功能3 查看全部账单：排序视图、showAllBills()、printTableHeader()
 *
 *   【第二段】负责人：金同学 —— 功能 4、5、6
 *     · 功能4 按类别筛选账单：getAllCategories()、findByCategory()
 *     · 功能5 删除指定账单  ：getBillCount()、deleteBillByNo()
 *     · 功能6 修改已有账单  ：updateBillByNo()（类型/金额/分类/日期/备注 全部可改）
 *
 *   【第三段】负责人：师同学 —— 功能 7、8
 *     · 功能7 消费统计      ：showStatistics(Statistics) 接口回调
 *     · 功能8 数据持久化    ：init() 启动加载、saveBills() 保存到 bill.txt
 *     （功能9 输入异常捕获在本类中被"使用"：所有键盘输入都走 InputUtil）
 * --------------------------------------------------------------------------
 * 分组分工：功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学
 *
 * 本文件知识点：①封装 ③多态 ⑤接口（showStatistics 面向接口） ⑥集合框架
 *              （ArrayList / LinkedHashSet / List.sort / indexOf / set / remove）
 *              ⑨枚举+Comparator（SortMode） ⑦异常处理 ⑧IO流（经 BillFileDao 读写）
 * ==========================================================================
 */
package account;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 账本管理类（业务逻辑核心）
 *
 * 设计说明：
 * 1. 内存数据结构：ArrayList<Bill> 保存全部账单。Bill 是抽象类，
 *    列表里实际混合存放 IncomeBill / ExpenseBill 对象（多态容器）。
 * 2. 文件持久化：启动 init() 读入 bill.txt，保存 saveBills() 写回 bill.txt。
 * 3. 每个功能对应一个独立方法，Main 只负责"显示菜单 + 分发调度"。
 */
public class BillManager {

    /* ======================================================================
     *                   第一段 ｜ 负责人：徐同学 ｜ 功能 2、3
     * ====================================================================== */

    /* -------------------- 功能2：添加账单记录 -------------------- */

    /** 【功能2】支出的常用类别（功能4 的类别清单也读这两套常量） */
    private static final String[] EXPENSE_CATEGORIES = {"餐饮", "购物", "学习", "交通", "娱乐", "其他"};

    /** 【功能2】收入的常用类别（含作业要求的"兼职收入"） */
    private static final String[] INCOME_CATEGORIES = {"生活费", "兼职", "奖学金", "红包", "其他"};

    /**
     * 【功能2｜统一入账入口】负责人：徐同学
     * 把一条新账单追加到内存账本并打印成功提示；编号已在构造方法中自动生成。
     *
     * @param bill 待添加的账单（父类引用，可接收 IncomeBill / ExpenseBill）
     */
    public void addBill(Bill bill) {
        // 【知识点③多态】参数是父类引用 Bill，实际传入的是 ExpenseBill / IncomeBill 子类对象
        bills.add(bill);
        // 【知识点③多态】getType() 在运行时动态绑定到子类的实现
        System.out.println("[成功] 已添加" + bill.getType() + "记录："
                + bill.getCategory() + " ￥" + String.format("%.2f", bill.getAmount()));
    }

    /**
     * 【功能2｜类别快捷选择】负责人：徐同学
     * 按 isExpense 选择"支出类别"或"收入类别"清单，打印序号菜单并读取用户选择。
     *
     * @param isExpense true = 支出类别；false = 收入类别
     * @return 用户选中的类别名
     */
    public String chooseCategory(boolean isExpense) {
        String[] categories = isExpense ? EXPENSE_CATEGORIES : INCOME_CATEGORIES;
        System.out.println("请选择类别：");
        for (int i = 0; i < categories.length; i++) {
            System.out.println("  " + (i + 1) + ". " + categories[i]);
        }
        int choice = InputUtil.readInt("请输入序号：", 1, categories.length);
        return categories[choice - 1];
    }

    /* -------------------- 功能3：查看全部账单 -------------------- */

    // 【知识点①封装｜⑥集合框架】private 修饰：外部不能直接操作列表；ArrayList<Bill> 是泛型"多态容器"
    /** 【功能3】全部账单（内存中的"数据库"，混合存放收入/支出对象） */
    private List<Bill> bills = new ArrayList<>();

    /** 【功能3/8】bill.txt 读写工具（功能8 由 dao 完成实际 IO） */
    private BillFileDao dao = new BillFileDao();

    /** 【功能3】当前列表显示顺序，默认日期降序（刚添加的账单一打开就在最上面） */
    private SortMode sortMode = SortMode.DATE_DESC;

    /** 【功能3】修改显示顺序（Main 的排序选择调用） */
    public void setSortMode(SortMode mode) {
        if (mode != null) {
            this.sortMode = mode;
        }
    }

    public SortMode getSortMode() {
        return sortMode;
    }

    /**
     * 【功能3｜排序视图】负责人：徐同学
     * 生成按当前排序方式排好的"显示副本"。
     * 排序只作用于副本，bills 本身保持添加顺序 —— 这样写文件的顺序稳定，
     * 功能7 的统计口径也不受显示排序影响。
     */
    public List<Bill> sortedView() {
        // 【知识点⑥集合框架】new ArrayList<>(bills)：集合拷贝构造，排序只影响副本
        List<Bill> view = new ArrayList<>(bills);
        // 【知识点⑥集合框架｜⑨枚举+Comparator】List.sort 接收 SortMode 返回的比较器
        view.sort(sortMode.comparator());
        return view;
    }

    /**
     * 【功能3/5/6｜按显示编号取账单】负责人：徐同学（金同学的功能5、6 复用）
     * 把用户看到的列表编号翻译成真实账单对象，避免"看到的 3 号"和"改掉的 3 号"不是同一条。
     *
     * @param no 显示编号，1 开始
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
     * 【功能3｜查看全部账单列表】负责人：徐同学
     * 以表格形式打印全部账单，编号为当前显示顺序的 1..N。
     */
    public void showAllBills() {
        List<Bill> view = sortedView();
        System.out.println("\n========== 【功能3】全部账单（共 " + view.size()
                + " 条｜排序：" + sortMode.getLabel() + "）==========");
        if (view.isEmpty()) {
            System.out.println("（空）还没有任何账单，快去添加一条吧！");
            return;
        }
        printTableHeader();
        for (int i = 0; i < view.size(); i++) {
            // 【知识点⑥集合框架】List.get(i) 按下标取元素；【知识点③多态】getDetailLine 内部再通过 getType() 多态带出收入/支出
            System.out.println(view.get(i).getDetailLine(i + 1));
        }
        System.out.println("------------------------------------------------------");
    }

    /**
     * 【功能3｜表格表头】负责人：徐同学（功能4 的筛选结果复用同一表头）
     * 列宽与 Bill.getDetailLine() 严格对应，保证控制台对齐。
     */
    private void printTableHeader() {
        System.out.printf("%-4s %-4s %-6s %-10s %-12s %s%n",
                "编号", "类型", "类别", "金额(￥)", "日期", "备注");
        System.out.println("------------------------------------------------------");
    }

    /* ======================================================================
     *                   第二段 ｜ 负责人：金同学 ｜ 功能 4、5、6
     * ====================================================================== */

    /* -------------------- 功能4：按类别筛选账单 -------------------- */

    /**
     * 【功能4｜类别清单数据源】负责人：金同学
     * 把支出类别与收入类别合并成一张不重复的清单（先支出、后收入），供筛选菜单编号使用。
     * 只"读"徐同学定义的两套 private 常量，不修改其定义。
     *
     * @return 形如 {餐饮, 购物, 学习, 交通, 娱乐, 其他, 生活费, 兼职, 奖学金, 红包}
     */
    public String[] getAllCategories() {
        // 【知识点⑥集合框架】LinkedHashSet：去重 + 保持插入顺序（Set 集合不允许重复元素）
        Set<String> all = new LinkedHashSet<>();
        for (String c : EXPENSE_CATEGORIES) {       // 增强 for 遍历数组
            all.add(c);
        }
        for (String c : INCOME_CATEGORIES) {
            all.add(c);
        }
        // 【知识点⑥集合框架】集合 → 数组：toArray(new String[0])
        return all.toArray(new String[0]);
    }

    /**
     * 【功能4｜按类别筛选账单】负责人：金同学
     * 找出类别等于指定名称的全部账单，列出明细并给出收入/支出分列小计。
     *
     * @param category 待筛选的类别名（餐饮、购物、学习、娱乐、兼职……）
     */
    public void findByCategory(String category) {
        List<Bill> result = new ArrayList<>();
        for (Bill bill : sortedView()) {
            // 中文类别按 equals 精确匹配（忽略大小写没有必要）
            if (bill.getCategory().equals(category)) {
                result.add(bill);
            }
        }

        System.out.println("\n========== 【功能4】类别【" + category + "】的账单（共 "
                + result.size() + " 条）==========");
        if (result.isEmpty()) {
            System.out.println("没有找到该类别的记录。");
            return;
        }

        printTableHeader();
        double sum = 0;
        double incomeSum = 0;
        double expenseSum = 0;
        for (int i = 0; i < result.size(); i++) {
            Bill bill = result.get(i);
            System.out.println(bill.getDetailLine(i + 1));    // 编号为本结果内的 1..N
            sum += bill.getAmount();
            // 【知识点③多态】getType() 多态调用：收入累加 incomeSum，支出累加 expenseSum
            if ("收入".equals(bill.getType())) {
                incomeSum += bill.getAmount();
            } else {
                expenseSum += bill.getAmount();
            }
        }
        System.out.println("------------------------------------------------------");
        System.out.printf("收入小计：￥%.2f%n", incomeSum);
        System.out.printf("支出小计：￥%.2f%n", expenseSum);
        System.out.printf("小计：    ￥%.2f%n", sum);
        System.out.println("------------------------------------------------------");
    }

    /* -------------------- 功能5：删除指定账单 -------------------- */

    /**
     * 【功能5｜账单总条数】负责人：金同学
     * 供 Main 在删除/修改前判断账本是否为空，避免空账本下还要读编号。
     */
    public int getBillCount() {
        return bills.size();
    }

    /**
     * 【功能5｜按编号删除账单】负责人：金同学
     * 按列表里显示的编号定位对象后从集合中移除（Bill 未重写 equals，按引用删除，安全）。
     *
     * @param no 显示编号（1 开始）
     * @return true = 删除成功；false = 编号不存在
     */
    public boolean deleteBillByNo(int no) {
        Bill target = getBillByNo(no);
        if (target == null) {
            System.out.println("[失败] 未找到编号为 " + no + " 的账单，请核对后重试。");
            return false;
        }
        // 【知识点⑥集合框架】Collection.remove(Object)：按对象引用从 ArrayList 中删除
        bills.remove(target);
        System.out.println("[成功] 已删除编号为 " + no + " 的账单（" + target.getType() + " "
                + target.getCategory() + " ￥" + String.format("%.2f", target.getAmount()) + "）。");
        return true;
    }

    /* -------------------- 功能6：修改已有账单 -------------------- */

    /**
     * 【功能6｜按编号修改账单（类型/金额/分类/日期/备注 五项全可改）】负责人：金同学
     *
     * 实现要点：
     * 1. 先按显示编号定位，找不到就提示；金额 <= 0 直接拒绝（功能9 的业务校验）；
     * 2. 类型没变：就地调用父类 setter 覆盖（setAmount 带校验，捕获 InvalidAmountException）；
     * 3. 类型变了（收入 <-> 支出）：新建另一个子类对象，用"可指定编号"的构造方法
     *    保持编号不变，再用 List.set 替换原对象 —— 这就是父类容器里的"多态换身"；
     * 4. 修改只作用于内存账本，选 8 或退出系统时由功能8 统一写回 bill.txt。
     *
     * @param no       显示编号
     * @param type     新类型（"收入" / "支出"）
     * @param category 新类别
     * @param amount   新金额（必须 > 0）
     * @param date     新日期
     * @param remark   新备注
     * @return 修改后的账单对象（类型没变返回原对象，换了类型返回新子类对象）；编号不存在或金额非法返回 null
     */
    public Bill updateBillByNo(int no, String type, String category, double amount,
                               LocalDate date, String remark) {
        Bill old = getBillByNo(no);
        if (old == null) {
            System.out.println("[失败] 未找到编号为 " + no + " 的账单，请核对后重试。");
            return null;
        }
        // 【Bug修复｜知识点⑦异常处理】一并拦截 NaN / Infinity（原写法 amount <= 0 对 NaN 为 false）
        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("[失败] 金额必须是大于 0 的有效数字。");
            return null;
        }

        if (type.equals(old.getType())) {
            // 【知识点③多态】old 是父类引用，getType() 动态绑定到子类；
            // 类型没变：就地修改，仍是集合中的同一个对象
            try {
                old.setAmount(amount);        // 【知识点⑦异常处理】复用父类的业务校验，可能抛 InvalidAmountException
            } catch (InvalidAmountException e) {
                System.out.println("[失败] " + e.getMessage());
                return null;
            }
            old.setCategory(category);
            old.setDate(date);
            old.setRemark(remark);
            System.out.println("[成功] 已修改编号为 " + no + " 的账单。");
            // 【Bug修复】返回修改后的对象，调用方不必再用旧编号去重新查（改日期会让排序位置变化，旧编号会指错）
            return old;
        }

        // 类型变了：用同一个编号新建另一个子类对象，再替换集合中的旧对象
        // 【知识点③多态｜④抽象类】Bill 父类引用指向另一个子类实例；【知识点②继承】protected 构造保持编号
        Bill fresh = "收入".equals(type)
                ? new IncomeBill(old.getId(), category, amount, date, remark)
                : new ExpenseBill(old.getId(), category, amount, date, remark);
        // 【知识点⑥集合框架】List.indexOf 找旧对象下标 + List.set 原位替换
        bills.set(bills.indexOf(old), fresh);
        System.out.println("[成功] 已修改编号为 " + no + " 的账单，类型已改为【" + type + "】。");
        return fresh;
    }

    /* ======================================================================
     *                   第三段 ｜ 负责人：师同学 ｜ 功能 7、8
     * ====================================================================== */

    /* -------------------- 功能7：消费统计 -------------------- */

    /**
     * 【功能7｜执行统计报表（面向接口）】负责人：师同学
     * 参数类型是 Statistics 接口，Main 传入不同的实现类就得到不同的报表，
     * 本方法不关心统计细节 —— 接口回调 / 运行时多态。
     *
     * @param statistics 统计策略对象（CategoryStatistics 或 MonthlyStatistics）
     */
    public void showStatistics(Statistics statistics) {
        // 【知识点⑤接口｜③多态】形参是接口引用，运行时指向 CategoryStatistics / MonthlyStatistics 实现类对象
        statistics.showReport(bills);
    }

    /* -------------------- 功能8：数据持久化 -------------------- */

    /**
     * 【功能8｜启动时自动读取 bill.txt】负责人：师同学
     * 由 Main 在程序启动时调用一次，把历史账单装入内存账本。
     * 文件不存在时 DAO 返回空列表，程序以空白账本启动（不报错）。
     */
    public void init() {
        // 【知识点⑧IO流】通过 DAO 读取 bill.txt（具体流操作封装在 BillFileDao）
        bills = dao.loadFromFile();
        System.out.println("[功能8] 已从 " + BillFileDao.FILE_PATH + " 加载 " + bills.size() + " 条历史账单。");
    }

    /**
     * 【功能8｜保存到 bill.txt】负责人：师同学
     * 内存账本 → 文件（覆盖式）。菜单选 8 手动保存，选 0 退出时自动保存。
     *
     * @return true = 保存成功
     */
    public boolean saveBills() {
        // 【知识点⑧IO流】通过 DAO 原子写回 bill.txt
        return dao.saveToFile(bills);
    }
}
