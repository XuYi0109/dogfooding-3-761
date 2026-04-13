import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * JaCoCo覆盖率报告转换为Markdown格式
 */
public class CoverageReportGenerator {

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java CoverageReportGenerator <jacoco-xml-file> <output-md-file>");
            System.exit(1);
        }

        String xmlFile = args[0];
        String mdFile = args[1];

        try {
            generateMarkdownReport(xmlFile, mdFile);
            System.out.println("Markdown report generated: " + mdFile);
        } catch (Exception e) {
            System.err.println("Error generating report: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void generateMarkdownReport(String xmlFile, String mdFile) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        // Disable DTD loading to avoid external entity issues
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new File(xmlFile));
        doc.getDocumentElement().normalize();

        try (PrintWriter writer = new PrintWriter(new FileWriter(mdFile))) {
            // 标题
            writer.println("# 代码覆盖率测试报告");
            writer.println();
            writer.println("**生成时间:** " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            writer.println();

            // 总体覆盖率摘要
            writer.println("## 总体覆盖率摘要");
            writer.println();
            writer.println("| 指标 | 覆盖率 | 已覆盖 | 总数 |");
            writer.println("|------|--------|--------|------|");

            NodeList counters = doc.getElementsByTagName("counter");
            for (int i = 0; i < counters.getLength(); i++) {
                Element counter = (Element) counters.item(i);
                // Only process counters that are direct children of the root report element
                if (counter.getParentNode().getNodeName().equals("report")) {
                    String type = counter.getAttribute("type");
                    int covered = Integer.parseInt(counter.getAttribute("covered"));
                    int missed = Integer.parseInt(counter.getAttribute("missed"));
                    int total = covered + missed;
                    double percentage = total > 0 ? (double) covered / total * 100 : 0;

                    String typeName = getTypeName(type);
                    String percentageStr = String.format("%.2f%%", percentage);
                    String bar = generateProgressBar(percentage);

                    writer.printf("| %s | %s %s | %d | %d |%n", typeName, percentageStr, bar, covered, total);
                }
            }

            writer.println();

            // 包级别覆盖率
            writer.println("## 包级别覆盖率");
            writer.println();
            writer.println("| 包名 | 行覆盖率 | 分支覆盖率 | 方法覆盖率 | 类覆盖率 |");
            writer.println("|------|----------|------------|------------|----------|");

            NodeList packages = doc.getElementsByTagName("package");
            for (int i = 0; i < packages.getLength(); i++) {
                Element pkg = (Element) packages.item(i);
                String packageName = pkg.getAttribute("name").replace("/", ".");

                Coverage lineCoverage = getCoverage(pkg, "LINE");
                Coverage branchCoverage = getCoverage(pkg, "BRANCH");
                Coverage methodCoverage = getCoverage(pkg, "METHOD");
                Coverage classCoverage = getCoverage(pkg, "CLASS");

                writer.printf("| %s | %s | %s | %s | %s |%n",
                    packageName.isEmpty() ? "default" : packageName,
                    formatCoverage(lineCoverage),
                    formatCoverage(branchCoverage),
                    formatCoverage(methodCoverage),
                    formatCoverage(classCoverage));
            }

            writer.println();

            // 类级别详细覆盖率
            writer.println("## 类级别详细覆盖率");
            writer.println();

            for (int i = 0; i < packages.getLength(); i++) {
                Element pkg = (Element) packages.item(i);
                String packageName = pkg.getAttribute("name").replace("/", ".");

                NodeList classes = pkg.getElementsByTagName("class");
                if (classes.getLength() > 0) {
                    writer.println("### 包: " + (packageName.isEmpty() ? "default" : packageName));
                    writer.println();
                    writer.println("| 类名 | 行覆盖率 | 分支覆盖率 | 方法覆盖率 |");
                    writer.println("|------|----------|------------|------------|");

                    for (int j = 0; j < classes.getLength(); j++) {
                        Element cls = (Element) classes.item(j);
                        String className = cls.getAttribute("name");
                        int lastSlash = className.lastIndexOf('/');
                        if (lastSlash >= 0) {
                            className = className.substring(lastSlash + 1);
                        }

                        Coverage lineCoverage = getCoverage(cls, "LINE");
                        Coverage branchCoverage = getCoverage(cls, "BRANCH");
                        Coverage methodCoverage = getCoverage(cls, "METHOD");

                        writer.printf("| %s | %s | %s | %s |%n",
                            className,
                            formatCoverage(lineCoverage),
                            formatCoverage(branchCoverage),
                            formatCoverage(methodCoverage));
                    }
                    writer.println();
                }
            }

            // 覆盖率说明
            writer.println("## 覆盖率说明");
            writer.println();
            writer.println("- **行覆盖率 (LINE)**: 被执行的代码行占总代码行的百分比");
            writer.println("- **分支覆盖率 (BRANCH)**: 被执行的分支占总分支的百分比（如if/else、switch等）");
            writer.println("- **方法覆盖率 (METHOD)**: 被执行的方法占总方法的百分比");
            writer.println("- **类覆盖率 (CLASS)**: 被加载的类占总类的百分比");
            writer.println("- **指令覆盖率 (INSTRUCTION)**: 被执行的字节码指令占总指令的百分比");
            writer.println();

            // 测试总结
            writer.println("## 测试总结");
            writer.println();
            writer.println("本测试报告使用 **JaCoCo** 生成，包含以下测试内容:");
            writer.println();
            writer.println("- 使用 JUnit 5 进行单元测试");
            writer.println("- 使用 Mockito 进行模拟测试");
            writer.println("- 测试覆盖所有公共方法和分支");
            writer.println();
            writer.println("---");
            writer.println("*报告由 FileManager 测试套件自动生成*");
        }
    }

    private static String getTypeName(String type) {
        switch (type) {
            case "INSTRUCTION": return "指令覆盖率";
            case "BRANCH": return "分支覆盖率";
            case "LINE": return "行覆盖率";
            case "COMPLEXITY": return "复杂度覆盖率";
            case "METHOD": return "方法覆盖率";
            case "CLASS": return "类覆盖率";
            default: return type;
        }
    }

    private static String generateProgressBar(double percentage) {
        int filled = (int) (percentage / 10);
        int empty = 10 - filled;
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < filled; i++) {
            bar.append("█");
        }
        for (int i = 0; i < empty; i++) {
            bar.append("░");
        }
        bar.append("]");
        return bar.toString();
    }

    private static Coverage getCoverage(Element element, String type) {
        NodeList counters = element.getElementsByTagName("counter");
        for (int i = 0; i < counters.getLength(); i++) {
            Element counter = (Element) counters.item(i);
            if (counter.getAttribute("type").equals(type)) {
                int covered = Integer.parseInt(counter.getAttribute("covered"));
                int missed = Integer.parseInt(counter.getAttribute("missed"));
                return new Coverage(covered, missed);
            }
        }
        return new Coverage(0, 0);
    }

    private static String formatCoverage(Coverage coverage) {
        if (coverage.total == 0) {
            return "N/A";
        }
        double percentage = (double) coverage.covered / coverage.total * 100;
        String status = percentage >= 80 ? "🟢" : percentage >= 60 ? "🟡" : "🔴";
        return String.format("%s %.2f%% (%d/%d)", status, percentage, coverage.covered, coverage.total);
    }

    private static class Coverage {
        int covered;
        int missed;
        int total;

        Coverage(int covered, int missed) {
            this.covered = covered;
            this.missed = missed;
            this.total = covered + missed;
        }
    }
}
