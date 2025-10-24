package com.agai.examgen.controller;

import com.agai.examgen.dto.response.ApiResponse;
import com.agai.examgen.dto.response.LessonDto;
import com.agai.examgen.dto.response.PagedResponse;
import com.agai.examgen.entity.Lesson;
import com.agai.examgen.repository.LessonRepository;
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
@RequestMapping("/api/lessons")
@Tag(name = "Lessons", description = "Lesson management endpoints")
public class LessonController {

    @Autowired
    private LessonRepository lessonRepository;

    @GetMapping("/all")
    @Operation(summary = "Get all lessons", description = "Returns all lessons without pagination")
    public ResponseEntity<ApiResponse<List<LessonDto>>> getAllLessonsNoPagination() {
        List<Lesson> lessons = lessonRepository.findAll();

        List<LessonDto> lessonDtos = lessons.stream()
                .map(lesson -> new LessonDto(
                    lesson.getId(),
                    lesson.getTitle(),
                    lesson.getDescription(),
                    lesson.getLessonOrder(),
                    lesson.getSubject() != null ? lesson.getSubject().getName() : null,
                    lesson.getGrade() != null ? lesson.getGrade().getName() : null
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(new ApiResponse<>("success", "Lessons retrieved successfully", lessonDtos));
    }

    @GetMapping
    @Operation(summary = "Get lessons with pagination", description = "Returns paginated lightweight lesson data")
    public ResponseEntity<PagedResponse<LessonDto>> getAllLessons(
            @Parameter(description = "Page number (0-based)") @RequestParam(required = false, defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(required = false, defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Lesson> lessonPage = lessonRepository.findAll(pageable);

        List<LessonDto> lessonDtos = lessonPage.getContent().stream()
                .map(lesson -> new LessonDto(
                    lesson.getId(),
                    lesson.getTitle(),
                    lesson.getDescription(),
                    lesson.getLessonOrder(),
                    lesson.getSubject() != null ? lesson.getSubject().getName() : null,
                    lesson.getGrade() != null ? lesson.getGrade().getName() : null
                ))
                .collect(Collectors.toList());

        PagedResponse<LessonDto> response = new PagedResponse<>(
            lessonDtos, page, size, lessonPage.getTotalElements()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-subject-grade")
    @Operation(summary = "Get lessons by subject and grade", description = "Filter lessons by subject and grade")
    public ResponseEntity<ApiResponse<List<LessonDto>>> getLessonsBySubjectAndGrade(
            @Parameter(description = "Subject ID") @RequestParam Long subjectId,
            @Parameter(description = "Grade ID") @RequestParam Long gradeId) {

        List<Lesson> lessons = lessonRepository.findBySubjectIdAndGradeId(subjectId, gradeId);

        List<LessonDto> lessonDtos = lessons.stream()
                .map(lesson -> new LessonDto(
                    lesson.getId(),
                    lesson.getTitle(),
                    lesson.getDescription(),
                    lesson.getLessonOrder(),
                    lesson.getSubject() != null ? lesson.getSubject().getName() : null,
                    lesson.getGrade() != null ? lesson.getGrade().getName() : null
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(new ApiResponse<>("success", "Lessons retrieved successfully", lessonDtos));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get lesson by ID", description = "Get a specific lesson by ID")
    public ResponseEntity<LessonDto> getLessonById(@PathVariable Long id) {
        return lessonRepository.findById(id)
                .map(lesson -> ResponseEntity.ok(new LessonDto(
                    lesson.getId(),
                    lesson.getTitle(),
                    lesson.getDescription(),
                    lesson.getLessonOrder(),
                    lesson.getSubject() != null ? lesson.getSubject().getName() : null,
                    lesson.getGrade() != null ? lesson.getGrade().getName() : null
                )))
                .orElse(ResponseEntity.notFound().build());
    }
}
