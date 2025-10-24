package com.agai.examgen.controller;

import com.agai.examgen.dto.request.CreateQuestionRequest;
import com.agai.examgen.dto.response.ApiResponse;
import com.agai.examgen.entity.*;
import com.agai.examgen.repository.*;
import com.agai.examgen.security.UserDetailsServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/question-management")
@RequiredArgsConstructor
@Tag(name = "Question Management", description = "Create and manage questions with options")
public class QuestionManagementController {

    private final QuestionRepository questionRepository;
    private final LessonRepository lessonRepository;
    private final LearningObjectiveRepository learningObjectiveRepository;
    private final UserDetailsServiceImpl userDetailsService;

    @Operation(summary = "Create Question", description = "Create a new question with options")
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<Question>> createQuestion(
            @Valid @RequestBody CreateQuestionRequest request,
            Authentication authentication) {

        System.out.println("=== CREATE QUESTION API CALLED ===");
        System.out.println("Authentication: " + (authentication != null ? authentication.getName() : "null"));
        System.out.println("Is Authenticated: " + (authentication != null ? authentication.isAuthenticated() : "false"));
        System.out.println("Authorities: " + (authentication != null ? authentication.getAuthorities() : "none"));

        Teacher teacher = userDetailsService.getCurrentTeacher(authentication);
        System.out.println("Teacher found: " + teacher.getUsername());

        // Get lesson
        Lesson lesson = lessonRepository.findById(request.getLessonId())
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        // Create question
        Question question = new Question();
        question.setQuestionText(request.getQuestionText());
        question.setQuestionType(request.getQuestionType());
        question.setLevel(request.getLevel());
        question.setLesson(lesson);
        question.setCorrectAnswer(request.getCorrectAnswer());
        question.setExplanation(request.getExplanation());
        question.setCreatedBy(teacher);
        question.setUsageCount(0);

        // Create options if MULTIPLE_CHOICE
        if (request.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
            Options options = new Options();
            options.setOptionA(request.getOptionA());
            options.setOptionB(request.getOptionB());
            options.setOptionC(request.getOptionC());
            options.setOptionD(request.getOptionD());
            options.setQuestion(question);
            question.setOptions(options);
        }

        // Add learning objectives
        if (request.getLearningObjectiveIds() != null && !request.getLearningObjectiveIds().isEmpty()) {
            List<LearningObjective> objectives = learningObjectiveRepository.findAllById(request.getLearningObjectiveIds());
            question.setLearningObjectives(objectives);
        }

        // Save question
        Question savedQuestion = questionRepository.save(question);

        return ResponseEntity.ok(new ApiResponse<>("success", "Question created successfully", savedQuestion));
    }

    @Operation(summary = "Get All Questions", description = "Get all questions with options")
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<Question>>> getAllQuestions() {
        List<Question> questions = questionRepository.findAll();
        return ResponseEntity.ok(new ApiResponse<>("success", "Questions retrieved successfully", questions));
    }

    @Operation(summary = "Get Question Details", description = "Get question details with options by ID")
    @GetMapping("/details/{id}")
    public ResponseEntity<ApiResponse<Question>> getQuestionDetails(@PathVariable Long id) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));
        return ResponseEntity.ok(new ApiResponse<>("success", "Question retrieved successfully", question));
    }

    @Operation(summary = "Delete Question", description = "Delete a question by ID")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteQuestion(@PathVariable Long id) {
        questionRepository.deleteById(id);
        return ResponseEntity.ok(new ApiResponse<>("success", "Question deleted successfully", null));
    }
}
