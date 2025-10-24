package com.agai.examgen.controller;

import com.agai.examgen.dto.request.QuestionBankFilterRequest;
import com.agai.examgen.dto.response.ApiResponse;
import com.agai.examgen.dto.response.QuestionBankResponse;
import com.agai.examgen.service.QuestionBankService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/question-bank")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class QuestionBankController {

    private final QuestionBankService questionBankService;

    @PostMapping("/filter")
    public ResponseEntity<ApiResponse<List<QuestionBankResponse>>> getFilteredQuestions(
            @RequestBody QuestionBankFilterRequest filterRequest) {
        List<QuestionBankResponse> questions = questionBankService.getFilteredQuestions(filterRequest);
        return ResponseEntity.ok(new ApiResponse<>("success", "Questions retrieved successfully", questions));
    }

    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<ApiResponse<List<QuestionBankResponse>>> getQuestionsBySubject(@PathVariable Long subjectId) {
        List<QuestionBankResponse> questions = questionBankService.getQuestionsBySubject(subjectId);
        return ResponseEntity.ok(new ApiResponse<>("success", "Questions retrieved successfully", questions));
    }

    @GetMapping("/lesson/{lessonId}")
    public ResponseEntity<ApiResponse<List<QuestionBankResponse>>> getQuestionsByLesson(@PathVariable Long lessonId) {
        List<QuestionBankResponse> questions = questionBankService.getQuestionsByLesson(lessonId);
        return ResponseEntity.ok(new ApiResponse<>("success", "Questions retrieved successfully", questions));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<QuestionBankResponse>>> searchQuestions(@RequestParam String keyword) {
        List<QuestionBankResponse> questions = questionBankService.searchQuestions(keyword);
        return ResponseEntity.ok(new ApiResponse<>("success", "Search completed successfully", questions));
    }

    @PostMapping("/usage/{questionId}")
    public ResponseEntity<ApiResponse<Void>> incrementQuestionUsage(@PathVariable Long questionId) {
        questionBankService.incrementQuestionUsage(questionId);
        return ResponseEntity.ok(new ApiResponse<>("success", "Question usage updated", null));
    }

    @GetMapping("/count/lesson/{lessonId}")
    public ResponseEntity<ApiResponse<Long>> getQuestionCountByLesson(@PathVariable Long lessonId) {
        Long count = questionBankService.getQuestionCountByLesson(lessonId);
        return ResponseEntity.ok(new ApiResponse<>("success", "Question count retrieved", count));
    }

    @PostMapping("/questions")
    public ResponseEntity<ApiResponse<List<QuestionBankResponse>>> getQuestionsByIds(@RequestBody List<Long> questionIds) {
        List<QuestionBankResponse> questions = questionBankService.getQuestionsByIds(questionIds);
        return ResponseEntity.ok(new ApiResponse<>("success", "Questions retrieved successfully", questions));
    }
}