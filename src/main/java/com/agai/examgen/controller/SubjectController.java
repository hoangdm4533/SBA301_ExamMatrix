package com.agai.examgen.controller;

import com.agai.examgen.dto.response.SubjectDto;
import com.agai.examgen.entity.Subject;
import com.agai.examgen.repository.SubjectRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/subjects")
@Tag(name = "Subjects", description = "Subject management endpoints")
public class SubjectController {

    @Autowired
    private SubjectRepository subjectRepository;

    @GetMapping
    @Operation(summary = "Get all subjects", description = "Returns a clean list of subjects without nested data")
    public ResponseEntity<List<SubjectDto>> getAllSubjects() {
        List<SubjectDto> subjects = subjectRepository.findAll().stream()
                .map(subject -> new SubjectDto(subject.getId(), subject.getName(), subject.getDescription()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(subjects);
    }

    @PostMapping
    @Operation(summary = "Create subject", description = "Create a new subject")
    public ResponseEntity<SubjectDto> createSubject(@RequestBody Subject subject) {
        Subject saved = subjectRepository.save(subject);
        SubjectDto dto = new SubjectDto(saved.getId(), saved.getName(), saved.getDescription());
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get subject by ID", description = "Get a specific subject by ID")
    public ResponseEntity<SubjectDto> getSubjectById(@PathVariable Long id) {
        return subjectRepository.findById(id)
                .map(subject -> ResponseEntity.ok(new SubjectDto(subject.getId(), subject.getName(), subject.getDescription())))
                .orElse(ResponseEntity.notFound().build());
    }
}
