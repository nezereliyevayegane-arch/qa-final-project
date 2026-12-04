
package ui.tests;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;
import ui.BaseTest;
import ui.ExamListPage;
import ui.ExamCreatePage;

public class ExamCreatePageTest extends BaseTest {

    private ExamCreatePage examCreatePage;

    // Runs after every test
    @AfterMethod(alwaysRun = true)
    public void cleanUp() {

        if (examCreatePage != null) {
            examCreatePage.closePopup();
            examCreatePage.closeCreateExamModal();
        }
    }

    // TC-167: Create General Exam
    @Test
    public void createGeneralExamTest() {

        ExamListPage examListPage = new ExamListPage(driver);

        examListPage.clickCreateExam();

        examCreatePage = new ExamCreatePage(driver);

        examCreatePage.enterExamTitle("UI Test - General Exam");
        examCreatePage.enterExamDuration("60");
        examCreatePage.enterTodayExamDate();

        examCreatePage.selectGeneralExamType();
        examCreatePage.selectQuestions(1, 2, 3);

        examCreatePage.clickCreateButton();

        Assert.assertTrue(
                examCreatePage.isExamCreatedSuccessfully(),
                "TC-167 FAILED: General exam was not created successfully!"
        );
    }

    // TC-189: Create Private Exam
    @Test
    public void createPrivateExamTest() {

        ExamListPage examListPage = new ExamListPage(driver);

        examListPage.clickCreateExam();

        examCreatePage = new ExamCreatePage(driver);

        examCreatePage.enterExamTitle("UI Test - Private Exam");
        examCreatePage.enterExamDuration("60");
        examCreatePage.enterTodayExamDate();

        examCreatePage.selectPrivateExamType();
        examCreatePage.selectStudent("f14893321@gmail.com");

        examCreatePage.selectQuestions(1, 2, 3);

        examCreatePage.clickCreateButton();

        Assert.assertTrue(
                examCreatePage.isExamCreatedSuccessfully(),
                "TC-189 FAILED: Private exam was not created successfully!"
        );
    }

    // TC-190: Create Group Exam
    @Test
    public void createGroupExamTest() {

        ExamListPage examListPage = new ExamListPage(driver);

        examListPage.clickCreateExam();

        examCreatePage = new ExamCreatePage(driver);

        examCreatePage.enterExamTitle("UI Test - Group Exam");
        examCreatePage.enterExamDuration("60");
        examCreatePage.enterTodayExamDate();

        examCreatePage.selectGroupExamType();
        examCreatePage.selectGroup("TEST GROUP 01");

        examCreatePage.selectQuestions(1, 2, 3);

        examCreatePage.clickCreateButton();

        Assert.assertTrue(
                examCreatePage.isExamCreatedSuccessfully(),
                "TC-190 FAILED: Group exam was not created successfully!"
        );
    }

    // TC-191: Create Exam Without Selecting Questions
    @Test
    public void createExamWithoutQuestionsTest() {

        ExamListPage examListPage = new ExamListPage(driver);

        examListPage.clickCreateExam();

        examCreatePage = new ExamCreatePage(driver);

        examCreatePage.enterExamTitle("QA sual validasiyası testi");
        examCreatePage.enterExamDuration("60");
        examCreatePage.enterTodayExamDate();

        examCreatePage.selectGeneralExamType();

        // No questions selected
        examCreatePage.clickCreateButton();

        Assert.assertTrue(
                examCreatePage.isQuestionValidationDisplayed(),
                "TC-191 FAILED: Question validation message was not displayed!"
        );
    }
}
