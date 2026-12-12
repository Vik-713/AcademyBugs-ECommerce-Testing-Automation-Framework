package framework.utilities;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures and persists browser screenshots with unique timestamped filenames.
 */
public final class ScreenshotUtil {

    private static final Logger LOGGER = LogManager.getLogger(ScreenshotUtil.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtil() {
    }

    /**
     * Captures a PNG screenshot when a test fails and returns its normalized absolute path.
     */
    public static Path captureFailureScreenshot(WebDriver driver, String testName) {
        return captureScreenshot(driver, testName, "FAILURE");
    }

    /**
     * Captures a PNG screenshot for important test checkpoints and returns its normalized path.
     */
    public static Path captureScreenshot(WebDriver driver, String testName, String tag) {
        if (!(driver instanceof TakesScreenshot screenshotDriver)) {
            LOGGER.warn("WebDriver instance does not support screenshot capture for test '{}'.", testName);
            return null;
        }

        String sanitizedTestName = testName.replaceAll("[^a-zA-Z0-9_-]", "_");
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String filename = String.format("%s_%s_%s.png", sanitizedTestName, tag, timestamp);

        Path screenshotDir = ConfigReader.resolveFrameworkPath(ConfigReader.get("screenshot.dir"));
        Path destination = screenshotDir.resolve(filename).toAbsolutePath().normalize();

        try {
            Files.createDirectories(screenshotDir);
            File tempFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
            Files.copy(tempFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
            LOGGER.info("Screenshot saved at: {}", destination);
            return destination;
        } catch (IOException e) {
            LOGGER.error("Failed to save screenshot for test '{}': {}", testName, e.getMessage());
            return null;
        }
    }
}
