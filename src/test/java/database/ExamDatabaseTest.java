package database;

import dao.ExamDAO;
import entity.Exam;

import org.testng.Assert;
import org.testng.annotations.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.sql.SQLException;

public class ExamDatabaseTest {

    @Test
    public void verifyExamCanBeRetrievedFromDatabase()
            throws SQLException {

        ExamDAO examDAO = new ExamDAO();

        // Database-də mövcud olan imtahan ID-si
        long examId = 86;

        Exam exam = examDAO.getExamById(examId);

        Assert.assertNotNull(exam, "Exam was not found!");
        Assert.assertEquals(exam.getId().longValue(), examId);

        Assert.assertNotNull(exam.getTitle());
        Assert.assertNotNull(exam.getExamCode());
        Assert.assertNotNull(exam.getExamType());
        Assert.assertTrue(exam.getDurationMinutes() > 0);
        Assert.assertTrue(exam.getTotalMarks() > 0);

        System.out.println("Exam ID: " + exam.getId());
        System.out.println("Exam Title: " + exam.getTitle());
        System.out.println("Exam Type: " + exam.getExamType());
        System.out.println("Duration: " + exam.getDurationMinutes());
        System.out.println("Active: " + exam.getActive());

        System.out.println(
                "Database SELECT test PASSED!"
        );
    }

    @Test
    public void verifyNonExistingExamReturnsNull() throws SQLException {

        ExamDAO examDAO = new ExamDAO();

        long nonExistingExamId = 999999999L;

        Exam exam = examDAO.getExamById(nonExistingExamId);

        Assert.assertNull(exam,
                "Expected null for non-existing exam ID!");

        System.out.println("Non-existing Exam ID: " + nonExistingExamId);
        System.out.println("DB-03 READ NEGATIVE TEST PASSED!");
    }

    @Test
    public void verifyExamCanBeCreatedInDatabase() throws SQLException {

        Exam exam = new Exam();

        exam.setActive(true);
        exam.setCalculatorEnabled(false);
        exam.setCreatedAt(LocalDateTime.now());
        exam.setDefaultPenaltyPerWrong(null);
        exam.setDescription("Database automation test exam");
        exam.setDurationMinutes(60);

        String examCode = "AUTO" + System.currentTimeMillis();
        exam.setExamCode(examCode);

        exam.setExamType("GENERAL");
        exam.setPrice(BigDecimal.ZERO);
        exam.setScheduledAt(null);
        exam.setTitle("DB Automation Test Exam");
        exam.setTotalMarks(100);
        exam.setUseDefaultPenaltyPerSubject(false);
        exam.setWrongAnswerPenaltyEnabled(false);
        exam.setCreatedBy(null);

        ExamDAO examDAO = new ExamDAO();

        // Create exam
        long generatedExamId = examDAO.insertExam(exam);

        // Retrieve created exam
        Exam savedExam = examDAO.getExamById(generatedExamId);

        // Verify database record
        Assert.assertNotNull(savedExam);
        Assert.assertEquals(savedExam.getId().longValue(), generatedExamId);
        Assert.assertEquals(savedExam.getTitle(), exam.getTitle());
        Assert.assertEquals(savedExam.getExamCode(), examCode);

        System.out.println("Created Exam ID: " + generatedExamId);
        System.out.println("Exam Title: " + savedExam.getTitle());
        System.out.println("Exam Code: " + savedExam.getExamCode());

        System.out.println("DB-01 CREATE TEST PASSED!");
    }


    @Test
    public void verifyExamCanBeUpdatedInDatabase() throws SQLException {

        ExamDAO examDAO = new ExamDAO();

        // DB-01 testində yaradılmış imtahan
        long examId = 125;

        // Mövcud imtahanı əldə et
        Exam exam = examDAO.getExamById(examId);

        Assert.assertNotNull(exam, "Exam was not found!");

        // İmtahan məlumatlarını dəyiş
        exam.setTitle("DB Automation Test Exam - Updated");
        exam.setDescription("Updated by DB automation test");
        exam.setDurationMinutes(90);

        // Database-də yenilə
        int rowsUpdated = examDAO.updateExam(exam);

        Assert.assertEquals(rowsUpdated, 1,
                "Exam was not updated!");

        // Yenilənmiş məlumatları yenidən əldə et
        Exam updatedExam = examDAO.getExamById(examId);

        Assert.assertNotNull(updatedExam);
        Assert.assertEquals(updatedExam.getTitle(), exam.getTitle());
        Assert.assertEquals(updatedExam.getDescription(), exam.getDescription());
        Assert.assertEquals(updatedExam.getDurationMinutes().intValue(), 90);

        System.out.println("Updated Exam ID: " + updatedExam.getId());
        System.out.println("Updated Title: " + updatedExam.getTitle());
        System.out.println("Updated Duration: " + updatedExam.getDurationMinutes());

        System.out.println("DB-02 UPDATE TEST PASSED!");
    }

}