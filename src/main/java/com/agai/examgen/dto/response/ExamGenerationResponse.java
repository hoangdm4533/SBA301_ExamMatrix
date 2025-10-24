package com.agai.examgen.dto.response;

import com.agai.examgen.entity.Exam;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExamGenerationResponse {

    private Long examId;
    private String title;
    private String description;
    private String subjectName;
    private String gradeName;
    private String lessonTitle;
    private String generatedContent;
    private String answerKey;
    private String matrixContent;
    private String specificationContent;
    private Integer totalQuestions;
    private Exam.ExamFormat format;
    private Integer duration;
    private LocalDateTime createdAt;
    private String createdByName;
    private Boolean savedToQuestionBank;
    private List<QuestionDto> questions; // Add this field to show individual questions

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuestionDto {
        private Integer questionNumber;
        private String questionText;
        private String questionType;
        private List<String> options;
        private String correctAnswer;
        private String explanation;
        private String difficultyLevel;
    }
}