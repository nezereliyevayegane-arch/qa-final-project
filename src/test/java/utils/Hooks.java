package utils;

import config.DriverManager;
import config.TestConfig;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.BeforeMethod;

public class Hooks {


    @After("@ui")
    public static void closeBrowser(){
       DriverManager.closeBrowser();
    }


}
