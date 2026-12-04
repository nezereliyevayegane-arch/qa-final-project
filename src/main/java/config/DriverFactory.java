
package config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

public class DriverFactory {

    private static final Logger log =
            LogManager.getLogger(DriverFactory.class);

    public WebDriver create(String browser) {

        String usedBrowser = (browser == null || browser.isBlank())
                ? "chrome"
                : browser.toLowerCase();

        log.info("Starting browser: {}", usedBrowser);

        WebDriver driver;

        switch (usedBrowser) {
            case "chrome" -> driver = new ChromeDriver();
            case "firefox" -> driver = new FirefoxDriver();
            default -> throw new IllegalArgumentException(
                    "Unsupported browser: " + usedBrowser);
        }

        driver.manage().window().maximize();

        return driver;
    }
}
