package com.agai.examgen.dto.response;

import com.agai.examgen.entity.Level;
import com.agai.examgen.entity.QuestionType;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestionBankResponse {

    private Long id;
    private String questionText;
    private QuestionType questionType;
    private Level level;
    private String correctAnswer;
    private String explanation;
    private Long lessonId;
    private String lessonTitle;
    private Long subjectId;
    private String subjectName;
    private Long gradeId;
    private String gradeName;
    private List<LearningObjectiveResponse> learningObjectives;
    private List<OptionResponse> options;
    private Integer usageCount;
    private Double difficultyScore;
    private LocalDateTime createdAt;
    private String createdByName;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OptionResponse {
        private String optionA;
        private String optionB;
        private String optionC;
        private String optionD;
    }
}