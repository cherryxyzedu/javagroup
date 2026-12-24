/* ==========================================================================
 * 大学生个人收支记账系统 · 《Java 程序设计》分组大作业
 * --------------------------------------------------------------------------
 * 本文件所属区块：【师同学】功能 7-9（消费统计 / 数据持久化 / 输入异常捕获）
 * 本文件涉及的功能与负责人：
 *   · 功能8 数据持久化 —— 程序启动时从 bill.txt 读入、退出/手动保存时写回 bill.txt
 *                        （UTF-8 字符缓冲流 + try-with-resources）        师同学
 *   · 功能9 输入异常捕获 —— 文件不存在、某行损坏都不影响程序运行，坏行跳过  师同学
 * --------------------------------------------------------------------------
 * 分组分工：功能 1-3 徐同学 ｜ 功能 4-6 金同学 ｜ 功能 7-9 师同学
 * ==========================================================================
 */
package account;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 账单文件读写工具类（IO 流 + 异常处理）
 *
 * 存储格式（每行一条账单，字段用英文逗号分隔，文件为 UTF-8）：
 *   支出,餐饮,25.5,2026-12-24,食堂午饭
 *   收入,生活费,1500.0,2026-12-24,12月生活费
 *
 * 三个技术要点：
 * 1. 字符流 Reader/Writer + UTF-8，避免中文乱码；缓冲流按行读写，效率更高；
 * 2. try-with-resources 自动关流，即使中途抛异常也不会泄漏资源；
 * 3. 读文件时"文件不存在""某一行为坏数据"都只提示、不崩溃 —— 这也是功能9 的一部分。
 */
public class BillFileDao {

    /**
     * 【功能8｜数据文件路径】负责人：师同学
     * 按作业要求固定为项目根目录下的 bill.txt；
     * 命令行版与网页版共用这一个文件，所以两边看到的是同一份账单。
     */
    public static final String FILE_PATH = "bill.txt";

    /* ======================================================================
     * 区块① ｜ 负责人：师同学 ｜ 功能 8：保存（覆盖式写文件）
     * ====================================================================== */

    /**
     * 【功能8｜保存到 bill.txt】负责人：师同学
     * 把内存账本一次性写回文件（覆盖式）。
     * 若 bill.txt 所在目录不存在则先自动创建；捕获 IOException 后打印提示并返回 false。
     *
     * @param bills 待保存的账单列表
     * @return true = 保存成功；false = IO 失败
     */
    public boolean saveToFile(List<Bill> bills) {
        File file = new File(FILE_PATH);
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        // try-with-resources：语句块结束（或抛异常）时自动关闭流
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(FILE_PATH), "UTF-8"))) {

            for (Bill bill : bills) {
                // toFileLine() 是多态调用：收入/支出各自写入正确的类型字段
                writer.write(bill.toFileLine());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("[错误] 保存文件失败：" + e.getMessage());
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
     * 单行解析失败只跳过该行并打印警告，不影响其他数据 —— 功能9 的容错体现。
     *
     * @return 账单列表（文件不存在或损坏时返回已读到的部分，可能为空列表）
     */
    public List<Bill> loadFromFile() {
        List<Bill> bills = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(FILE_PATH), "UTF-8"))) {

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;                   // 跳过空行
                }
                try {
                    Bill bill = parseLine(line);
                    if (bill != null) {
                        bills.add(bill);
                    }
                } catch (Exception e) {
                    // 单行损坏不影响其他行，这是"坏一行不拖垮整个程序"的关键
                    System.out.println("[警告] 跳过损坏的数据行：" + line);
                }
            }
        } catch (IOException e) {
            System.out.println("[提示] 未找到历史数据文件 " + FILE_PATH + "，将以空白账本启动。");
        }
        return bills;
    }

    /**
     * 【功能8/9｜CSV 反序列化】负责人：师同学
     * 一行文本 → 对应的收入/支出账单对象（多态的另一种体现：按内容创建不同子类）。
     * split(",", -1) 保留末尾空字段（备注可以为空）；
     * 金额与日期分别可能抛 NumberFormatException / DateTimeParseException，
     * 由 loadFromFile 的内层 catch 统一兜住。
     *
     * @param line 形如 "支出,餐饮,25.5,2026-12-24,食堂午饭"
     * @return Bill 对象；类型字段无法识别时返回 null
     */
    private Bill parseLine(String line) {
        String[] fields = line.split(",", -1);
        if (fields.length < 5) {
            throw new IllegalArgumentException("字段数量不足：" + line);
        }

        String type = fields[0];
        String category = fields[1];
        double amount = Double.parseDouble(fields[2]);
        LocalDate date = LocalDate.parse(fields[3]);
        String remark = fields[4];

        if ("收入".equals(type)) {
            return new IncomeBill(category, amount, date, remark);
        } else if ("支出".equals(type)) {
            return new ExpenseBill(category, amount, date, remark);
        }
        return null;
    }
}
