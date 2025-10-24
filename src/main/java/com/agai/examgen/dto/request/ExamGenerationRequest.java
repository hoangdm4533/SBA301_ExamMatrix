package com.agai.examgen.dto.request;

import com.agai.examgen.entity.Exam;
import com.agai.examgen.entity.Level;
import com.agai.examgen.entity.QuestionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request object for generating a new exam")
public class ExamGenerationRequest {

    @Schema(description = "Title of the exam", example = "Đề kiểm tra 15 phút - Hàm số bậc nhất")
    @NotBlank(message = "Exam title is required")
    private String examTitle;

    @Schema(description = "Subject ID", example = "1")
    @NotNull(message = "Subject ID is required")
    private Long subjectId;

    @Schema(description = "Grade ID", example = "1")
    @NotNull(message = "Grade ID is required")
    private Long gradeId;

    @Schema(description = "Lesson ID", example = "2")
    @NotNull(message = "Lesson ID is required")
    private Long lessonId;

    @Schema(description = "Number of questions to generate", example = "5", minimum = "1", maximum = "50")
    @NotNull(message = "Number of questions is required")
    @Min(value = 1, message = "Number of questions must be at least 1")
    @Max(value = 50, message = "Number of questions cannot exceed 50")
    private Integer numberOfQuestions;

    @Schema(description = "Difficulty level", example = "THONG_HIEU")
    @NotNull(message = "Difficulty level is required")
    private Level difficultyLevel;

    @Schema(description = "Type of questions", example = "MULTIPLE_CHOICE")
    @NotNull(message = "Question type is required")
    private QuestionType questionType;

    @Schema(description = "List of learning objective IDs", example = "[1, 2, 3]")
    private List<Long> learningObjectiveIds;

    @Schema(description = "List of web links for reference", example = "[\"https://example.com\"]")
    private List<String> webLinks;

    @Schema(description = "List of knowledge source IDs", example = "[1, 2]")
    private List<Long> knowledgeSourceIds;

    @Schema(description = "Format for mathematical expressions", example = "NORMAL")
    private Exam.ExamFormat format = Exam.ExamFormat.NORMAL;

    @Schema(description = "Include explanations for answers", example = "false")
    private Boolean includeExplanations = false;

    @Schema(description = "Save generated questions to question bank", example = "true")
    private Boolean saveToQuestionBank = true;

    @Schema(description = "Exam duration in minutes", example = "45")
    private Integer duration;

    @Schema(description = "Additional description for the exam")
    private String description;
}