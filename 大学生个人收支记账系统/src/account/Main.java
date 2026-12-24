/**
 * ==========================================================
 * 所属区块：功能 1-3（主菜单 / 添加账单 / 查看全部）｜负责人：徐同学
 * 文件作用：程序入口与控制台菜单交互层，只做「显示菜单 + 分发调度」，不写业务细节。
 * 涉及功能：1 主菜单循环、2 添加账单录入、3 查看全部（case 3 调用）；
 *          另含功能 4、5 的交互入口（负责人：金同学）与功能 8 的启动/退出自动存取调用（负责人：师同学）。
 * ==========================================================
 */
package account;

import java.time.LocalDate;

/**
 * 程序入口：菜单交互（设计合理的功能导航菜单 + 每个功能一个方法）
 *
 * 交互设计：
 * 1. do-while 循环保证菜单反复出现，直到用户选择退出；
 * 2. switch-case 分发到对应功能方法；
 * 3. 退出前自动保存，防止忘记保存丢数据。
 */
public class Main {

    /**
     * 【功能 1｜主菜单：显示功能导航并循环选择操作】负责人：徐同学
     * 功能：加载历史账单后反复显示菜单，把用户选择分发给各功能方法，退出前自动保存。
     * 关键逻辑：while(running) 保证菜单循环出现；switch-case 按 choice 分发；
     *          case 0 置 running=false 跳出循环，循环外再调用一次 saveBills() 兜底持久化。
     * 主要变量/参数：args 命令行参数（本程序未使用）；manager 账本业务对象，是全部功能的数据入口；
     *              running 循环开关；choice 菜单序号，由 InputUtil.readInt 限定在 0~8。
     */
    public static void main(String[] args) {
        BillManager manager = new BillManager();
        manager.init();     // 启动时加载历史账单

        System.out.println("==============================================");
        System.out.println("     欢迎使用「大学生个人收支记账系统」");
        System.out.println("  记录每一笔生活费，做明明白白的大学生！");
        System.out.println("==============================================");

        boolean running = true;
        while (running) {
            showMenu();     // 显示菜单（独立方法）
            int choice = InputUtil.readInt("请输入功能序号：", 0, 8);

            switch (choice) {
                // 【功能 2】添加支出记录：负责人 徐同学
                case 1:
                    addExpense(manager);     // 添加支出
                    break;
                // 【功能 2】添加收入记录：负责人 徐同学
                case 2:
                    addIncome(manager);      // 添加收入
                    break;
                // 【功能 3】查看全部账单：负责人 徐同学（列表打印实现在 BillManager 中）
                /*更新 2026-12-23：功能 3 增加「排序方式选择」子交互，选完再打印列表*/
                case 3: {
                    SortMode mode = chooseSortMode();
                    if (mode != null) {
                        manager.setSortMode(mode);
                        manager.showAllBills();  // 按所选排序方式显示
                    }
                    break;
                }
                // 【功能 4】按类别查询：负责人 金同学
                case 4:
                    queryByCategory(manager);// 按类别查询
                    break;
                // 【功能 5】删除账单：负责人 金同学
                case 5:
                    deleteBill(manager);     // 删除账单
                    break;
                // 【功能 7】分类统计报表：负责人 师同学
                case 6:
                    // 多态：同一个方法调用，传入不同实现类得到不同报表
                    manager.showStatistics(new CategoryStatistics());
                    break;
                // 【功能 7】月度收支统计：负责人 师同学
                case 7:
                    manager.showStatistics(new MonthlyStatistics());
                    break;
                // 【功能 8】手动保存到文件：负责人 师同学
                case 8:
                    manager.saveBills();     // 保存到文件
                    break;
                // 【功能 1】退出循环：负责人 徐同学
                case 0:
                    running = false;         // 退出循环
                    break;
                default:
                    // readInt 已限制范围，此处仅为兜底
                    System.out.println("[提示] 无效选项！");
            }
        }

        // 【功能 8】退出前自动保存一次，防止数据丢失：负责人 师同学
        manager.saveBills();
        System.out.println("账单已保存到 " + BillFileDao.FILE_PATH + "，再见！");
    }

    /**
     * 【功能 1｜主菜单：显示功能导航】负责人：徐同学
     * 功能：打印带分隔线的功能菜单，列出全部可选功能序号与名称。
     * 关键逻辑：纯输出方法，无分支、无返回值；由 main 的 while 循环每轮调用一次。
     * 主要变量/参数：无参数；无局部变量，全部为 println 输出的菜单文案常量。
     */
    /** 显示主菜单 */
    private static void showMenu() {
        System.out.println("\n------------------ 功能菜单 ------------------");
        System.out.println("  1. 添加支出记录        2. 添加收入记录");
        System.out.println("  3. 查看全部账单        4. 按类别查询");
        System.out.println("  5. 删除账单            6. 分类统计报表");
        System.out.println("  7. 月度收支统计        8. 保存到文件");
        System.out.println("  0. 退出系统");
        System.out.println("----------------------------------------------");
    }

    /**
     * 【功能 2｜添加账单：支出记录录入】负责人：徐同学
     * 功能：采集「类别、金额、日期、备注」四项信息，构造支出账单并加入账本。
     * 关键逻辑：先由 chooseCategory(true) 选支出类别，再依次读金额/日期/备注；
     *          用父类引用 Bill 指向子类对象 ExpenseBill（多态），最后交给 manager.addBill 统一入账。
     * 主要变量/参数：manager 账本业务对象；category 支出类别（餐饮/购物/学习等）；
     *              amount 金额（>0，由 InputUtil 校验）；date 日期（回车默认今天）；
     *              remark 备注（可为空）；bill 新建的支出账单对象。
     */
    /** 功能 1：录入一笔支出 */
    private static void addExpense(BillManager manager) {
        String category = manager.chooseCategory(true);          // 选类别
        double amount = InputUtil.readAmount("请输入支出金额（￥）：");
        LocalDate date = InputUtil.readDate("请输入日期");
        String remark = InputUtil.readLine("请输入备注（直接回车可跳过）：");

        // 多态：父类引用指向子类对象
        Bill bill = new ExpenseBill(category, amount, date, remark);
        manager.addBill(bill);
    }

    /**
     * 【功能 2｜添加账单：收入记录录入】负责人：徐同学
     * 功能：采集「类别、金额、日期、备注」四项信息，构造收入账单并加入账本。
     * 关键逻辑：与 addExpense 完全对称，仅 chooseCategory(false) 取收入类别、构造 IncomeBill；
     *          二者共用同一个 addBill 入口，体现收入/支出统一建模。
     * 主要变量/参数：manager 账本业务对象；category 收入类别（生活费/兼职/奖学金等）；
     *              amount 金额；date 日期；remark 备注；bill 新建的收入账单对象。
     */
    /** 功能 2：录入一笔收入 */
    private static void addIncome(BillManager manager) {
        String category = manager.chooseCategory(false);
        double amount = InputUtil.readAmount("请输入收入金额（￥）：");
        LocalDate date = InputUtil.readDate("请输入日期");
        String remark = InputUtil.readLine("请输入备注（直接回车可跳过）：");

        Bill bill = new IncomeBill(category, amount, date, remark);
        manager.addBill(bill);
    }

    /**
     * 【功能 4｜按类别筛选账单：交互入口】负责人：金同学
     * ★【本次修改 F】由「只能手输类别名」升级为「类别清单按序号选 + 手动输入兜底」。
     * 功能：展示全部可选类别（含支出 餐饮/购物/学习/娱乐 与收入 兼职 等），确定类别后交给业务层筛选。
     * 关键逻辑：manager.getAllCategories() 取合并去重后的类别清单并逐条编号打印；
     *          readInt 把序号限制在 0~categories.length（0 表示手动输入类别名）；
     *          选 0 时仍用 readNonEmptyString 保证类别非空；最后调用 manager.findByCategory 完成筛选/小计。
     * 主要变量/参数：manager 账本业务对象；categories 可选类别数组；choice 用户选择的序号；category 最终类别名。
     */
    /** 功能 4：按类别查询 */
    private static void queryByCategory(BillManager manager) {
        String[] categories = manager.getAllCategories();   // ★本次新增调用
        System.out.println("请选择要查询的类别：");
        for (int i = 0; i < categories.length; i++) {
            System.out.println("  " + (i + 1) + ". " + categories[i]);
        }
        System.out.println("  0. 手动输入类别名");
        int choice = InputUtil.readInt("请输入序号：", 0, categories.length);
        String category = (choice == 0)
                ? InputUtil.readNonEmptyString("请输入要查询的类别（如 餐饮、兼职）：")
                : categories[choice - 1];
        manager.findByCategory(category);
    }

    /**
     * 【功能 5｜删除指定账单：交互入口】负责人：金同学
     * ★【本次修改 G】扩展为「账单管理」子菜单：1 删除 / 2 修改 / 0 返回。
     * 为什么这样接入：showMenu() 与 main() 的 switch 属于徐同学的冻结契约，菜单序号 0~8 已满，
     *                为严格遵守「只在金同学负责的代码部分修改」，把新增的修改功能挂在
     *                金同学负责的 case 5 入口下，用子菜单分发，不新增也不改动任何菜单项。
     * 关键逻辑：readInt 把子菜单选项限制在 0~2；case 1 走原有删除流程，case 2 走新增修改流程。
     * 主要变量/参数：manager 账本业务对象；option 子菜单选项。
     */
    /** 功能 5：删除账单（★本次扩展为「删除 / 修改」子菜单入口） */
    private static void deleteBill(BillManager manager) {
        System.out.println("\n--------------- 账单管理 ---------------");
        System.out.println("  1. 删除账单        2. 修改账单");
        System.out.println("  0. 返回上级菜单");
        System.out.println("----------------------------------------");
        int option = InputUtil.readInt("请选择操作：", 0, 2);
        switch (option) {
            case 1:
                deleteBillById(manager);     // 原有删除流程（原 deleteBill 方法体抽出）
                break;
            case 2:
                modifyBill(manager);         // ★本次新增：功能 6 修改账单
                break;
            default:
                System.out.println("已返回上级菜单。");
        }
    }

    /**
     * ★【本次新增 H｜功能 5｜删除流程】负责人：金同学
     * 功能：原 deleteBill 的方法体原样抽出为独立方法，删除逻辑本身零改动。
     * 关键逻辑：先 showAllBills 展示；getBillCount()==0 时直接返回，避免空账本下无效输入；
     *          readInt 保证编号是 >=1 的整数，具体删除交由 deleteBillById 完成。
     * 主要变量/参数：manager 账本业务对象；id 用户输入的待删除账单编号。
     */
    private static void deleteBillById(BillManager manager) {
        manager.showAllBills();     // 先展示全部账单方便用户找编号
        if (manager.getBillCount() == 0) {
            return;
        }
        /*更新 2026-12-23：改为按「列表里的显示序号」删除（原来读的是内部编号）*/
        int no = InputUtil.readInt("请输入要删除的账单序号（列表编号列）：", 1, Integer.MAX_VALUE);
        manager.deleteBillByNo(no);
    }

    /**
     * ★【本次新增 I｜功能 6｜修改已有账单信息：交互入口】负责人：金同学
     * 功能：展示全部账单 → 读编号 → 定位对象 → 显示原值 → 逐项采集新值 → 交给业务层落库。
     * 关键逻辑：
     *  1. showAllBills + getBillCount()==0 判空，与删除流程保持一致的交互习惯；
     *  2. manager.findBillById(id) 拿到的是 Bill 父类引用（多态，实际可能是 IncomeBill/ExpenseBill）；
     *  3. 四项新值都由「回车保持原值」辅助方法读取，避免误改不想动的字段；
     *  4. 统一调用 manager.updateBillById(id, ...) 一次性提交，本层不直接调 setter、不写业务细节；
     *  5. 修改成功后提示保存时机（退出自动保存 / 功能 8 手动保存），不改动师同学的持久化代码。
     * 主要变量/参数：manager 账本业务对象；id 待修改编号；target 命中的账单对象；
     *              category/amount/date/remark 四项最终新值。
     */
    private static void modifyBill(BillManager manager) {
        manager.showAllBills();
        if (manager.getBillCount() == 0) {
            return;
        }
        /*更新 2026-12-23：改为按「显示序号」定位（与删除一致），再用对象的内部编号提交修改*/
        int no = InputUtil.readInt("请输入要修改的账单序号（列表编号列）：", 1, Integer.MAX_VALUE);
        Bill target = manager.getBillByNo(no);
        if (target == null) {
            System.out.println("[失败] 未找到序号为 " + no + " 的账单，请核对后重试。");
            return;
        }

        System.out.println("当前账单：" + target.getDetailLine(no));
        System.out.println("[提示] 以下各项直接回车 = 保持原值");

        String category = readCategoryOrKeep(manager, target.getCategory());
        double amount = readAmountOrKeep(target.getAmount());
        LocalDate date = readDateOrKeep(target.getDate());
        String remark = readRemarkOrKeep(target.getRemark());

        /*更新 2026-12-23：updateBillById 仍按内部编号提交，这里传 target.getId()，业务层零改动；
          修改成功的回显由本层用「显示序号」打印，避免出现两套编号*/
        if (manager.updateBillById(target.getId(), category, amount, date, remark)) {
            System.out.println("修改后（序号 " + no + "）：" + target.getDetailLine(no));
            System.out.println("[提示] 修改已写入内存账本，选择 8 或退出系统时会自动保存到文件。");
        }
    }

    /*更新 2026-12-23：新增功能 3 的「排序方式选择」子菜单。返回 null 表示用户选 0 返回、不打印列表*/
    /**
     * 功能 3：选择排序方式。
     * 用 SortMode.values() 自动生成菜单项，以后枚举里加一种排序，这里不用改代码。
     *
     * @return 选中的排序方式；用户输入 0 时返回 null
     */
    private static SortMode chooseSortMode() {
        System.out.println("\n--------------- 选择排序方式 ---------------");
        SortMode[] all = SortMode.values();
        for (int i = 0; i < all.length; i++) {
            System.out.println("  " + (i + 1) + ". " + all[i].getLabel());
        }
        System.out.println("  0. 返回（不显示列表）");
        System.out.println("-------------------------------------------");
        int choice = InputUtil.readInt("请输入序号：", 0, all.length);
        // 枚举下标从 0 开始，菜单序号从 1 开始，所以要 -1
        return choice == 0 ? null : all[choice - 1];
    }

    /**
     * ★【本次新增 J-1｜功能 6｜类别输入（可保持原值）】负责人：金同学
     * 功能：展示类别清单，允许「回车保持 / 序号选择 / 直接输入类别名」三种方式确定新类别。
     * 关键逻辑：复用 getAllCategories() 的清单；Integer.parseInt 成功且在 1~length 内按下标取类别名，
     *          越界提示后循环重输；parseInt 抛 NumberFormatException 说明是文字，直接当作类别名返回
     *          （兼容自定义类别）；空串返回 oldValue。
     * 主要变量/参数：manager 账本业务对象；oldValue 原类别；categories 类别清单；input 原始输入；idx 序号。
     */
    private static String readCategoryOrKeep(BillManager manager, String oldValue) {
        String[] categories = manager.getAllCategories();
        System.out.println("可选类别：");
        for (int i = 0; i < categories.length; i++) {
            System.out.println("  " + (i + 1) + ". " + categories[i]);
        }
        while (true) {
            String input = InputUtil.readLine("新类别（回车 = 保持【" + oldValue + "】，可输序号或类别名）：");
            if (input.isEmpty()) {
                return oldValue;
            }
            try {
                int idx = Integer.parseInt(input);
                if (idx >= 1 && idx <= categories.length) {
                    return categories[idx - 1];
                }
                System.out.println("[提示] 序号应为 1 ~ " + categories.length + "。");
            } catch (NumberFormatException e) {
                return input;   // 不是数字，按自定义类别名处理
            }
        }
    }

    /**
     * ★【本次新增 J-2｜功能 6｜金额输入（可保持原值 + 异常捕获）】负责人：金同学
     * 功能：读取新金额，回车保持、非数字重输、<=0 重输，合法值四舍五入两位小数。
     * 关键逻辑：while(true) + try-catch(NumberFormatException)，与师同学 InputUtil.readAmount 同样的
     *          「循环直到合法」思路，但额外支持空串保持原值；不修改 InputUtil（属师同学区块）。
     *          业务层的 setAmount 仍会二次校验（InvalidAmountException），形成双保险。
     * 主要变量/参数：oldValue 原金额；input 原始输入；value 解析后的金额；返回最终金额。
     */
    private static double readAmountOrKeep(double oldValue) {
        while (true) {
            String input = InputUtil.readLine("新金额（￥，回车 = 保持 " + oldValue + "）：");
            if (input.isEmpty()) {
                return oldValue;
            }
            try {
                double value = Double.parseDouble(input);
                if (value <= 0) {
                    System.out.println("[提示] 金额必须大于 0，请重新输入！");
                    continue;
                }
                return Math.round(value * 100) / 100.0;
            } catch (NumberFormatException e) {
                System.out.println("[提示] 金额请输入数字（例如 25.5）。");
            }
        }
    }

    /**
     * ★【本次新增 J-3｜功能 6｜日期输入（可保持原值 + 异常捕获）】负责人：金同学
     * 功能：读取 yyyy-MM-dd 新日期，回车保持，格式错误循环重输。
     * 关键逻辑：LocalDate.parse 抛 java.time.format.DateTimeParseException 时提示正确格式；
     *          用完全限定名写异常类型，避免改动文件顶部公共 import 区。
     * 主要变量/参数：oldValue 原日期；input 原始输入；返回最终 LocalDate 日期。
     */
    private static LocalDate readDateOrKeep(LocalDate oldValue) {
        while (true) {
            String input = InputUtil.readLine("新日期（yyyy-MM-dd，回车 = 保持 " + oldValue + "）：");
            if (input.isEmpty()) {
                return oldValue;
            }
            try {
                return LocalDate.parse(input);
            } catch (java.time.format.DateTimeParseException e) {
                System.out.println("[提示] 日期格式应为 yyyy-MM-dd（如 2026-03-01），请重新输入！");
            }
        }
    }

    /**
     * ★【本次新增 J-4｜功能 6｜备注输入（可保持原值 / 可清空）】负责人：金同学
     * 功能：读取新备注，回车保持、输入 "-" 表示清空备注。
     * 关键逻辑：InputUtil.readLine 会 trim 且允许空串，无法区分「保持」与「清空」，
     *          故约定 "-" 为清空标记（返回空字符串），其余文本原样返回。
     * 主要变量/参数：oldValue 原备注；input 原始输入；返回最终备注。
     */
    private static String readRemarkOrKeep(String oldValue) {
        String input = InputUtil.readLine("新备注（回车 = 保持【" + oldValue + "】，输入 - 清空）：");
        if (input.isEmpty()) {
            return oldValue;
        }
        return "-".equals(input) ? "" : input;
    }
}
