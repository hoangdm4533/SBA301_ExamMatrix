package com.agai.examgen.dto.request;

import com.agai.examgen.entity.Level;
import com.agai.examgen.entity.QuestionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateQuestionRequest {

    @NotBlank(message = "Question text is required")
    private String questionText;

    @NotNull(message = "Question type is required")
    private QuestionType questionType;

    @NotNull(message = "Level is required")
    private Level level;

    @NotNull(message = "Lesson ID is required")
    private Long lessonId;

    // For MULTIPLE_CHOICE questions
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;

    @NotBlank(message = "Correct answer is required")
    private String correctAnswer;

    private String explanation;

    private List<Long> learningObjectiveIds;
}

