package com.agai.examgen.controller;

import com.agai.examgen.dto.response.PagedResponse;
import com.agai.examgen.entity.Exam;
import com.agai.examgen.entity.Subject;
import com.agai.examgen.entity.Grade;
import com.agai.examgen.entity.Teacher;
import com.agai.examgen.repository.ExamRepository;
import com.agai.examgen.repository.SubjectRepository;
import com.agai.examgen.repository.GradeRepository;
import com.agai.examgen.repository.TeacherRepository;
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
@RequestMapping("/api/simple-exams")  // Changed to avoid conflict
@Tag(name = "Simple Exams", description = "Simple exam management - Easy exam creation!")
public class SimpleExamController {

    @Autowired
    private ExamRepository examRepository;
    @Autowired
    private SubjectRepository subjectRepository;
    @Autowired
    private GradeRepository gradeRepository;
    @Autowired
    private TeacherRepository teacherRepository;

    @GetMapping
    @Operation(summary = "Get all exams", description = "Get paginated list of exams")
    public ResponseEntity<PagedResponse<ExamDto>> getAllExams(
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Exam> examPage = examRepository.findAll(pageable);

        List<ExamDto> examDtos = examPage.getContent().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        PagedResponse<ExamDto> response = new PagedResponse<>(
            examDtos, page, size, examPage.getTotalElements()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/create")
    @Operation(summary = "Create new exam", description = "Create a new exam - EASY WAY!")
    public ResponseEntity<?> createExam(@RequestBody CreateExamRequest request) {
        try {
            // Find required entities
            Subject subject = subjectRepository.findById(request.getSubjectId())
                    .orElseThrow(() -> new RuntimeException("Subject not found"));
            Grade grade = gradeRepository.findById(request.getGradeId())
                    .orElseThrow(() -> new RuntimeException("Grade not found"));
            Teacher teacher = teacherRepository.findById(request.getTeacherId())
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            // Create exam
            Exam exam = new Exam();
            exam.setTitle(request.getTitle());
            exam.setDescription(request.getDescription());
            exam.setSubject(subject);
            exam.setGrade(grade);
            exam.setTeacher(teacher);
            exam.setDuration(request.getDuration());
            exam.setTotalQuestions(request.getTotalQuestions());
            exam.setFormat(Exam.ExamFormat.NORMAL);
            exam.setGeneratedContent("Exam content will be generated");
            exam.setAnswerKey("Answer key will be generated");
            exam.setMatrixContent("Matrix content will be generated");
            exam.setSpecificationContent("Specification will be generated");

            Exam savedExam = examRepository.save(exam);

            return ResponseEntity.ok(convertToDto(savedExam));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating exam: " + e.getMessage());
        }
    }

    @GetMapping("/details/{id}")  // Changed to avoid conflict
    @Operation(summary = "Get exam by ID", description = "Get specific exam details")
    public ResponseEntity<ExamDto> getExamById(@PathVariable Long id) {
        return examRepository.findById(id)
                .map(exam -> ResponseEntity.ok(convertToDto(exam)))
                .orElse(ResponseEntity.notFound().build());
    }

    private ExamDto convertToDto(Exam exam) {
        return new ExamDto(
            exam.getId(),
            exam.getTitle(),
            exam.getDescription(),
            exam.getSubject() != null ? exam.getSubject().getName() : null,
            exam.getGrade() != null ? exam.getGrade().getName() : null,
            exam.getTeacher() != null ? exam.getTeacher().getFullName() : null,
            exam.getDuration(),
            exam.getTotalQuestions(),
            exam.getFormat() != null ? exam.getFormat().toString() : null
        );
    }

    // DTO Classes
    public static class CreateExamRequest {
        private String title;
        private String description;
        private Long subjectId;
        private Long gradeId;
        private Long teacherId;
        private Integer duration;
        private Integer totalQuestions;

        // Getters and Setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Long getSubjectId() { return subjectId; }
        public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }
        public Long getGradeId() { return gradeId; }
        public void setGradeId(Long gradeId) { this.gradeId = gradeId; }
        public Long getTeacherId() { return teacherId; }
        public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }
        public Integer getDuration() { return duration; }
        public void setDuration(Integer duration) { this.duration = duration; }
        public Integer getTotalQuestions() { return totalQuestions; }
        public void setTotalQuestions(Integer totalQuestions) { this.totalQuestions = totalQuestions; }
    }

    public static class ExamDto {
        private Long id;
        private String title;
        private String description;
        private String subjectName;
        private String gradeName;
        private String teacherName;
        private Integer duration;
        private Integer totalQuestions;
        private String format;

        public ExamDto(Long id, String title, String description, String subjectName, String gradeName, String teacherName, Integer duration, Integer totalQuestions, String format) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.subjectName = subjectName;
            this.gradeName = gradeName;
            this.teacherName = teacherName;
            this.duration = duration;
            this.totalQuestions = totalQuestions;
            this.format = format;
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getSubjectName() { return subjectName; }
        public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
        public String getGradeName() { return gradeName; }
        public void setGradeName(String gradeName) { this.gradeName = gradeName; }
        public String getTeacherName() { return teacherName; }
        public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
        public Integer getDuration() { return duration; }
        public void setDuration(Integer duration) { this.duration = duration; }
        public Integer getTotalQuestions() { return totalQuestions; }
        public void setTotalQuestions(Integer totalQuestions) { this.totalQuestions = totalQuestions; }
        public String getFormat() { return format; }
        public void setFormat(String format) { this.format = format; }
    }
}
