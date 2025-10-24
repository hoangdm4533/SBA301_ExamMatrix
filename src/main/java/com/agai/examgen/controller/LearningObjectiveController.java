package com.agai.examgen.controller;

import com.agai.examgen.dto.request.LearningObjectiveRequest;
import com.agai.examgen.dto.response.ApiResponse;
import com.agai.examgen.dto.response.LearningObjectiveResponse;
import com.agai.examgen.service.LearningObjectiveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/learning-objectives")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Learning Objectives", description = "Manage learning objectives for lessons")
@SecurityRequirement(name = "Bearer Authentication")
public class LearningObjectiveController {

    private final LearningObjectiveService learningObjectiveService;

    @GetMapping("/lesson/{lessonId}")
    public ResponseEntity<ApiResponse<List<LearningObjectiveResponse>>> getByLessonId(@PathVariable Long lessonId) {
        List<LearningObjectiveResponse> objectives = learningObjectiveService.getObjectivesByLessonId(lessonId);
        return ResponseEntity.ok(new ApiResponse<>("success", "Learning objectives retrieved successfully", objectives));
    }

    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<ApiResponse<List<LearningObjectiveResponse>>> getBySubjectId(@PathVariable Long subjectId) {
        List<LearningObjectiveResponse> objectives = learningObjectiveService.getObjectivesBySubjectId(subjectId);
        return ResponseEntity.ok(new ApiResponse<>("success", "Learning objectives retrieved successfully", objectives));
    }

    @GetMapping("/custom")
    public ResponseEntity<ApiResponse<List<LearningObjectiveResponse>>> getCustomObjectives() {
        List<LearningObjectiveResponse> objectives = learningObjectiveService.getCustomObjectives();
        return ResponseEntity.ok(new ApiResponse<>("success", "Custom learning objectives retrieved successfully", objectives));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LearningObjectiveResponse>> createObjective(@Valid @RequestBody LearningObjectiveRequest request) {
        LearningObjectiveResponse response = learningObjectiveService.createObjective(request);
        return ResponseEntity.ok(new ApiResponse<>("success", "Learning objective created successfully", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LearningObjectiveResponse>> updateObjective(
            @PathVariable Long id,
            @Valid @RequestBody LearningObjectiveRequest request) {
        LearningObjectiveResponse response = learningObjectiveService.updateObjective(id, request);
        return ResponseEntity.ok(new ApiResponse<>("success", "Learning objective updated successfully", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteObjective(@PathVariable Long id) {
        learningObjectiveService.deleteObjective(id);
        return ResponseEntity.ok(new ApiResponse<>("success", "Learning objective deleted successfully", null));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<LearningObjectiveResponse>>> searchObjectives(@RequestParam String keyword) {
        List<LearningObjectiveResponse> objectives = learningObjectiveService.searchObjectives(keyword);
        return ResponseEntity.ok(new ApiResponse<>("success", "Search completed successfully", objectives));
    }
}