package com.agai.examgen.dto.request;

import java.util.Map;

public class ExamGenerateRequest {

    private Long subjectId;
    private Long gradeId;
    private String examTitle;
    private Integer duration;
    private Map<String, Integer> questionDistribution; // e.g., {"EASY": 5, "MEDIUM": 10, "HARD": 5}

    public ExamGenerateRequest() {
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public Long getGradeId() {
        return gradeId;
    }

    public void setGradeId(Long gradeId) {
        this.gradeId = gradeId;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public void setExamTitle(String examTitle) {
        this.examTitle = examTitle;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Map<String, Integer> getQuestionDistribution() {
        return questionDistribution;
    }

    public void setQuestionDistribution(Map<String, Integer> questionDistribution) {
        this.questionDistribution = questionDistribution;
    }
}

