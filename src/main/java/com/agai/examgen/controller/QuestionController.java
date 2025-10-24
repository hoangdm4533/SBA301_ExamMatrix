package com.agai.examgen.controller;

import com.agai.examgen.dto.response.QuestionDto;
import com.agai.examgen.dto.response.PagedResponse;
import com.agai.examgen.entity.Question;
import com.agai.examgen.repository.QuestionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/questions")
@Tag(name = "Questions", description = "Question management endpoints")
public class QuestionController {

    @Autowired
    private QuestionRepository questionRepository;

    @GetMapping
    @Operation(summary = "Get questions with pagination", description = "Returns paginated lightweight question data - MUCH FASTER!")
    public ResponseEntity<PagedResponse<QuestionDto>> getAllQuestions(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Question> questionPage = questionRepository.findAll(pageable);

        List<QuestionDto> questionDtos = questionPage.getContent().stream()
                .map(question -> new QuestionDto(
                    question.getId(),
                    question.getQuestionText(),
                    question.getQuestionType() != null ? question.getQuestionType().toString() : null,
                    question.getLevel() != null ? question.getLevel().toString() : null,
                    question.getLesson() != null ? question.getLesson().getTitle() : null,
                    question.getLesson() != null && question.getLesson().getSubject() != null ?
                        question.getLesson().getSubject().getName() : null,
                    question.getLesson() != null && question.getLesson().getGrade() != null ?
                        question.getLesson().getGrade().getName() : null
                ))
                .collect(Collectors.toList());

        PagedResponse<QuestionDto> response = new PagedResponse<>(
            questionDtos, page, size, questionPage.getTotalElements()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get question by ID", description = "Get a specific question by ID")
    public ResponseEntity<QuestionDto> getQuestionById(@PathVariable Long id) {
        return questionRepository.findById(id)
                .map(question -> ResponseEntity.ok(new QuestionDto(
                    question.getId(),
                    question.getQuestionText(),
                    question.getQuestionType() != null ? question.getQuestionType().toString() : null,
                    question.getLevel() != null ? question.getLevel().toString() : null,
                    question.getLesson() != null ? question.getLesson().getTitle() : null,
                    question.getLesson() != null && question.getLesson().getSubject() != null ?
                        question.getLesson().getSubject().getName() : null,
                    question.getLesson() != null && question.getLesson().getGrade() != null ?
                        question.getLesson().getGrade().getName() : null
                )))
                .orElse(ResponseEntity.notFound().build());
    }
}
