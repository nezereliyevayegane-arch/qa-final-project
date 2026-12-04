package     ui;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ExamEditPage {

    private WebDriver driver;
    private WebDriverWait wait;

    private static final By TABLE_ROWS =
            By.cssSelector("table tbody tr");

    private static final By NEXT_PAGE_BUTTON =
            By.xpath("//div[contains(@class,'results-pagination')]//button[contains(@class,'results-pagination-btn') and contains(normalize-space(),'Növbəti')]");

    private static final By PREVIOUS_PAGE_BUTTON =
            By.xpath("//div[contains(@class,'results-pagination')]//button[contains(@class,'results-pagination-btn') and contains(normalize-space(),'Əvvəlki')]");

    private static final By POPUP_OVERLAY =
            By.cssSelector(".parabola-popup__overlay");

    public ExamEditPage(WebDriver driver) {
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

    // =====================================================
    // COMMON / PAGINATION METHODS
    // =====================================================

    /*
     * Cari səhifədən birinci səhifəyə qayıdır:
     * "Əvvəlki" düyməsi deaktiv olana qədər kliklənir.
     */
    private void goToFirstPage() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(TABLE_ROWS));

        int safetyCounter = 0;
        while (isPreviousPageAvailable() && safetyCounter < 50) {
            clickPreviousPage();
            safetyCounter++;
        }

        if (safetyCounter >= 50) {
            throw new RuntimeException("Pagination birinci səhifəyə qayıtmadı!");
        }
    }

    private boolean isButtonEnabled(By locator) {
        List<WebElement> buttons = driver.findElements(locator);
        if (buttons.isEmpty()) return false;

        WebElement button = buttons.get(0);
        if (!button.isDisplayed() || !button.isEnabled()) return false;

        String disabled = button.getAttribute("disabled");
        String ariaDisabled = button.getAttribute("aria-disabled");
        String className = button.getAttribute("class");

        return disabled == null
                && !"true".equalsIgnoreCase(ariaDisabled)
                && (className == null || !className.toLowerCase().contains("disabled"));
    }

    private boolean isNextPageAvailable() {
        return isButtonEnabled(NEXT_PAGE_BUTTON);
    }

    private boolean isPreviousPageAvailable() {
        return isButtonEnabled(PREVIOUS_PAGE_BUTTON);
    }

    private String getFirstRowText() {
        List<WebElement> rows = driver.findElements(TABLE_ROWS);
        return rows.isEmpty() ? "" : rows.get(0).getText().trim();
    }

    private void clickPaginationButton(By locator) {
        String oldFirstRowText = getFirstRowText();

        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(locator));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", button
        );
        button.click();

        wait.until(currentDriver -> {
            String newFirstRowText = getFirstRowText();
            return !newFirstRowText.isEmpty() && !newFirstRowText.equals(oldFirstRowText);
        });
    }

    private void clickNextPage() {
        if (isNextPageAvailable()) clickPaginationButton(NEXT_PAGE_BUTTON);
    }

    private void clickPreviousPage() {
        if (isPreviousPageAvailable()) clickPaginationButton(PREVIOUS_PAGE_BUTTON);
    }

    /*
     * İmtahanı bütün pagination səhifələrində axtarır.
     * Tapıldıqda həmin səhifədə qalır.
     */
    private WebElement findExamRowAcrossPages(int examId) {
        goToFirstPage();
        int safetyCounter = 0;

        while (true) {
            List<WebElement> rows = driver.findElements(TABLE_ROWS);

            for (WebElement row : rows) {
                try {
                    List<WebElement> cells = row.findElements(By.tagName("td"));
                    // 1-ci sütun checkbox, 2-ci sütun Exam ID-dir.
                    if (cells.size() >= 2
                            && cells.get(1).getText().trim().equals(String.valueOf(examId))) {
                        return row;
                    }
                } catch (StaleElementReferenceException ignored) {
                    break;
                }
            }

            if (!isNextPageAvailable() || safetyCounter++ >= 50) break;
            clickNextPage();
        }

        throw new RuntimeException(
                "Exam ID " + examId + " heç bir pagination səhifəsində tapılmadı!"
        );
    }

    private List<Integer> getAllExamIdsAcrossPages() {
        goToFirstPage();
        List<Integer> allIds = new ArrayList<>();
        int safetyCounter = 0;

        while (true) {
            List<WebElement> rows = driver.findElements(TABLE_ROWS);

            for (WebElement row : rows) {
                try {
                    List<WebElement> cells = row.findElements(By.tagName("td"));
                    if (cells.size() >= 2) {
                        String id = cells.get(1).getText().trim();
                        try {
                            int examId = Integer.parseInt(id);
                            if (!allIds.contains(examId)) allIds.add(examId);
                        } catch (NumberFormatException ignored) {
                            // ID olmayan sətir nəzərə alınmır.
                        }
                    }
                } catch (StaleElementReferenceException ignored) {
                    // DOM yenilənərsə sətir ötürülür.
                }
            }

            if (!isNextPageAvailable() || safetyCounter++ >= 50) break;
            clickNextPage();
        }
        return allIds;
    }

    public List<Integer> getAllExamIds() {
        return getAllExamIdsAcrossPages();
    }

    private void waitForPopupOverlayToClose() {
        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        POPUP_OVERLAY
                )
        );
    }

    // =====================================================
    // EXAM INFORMATION
    // =====================================================

    private WebElement examRow(int examId) {
        return findExamRowAcrossPages(examId);
    }

    public String getExamStatus(int examId) {
        return examRow(examId)
                .findElement(By.cssSelector(".exam-status-cell"))
                .getText().trim();
    }

    public String getExamName(int examId) {
        return examRow(examId)
                .findElement(By.xpath("./td[3]"))
                .getText().trim();
    }

    public String getExamDuration(int examId) {
        return examRow(examId)
                .findElement(By.xpath("./td[4]"))
                .getText().trim();
    }

    /*
     * Klonlamadan əvvəlki ID siyahısı ilə müqayisə edərək
     * yeni yaranmış imtahanın ID-sini tapır.
     */
    public int getNewExamId(List<Integer> previousExamIds) {
        List<Integer> currentIds = getAllExamIdsAcrossPages();
        for (Integer id : currentIds) {
            if (!previousExamIds.contains(id)) return id;
        }
        throw new RuntimeException("Klonlanmış yeni imtahan ID-si tapılmadı!");
    }

    // Əvvəlki çağırışlarla uyğunluq üçün saxlanılıb.
    public int getNewExamId(int oldExamId) {
        List<Integer> ids = getAllExamIdsAcrossPages();
        int candidate = -1;
        for (Integer id : ids) {
            if (id != oldExamId && id > candidate) candidate = id;
        }
        if (candidate == -1) throw new RuntimeException("New exam ID was not found!");
        return candidate;
    }

    public boolean isExamPresent(int examId) {

        try {
            findExamRowAcrossPages(examId);
            return true;

        } catch (RuntimeException e) {
            return false;
        }
    }
    // =====================================================
    // TC-88 / TC-89: CLONE EXAM
    // =====================================================

    public void clickCloneButton(int examId) {

        waitForPopupOverlayToClose();

        WebElement cloneButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        examRow(examId).findElement(
                                By.xpath(
                                        ".//button[@aria-label='Klonla (yeni sessiya)']"
                                )
                        )
                )
        );

        cloneButton.click();
        pause();
    }

    private By cloneModal() {
        return By.cssSelector(
                "div[role='dialog'][aria-labelledby='clone-exam-title']"
        );
    }

    public boolean isCloneModalDisplayed() {
        try {
            return wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            cloneModal()
                    )
            ).isDisplayed();

        } catch (Exception e) {
            return false;
        }
    }

    public String getCloneExamName() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath(
                                "//div[@role='dialog']//p[contains(@class,'_summary_')]"
                        )
                )
        ).getText().trim();
    }

    public void enterCloneExamDate(String date) {

        WebElement dateInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("clone-exam-scheduled-at")
                )
        );

        JavascriptExecutor js =
                (JavascriptExecutor) driver;

        js.executeScript(
                "const input = arguments[0];" +
                        "const setter = Object.getOwnPropertyDescriptor(" +
                        "HTMLInputElement.prototype, 'value').set;" +
                        "setter.call(input, arguments[1]);" +
                        "input.dispatchEvent(new Event('input', { bubbles: true }));" +
                        "input.dispatchEvent(new Event('change', { bubbles: true }));",
                dateInput,
                date
        );

        String actualDate =
                dateInput.getAttribute("value");

        System.out.println("Expected clone date: " + date);
        System.out.println("Actual clone date: " + actualDate);

        if (!date.equals(actualDate)) {
            throw new AssertionError(
                    "Clone date was not entered correctly!"
            );
        }

        pause();
    }

    public void clickCloneSubmitButton() {

        WebElement submitButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "div[role='dialog'] button[type='submit']"
                        )
                )
        );

        submitButton.click();
        pause();
    }

    public boolean isExamClonedSuccessfully() {
        try {
            WebElement popup = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector(
                                    ".parabola-popup__modal[data-tone='success']"
                            )
                    )
            );

            String title = popup.findElement(
                    By.id("parabola-popup-title")
            ).getText().trim();

            String message = popup.findElement(
                    By.cssSelector(".parabola-popup__message-text")
            ).getText().trim();

            System.out.println("Popup title: " + title);
            System.out.println("Popup message: " + message);

            return title.equals("Uğurlu")
                    && message.equals("İmtahan klonlandı");

        } catch (Exception e) {
            return false;
        }
    }

    public void closeCloneSuccessPopup() {

        WebElement closeButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                ".parabola-popup__modal .ds-btn-primary"
                        )
                )
        );

        closeButton.click();
        waitForPopupOverlayToClose();
        pause();
    }

    // =====================================================
    // TC-91: EDIT EXAM
    // =====================================================

    public void clickEditButton(int examId) {

        waitForPopupOverlayToClose();

        WebElement editButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        examRow(examId).findElement(
                                By.cssSelector(
                                        "button[aria-label='Redaktə']"
                                )
                        )
                )
        );

        editButton.click();
        pause();
    }

    public String getEditExamTitle() {

        WebElement titleInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath(
                                "//div[contains(@class,'form-group')]/label[contains(text(),'Başlıq')]/following-sibling::input"
                        )
                )
        );

        return titleInput.getAttribute("value");
    }

    public void changeExamTitle(String newTitle) {

        WebElement titleInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath(
                                "//div[contains(@class,'form-group')]/label[contains(text(),'Başlıq')]/following-sibling::input"
                        )
                )
        );

        titleInput.clear();
        titleInput.sendKeys(newTitle);
        pause();
    }

    public void clickUpdateButton() {

        WebElement updateButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath(
                                "//button[@type='submit' and normalize-space()='Yenilə']"
                        )
                )
        );

        updateButton.click();
        pause();
    }

    public boolean isExamUpdatedSuccessfully() {
        try {
            WebElement popup = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector(
                                    ".parabola-popup__modal[data-tone='success']"
                            )
                    )
            );

            String title = popup.findElement(
                    By.id("parabola-popup-title")
            ).getText().trim();

            String message = popup.findElement(
                    By.cssSelector(".parabola-popup__message-text")
            ).getText().trim();

            System.out.println("Popup title: " + title);
            System.out.println("Popup message: " + message);

            return title.equals("Uğurlu")
                    && message.equals("İmtahan uğurla yeniləndi!");

        } catch (Exception e) {
            return false;
        }
    }

    public void closeUpdateSuccessPopup() {

        WebElement closeButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                ".parabola-popup__modal .ds-btn-primary"
                        )
                )
        );

        closeButton.click();
        waitForPopupOverlayToClose();
        pause();
    }
    // =====================================================
    // TC-90: VIEW EXAM
    // =====================================================

    public void clickViewButton(int examId) {

        waitForPopupOverlayToClose();

        WebElement viewButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        examRow(examId).findElement(
                                By.cssSelector(
                                        "button[aria-label='Baxış (iştirakçı görünüşü)']"
                                )
                        )
                )
        );

        viewButton.click();
        pause();
    }

    public boolean isPreviewLockCardDisplayed() {
        try {
            return wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector(".quiz-lock-card")
                    )
            ).isDisplayed();

        } catch (Exception e) {
            return false;
        }
    }

    public void clickFullscreenPreviewButton() {

        WebElement fullscreenButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath(
                                "//div[contains(@class,'quiz-lock-card')]//button[normalize-space()='Tam ekranda bax']"
                        )
                )
        );

        fullscreenButton.click();
        pause();
    }

    public boolean isExamPreviewDisplayed() {
        try {
            return wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector(
                                    ".quiz-page[role='dialog'][aria-modal='true']"
                            )
                    )
            ).isDisplayed();

        } catch (Exception e) {
            return false;
        }
    }

    public String getPreviewExamTitle() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".quiz-header .title")
                )
        ).getText().trim();
    }

    public String getPreviewExamDuration() {

        String duration = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("._durationHint_o3l1x_67")
                )
        ).getText().trim();

        return duration.replace("Müddət:", "").trim();
    }

    public void clickFinishPreviewButton() {

        By finishButtonLocator = By.xpath(
                "//button[contains(@class,'question-nav-finish-btn') " +
                        "and normalize-space()='Baxışı bitir']"
        );

        WebElement finishButton = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        finishButtonLocator
                )
        );

        wait.until(
                ExpectedConditions.visibilityOf(finishButton)
        );

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});",
                finishButton
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        finishButtonLocator
                )
        ).click();

        pause();
    }

    // =====================================================
    // TC-92 / TC-93: SINGLE DELETE
    // =====================================================

    private final By deleteConfirmationPopup =
            By.cssSelector(
                    ".parabola-popup__modal[data-variant='confirm']"
            );

    private final By deleteConfirmationMessage =
            By.cssSelector(
                    ".parabola-popup__confirm-message"
            );

    private final By deleteCancelButton =
            By.cssSelector(
                    ".parabola-popup__btn-secondary"
            );

    private final By deleteConfirmButton =
            By.cssSelector(
                    ".parabola-popup__confirm-ok"
            );

    public void clickDeleteButton(int examId) {

        waitForPopupOverlayToClose();

        WebElement deleteButton = examRow(examId).findElement(
                By.cssSelector("button[aria-label='Sil']")
        );

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});",
                deleteButton
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        deleteButton
                )
        ).click();

        pause();
    }

    public boolean isDeleteConfirmationDisplayed() {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        deleteConfirmationPopup
                )
        ).isDisplayed();
    }

    public String getDeleteConfirmationMessage() {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        deleteConfirmationMessage
                )
        ).getText().trim();
    }

    public void clickDeleteCancelButton() {

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        deleteCancelButton
                )
        ).click();

        waitForPopupOverlayToClose();
        pause();
    }

    public boolean isDeleteConfirmationClosed() {

        return wait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        deleteConfirmationPopup
                )
        );
    }

    public void clickDeleteConfirmButton() {

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        deleteConfirmButton
                )
        ).click();

        pause();
    }

    // =====================================================
    // DELETE SUCCESS / PERMISSION POPUP
    // =====================================================

    /*
     * Silinmə uğurlu olduqda success popup-u yoxlayır.
     * Mesajın dəqiq mətni fərqli ola biləcəyi üçün
     * "Uğurlu" və silinmə ilə bağlı mesaj axtarılır.
     */
    public boolean isExamDeletedSuccessfully() {

        try {
            WebElement popup = new WebDriverWait(
                    driver,
                    Duration.ofSeconds(5)
            ).until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector(
                                    ".parabola-popup__modal[data-tone='success']"
                            )
                    )
            );

            String title = popup.findElement(
                    By.id("parabola-popup-title")
            ).getText().trim();

            String message = popup.findElement(
                    By.cssSelector(".parabola-popup__message-text")
            ).getText().trim();

            System.out.println("Delete popup title: " + title);
            System.out.println("Delete popup message: " + message);

            String normalizedMessage =
                    message.toLowerCase();

            return title.equals("Uğurlu")
                    && normalizedMessage.contains("imtahan")
                    && normalizedMessage.contains("sil");

        } catch (Exception e) {
            return false;
        }
    }

    public boolean isPermissionErrorPopupDisplayed() {

        try {
            return new WebDriverWait(
                    driver,
                    Duration.ofSeconds(5)
            ).until(currentDriver -> {

                List<WebElement> popups =
                        currentDriver.findElements(
                                By.cssSelector(
                                        ".parabola-popup__modal"
                                )
                        );

                for (WebElement popup : popups) {

                    if (popup.isDisplayed()
                            && !popup.findElements(
                            By.xpath(
                                    ".//button[normalize-space()='Bağla']"
                            )
                    ).isEmpty()) {

                        return true;
                    }
                }

                return false;
            });

        } catch (Exception e) {
            return false;
        }
    }

    /*
     * Permission popup-un eyni Bağla düyməsi
     * single delete və bulk delete üçün istifadə olunur.
     */
    public void closePermissionErrorPopup() {

        WebElement popup = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath(
                                "//div[contains(@class,'parabola-popup__modal')]" +
                                        "[.//button[normalize-space()='Bağla']]"
                        )
                )
        );

        WebElement closeButton = popup.findElement(
                By.xpath(
                        ".//button[normalize-space()='Bağla']"
                )
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        closeButton
                )
        ).click();

        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        POPUP_OVERLAY
                )
        );

        pause();
    }

    // =====================================================
    // TC-105: MULTIPLE DELETE
    // =====================================================

    public List<Integer> getFirstThreeExamIds() {

        waitForPopupOverlayToClose();
        goToFirstPage();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        TABLE_ROWS
                )
        );

        List<WebElement> rows =
                driver.findElements(TABLE_ROWS);

        if (rows.size() < 3) {
            throw new RuntimeException(
                    "Siyahıda 3 imtahan mövcud deyil!"
            );
        }

        List<Integer> examIds = new ArrayList<>();

        for (int i = 0; i < 3; i++) {

            String id = rows.get(i)
                    .findElement(
                            By.cssSelector("td:nth-child(2)")
                    )
                    .getText()
                    .trim();

            examIds.add(Integer.parseInt(id));
        }

        return examIds;
    }

    public void selectFirstThreeExams() {

        waitForPopupOverlayToClose();
        goToFirstPage();

        for (int i = 0; i < 3; i++) {

            // Hər seçimdən sonra DOM yenilənə bilər.
            List<WebElement> rows =
                    driver.findElements(TABLE_ROWS);

            if (rows.size() < 3) {
                throw new RuntimeException(
                        "Siyahıda 3 imtahan mövcud deyil!"
                );
            }

            WebElement checkbox = rows.get(i).findElement(
                    By.cssSelector(
                            "td input[type='checkbox']"
                    )
            );

            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block:'center'});",
                    checkbox
            );

            if (!checkbox.isSelected()) {

                wait.until(
                        ExpectedConditions.elementToBeClickable(
                                checkbox
                        )
                ).click();
            }

            pause();
        }
    }

    public String getDeleteSelectedButtonText() {

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(
                                "button.ds-btn-danger-soft"
                        )
                )
        ).getText().trim();
    }

    public void clickDeleteSelectedButton() {

        WebElement button = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "button.ds-btn-danger-soft"
                        )
                )
        );

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});",
                button
        );

        button.click();
        pause();
    }
}