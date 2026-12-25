/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件所属区块：【师同学】功能 7-9（消费统计 / 数据持久化 / 输入异常捕获）
 * 本文件涉及的功能与负责人：
 *   · 功能8 数据持久化 —— 程序启动时从 bill.txt 读入、退出/手动保存时写回 bill.txt
 *                        （UTF-8 字符缓冲流 + try-with-resources + 原子替换）  师同学
 *   · 功能9 输入异常捕获 —— 文件不存在、BOM、未知类型、金额/类别非法、某行损坏
 *                        都不影响程序运行：坏行打印原因后跳过               师同学
 * --------------------------------------------------------------------------
 * 分组分工：功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学
 *
 * 本文件知识点：⑧IO 流（FileInputStream/InputStreamReader/BufferedReader 读、
 *              FileOutputStream/OutputStreamWriter/BufferedWriter 写、try-with-resources、
 *              NIO.2 Files.move 原子替换） ⑦异常处理（IOException /
 *              FileNotFoundException / NumberFormatException / DateTimeParseException /
 *              IllegalArgumentException） ③多态（按类型 new 不同子类） ⑥集合框架（ArrayList）
 * ==========================================================================
 */
package account;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * 账单文件读写工具类（IO 流 + 异常处理）
 *
 * 存储格式（每行一条账单，字段用英文逗号分隔，文件为 UTF-8）：
 *   支出,餐饮,25.5,2026-12-24,食堂午饭
 *   收入,生活费,1500.0,2026-12-24,12月生活费
 *
 * 四个技术要点：
 * 1. 字符流 Reader/Writer + UTF-8，避免中文乱码；缓冲流按行读写，效率更高；
 * 2. try-with-resources 自动关流，即使中途抛异常也不会泄漏资源；
 * 3. 读文件时"文件不存在""某一行为坏数据"都只提示、不崩溃 —— 这也是功能9 的一部分；
 * 4. 保存时先写 bill.txt.tmp 再原子替换，避免写到一半断电/崩溃把原数据损坏。
 */
public class BillFileDao {

    /**
     * 【功能8｜数据文件路径】负责人：师同学
     * 按作业要求固定为项目根目录下的 bill.txt；
     * 命令行版与网页版共用这一个文件，所以两边看到的是同一份账单。
     */
    public static final String FILE_PATH = "bill.txt";

    /** 【功能8｜原子保存的临时文件】先写临时文件，全部写完后再替换正式文件 */
    private static final String TMP_PATH = FILE_PATH + ".tmp";

    /* ======================================================================
     * 区块① ｜ 负责人：师同学 ｜ 功能 8：保存（先写临时文件，再原子替换）
     * ====================================================================== */

    /**
     * 【功能8｜保存到 bill.txt】负责人：师同学
     * 把内存账本先完整写入 bill.txt.tmp，再用 Files.move(ATOMIC_MOVE) 原子替换 bill.txt：
     * 如果写入过程中发生异常，正式文件 bill.txt 仍保持修改前的完整内容。
     * 若目标目录不存在则先自动创建；捕获 IOException 后打印提示并返回 false。
     *
     * @param bills 待保存的账单列表
     * @return true = 保存成功；false = IO 失败
     */
    public boolean saveToFile(List<Bill> bills) {
        Path target = Paths.get(FILE_PATH).toAbsolutePath();
        Path tmp = Paths.get(TMP_PATH).toAbsolutePath();
        try {
            Path parent = target.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            // 【知识点⑧IO流】字节流 FileOutputStream → 字符流 OutputStreamWriter(UTF-8) → 缓冲流 BufferedWriter
            // 【知识点⑧IO流】try-with-resources：语句块结束（或抛异常）时自动关闭流，不泄漏资源
            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(tmp.toFile()), StandardCharsets.UTF_8))) {
                for (Bill bill : bills) {
                    // 【知识点③多态】toFileLine() 内部调用 getType()，收入/支出各自写入正确的类型字段
                    writer.write(bill.toFileLine());
                    writer.newLine();               // 写入当前系统的行分隔符
                }
            }
            // 【Bug修复｜知识点⑧IO流】原子替换：同一目录内 rename 是原子操作，避免"半截文件"
            try {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                // 个别文件系统不支持原子移动时退化为普通替换
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException e) {
            // 【知识点⑦异常处理】捕获 IO 异常：打印原因并清理临时文件，返回失败标记
            System.out.println("[错误] 保存文件失败：" + e.getMessage());
            try {
                Files.deleteIfExists(tmp);
            } catch (IOException ignored) {
                // 清理失败不影响主流程
            }
            return false;
        }
    }

    /* ======================================================================
     * 区块② ｜ 负责人：师同学 ｜ 功能 8：加载（启动时读文件）+ 功能 9：坏行容错
     * ====================================================================== */

    /**
     * 【功能8｜启动时读取 bill.txt】负责人：师同学
     * 逐行读取并还原成账单对象列表，交给 BillManager.init() 装入内存账本。
     * 文件不存在（第一次运行）只提示"以空白账本启动"，不算错误；
     * 单行解析失败只跳过该行并打印警告（含原因），不影响其他数据 —— 功能9 的容错体现。
     *
     * @return 账单列表（文件不存在或损坏时返回已读到的部分，可能为空列表）
     */
    public List<Bill> loadFromFile() {
        // 【知识点⑥集合框架】ArrayList 动态数组保存读到的账单对象
        List<Bill> bills = new ArrayList<>();

        // 【知识点⑧IO流】字节流 FileInputStream → 字符流 InputStreamReader(UTF-8) → 缓冲流 BufferedReader
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(FILE_PATH), StandardCharsets.UTF_8))) {

            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    // 【Bug修复｜知识点⑧IO流】兼容 Windows 记事本保存的 UTF-8 BOM（文件头 \uFEFF），
                    // 不去掉会把第一行的类型读成 "\uFEFF支出"，导致整行被判为未知类型
                    line = line.replace("\uFEFF", "");
                    firstLine = false;
                }
                if (line.trim().isEmpty()) {
                    continue;                   // 跳过空行
                }
                try {
                    bills.add(parseLine(line));
                } catch (Exception e) {
                    // 【知识点⑦异常处理】单行损坏（字段不足/金额非法/日期格式错/未知类型）只跳过该行，不拖垮程序
                    System.out.println("[警告] 跳过损坏的数据行：" + line + "（原因：" + e.getMessage() + "）");
                }
            }
        } catch (FileNotFoundException e) {
            // 【知识点⑦异常处理】精确捕获"文件不存在"：首次运行属于正常情况
            System.out.println("[提示] 未找到历史数据文件 " + FILE_PATH + "，将以空白账本启动。");
        } catch (IOException e) {
            // 【知识点⑦异常处理】其余 IO 异常（权限、编码等）同样不崩溃
            System.out.println("[错误] 读取数据文件失败：" + e.getMessage() + "，将以空白账本启动。");
        }
        return bills;
    }

    /**
     * 【功能8/9｜CSV 反序列化】负责人：师同学
     * 一行文本 → 对应的收入/支出账单对象（【知识点③多态】按内容创建不同子类，用父类引用 Bill 接收）。
     *
     * 【Bug修复】
     * 1. split(",", 5)：limit=5 表示最多切 5 段，备注是第 5 段，里面再出现英文逗号也会被完整保留；
     *    原写法 split(",", -1) 会把备注拆成多段，重新加载后备注只剩第一个逗号前的内容。
     * 2. 首行 BOM 已在 loadFromFile 去掉；这里再对类别、金额做非空/有限数/>0 校验，
     *    避免负数或 0 元账单被加载进来污染统计结果。
     * 3. 未知类型不再静默返回 null，而是抛异常，由 loadFromFile 打印带原因的警告。
     *
     * @param line 形如 "支出,餐饮,25.5,2026-12-24,食堂午饭"
     * @return Bill 对象（IncomeBill 或 ExpenseBill）
     * @throws IllegalArgumentException 字段不足、类别为空、金额非法、日期格式错误或类型未知
     */
    private Bill parseLine(String line) {
        // 【Bug修复】limit=5：只切前 4 个逗号，第 5 个字段（备注）整体保留，允许备注含英文逗号
        String[] fields = line.split(",", 5);
        if (fields.length < 5) {
            throw new IllegalArgumentException("字段数量不足，应为 5 列");
        }

        String type = fields[0].trim();
        String category = fields[1].trim();
        if (category.isEmpty()) {
            throw new IllegalArgumentException("类别为空");
        }

        double amount;
        try {
            amount = Double.parseDouble(fields[2].trim());
        } catch (NumberFormatException e) {
            // 【知识点⑦异常处理】捕获金额解析异常，转成中文原因继续向上抛
            throw new IllegalArgumentException("金额不是合法数字");
        }
        // 【Bug修复｜知识点⑦异常处理】拒绝 NaN / Infinity / 0 / 负数，防止坏数据进入内存账本
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("金额必须是大于 0 的有效数字");
        }

        LocalDate date;
        try {
            date = LocalDate.parse(fields[3].trim());   // 期望格式 yyyy-MM-dd
        } catch (DateTimeParseException e) {
            // 【知识点⑦异常处理】捕获日期解析异常
            throw new IllegalArgumentException("日期格式应为 yyyy-MM-dd");
        }

        String remark = fields[4].trim();

        // 【知识点③多态｜④抽象类】父类引用 Bill 指向不同子类对象，读取时按类型字段决定 new 谁
        if ("收入".equals(type)) {
            return new IncomeBill(category, amount, date, remark);
        }
        if ("支出".equals(type)) {
            return new ExpenseBill(category, amount, date, remark);
        }
        // 【Bug修复】未知类型明确报错（原先返回 null 被静默忽略，坏数据无声消失）
        throw new IllegalArgumentException("未知的账单类型：" + type);
    }
}
