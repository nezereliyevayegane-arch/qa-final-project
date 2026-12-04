
package ui;

import config.ConfigReader;
import config.DriverManager;
import config.TestConfig;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.AfterClass;

import java.time.Duration;

public class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;


    @BeforeClass
    public void setUp() {

        driver = DriverManager.setDriver(TestConfig.browser());
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Login səhifəsi
        driver.get(TestConfig.uiUrl());
        sleep(2);

        // Email
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("login-email")
        )).sendKeys(ConfigReader.get("auth.email"));

        // Password
        driver.findElement(By.id("login-password"))
                .sendKeys(ConfigReader.get("auth.password"));

        sleep(1);

        // Login
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        // Dashboard yüklənməsini gözləyirik
        By examsMenu = By.xpath(
                "//li[contains(@class,'menu-item') and normalize-space()='İmtahanlar']"
        );

        wait.until(ExpectedConditions.visibilityOfElementLocated(examsMenu));
        sleep(2);

        // İmtahanlar bölməsinə keçid
        wait.until(ExpectedConditions.elementToBeClickable(examsMenu)).click();

        // URL dəyişməsini gözləyirik
        wait.until(ExpectedConditions.urlContains("section=exams"));

        // İmtahanlar səhifəsinin yüklənməsi
        sleep(3);
    }

    private void sleep(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    @AfterClass
    public void tearDown() {
        DriverManager.closeBrowser();
    }
}
