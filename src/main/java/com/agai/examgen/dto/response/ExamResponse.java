package com.agai.examgen.dto.response;

import com.agai.examgen.entity.Exam;

public class ExamResponse {
    
    private Long examId;
    private String examTitle;
    private String message;
    private Exam exam;

    public ExamResponse() {
    }

    public ExamResponse(Long examId, String examTitle, String message) {
        this.examId = examId;
        this.examTitle = examTitle;
        this.message = message;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public void setExamTitle(String examTitle) {
        this.examTitle = examTitle;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Exam getExam() {
        return exam;
    }

    public void setExam(Exam exam) {
        this.exam = exam;
    }
}

