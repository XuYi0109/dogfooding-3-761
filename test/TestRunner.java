import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import java.io.PrintWriter;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectPackage;

public class TestRunner {
    public static void main(String[] args) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();

        var request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectPackage("com.filemanager"))
                .build();

        var launcher = LauncherFactory.create();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);

        TestExecutionSummary summary = listener.getSummary();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("测试结果汇总");
        System.out.println("=".repeat(60));
        System.out.println("测试总数: " + summary.getTestsFoundCount());
        System.out.println("成功: " + summary.getTestsSucceededCount());
        System.out.println("失败: " + summary.getTestsFailedCount());
        System.out.println("跳过: " + summary.getTestsSkippedCount());
        System.out.println("开始时间: " + summary.getTimeStarted());
        System.out.println("结束时间: " + summary.getTimeFinished());
        System.out.println("总耗时: " + (summary.getTimeFinished() - summary.getTimeStarted()) + "ms");
        System.out.println("=".repeat(60));

        if (!summary.getFailures().isEmpty()) {
            System.out.println("\n失败的测试:");
            summary.getFailures().forEach(failure -> {
                System.out.println("- " + failure.getTestIdentifier().getDisplayName());
                System.out.println("  原因: " + failure.getException().getMessage());
            });
        }

        summary.printTo(new PrintWriter(System.out));

        System.exit(summary.getTestsFailedCount() > 0 ? 1 : 0);
    }
}
