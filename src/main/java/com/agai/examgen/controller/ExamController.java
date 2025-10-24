package com.agai.examgen.controller;

import com.agai.examgen.dto.request.ExamGenerationRequest;
import com.agai.examgen.dto.response.ApiResponse;
import com.agai.examgen.dto.response.ExamGenerationResponse;
import com.agai.examgen.entity.Teacher;
import com.agai.examgen.service.ExamService;
import com.agai.examgen.security.UserDetailsServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
@Tag(name = "Exam Management", description = "AI-powered exam generation and management")
@SecurityRequirement(name = "Bearer Authentication")
public class ExamController {

    private final ExamService examService;
    private final UserDetailsServiceImpl userDetailsService;

    @Operation(
        summary = "Generate New Exam",
        description = "Generate a new exam using AI based on specified criteria including subject, grade, lesson, and learning objectives"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Exam generated successfully",
            content = @Content(schema = @Schema(implementation = ExamGenerationResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid request parameters"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Authentication required"
        )
    })
    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<ExamGenerationResponse>> generateExam(
            @Parameter(description = "Exam generation request with all parameters", required = true)
            @Valid @RequestBody ExamGenerationRequest request,
            Authentication authentication) {

        try {
            System.out.println("=== DEBUG: Generate Exam API Called ===");
            System.out.println("Authentication: " + (authentication != null ? authentication.getName() : "null"));
            System.out.println("Is Authenticated: " + (authentication != null ? authentication.isAuthenticated() : "false"));

            Teacher teacher = userDetailsService.getCurrentTeacher(authentication);
            System.out.println("Teacher found: " + teacher.getUsername() + " (ID: " + teacher.getId() + ")");

            ExamGenerationResponse response = examService.generateExam(request, teacher);
            return ResponseEntity.ok(new ApiResponse<>("success", "Exam generated successfully", response));
        } catch (Exception e) {
            System.err.println("=== ERROR in generateExam ===");
            System.err.println("Error type: " + e.getClass().getName());
            System.err.println("Error message: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to generate exam: " + e.getMessage(), e);
        }
    }

    @Operation(
        summary = "Get My Exams",
        description = "Retrieve all exams created by the authenticated teacher"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Exams retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Authentication required"
        )
    })
    @GetMapping("/my-exams")
    public ResponseEntity<ApiResponse<List<ExamGenerationResponse>>> getMyExams(Authentication authentication) {
        Teacher teacher = userDetailsService.getCurrentTeacher(authentication);
        List<ExamGenerationResponse> exams = examService.getAllExamsByTeacher(teacher);
        return ResponseEntity.ok(new ApiResponse<>("success", "Exams retrieved successfully", exams));
    }

    @Operation(
        summary = "Get Exam by ID",
        description = "Retrieve a specific exam by its ID"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Exam retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Exam not found"
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExamGenerationResponse>> getExamById(
            @Parameter(description = "Exam ID", required = true)
            @PathVariable Long id) {
        ExamGenerationResponse exam = examService.getExamById(id);
        return ResponseEntity.ok(new ApiResponse<>("success", "Exam retrieved successfully", exam));
    }

    @Operation(
        summary = "Delete Exam",
        description = "Delete an exam by its ID"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Exam deleted successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Exam not found"
        )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExam(
            @Parameter(description = "Exam ID", required = true)
            @PathVariable Long id) {
        examService.deleteExam(id);
        return ResponseEntity.ok(new ApiResponse<>("success", "Exam deleted successfully", null));
    }

    @Operation(
        summary = "Create Manual Exam",
        description = "Create exam by manually selecting questions from question bank"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Manual exam created successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid request - questions not found"
        )
    })
    @PostMapping("/create-manual")
    public ResponseEntity<ApiResponse<ExamGenerationResponse>> createManualExam(
            @Parameter(description = "Manual exam request with selected question IDs", required = true)
            @Valid @RequestBody com.agai.examgen.dto.request.ManualExamRequest request,
            Authentication authentication) {

        Teacher teacher = userDetailsService.getCurrentTeacher(authentication);
        ExamGenerationResponse response = examService.createManualExam(request, teacher);
        return ResponseEntity.ok(new ApiResponse<>("success", "Manual exam created successfully", response));
    }
}
