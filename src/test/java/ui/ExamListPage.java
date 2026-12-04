
package ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ExamListPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // Yeni İmtahan düyməsi
    private final By createExamButton = By.xpath(
            "//button[contains(@class,'ds-btn-primary') and contains(normalize-space(),'Yeni İmtahan')]"
    );

    // Silinmə təsdiq pəncərəsi
    private final By deleteConfirmationPopup = By.cssSelector(
            ".parabola-popup__modal[data-variant='confirm']"
    );

    // Təsdiq mesajı
    private final By deleteConfirmationMessage = By.cssSelector(
            ".parabola-popup__confirm-message"
    );

    // Ləğv et düyməsi
    private final By deleteCancelButton = By.cssSelector(
            ".parabola-popup__btn-secondary"
    );

    // Təsdiq düyməsi
    private final By deleteConfirmButton = By.cssSelector(
            ".parabola-popup__confirm-ok"
    );

    public ExamListPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    private void pause() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // İmtahan sətrini ID-yə görə tapmaq
    private WebElement examRow(int examId) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tr[td[normalize-space()='" + examId + "']]")
        ));
    }

    // Yeni İmtahan düyməsinin klik edilməsi
    public void clickCreateExam() {
        wait.until(
                ExpectedConditions.elementToBeClickable(createExamButton)
        ).click();

        pause();
    }

    // Yeni İmtahan düyməsinin görünməsinin yoxlanılması
    public boolean isCreateExamButtonDisplayed() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(createExamButton)
        ).isDisplayed();
    }

    // İmtahanın Sil düyməsinə klik
    public void clickDeleteButton(int examId) {

        WebElement deleteButton = examRow(examId).findElement(
                By.cssSelector("button[aria-label='Sil']")
        );

        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});",
                deleteButton
        );

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector(".parabola-shell-overlay")
        ));

        wait.until(ExpectedConditions.elementToBeClickable(deleteButton)).click();

        pause();
    }

    // Silinmə təsdiq popup-unun görünməsinin yoxlanılması
    public boolean isDeleteConfirmationDisplayed() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(deleteConfirmationPopup)
        ).isDisplayed();
    }

    // Təsdiq popup-unda göstərilən mesajın əldə edilməsi
    public String getDeleteConfirmationMessage() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(deleteConfirmationMessage)
        ).getText().trim();
    }

    // Ləğv et düyməsinə klik
    public void clickDeleteCancelButton() {
        wait.until(
                ExpectedConditions.elementToBeClickable(deleteCancelButton)
        ).click();

        pause();
    }

    // Təsdiq popup-unun bağlanmasının yoxlanılması
    public boolean isDeleteConfirmationClosed() {
        return wait.until(
                ExpectedConditions.invisibilityOfElementLocated(deleteConfirmationPopup)
        );
    }

    // İmtahanın siyahıda mövcudluğunun yoxlanılması
    public boolean isExamPresent(int examId) {
        return !driver.findElements(
                By.xpath("//tr[td[normalize-space()='" + examId + "']]")
        ).isEmpty();
    }
}
