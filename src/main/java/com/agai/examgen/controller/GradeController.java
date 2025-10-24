package com.agai.examgen.controller;

import com.agai.examgen.dto.response.GradeDto;
import com.agai.examgen.entity.Grade;
import com.agai.examgen.repository.GradeRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/grades")
@Tag(name = "Grades", description = "Grade management endpoints")
public class GradeController {

    @Autowired
    private GradeRepository gradeRepository;

    @GetMapping
    @Operation(summary = "Get all grades", description = "Returns a lightweight list of all grades")
    public ResponseEntity<List<GradeDto>> getAllGrades() {
        List<GradeDto> grades = gradeRepository.findAll().stream()
                .map(grade -> new GradeDto(grade.getId(), grade.getName(), grade.getDescription()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(grades);
    }

    @PostMapping
    @Operation(summary = "Create grade", description = "Create a new grade")
    public ResponseEntity<GradeDto> createGrade(@RequestBody Grade grade) {
        Grade saved = gradeRepository.save(grade);
        GradeDto dto = new GradeDto(saved.getId(), saved.getName(), saved.getDescription());
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get grade by ID", description = "Get a specific grade by ID")
    public ResponseEntity<GradeDto> getGradeById(@PathVariable Long id) {
        return gradeRepository.findById(id)
                .map(grade -> ResponseEntity.ok(new GradeDto(grade.getId(), grade.getName(), grade.getDescription())))
                .orElse(ResponseEntity.notFound().build());
    }
}
