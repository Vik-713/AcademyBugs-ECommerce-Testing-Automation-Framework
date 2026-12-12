package framework.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import framework.utilities.DriverFactory;
import framework.utilities.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Path;

/**
 * TestNG listener managing ExtentReports lifecycle, structured test logging, and failure screenshots.
 */
public class TestListener implements ITestListener {

    private static final Logger LOGGER = LogManager.getLogger(TestListener.class);
    private static final ThreadLocal<ExtentTest> EXTENT_TEST = new ThreadLocal<>();

    public static void logStep(String message) {
        LOGGER.info(message);
        ExtentTest currentTest = EXTENT_TEST.get();
        if (currentTest != null) {
            currentTest.log(Status.INFO, message);
        }
    }

    @Override
    public void onStart(ITestContext context) {
        ExtentManager.getExtentReports();
        LOGGER.info("Test suite started: {}", context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        ExtentReports extent = ExtentManager.getExtentReports();

        ExtentTest test = (description != null && !description.isBlank())
                ? extent.createTest(testName, description)
                : extent.createTest(testName);

        String[] groups = result.getMethod().getGroups();
        if (groups != null && groups.length > 0) {
            test.assignCategory(groups);
        }

        EXTENT_TEST.set(test);
        LOGGER.info("===== Test execution started: {} =====", testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        ExtentTest test = EXTENT_TEST.get();
        if (test != null) {
            test.pass("Test passed successfully.");
        }
        LOGGER.info("===== Test PASSED: {} =====", testName);
        EXTENT_TEST.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        Throwable throwable = result.getThrowable();
        String errorMessage = throwable != null ? throwable.getMessage() : "Unknown failure";
        LOGGER.error("===== Test FAILED: {} | Reason: {} =====", testName, errorMessage);

        ExtentTest test = EXTENT_TEST.get();
        WebDriver driver = DriverFactory.getDriver();
        Path screenshotPath = null;

        if (driver != null) {
            screenshotPath = ScreenshotUtil.captureFailureScreenshot(driver, testName);
        }

        if (test != null) {
            if (screenshotPath != null) {
                Path reportDir = ExtentManager.getReportDirectory().toAbsolutePath().normalize();
                String relativePath = reportDir.relativize(screenshotPath).toString().replace("\\", "/");
                test.fail(throwable, MediaEntityBuilder.createScreenCaptureFromPath(relativePath).build());
                test.info("Failure screenshot captured at: " + screenshotPath);
            } else {
                test.fail(throwable);
            }
        }
        EXTENT_TEST.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        LOGGER.warn("===== Test SKIPPED: {} =====", testName);
        ExtentTest test = EXTENT_TEST.get();
        if (test != null) {
            if (result.getThrowable() != null) {
                test.skip(result.getThrowable());
            } else {
                test.skip("Test execution was skipped.");
            }
        }
        EXTENT_TEST.remove();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.flushReports();
        LOGGER.info("ExtentReport generated at: {}", ExtentManager.getReportDirectory().resolve("ExtentReport.html"));
        LOGGER.info("Test suite finished: {} (Passed={}, Failed={}, Skipped={})",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }
}
