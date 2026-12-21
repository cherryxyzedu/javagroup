/**
 * ==========================================================
 * 所属区块：功能 7-9（最后一个区块：消费统计 / 数据持久化 / 输入异常捕获）｜负责人：师同学
 * 文件作用：功能 8 的数据持久化层，用 UTF-8 字符缓冲流按行读写账单文件。
 * 涉及功能：8 退出自动保存 / 启动自动加载（含功能 9 的坏数据行容错）；
 *          由 BillManager.init()/saveBills() 委托调用，写出行格式由 Bill.toFileLine() 提供。
 * ==========================================================
 */
package account;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * 账单文件读写工具类（IO 流：字符输入/输出流 + 异常处理）
 *
 * 存储格式（每行一条账单，字段用英文逗号分隔）：
 *   支出,餐饮,25.5,2026-03-01,食堂午饭
 *   收入,生活费,1500.0,2026-03-01,3月生活费
 *
 * 技术要点：
 * 1. 使用字符流（Reader/Writer）并以 UTF-8 编码读写，避免中文乱码；
 * 2. 缓冲流（BufferedReader/BufferedWriter）按行读写，效率更高；
 * 3. 读文件时可能出现：文件不存在（FileNotFoundException）、
 *    某一行格式损坏（数组越界 / 类型转换失败）—— 全部用 try-catch 处理，
 *    保证"坏一行不至于拖垮整个程序"。
 */
public class BillFileDao {

    /**
     * 【功能 8｜数据持久化：数据文件路径】负责人：师同学
     * 功能：定义账单文件的固定路径，供读写方法与退出提示共用。
     * 关键逻辑：public static final 常量，相对路径基于项目运行目录；保存时若父目录不存在会自动创建。
     * 主要变量/参数：FILE_PATH = "data/bills.txt"，UTF-8 编码；Main 退出时打印该路径。
     */
    /** 数据文件路径：项目目录下的 data/bills.txt */
    public static final String FILE_PATH = "data/bills.txt";

    /**
     * 【功能 8｜数据持久化：覆盖式保存】负责人：师同学
     * 功能：把内存中的全部账单一次性写入文件（清空重写）。
     * 关键逻辑：先检查并 mkdirs() 创建父目录；try-with-resources 自动关闭 BufferedWriter；
     *          遍历 bills 调用多态方法 bill.toFileLine() 得到 CSV 行，writer.newLine() 换行；
     *          捕获 IOException 打印错误并返回 false，成功返回 true。
     * 主要变量/参数：bills 待保存的账单列表；file/parent 用于目录检查；writer UTF-8 缓冲写流；
     *              返回 true=成功、false=失败。
     */
    /**
     * 把全部账单写入文件（覆盖式保存）。
     *
     * @param bills 账单列表
     * @return 成功返回 true，失败返回 false
     */
    public boolean saveToFile(List<Bill> bills) {
        // 若 data/ 目录不存在（例如只拷贝了 src 单独编译运行），先自动创建
        java.io.File file = new java.io.File(FILE_PATH);
        java.io.File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        // try-with-resources：括号中打开的流会在语句块结束后自动关闭，
        // 即使中途抛异常也会关闭，避免资源泄漏。
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(FILE_PATH), "UTF-8"))) {

            for (Bill bill : bills) {
                // toFileLine() 是多态调用：收入/支出各自写入正确的类型
                writer.write(bill.toFileLine());
                writer.newLine();   // 换行
            }
            return true;
        } catch (IOException e) {
            // 捕获 IO 异常：磁盘不可写、目录不存在等
            System.out.println("[错误] 保存文件失败：" + e.getMessage());
            return false;
        }
    }

    /**
     * 【功能 8｜数据持久化：启动自动加载 + 功能 9 坏行容错】负责人：师同学
     * 功能：逐行读取文件并还原为账单对象列表，交给 BillManager.init() 装入内存账本。
     * 关键逻辑：try-with-resources 打开 UTF-8 BufferedReader；readLine() 到末尾返回 null 结束；
     *          空行跳过；单行 parseLine 用内层 try-catch 包裹，坏行只打印警告并跳过，不影响其他数据；
     *          外层 catch(IOException) 视为「首次运行无历史文件」，返回空列表。
     * 主要变量/参数：bills 还原出的账单列表；reader UTF-8 缓冲读流；line 当前读到的原始文本行；
     *              返回 List<Bill>（文件不存在或损坏时返回空列表）。
     */
    /**
     * 从文件读取全部账单。
     *
     * @return 账单列表（文件不存在或读取失败时返回空列表）
     */
    public List<Bill> loadFromFile() {
        List<Bill> bills = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(FILE_PATH), "UTF-8"))) {

            String line;
            // readLine() 逐行读取，读到文件末尾返回 null
            while ((line = reader.readLine()) != null) {
                // 跳过空行
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    Bill bill = parseLine(line);
                    if (bill != null) {
                        bills.add(bill);
                    }
                } catch (Exception e) {
                    // 单行解析失败只跳过该行，不影响其他数据
                    System.out.println("[警告] 跳过损坏的数据行：" + line);
                }
            }
        } catch (IOException e) {
            // 第一次运行时文件不存在是正常情况，不当作错误处理
            System.out.println("[提示] 未找到历史数据文件，将以空白账本启动。");
        }
        return bills;
    }

    /**
     * 【功能 8｜数据持久化：CSV 反序列化 + 功能 9 格式异常处理】负责人：师同学
     * 功能：把一行 CSV 文本还原成对应的收入/支出账单对象。
     * 关键逻辑：split(",", -1) 保留末尾空字段（备注可为空）；字段少于 5 个抛 IllegalArgumentException；
     *          Double.parseDouble 与 LocalDate.parse 分别可能抛 NumberFormatException / DateTimeParseException，
     *          统一由 loadFromFile 的内层 catch 兜住；按 fields[0] 的类型字符串决定 new IncomeBill 还是 new ExpenseBill。
     * 主要变量/参数：line 原始文本行；fields 切分后的字段数组；type 类型、category 类别、
     *              amount 金额、date 日期、remark 备注；返回 Bill 对象（类型无法识别返回 null）。
     */
    /**
     * 解析一行文本为 Bill 对象（多态的另一种体现：根据内容创建不同子类）。
     *
     * @param line 形如 "支出,餐饮,25.5,2026-03-01,食堂午饭" 的一行
     * @return Bill 对象（类型无法识别时返回 null）
     */
    private Bill parseLine(String line) {
        // split(",") 按逗号切分；limit=-1 保留末尾空字段（备注可能为空）
        String[] fields = line.split(",", -1);
        if (fields.length < 5) {
            throw new IllegalArgumentException("字段数量不足：" + line);
        }

        String type = fields[0];
        String category = fields[1];
        double amount = Double.parseDouble(fields[2]);       // 可能抛 NumberFormatException
        LocalDate date = LocalDate.parse(fields[3]);          // 可能抛 DateTimeParseException
        String remark = fields[4];

        // 根据文件中的类型字段决定实例化哪个子类
        if ("收入".equals(type)) {
            return new IncomeBill(category, amount, date, remark);
        } else if ("支出".equals(type)) {
            return new ExpenseBill(category, amount, date, remark);
        }
        return null;
    }
}
