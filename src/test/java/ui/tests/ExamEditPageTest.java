package ui.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ui.BaseTest;
import ui.ExamEditPage;

import java.util.List;

public class ExamEditPageTest extends BaseTest {

    // =========================
    // TC-88: Aktiv imtahanın klonlanması
    // =========================

    @Test
    public void cloneActiveExamTest() {

        ExamEditPage examEditPage = new ExamEditPage(driver);

        int oldExamId = 76;
        List<Integer> previousExamIds = examEditPage.getAllExamIds();

        examEditPage.clickCloneButton(oldExamId);

        Assert.assertTrue(
                examEditPage.isCloneModalDisplayed(),
                "TC-88 FAILED: Clone modal was not displayed!"
        );

        examEditPage.enterCloneExamDate("2026-12-10T13:00");
        examEditPage.clickCloneSubmitButton();

        Assert.assertTrue(
                examEditPage.isExamClonedSuccessfully(),
                "TC-88 FAILED: Exam cloning was not successful!"
        );

        examEditPage.closeCloneSuccessPopup();

        int newExamId = examEditPage.getNewExamId(previousExamIds);

        Assert.assertNotEquals(
                newExamId,
                oldExamId,
                "TC-88 FAILED: New exam ID was not generated!"
        );

        Assert.assertEquals(
                examEditPage.getExamStatus(oldExamId),
                "Deaktiv",
                "TC-88 FAILED: Original exam should be deactivated!"
        );

        Assert.assertEquals(
                examEditPage.getExamStatus(newExamId),
                "Aktiv",
                "TC-88 FAILED: Cloned exam should be active!"
        );
    }

    // =========================
    // TC-89: Deaktiv imtahanın klonlanması
    // =========================

    @Test
    public void cloneDeactivatedExamTest() {

        ExamEditPage examEditPage = new ExamEditPage(driver);

        int oldExamId = 78;
        List<Integer> previousExamIds = examEditPage.getAllExamIds();

        examEditPage.clickCloneButton(oldExamId);

        Assert.assertTrue(
                examEditPage.isCloneModalDisplayed(),
                "TC-89 FAILED: Clone modal was not displayed!"
        );

        Assert.assertFalse(
                examEditPage.getCloneExamName().isEmpty(),
                "TC-89 FAILED: Clone exam name is empty!"
        );

        examEditPage.enterCloneExamDate("2026-12-10T13:00");
        examEditPage.clickCloneSubmitButton();

        Assert.assertTrue(
                examEditPage.isExamClonedSuccessfully(),
                "TC-89 FAILED: Exam cloning was not successful!"
        );

        examEditPage.closeCloneSuccessPopup();

        int newExamId = examEditPage.getNewExamId(previousExamIds);

        Assert.assertNotEquals(
                newExamId,
                oldExamId,
                "TC-89 FAILED: New exam ID was not generated!"
        );

        Assert.assertEquals(
                examEditPage.getExamStatus(oldExamId),
                "Deaktiv",
                "TC-89 FAILED: Original exam should remain deactivated!"
        );

        Assert.assertEquals(
                examEditPage.getExamStatus(newExamId),
                "Aktiv",
                "TC-89 FAILED: Cloned exam should be active!"
        );
    }

    // =========================
    // TC-91: İmtahan məlumatlarının redaktə edilməsi
    // =========================

    @Test
    public void editExamTitleTest() {

        ExamEditPage examEditPage = new ExamEditPage(driver);

        int examId = 87;
        String newTitle = "UI Test - Edited Exam";

        String oldTitle = examEditPage.getExamName(examId);

        System.out.println("Old Exam Title: " + oldTitle);

        examEditPage.clickEditButton(examId);

        Assert.assertEquals(
                examEditPage.getEditExamTitle(),
                oldTitle,
                "TC-91 FAILED: Existing exam title was not displayed correctly!"
        );

        examEditPage.changeExamTitle(newTitle);
        examEditPage.clickUpdateButton();

        Assert.assertTrue(
                examEditPage.isExamUpdatedSuccessfully(),
                "TC-91 FAILED: Exam was not updated successfully!"
        );

        examEditPage.closeUpdateSuccessPopup();

        Assert.assertEquals(
                examEditPage.getExamName(examId),
                newTitle,
                "TC-91 FAILED: Updated exam title was not displayed in Exam List!"
        );

        System.out.println(
                "Updated Exam Title: " +
                        examEditPage.getExamName(examId)
        );
    }

    // =========================
    // TC-90: İmtahan məlumatlarına baxış
    // =========================

    @Test
    public void viewExamDetailsTest() {

        ExamEditPage examEditPage = new ExamEditPage(driver);

        int examId = 86;

        // Siyahıdakı məlumatları götürürük.
        String expectedTitle =
                examEditPage.getExamName(examId);

        String expectedDuration =
                examEditPage.getExamDuration(examId);

        System.out.println("Exam ID: " + examId);
        System.out.println("Expected Title: " + expectedTitle);
        System.out.println("Expected Duration: " + expectedDuration);

        // View ikonuna klik edirik.
        examEditPage.clickViewButton(examId);

        Assert.assertTrue(
                examEditPage.isPreviewLockCardDisplayed(),
                "TC-90 FAILED: Preview lock card was not displayed!"
        );

        // Tam ekranda baxırıq.
        examEditPage.clickFullscreenPreviewButton();

        Assert.assertTrue(
                examEditPage.isExamPreviewDisplayed(),
                "TC-90 FAILED: Exam preview page was not displayed!"
        );

        // Başlıq və müddəti yoxlayırıq.
        String actualTitle =
                examEditPage.getPreviewExamTitle();

        String actualDuration =
                examEditPage.getPreviewExamDuration();

        System.out.println("Actual Title: " + actualTitle);
        System.out.println("Actual Duration: " + actualDuration);

        Assert.assertEquals(
                actualTitle,
                expectedTitle,
                "TC-90 FAILED: Exam title does not match!"
        );

        Assert.assertEquals(
                actualDuration,
                expectedDuration,
                "TC-90 FAILED: Exam duration does not match!"
        );

        // Baxışı bitiririk.
        examEditPage.clickFinishPreviewButton();
    }
    // =========================
    // TC-93: Silinmə təsdiq pəncərəsinin yoxlanılması
    // =========================

    @Test
    public void verifyDeleteConfirmationAndCancelTest() {

        ExamEditPage examEditPage = new ExamEditPage(driver);

        int examId = 81;

        // İmtahanın siyahıda olduğunu yoxlayırıq.
        Assert.assertTrue(
                examEditPage.isExamPresent(examId),
                "TC-93 FAILED: Exam was not found!"
        );

        // Sil düyməsinə klik edirik.
        examEditPage.clickDeleteButton(examId);

        Assert.assertTrue(
                examEditPage.isDeleteConfirmationDisplayed(),
                "TC-93 FAILED: Delete confirmation popup was not displayed!"
        );

        String expectedMessage =
                "Bu imtahanı silmək istədiyinizə əminsiniz? Bütün suallar və nəticələr də silinəcək.";

        Assert.assertEquals(
                examEditPage.getDeleteConfirmationMessage(),
                expectedMessage,
                "TC-93 FAILED: Confirmation message is incorrect!"
        );

        // Ləğv et düyməsinə klik edirik.
        examEditPage.clickDeleteCancelButton();

        Assert.assertTrue(
                examEditPage.isDeleteConfirmationClosed(),
                "TC-93 FAILED: Confirmation popup was not closed!"
        );

        // İmtahanın silinmədiyini yoxlayırıq.
        Assert.assertTrue(
                examEditPage.isExamPresent(examId),
                "TC-93 FAILED: Exam was deleted after cancellation!"
        );

        System.out.println(
                "TC-93 PASSED: Delete confirmation and cancel operation verified!"
        );
    }

    // =========================
    // TC-92: İmtahanın silinməsi
    // =========================

    @Test
    public void deleteExamTest() {

        ExamEditPage examEditPage = new ExamEditPage(driver);

        int examId = 81;

        // İmtahanın mövcudluğunu yoxlayırıq.
        Assert.assertTrue(
                examEditPage.isExamPresent(examId),
                "TC-92 FAILED: Exam was not found!"
        );

        // Sil düyməsinə klik edirik.
        examEditPage.clickDeleteButton(examId);

        Assert.assertTrue(
                examEditPage.isDeleteConfirmationDisplayed(),
                "TC-92 FAILED: Confirmation popup was not displayed!"
        );

        // Silinməni təsdiqləyirik.
        examEditPage.clickDeleteConfirmButton();

        // Əvvəlcə uğurlu silinmə popup-unu yoxlayırıq.
        boolean deletionSuccessful =
                examEditPage.isExamDeletedSuccessfully();

        // İcazə xətası çıxıbsa, popup-u bağlayırıq.
        boolean permissionError =
                examEditPage.isPermissionErrorPopupDisplayed();

        if (permissionError) {

            System.out.println(
                    "TC-92 BUG DETECTED: Application displayed 'İcazəniz yoxdur'!"
            );

            examEditPage.closePermissionErrorPopup();
        }

        // Expected Result uğurlu silinmədir.
        // İcazə xətası çıxdığı üçün bu assertion FAILED olacaq.
        Assert.assertTrue(
                deletionSuccessful,
                "TC-92 FAILED: Expected successful exam deletion popup, " +
                        "but application displayed a permission error!"
        );

        System.out.println(
                "TC-92 PASSED: Exam deleted successfully!"
        );
    }

    // =========================
    // TC-105: İmtahanların seçilərək silinməsi
    // =========================

    @Test
    public void deleteMultipleExamsTest() {

        ExamEditPage examEditPage = new ExamEditPage(driver);

        // İlk 3 imtahanın ID-lərini yadda saxlayırıq.
        List<Integer> selectedExamIds =
                examEditPage.getFirstThreeExamIds();

        Assert.assertEquals(
                selectedExamIds.size(),
                3,
                "TC-105 FAILED: Siyahıda 3 imtahan mövcud deyil!"
        );

        System.out.println(
                "Selected exam IDs: " + selectedExamIds
        );

        // İlk 3 imtahanı seçirik.
        examEditPage.selectFirstThreeExams();

        // Seçilmişləri sil düyməsini yoxlayırıq.
        String deleteButtonText =
                examEditPage.getDeleteSelectedButtonText();

        Assert.assertTrue(
                deleteButtonText.contains("Seçilmişləri Sil"),
                "TC-105 FAILED: Bulk delete button was not displayed!"
        );

        System.out.println(
                "Bulk delete button: " + deleteButtonText
        );

        // Seçilmişləri sil düyməsinə klik edirik.
        examEditPage.clickDeleteSelectedButton();

        // Təsdiq popup-unu yoxlayırıq.
        Assert.assertTrue(
                examEditPage.isDeleteConfirmationDisplayed(),
                "TC-105 FAILED: Confirmation popup was not displayed!"
        );

        // Silinməni təsdiqləyirik.
        examEditPage.clickDeleteConfirmButton();

        // Uğurlu silinmə popup-unu yoxlayırıq.
        boolean deletionSuccessful =
                examEditPage.isExamDeletedSuccessfully();

        // İcazə xətası çıxıbsa, popup-u bağlayırıq.
        boolean permissionError =
                examEditPage.isPermissionErrorPopupDisplayed();

        if (permissionError) {

            System.out.println(
                    "TC-105 BUG DETECTED: Application displayed 'İcazəniz yoxdur'!"
            );

            examEditPage.closePermissionErrorPopup();
        }

        // Expected Result: seçilmiş imtahanlar uğurla silinməlidir.
        // Permission error olduqda test FAILED olacaq.
        Assert.assertTrue(
                deletionSuccessful,
                "TC-105 FAILED: Expected successful bulk deletion popup, " +
                        "but application displayed a permission error!"
        );

        System.out.println(
                "TC-105 PASSED: Selected exams deleted successfully!"
        );
    }
}