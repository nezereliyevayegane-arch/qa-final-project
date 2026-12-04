package ui.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ui.BaseTest;

public class LoginTest extends BaseTest {

    @Test
    public void verifySuccessfulLogin() {

        Assert.assertTrue(
                driver.getCurrentUrl().contains("admin"),
                "Login failed or dashboard did not open!"
        );

        System.out.println("Login successful!");
        System.out.println("Current URL: " + driver.getCurrentUrl());
    }
}