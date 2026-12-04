
package ui;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ExamCreatePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private void pause() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    // Exam form fields
    private final By examTitle = By.xpath(
            "//label[contains(normalize-space(),'Başlıq')]/following-sibling::input"
    );

    private final By examDuration = By.xpath(
            "//input[@type='number' and @min='5']"
    );

    private final By examDate = By.xpath(
            "//label[contains(normalize-space(),'İmtahan tarixi')]/following-sibling::input[@type='datetime-local']"
    );

    // Exam type dropdown
    private final By examTypeDropdown = By.xpath(
            "//span[contains(@class,'parabola-combobox__chevron')]/ancestor::div[contains(@class,'form-group')]"
    );

    private final By generalType = By.xpath(
            "//button[@role='option' and normalize-space()='Ümumi']"
    );

    private final By privateType = By.xpath(
            "//button[@role='option' and normalize-space()='Şəxsi']"
    );

    private final By groupType = By.xpath(
            "//button[@role='option' and normalize-space()='Qrup']"
    );

    // Student dropdown
    private final By studentDropdown = By.xpath(
            "//label[contains(normalize-space(),'Tələbələr')]/following-sibling::button"
    );

    // Group dropdown
    private final By groupDropdown = By.xpath(
            "//button[.//span[normalize-space()='Qrup seçin...']]"
    );

    // Question table
    private final By questionTable = By.xpath(
            "//form[contains(@class,'modal-body')]//table[contains(@class,'data-table')]"
    );

    // Create button
    private final By createButton = By.xpath(
            "//button[@type='submit' and normalize-space()='Yarat']"
    );

    // Success popup
    private final By successPopup = By.cssSelector(
            "div.parabola-popup__modal[data-tone='success']"
    );

    // Validation popup
    private final By validationPopup = By.cssSelector(
            "div.parabola-popup__modal[data-tone='info']"
    );

    private final By popupTitle = By.id("parabola-popup-title");

    private final By popupMessage = By.cssSelector(
            ".parabola-popup__message-text"
    );

    private final By popupCloseButton = By.cssSelector(
            ".parabola-popup__modal .ds-btn-primary"
    );

    // Create Exam modal
    private final By createExamModal = By.cssSelector(".modal");

    private final By closeModalButton = By.cssSelector(
            ".modal-header .close"
    );

    public ExamCreatePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // Enter exam title
    public void enterExamTitle(String title) {
        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(examTitle)
        );

        field.clear();
        field.sendKeys(title);
        pause();
    }

    // Enter exam duration
    public void enterExamDuration(String duration) {
        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(examDuration)
        );

        field.clear();
        field.sendKeys(duration);
        pause();
    }

    // Date method - unchanged
    public void enterTodayExamDate() {
        WebElement dateField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(examDate)
        );

        String dateTime = LocalDateTime.now()
                .plusHours(1)
                .withNano(0)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));

        JavascriptExecutor js = (JavascriptExecutor) driver;

        js.executeScript(
                "arguments[0].setAttribute('step', '1');",
                dateField
        );

        js.executeScript(
                "const input = arguments[0];" +
                        "const setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
                        "setter.call(input, arguments[1]);" +
                        "input.dispatchEvent(new Event('input', { bubbles: true }));" +
                        "input.dispatchEvent(new Event('change', { bubbles: true }));",
                dateField, dateTime
        );

        String actualValue = dateField.getAttribute("value");

        System.out.println("Expected: " + dateTime);
        System.out.println("Actual: " + actualValue);

        if (!dateTime.equals(actualValue)) {
            throw new AssertionError("Date/time was not set correctly!");
        }
    }

    // Open exam type dropdown
    private void openExamTypeDropdown() {
        wait.until(
                ExpectedConditions.elementToBeClickable(examTypeDropdown)
        ).click();
    }

    // Select General exam
    public void selectGeneralExamType() {
        openExamTypeDropdown();

        wait.until(
                ExpectedConditions.elementToBeClickable(generalType)
        ).click();

        pause();
    }

    // Select Private exam
    public void selectPrivateExamType() {
        openExamTypeDropdown();

        wait.until(
                ExpectedConditions.elementToBeClickable(privateType)
        ).click();

        pause();
    }

    // Select Group exam
    public void selectGroupExamType() {
        openExamTypeDropdown();

        wait.until(
                ExpectedConditions.elementToBeClickable(groupType)
        ).click();

        pause();
    }

    // Select student
    public void selectStudent(String studentEmail) {
        wait.until(
                ExpectedConditions.elementToBeClickable(studentDropdown)
        ).click();

        By studentOption = By.xpath(
                "//label[contains(.,'" + studentEmail + "')]"
        );

        WebElement student = wait.until(
                ExpectedConditions.visibilityOfElementLocated(studentOption)
        );

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});",
                student
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(studentOption)
        ).click();

        pause();

        System.out.println("Selected student: " + studentEmail);
    }

    // Select group
    public void selectGroup(String groupName) {
        wait.until(
                ExpectedConditions.elementToBeClickable(groupDropdown)
        ).click();

        pause();

        By groupOption = By.xpath(
                "//label[contains(normalize-space(),'" + groupName + "')]"
        );

        WebElement group = wait.until(
                ExpectedConditions.visibilityOfElementLocated(groupOption)
        );

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});",
                group
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(group)
        ).click();

        pause();

        System.out.println("Selected group: " + groupName);
    }

    // Select questions
    public void selectQuestions(int... questionNumbers) {
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(questionTable)
        );

        for (int number : questionNumbers) {

            By checkboxLocator = By.xpath(
                    "//form[contains(@class,'modal-body')]//table[contains(@class,'data-table')]//tbody/tr["
                            + number + "]//input[@type='checkbox']"
            );

            WebElement checkbox = wait.until(
                    ExpectedConditions.presenceOfElementLocated(checkboxLocator)
            );

            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block:'center'});",
                    checkbox
            );

            if (!checkbox.isSelected()) {
                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].click();",
                        checkbox
                );
            }

            wait.until(
                    ExpectedConditions.elementToBeSelected(checkboxLocator)
            );

            System.out.println("Selected question: " + number);
        }
    }

    // Click Create button
    public void clickCreateButton() {
        wait.until(
                ExpectedConditions.elementToBeClickable(createButton)
        ).click();
    }

    // Validate successful exam creation
    public boolean isExamCreatedSuccessfully() {
        WebElement popup = wait.until(
                ExpectedConditions.visibilityOfElementLocated(successPopup)
        );

        String title = popup.findElement(popupTitle).getText();
        String message = popup.findElement(popupMessage).getText();

        System.out.println("Popup title: " + title);
        System.out.println("Popup message: " + message);

        return title.equals("Uğurlu")
                && message.equals("İmtahan yaradıldı!");
    }

    // Validate question selection message
    public boolean isQuestionValidationDisplayed() {
        WebElement popup = wait.until(
                ExpectedConditions.visibilityOfElementLocated(validationPopup)
        );

        pause();

        String title = popup.findElement(popupTitle).getText();
        String message = popup.findElement(popupMessage).getText();

        System.out.println("Popup title: " + title);
        System.out.println("Popup message: " + message);

        return title.equals("Bildiriş")
                && message.equals("Ən azı bir sual seçməlisiniz");
    }

    // Close success or validation popup
    public void closePopup() {
        if (!driver.findElements(popupCloseButton).isEmpty()) {

            WebElement closeButton = wait.until(
                    ExpectedConditions.elementToBeClickable(popupCloseButton)
            );

            pause();
            closeButton.click();

            wait.until(
                    ExpectedConditions.invisibilityOfElementLocated(
                            By.cssSelector(".parabola-popup__overlay")
                    )
            );

            pause();

            System.out.println("Popup closed successfully.");
        }
    }

    // Close Create Exam modal
    public void closeCreateExamModal() {
        if (!driver.findElements(createExamModal).isEmpty()) {

            WebElement modal = driver.findElement(createExamModal);

            if (modal.isDisplayed()) {

                WebElement closeButton = wait.until(
                        ExpectedConditions.elementToBeClickable(closeModalButton)
                );

                closeButton.click();

                wait.until(
                        ExpectedConditions.invisibilityOfElementLocated(createExamModal)
                );

                pause();

                System.out.println("Create Exam modal closed successfully.");
            }
        }
    }
}
