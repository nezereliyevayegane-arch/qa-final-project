package runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
@CucumberOptions(
        features="src/test/resources/features",
        glue={"steps.api","steps.ui","steps.database"},
        monochrome=true,
        plugin = "pretty"

)
public class TestRunner extends AbstractTestNGCucumberTests {
}