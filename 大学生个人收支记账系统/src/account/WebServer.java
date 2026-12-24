/*更新 2026-12-24：新增文件。网页版（B/S）入口：JDK 自带 com.sun.net.httpserver 起一个本地 HTTP 服务，
  /api/* 返回 JSON 给前端，其余路径返回 web/index.html 静态页面。不引入任何第三方依赖，双击/运行即用。*/
/**
 * ==========================================================
 * 所属区块：网页版入口（新增）
 * 文件作用：启动 8080 端口的小型 Web 服务器：前端页面 + JSON 接口。
 * 涉及知识点：HTTP 协议基础、网络编程（ServerSocket 之上的 HttpServer）、IO 流读写响应体、
 *           URL 编码 / 解码、异常处理与状态码。
 * 运行方式：编译后执行 java -cp out account.WebServer，浏览器打开 http://localhost:8080
 * ==========================================================
 */
package account;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WebServer {

    /** 监听端口：可用 -Dport=9090 覆盖 */
    private static final int PORT = Integer.parseInt(System.getProperty("port", "8080"));

    /** 业务层：整个服务共用一个实例，数据在内存 + data/bills.txt */
    private static final BillService SERVICE = new BillService();

    /** 前端静态页面目录 */
    private static Path webRoot;

    public static void main(String[] args) throws IOException {
        webRoot = locateWebRoot();

        // HttpServer：JDK 自带的极简 HTTP 服务，不需要 Tomcat / Spring
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/api", WebServer::handleApi);      // 接口
        server.createContext("/", WebServer::handleStatic);      // 页面
        server.setExecutor(null);
        server.start();

        System.out.println("==============================================");
        System.out.println("  大学生个人收支记账系统 · 网页版已启动");
        System.out.println("  浏览器打开：http://localhost:" + PORT);
        System.out.println("  页面目录：" + webRoot.toAbsolutePath());
        System.out.println("  数据文件：" + BillFileDao.FILE_PATH + "（与命令行版共用）");
        System.out.println("  结束服务：Ctrl + C");
        System.out.println("==============================================");
    }

    /* ---------------- 静态页面 ---------------- */

    private static void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/") || path.isEmpty()) {
            path = "/index.html";
        }
        // 去掉开头的 /，并拒绝 .. 穿越
        Path file = webRoot.resolve(path.substring(1)).normalize();
        if (!file.startsWith(webRoot) || !Files.isRegularFile(file)) {
            sendText(ex, 404, "404 页面不存在：" + path);
            return;
        }
        byte[] bytes = Files.readAllBytes(file);
        ex.getResponseHeaders().set("Content-Type", contentTypeOf(path));
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String contentTypeOf(String path) {
        if (path.endsWith(".html")) return "text/html; charset=UTF-8";
        if (path.endsWith(".css")) return "text/css; charset=UTF-8";
        if (path.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    /* ---------------- 接口路由 ---------------- */

    /*更新 2026-12-24：修复「网页下拉框全空、无法添加账单」的 bug 之服务端部分。
      原因：index.html 被直接双击（file://）或用 IDE 内置预览（如 63342 端口）打开时，
            页面与 8080 不同源，浏览器按同源策略会拦截跨域请求。
      修法：给所有响应加 CORS 头（Access-Control-Allow-Origin: *），并响应 OPTIONS 预检，
            这样前端就能从任意源访问本服务的 /api/*。 */
    private static void handleApi(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        // 预检请求：只回响应头，不执行业务
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            addCors(ex);
            ex.sendResponseHeaders(204, -1);
            ex.close();
            return;
        }
        try {
            switch (path) {
                case "/api/meta":
                    handleMeta(ex);
                    return;
                case "/api/bills":
                    if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                        handleAdd(ex);
                    } else {
                        handleList(ex);
                    }
                    return;
                case "/api/bills/delete":
                    handleDelete(ex);
                    return;
                case "/api/bills/update":
                    handleUpdate(ex);
                    return;
                case "/api/stats":
                    handleStats(ex);
                    return;
                default:
                    sendJson(ex, 404, "{\"ok\":false,\"message\":\"接口不存在\"}");
            }
        } catch (Exception e) {
            // 任何业务异常都转成前端可读的提示，服务不退出
            sendJson(ex, 400, "{\"ok\":false,\"message\":" + quote(msgOf(e)) + "}");
        }
    }

    /** 下拉框数据：类别清单 + 排序方式清单 */
    private static void handleMeta(HttpExchange ex) throws IOException {
        StringBuilder sb = new StringBuilder("{\"ok\":true");
        sb.append(",\"expenseCategories\":").append(array(SERVICE.getExpenseCategories()));
        sb.append(",\"incomeCategories\":").append(array(SERVICE.getIncomeCategories()));
        sb.append(",\"sortOptions\":[");
        SortMode[] modes = SortMode.values();
        for (int i = 0; i < modes.length; i++) {
            if (i > 0) sb.append(',');
            sb.append("{\"key\":").append(quote(modes[i].key()))
              .append(",\"label\":").append(quote(modes[i].getLabel())).append('}');
        }
        sb.append("]}");
        sendJson(ex, 200, sb.toString());
    }

    /** 账单列表（按 sort 参数排序，带显示序号） */
    private static void handleList(HttpExchange ex) throws IOException {
        Map<String, String> q = query(ex);
        SortMode mode = SortMode.fromKey(q.get("sort"));
        List<Bill> view = SERVICE.viewOf(mode);

        StringBuilder sb = new StringBuilder("{\"ok\":true");
        sb.append(",\"sort\":").append(quote(mode.key()));
        sb.append(",\"sortLabel\":").append(quote(mode.getLabel()));
        sb.append(",\"bills\":[");
        for (int i = 0; i < view.size(); i++) {
            Bill b = view.get(i);
            if (i > 0) sb.append(',');
            sb.append("{\"no\":").append(i + 1)
              .append(",\"type\":").append(quote(b.getType()))      // 多态：子类返回收入/支出
              .append(",\"category\":").append(quote(b.getCategory()))
              .append(",\"amount\":").append(num(b.getAmount()))
              .append(",\"date\":").append(quote(b.getDate().toString()))
              .append(",\"remark\":").append(quote(b.getRemark()))
              .append('}');
        }
        sb.append("]}");
        sendJson(ex, 200, sb.toString());
    }

    /** 新增账单 */
    private static void handleAdd(HttpExchange ex) throws Exception {
        Map<String, String> f = form(ex);
        String type = "收入".equals(f.get("type")) ? "收入" : "支出";
        String category = required(f, "category", "类别");
        double amount = parseAmount(f.get("amount"));
        LocalDate date = parseDate(f.get("date"));
        String remark = f.getOrDefault("remark", "");

        SERVICE.add(type, category, amount, date, remark);
        sendJson(ex, 200, "{\"ok\":true,\"message\":" + quote("已添加" + type + "记录：" + category) + "}");
    }

    /** 按显示序号修改 */
    private static void handleUpdate(HttpExchange ex) throws Exception {
        Map<String, String> f = form(ex);
        SortMode mode = SortMode.fromKey(f.get("sort"));
        int no = parseInt(f.get("no"), "序号");
        String category = required(f, "category", "类别");
        double amount = parseAmount(f.get("amount"));
        LocalDate date = parseDate(f.get("date"));
        String remark = f.getOrDefault("remark", "");

        Bill updated = SERVICE.update(no, mode, category, amount, date, remark);
        if (updated == null) {
            sendJson(ex, 200, "{\"ok\":false,\"message\":" + quote("序号 " + no + " 不存在") + "}");
            return;
        }
        sendJson(ex, 200, "{\"ok\":true,\"message\":" + quote("已修改序号 " + no + " 的账单") + "}");
    }

    /** 按显示序号删除 */
    private static void handleDelete(HttpExchange ex) throws IOException {
        Map<String, String> f = form(ex);
        SortMode mode = SortMode.fromKey(f.get("sort"));
        int no = parseInt(f.get("no"), "序号");

        if (!SERVICE.delete(no, mode)) {
            sendJson(ex, 200, "{\"ok\":false,\"message\":" + quote("序号 " + no + " 不存在") + "}");
            return;
        }
        sendJson(ex, 200, "{\"ok\":true,\"message\":" + quote("已删除序号 " + no + " 的账单") + "}");
    }

    /** 统计：mode=category 分类支出汇总；mode=month 月度收支结余 */
    private static void handleStats(HttpExchange ex) throws IOException {
        Map<String, String> q = query(ex);
        String mode = "month".equalsIgnoreCase(q.get("mode")) ? "month" : "category";
        List<Bill> all = SERVICE.viewOf(SortMode.ADDED_DESC);

        if ("month".equals(mode)) {
            Map<String, double[]> monthMap = new HashMap<>();   // key=yyyy-MM，value=[收入, 支出]
            for (Bill b : all) {
                String month = b.getDate().withDayOfMonth(1).toString().substring(0, 7);
                double[] sum = monthMap.computeIfAbsent(month, k -> new double[2]);
                if ("收入".equals(b.getType())) {
                    sum[0] += b.getAmount();
                } else {
                    sum[1] += b.getAmount();
                }
            }
            List<String> keys = new ArrayList<>(monthMap.keySet());
            keys.sort(Comparator.naturalOrder());

            StringBuilder sb = new StringBuilder("{\"ok\":true,\"mode\":\"month\",\"items\":[");
            for (int i = 0; i < keys.size(); i++) {
                double[] v = monthMap.get(keys.get(i));
                if (i > 0) sb.append(',');
                sb.append("{\"month\":").append(quote(keys.get(i)))
                  .append(",\"income\":").append(num(v[0]))
                  .append(",\"expense\":").append(num(v[1]))
                  .append(",\"balance\":").append(num(v[0] - v[1]))
                  .append('}');
            }
            sb.append("]}");
            sendJson(ex, 200, sb.toString());
            return;
        }

        // 分类统计：只统计支出（与 CategoryStatistics 的口径一致）
        Map<String, Double> categoryMap = new LinkedHashMap<>();
        for (Bill b : all) {
            if (b instanceof ExpenseBill) {
                categoryMap.merge(b.getCategory(), b.getAmount(), Double::sum);
            }
        }
        List<Map.Entry<String, Double>> list = new ArrayList<>(categoryMap.entrySet());
        list.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));   // 金额降序

        double total = 0;
        for (Map.Entry<String, Double> e : list) {
            total += e.getValue();
        }
        StringBuilder sb = new StringBuilder("{\"ok\":true,\"mode\":\"category\"");
        sb.append(",\"total\":").append(num(total));
        sb.append(",\"top\":").append(quote(list.isEmpty() ? "无" : list.get(0).getKey()));
        sb.append(",\"items\":[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append("{\"name\":").append(quote(list.get(i).getKey()))
              .append(",\"amount\":").append(num(list.get(i).getValue()))
              .append('}');
        }
        sb.append("]}");
        sendJson(ex, 200, sb.toString());
    }

    /* ---------------- 参数解析 ---------------- */

    private static Map<String, String> query(HttpExchange ex) {
        return parseEncoded(ex.getRequestURI().getRawQuery());
    }

    private static Map<String, String> form(HttpExchange ex) throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try (InputStream in = ex.getRequestBody()) {
            byte[] tmp = new byte[4096];
            int n;
            while ((n = in.read(tmp)) > 0) {
                buf.write(tmp, 0, n);
            }
        }
        return parseEncoded(new String(buf.toByteArray(), StandardCharsets.UTF_8));
    }

    /** 解析 a=1&b=2 形式的参数（查询串与表单体通用），值做 URL 解码 */
    private static Map<String, String> parseEncoded(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) {
            return map;
        }
        for (String pair : raw.split("&")) {
            if (pair.isEmpty()) continue;
            int idx = pair.indexOf('=');
            String k = idx < 0 ? pair : pair.substring(0, idx);
            String v = idx < 0 ? "" : pair.substring(idx + 1);
            map.put(URLDecoder.decode(k, StandardCharsets.UTF_8),
                    URLDecoder.decode(v, StandardCharsets.UTF_8));
        }
        return map;
    }

    private static int parseInt(String v, String name) {
        try {
            return Integer.parseInt(v == null ? "" : v.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + "必须是整数");
        }
    }

    private static double parseAmount(String v) {
        double value;
        try {
            value = Double.parseDouble(v == null ? "" : v.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("金额请输入数字");
        }
        if (value <= 0) {
            throw new IllegalArgumentException("金额必须大于 0");
        }
        return Math.round(value * 100) / 100.0;
    }

    private static LocalDate parseDate(String v) {
        try {
            return LocalDate.parse(v == null ? "" : v.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("日期格式应为 yyyy-MM-dd");
        }
    }

    private static String required(Map<String, String> f, String key, String name) {
        String v = f.get(key);
        if (v == null || v.trim().isEmpty()) {
            throw new IllegalArgumentException(name + "不能为空");
        }
        return v.trim();
    }

    /* ---------------- 输出工具 ---------------- */

    /*更新 2026-12-24：输出前统一补 CORS 头（配合前端跨源探测）*/
    private static void addCors(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        ex.getResponseHeaders().set("Cache-Control", "no-store");
    }

    private static void sendJson(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        addCors(ex);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendText(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        addCors(ex);
        ex.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    /** JSON 字符串转义：反斜杠、引号、换行、控制字符 */
    private static String quote(String s) {
        if (s == null) return "null";
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.append('"').toString();
    }

    /** 金额统一输出两位小数的 JSON 数字（不带引号） */
    private static String num(double v) {
        return String.format("%.2f", v);
    }

    private static String array(String[] items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(quote(items[i]));
        }
        return sb.append(']').toString();
    }

    private static String msgOf(Exception e) {
        String m = e.getMessage();
        return (m == null || m.isEmpty()) ? e.getClass().getSimpleName() : m;
    }

    /**
     * 定位 web/index.html：依次尝试运行目录下的 web、src/web、../web。
     * 兼容「IDEA 里直接运行」和「命令行 java -cp out」两种工作目录。
     */
    private static Path locateWebRoot() throws IOException {
        List<Path> candidates = new ArrayList<>();
        candidates.add(Paths.get("web"));
        candidates.add(Paths.get("src", "web"));
        candidates.add(Paths.get("..", "web"));
        for (Path p : candidates) {
            if (Files.isRegularFile(p.resolve("index.html"))) {
                return p.toAbsolutePath().normalize();
            }
        }
        throw new IOException("找不到 web/index.html，请在项目根目录（包含 web 文件夹）下运行本程序");
    }
}
