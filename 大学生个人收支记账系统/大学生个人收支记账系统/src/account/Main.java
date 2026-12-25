/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件是程序入口（命令行版），按负责人分成三段：
 *
 *   【第一段】负责人：徐同学 —— 功能 1、2、3
 *     功能1 主菜单：main() 的 while 循环 + showMenu() + 退出入口
 *     功能2 添加账单记录：addBillRecord() + readType()（收入/支出、金额、分类、日期、备注）
 *     功能3 查看全部账单列表：viewAllBills() + chooseSortMode()
 *
 *   【第二段】负责人：金同学 —— 功能 4、5、6
 *     功能4 按类别筛选账单：queryByCategory()
 *     功能5 删除指定账单  ：deleteBill()
 *     功能6 修改已有账单  ：modifyBill() + 四项"回车保持原值"的读取方法
 *
 *   【第三段】负责人：师同学 —— 功能 7、8、9
 *     功能7 消费统计      ：showStatistics()
 *     功能8 数据持久化    ：saveBills() + 启动 init() / 退出自动保存
 *     功能9 输入异常捕获  ：showInputGuide()（说明页；真正实现见 InputUtil）
 * --------------------------------------------------------------------------
 * 菜单序号与九项功能一一对应：1 主菜单、2 添加、3 查看、4 筛选、5 删除、
 * 6 修改、7 统计、8 保存、9 输入说明，0 退出。
 * 分组分工：功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学
 *
 * 本文件知识点：⑦异常处理（NoSuchElementException / NumberFormatException /
 *              DateTimeParseException / InvalidAmountException） ③多态 ④抽象类
 *              ⑤接口 ⑨枚举 ⑥集合框架（List / indexOf）
 * ==========================================================================
 */
package account;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * 程序入口：控制台菜单交互层
 *
 * 只做"显示菜单 + 分发调度"，业务细节都交给 BillManager 与各工具类：
 * 1. while 循环让菜单反复出现，输入 0 才退出（功能1）；
 * 2. switch-case 按功能序号分发到对应方法；
 * 3. 退出前自动保存一次，避免忘记保存导致数据丢失（功能8）。
 */
public class Main {

    /* ======================================================================
     *                   第一段 ｜ 负责人：徐同学 ｜ 功能 1、2、3
     * ====================================================================== */

    /* -------------------- 功能1：主菜单（循环 + 退出入口） -------------------- */

    /**
     * 【功能1｜主菜单】负责人：徐同学
     * 程序入口：启动时自动加载历史账单（功能8），然后循环显示菜单并分发功能。
     *
     * @param args 命令行参数（本程序未使用）
     */
    public static void main(String[] args) {
        BillManager manager = new BillManager();
        manager.init();                 // 【功能8】启动时自动读取 bill.txt（师同学）

        printBanner();

        boolean running = true;
        // 【知识点⑦异常处理】try-catch 包住主循环：
        // 输入流提前结束（Ctrl+D / Ctrl+Z / 管道关闭）时 InputUtil 会抛 NoSuchElementException，
        // 捕获后不打印堆栈，并且下面的"退出自动保存"照常执行，已完成的操作不会丢
        try {
            while (running) {               // 【功能1】循环显示菜单
                showMenu();
                int choice = InputUtil.readInt("请输入功能序号（0-9）：", 0, 9);

                switch (choice) {
                    case 1:                 // 【功能1】刷新主菜单
                        System.out.println("[功能1] 已返回主菜单。");
                        break;
                    case 2:                 // 【功能2】添加账单记录（徐同学）
                        addBillRecord(manager);
                        break;
                    case 3:                 // 【功能3】查看全部账单列表（徐同学）
                        viewAllBills(manager);
                        break;
                    case 4:                 // 【功能4】按类别筛选账单（金同学）
                        queryByCategory(manager);
                        break;
                    case 5:                 // 【功能5】删除指定账单（金同学）
                        deleteBill(manager);
                        break;
                    case 6:                 // 【功能6】修改已有账单（金同学）
                        modifyBill(manager);
                        break;
                    case 7:                 // 【功能7】消费统计（师同学）
                        showStatistics(manager);
                        break;
                    case 8:                 // 【功能8】手动保存到 bill.txt（师同学）
                        saveBills(manager);
                        break;
                    case 9:                 // 【功能9】输入异常捕获说明（师同学）
                        showInputGuide();
                        break;
                    case 0:                 // 【功能1】退出入口
                        running = false;
                        break;
                    default:
                        System.out.println("[提示] 无效选项！");
                }
            }
        } catch (NoSuchElementException e) {
            // 【知识点⑦异常处理】捕获输入流结束异常：跳过未完成的操作，继续走下面的自动保存
            System.out.println("\n[提示] 检测到输入流结束（EOF），已跳过未完成的操作并自动保存。");
        }

        // 【功能8】退出前自动保存一次，防止数据丢失（师同学）
        boolean ok = manager.saveBills();
        System.out.println(ok
                ? "\n[功能8] 账单已自动保存到 " + BillFileDao.FILE_PATH + "，感谢使用，再见！"
                : "\n[功能8] 保存失败，请检查目录写权限。再见！");
    }

    /** 【功能1｜欢迎界面】负责人：徐同学 */
    private static void printBanner() {
        System.out.println("=====================================================");
        System.out.println("        欢迎使用「大学生个人收支记账系统」");
        System.out.println("   记录每一笔生活费，做明明白白的大学生！");
        System.out.println("   分组分工：功能 1-3 徐同学 ｜ 4-6 金同学 ｜ 7-9 师同学");
        System.out.println("=====================================================");
    }

    /**
     * 【功能1｜功能导航菜单】负责人：徐同学
     * 菜单序号与作业要求的九项功能一一对应（1 主菜单 … 9 输入异常捕获，0 退出）。
     */
    private static void showMenu() {
        System.out.println("\n-------------------- 【功能1】主菜单 --------------------");
        System.out.println("  —— 徐同学：功能 1-3 ——");
        System.out.println("    1. 返回主菜单（刷新导航）");
        System.out.println("    2. 添加账单记录（收入 / 支出）");
        System.out.println("    3. 查看全部账单列表");
        System.out.println("  —— 金同学：功能 4-6 ——");
        System.out.println("    4. 按类别筛选账单");
        System.out.println("    5. 删除指定账单");
        System.out.println("    6. 修改已有账单");
        System.out.println("  —— 师同学：功能 7-9 ——");
        System.out.println("    7. 消费统计");
        System.out.println("    8. 保存数据到 " + BillFileDao.FILE_PATH);
        System.out.println("    9. 输入异常捕获说明");
        System.out.println("    0. 退出系统（自动保存）");
        System.out.println("---------------------------------------------------------");
    }

    /* -------------------- 功能2：添加账单记录 -------------------- */

    /**
     * 【功能2｜添加账单记录】负责人：徐同学
     * 一条账单要求的五项信息全部在这里采集：类型（收入/支出）、分类、金额、日期、备注。
     * 金额、日期、类别序号都通过 InputUtil 读取，出错会提示并重输（功能9）。
     */
    private static void addBillRecord(BillManager manager) {
        System.out.println("\n--------------- 【功能2】添加账单记录 ---------------");
        String type = readType();
        boolean isExpense = "支出".equals(type);

        String category = manager.chooseCategory(isExpense);
        double amount = InputUtil.readAmount("请输入" + type + "金额（￥）：");
        LocalDate date = InputUtil.readDate("请输入日期");
        String remark = InputUtil.readLine("请输入备注（直接回车可跳过）：");

        // 【知识点③多态｜④抽象类】父类引用 Bill 指向子类对象 ExpenseBill / IncomeBill
        Bill bill = isExpense
                ? new ExpenseBill(category, amount, date, remark)
                : new IncomeBill(category, amount, date, remark);
        manager.addBill(bill);
    }

    /** 【功能2｜选择账单类型】负责人：徐同学 —— 收入 / 支出 二选一 */
    private static String readType() {
        System.out.println("请选择账单类型：");
        System.out.println("  1. 收入        2. 支出");
        int choice = InputUtil.readInt("请输入序号：", 1, 2);
        return choice == 1 ? "收入" : "支出";
    }

    /* -------------------- 功能3：查看全部账单列表 -------------------- */

    /**
     * 【功能3｜查看全部账单列表】负责人：徐同学
     * 先选显示顺序（可直接回车/选 0 用当前排序），再调用 showAllBills() 打印表格。
     */
    private static void viewAllBills(BillManager manager) {
        System.out.println("\n--------------- 【功能3】查看全部账单 ---------------");
        SortMode mode = chooseSortMode(manager.getSortMode());
        if (mode != null) {
            manager.setSortMode(mode);
        }
        manager.showAllBills();
    }

    /**
     * 【功能3｜选择显示顺序】负责人：徐同学
     * 用 SortMode.values() 自动生成菜单项：以后枚举里加一种排序，这里不用改代码。
     *
     * @return 选中的排序方式；输入 0 返回 null（表示沿用当前排序）
     */
    private static SortMode chooseSortMode(SortMode current) {
        // 【知识点⑨枚举+Comparator】values() 返回全部枚举常量数组，菜单项自动生成
        SortMode[] all = SortMode.values();
        System.out.println("请选择显示顺序（当前：" + current.getLabel() + "）：");
        for (int i = 0; i < all.length; i++) {
            System.out.println("  " + (i + 1) + ". " + all[i].getLabel());
        }
        System.out.println("  0. 沿用当前排序，直接显示");
        int choice = InputUtil.readInt("请输入序号：", 0, all.length);
        // 枚举下标从 0 开始、菜单序号从 1 开始，所以要 -1
        return choice == 0 ? null : all[choice - 1];
    }

    /* ======================================================================
     *                   第二段 ｜ 负责人：金同学 ｜ 功能 4、5、6
     * ====================================================================== */

    /* -------------------- 功能4：按类别筛选账单 -------------------- */

    /**
     * 【功能4｜按类别筛选账单】负责人：金同学
     * 先按序号展示合并去重后的类别清单（餐饮/购物/学习/交通/娱乐/其他/生活费/兼职/奖学金/红包），
     * 输入序号即可筛选；输入 0 则手动输入类别名，兼容清单外的自定义类别。
     */
    private static void queryByCategory(BillManager manager) {
        System.out.println("\n--------------- 【功能4】按类别筛选账单 ---------------");
        String[] categories = manager.getAllCategories();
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

    /* -------------------- 功能5：删除指定账单 -------------------- */

    /**
     * 【功能5｜删除指定账单】负责人：金同学
     * 先展示全部账单方便找编号 → 空账本直接返回 → 读编号 → 交给 deleteBillByNo 删除并提示结果。
     */
    private static void deleteBill(BillManager manager) {
        System.out.println("\n--------------- 【功能5】删除指定账单 ---------------");
        manager.showAllBills();
        if (manager.getBillCount() == 0) {
            return;
        }
        // 【修改｜Bug修复】编号范围限定为有效区间，输错会自动提示重输，不必再进入"未找到"分支
        int no = InputUtil.readInt("请输入要删除的账单编号：", 1, manager.getBillCount());
        Bill target = manager.getBillByNo(no);
        if (target == null) {
            System.out.println("[失败] 未找到编号为 " + no + " 的账单，请核对后重试。");
            return;
        }
        // 【新增】删除前二次确认，避免手误删错账单（网页版同样有确认弹窗）
        System.out.println("即将删除：" + target.getDetailLine(no));
        String confirm = InputUtil.readLine("确认删除？输入 y 确认，其他任意键取消：");
        if (!"y".equalsIgnoreCase(confirm)) {
            System.out.println("[已取消] 未删除任何账单。");
            return;
        }
        manager.deleteBillByNo(no);
    }

    /* -------------------- 功能6：修改已有账单 -------------------- */

    /**
     * 【功能6｜修改已有账单】负责人：金同学
     * 展示全部账单 → 读编号 → 显示原值 → 依次采集五项新值（类型/分类/金额/日期/备注）→ 提交。
     * 每一项都支持"直接回车 = 保持原值"，避免误改不想动的字段。
     */
    private static void modifyBill(BillManager manager) {
        System.out.println("\n--------------- 【功能6】修改已有账单 ---------------");
        manager.showAllBills();
        if (manager.getBillCount() == 0) {
            return;
        }
        int no = InputUtil.readInt("请输入要修改的账单编号：", 1, manager.getBillCount());
        Bill target = manager.getBillByNo(no);
        if (target == null) {
            System.out.println("[失败] 未找到编号为 " + no + " 的账单，请核对后重试。");
            return;
        }

        System.out.println("当前账单：" + target.getDetailLine(no));
        System.out.println("[提示] 以下各项直接回车 = 保持原值");

        String type = readTypeOrKeep(target.getType());
        String category = readCategoryOrKeep(manager, target.getCategory());
        double amount = readAmountOrKeep(target.getAmount());
        LocalDate date = readDateOrKeep(target.getDate());
        String remark = readRemarkOrKeep(target.getRemark());

        // 【Bug修复】直接接收 updateBillByNo 返回的"修改后的账单对象"来定位显示编号：
        // 改日期或改金额后排序位置可能变化，原写法用旧编号 no 重新查询会定位到别的账单，显示错位
        Bill updated = manager.updateBillByNo(no, type, category, amount, date, remark);
        if (updated != null) {
            // 【知识点⑥集合框架】List.indexOf 按对象引用查找在新排序视图中的下标
            List<Bill> view = manager.sortedView();
            int idx = view.indexOf(updated);
            if (idx >= 0) {
                System.out.println("修改后（编号 " + (idx + 1) + "）：" + updated.getDetailLine(idx + 1));
            }
            System.out.println("[提示] 修改结果已在内存账本中，选 8 或退出系统时会自动保存到文件。");
        }
    }

    /** 【功能6｜新类型输入】负责人：金同学 —— 回车保持原值，可改为收入/支出 */
    private static String readTypeOrKeep(String oldValue) {
        System.out.println("新类型（回车 = 保持【" + oldValue + "】）：1. 收入    2. 支出");
        while (true) {
            String input = InputUtil.readLine("请输入序号：");
            if (input.isEmpty()) {
                return oldValue;
            }
            try {
                int choice = Integer.parseInt(input);
                if (choice == 1) {
                    return "收入";
                }
                if (choice == 2) {
                    return "支出";
                }
                System.out.println("[提示] 请输入 1（收入）或 2（支出）。");
            } catch (NumberFormatException e) {
                System.out.println("[提示] 请输入数字 1 或 2。");
            }
        }
    }

    /** 【功能6｜新类别输入】负责人：金同学 —— 回车保持 / 输序号 / 直接输类别名 */
    private static String readCategoryOrKeep(BillManager manager, String oldValue) {
        String[] categories = manager.getAllCategories();
        System.out.println("可选类别：" + String.join(" / ", categories));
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
                // 【知识点⑦异常处理】区分"数字序号"与"自定义类别名"：不是数字就按类别名处理
                // 【Bug修复】自定义类别里的英文逗号替换为中文逗号，避免破坏 bill.txt 的列结构
                return input.replace(",", "，");
            }
        }
    }

    /** 【功能6｜新金额输入】负责人：金同学 —— 回车保持；字母、0、负数都会提示重输（功能9） */
    private static double readAmountOrKeep(double oldValue) {
        while (true) {
            String input = InputUtil.readLine("新金额（￥，回车 = 保持 " + oldValue + "）：");
            if (input.isEmpty()) {
                return oldValue;
            }
            try {
                double value = Double.parseDouble(input);
                // 【Bug修复｜知识点⑦异常处理】拦截 NaN / Infinity，否则 NaN <= 0 为 false 会绕过校验
                if (!Double.isFinite(value)) {
                    System.out.println("[提示] 金额必须是有效数字（不能是 NaN / Infinity），请重新输入！");
                    continue;
                }
                if (value <= 0) {
                    System.out.println("[提示] 金额必须大于 0，请重新输入！");
                    continue;
                }
                return Math.round(value * 100) / 100.0;
            } catch (NumberFormatException e) {
                // 【知识点⑦异常处理】捕获字母代替数字的情况
                System.out.println("[提示] 金额请输入数字（例如 25.5）。");
            }
        }
    }

    /** 【功能6｜新日期输入】负责人：金同学 —— 回车保持；格式错误提示重输（功能9） */
    private static LocalDate readDateOrKeep(LocalDate oldValue) {
        while (true) {
            String input = InputUtil.readLine("新日期（yyyy-MM-dd，回车 = 保持 " + oldValue + "）：");
            if (input.isEmpty()) {
                return oldValue;
            }
            try {
                return LocalDate.parse(input);
            } catch (java.time.format.DateTimeParseException e) {
                // 【知识点⑦异常处理】捕获日期格式异常
                System.out.println("[提示] 日期格式应为 yyyy-MM-dd（如 2026-12-24），请重新输入！");
            }
        }
    }

    /** 【功能6｜新备注输入】负责人：金同学 —— 回车保持；输入 "-" 表示清空备注 */
    private static String readRemarkOrKeep(String oldValue) {
        String input = InputUtil.readLine("新备注（回车 = 保持【" + oldValue + "】，输入 - 清空）：");
        if (input.isEmpty()) {
            return oldValue;
        }
        return "-".equals(input) ? "" : input;
    }

    /* ======================================================================
     *                   第三段 ｜ 负责人：师同学 ｜ 功能 7、8、9
     * ====================================================================== */

    /* -------------------- 功能7：消费统计 -------------------- */

    /**
     * 【功能7｜消费统计】负责人：师同学
     * 依次输出两张报表，都是"接口引用指向实现类对象"的多态调用：
     * ① 收支总览与各类别花费：总收入、总支出、结余、每个类别的花费及占比；
     * ② 按月度收支统计：每月收入、支出、结余，超支月份给出提示。
     */
    private static void showStatistics(BillManager manager) {
        System.out.println("\n--------------- 【功能7】消费统计 ---------------");
        // 【知识点⑤接口｜③多态】接口引用 Statistics 指向实现类对象，运行时多态调用 showReport
        Statistics overview = new CategoryStatistics();
        manager.showStatistics(overview);

        Statistics monthly = new MonthlyStatistics();
        manager.showStatistics(monthly);
    }

    /* -------------------- 功能8：数据持久化 -------------------- */

    /**
     * 【功能8｜手动保存】负责人：师同学
     * 把内存账本写入 bill.txt；启动自动读取与退出自动保存在 main() 中完成。
     */
    private static void saveBills(BillManager manager) {
        System.out.println("\n--------------- 【功能8】保存数据 ---------------");
        if (manager.saveBills()) {
            System.out.println("[成功] 已保存到 " + BillFileDao.FILE_PATH + "（共 "
                    + manager.getBillCount() + " 条）。");
        }
    }

    /* -------------------- 功能9：输入异常捕获 -------------------- */

    /**
     * 【功能9｜输入异常捕获说明】负责人：师同学
     * 真正实现见 InputUtil：所有键盘输入都"循环直到输入合法"，因此下面这些手误
     * 都不会让程序崩溃，而是给出明确提示后允许重新输入。
     */
    private static void showInputGuide() {
        System.out.println("\n--------------- 【功能9】输入异常捕获说明 ---------------");
        System.out.println("  所有输入环节都不会因为手误而崩溃，出错会提示并允许重新输入：");
        System.out.println("  1. 该输数字却输入字母  → [提示] \"abc\" 不是合法数字，请重新输入！");
        System.out.println("  2. 金额输入 0/负数/NaN/Infinity → [提示] 金额必须大于 0 / 必须是有效数字，请重新输入！");
        System.out.println("  3. 日期格式写错        → [提示] 日期格式应为 yyyy-MM-dd，请重新输入！");
        System.out.println("  4. 序号超出范围        → [提示] 请输入 x ~ y 之间的整数！");
        System.out.println("  5. 必填项输入空串      → [提示] 输入不能为空，请重新输入！");
        System.out.println("  6. bill.txt 某行损坏    → [警告] 跳过损坏的数据行（含原因），其余账单照常加载。");
        System.out.println("  7. 输入流意外结束(EOF) → [提示] 自动保存后安全退出，不打印异常堆栈。");
        System.out.println("---------------------------------------------------------");
    }
}
