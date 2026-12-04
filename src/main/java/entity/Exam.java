package entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Exam {

    private Long id;
    private Boolean active;
    private Boolean calculatorEnabled;
    private LocalDateTime createdAt;
    private BigDecimal defaultPenaltyPerWrong;
    private String description;
    private Integer durationMinutes;
    private String examCode;
    private String examType;
    private BigDecimal price;
    private LocalDateTime scheduledAt;
    private String title;
    private Integer totalMarks;
    private Boolean useDefaultPenaltyPerSubject;
    private Boolean wrongAnswerPenaltyEnabled;
    private Long createdBy;

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Boolean getCalculatorEnabled() {
        return calculatorEnabled;
    }

    public void setCalculatorEnabled(Boolean calculatorEnabled) {
        this.calculatorEnabled = calculatorEnabled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public BigDecimal getDefaultPenaltyPerWrong() {
        return defaultPenaltyPerWrong;
    }

    public void setDefaultPenaltyPerWrong(BigDecimal defaultPenaltyPerWrong) {
        this.defaultPenaltyPerWrong = defaultPenaltyPerWrong;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getExamCode() {
        return examCode;
    }

    public void setExamCode(String examCode) {
        this.examCode = examCode;
    }

    public String getExamType() {
        return examType;
    }

    public void setExamType(String examType) {
        this.examType = examType;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(Integer totalMarks) {
        this.totalMarks = totalMarks;
    }

    public Boolean getUseDefaultPenaltyPerSubject() {
        return useDefaultPenaltyPerSubject;
    }

    public void setUseDefaultPenaltyPerSubject(Boolean useDefaultPenaltyPerSubject) {
        this.useDefaultPenaltyPerSubject = useDefaultPenaltyPerSubject;
    }

    public Boolean getWrongAnswerPenaltyEnabled() {
        return wrongAnswerPenaltyEnabled;
    }

    public void setWrongAnswerPenaltyEnabled(Boolean wrongAnswerPenaltyEnabled) {
        this.wrongAnswerPenaltyEnabled = wrongAnswerPenaltyEnabled;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }
}