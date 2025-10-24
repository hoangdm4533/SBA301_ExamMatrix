package com.agai.examgen.controller;

import com.agai.examgen.dto.response.ApiResponse;
import com.agai.examgen.dto.response.SubjectDataResponse;
import com.agai.examgen.entity.*;
import com.agai.examgen.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/subject-data")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SubjectDataController {

    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;
    private final LessonRepository lessonRepository;
    private final QuestionRepository questionRepository;

    @GetMapping("/subjects")
    public ResponseEntity<ApiResponse<List<SubjectDataResponse>>> getAllSubjectsWithHierarchy() {
        List<Subject> subjects = subjectRepository.findAll();
        List<SubjectDataResponse> response = subjects.stream()
                .map(this::convertToSubjectDataResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(new ApiResponse<>("success", "Subject data retrieved successfully", response));
    }

    @GetMapping("/subjects/{subjectId}/grades")
    public ResponseEntity<ApiResponse<List<SubjectDataResponse.GradeDataResponse>>> getGradesBySubject(@PathVariable Long subjectId) {
        List<Grade> grades = gradeRepository.findBySubjectId(subjectId);
        List<SubjectDataResponse.GradeDataResponse> response = grades.stream()
                .map(this::convertToGradeDataResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(new ApiResponse<>("success", "Grades retrieved successfully", response));
    }

    @GetMapping("/grades/{gradeId}/lessons")
    public ResponseEntity<ApiResponse<List<SubjectDataResponse.LessonDataResponse>>> getLessonsByGrade(@PathVariable Long gradeId) {
        List<Lesson> lessons = lessonRepository.findByGradeIdOrderByLessonOrder(gradeId);
        List<SubjectDataResponse.LessonDataResponse> response = lessons.stream()
                .map(this::convertToLessonDataResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(new ApiResponse<>("success", "Lessons retrieved successfully", response));
    }

    @GetMapping("/subjects/{subjectId}/grades/{gradeId}/lessons")
    public ResponseEntity<ApiResponse<List<SubjectDataResponse.LessonDataResponse>>> getLessonsBySubjectAndGrade(
            @PathVariable Long subjectId, @PathVariable Long gradeId) {
        List<Lesson> lessons = lessonRepository.findBySubjectIdAndGradeIdOrderByLessonOrder(subjectId, gradeId);
        List<SubjectDataResponse.LessonDataResponse> response = lessons.stream()
                .map(this::convertToLessonDataResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(new ApiResponse<>("success", "Lessons retrieved successfully", response));
    }

    private SubjectDataResponse convertToSubjectDataResponse(Subject subject) {
        SubjectDataResponse response = new SubjectDataResponse();
        response.setId(subject.getId());
        response.setName(subject.getName());
        response.setDescription(subject.getDescription());

        if (subject.getLessons() != null) {
            // Group lessons by grade
            List<SubjectDataResponse.GradeDataResponse> grades = subject.getLessons().stream()
                    .collect(Collectors.groupingBy(lesson -> lesson.getGrade()))
                    .entrySet().stream()
                    .map(entry -> {
                        Grade grade = entry.getKey();
                        List<Lesson> lessons = entry.getValue();

                        SubjectDataResponse.GradeDataResponse gradeResponse = new SubjectDataResponse.GradeDataResponse();
                        gradeResponse.setId(grade.getId());
                        gradeResponse.setName(grade.getName());
                        gradeResponse.setDescription(grade.getDescription());
                        gradeResponse.setLessons(lessons.stream()
                                .map(this::convertToLessonDataResponse)
                                .collect(Collectors.toList()));

                        return gradeResponse;
                    })
                    .collect(Collectors.toList());

            response.setGrades(grades);
        }

        return response;
    }

    private SubjectDataResponse.GradeDataResponse convertToGradeDataResponse(Grade grade) {
        SubjectDataResponse.GradeDataResponse response = new SubjectDataResponse.GradeDataResponse();
        response.setId(grade.getId());
        response.setName(grade.getName());
        response.setDescription(grade.getDescription());

        if (grade.getLessons() != null) {
            response.setLessons(grade.getLessons().stream()
                    .map(this::convertToLessonDataResponse)
                    .collect(Collectors.toList()));
        }

        return response;
    }

    private SubjectDataResponse.LessonDataResponse convertToLessonDataResponse(Lesson lesson) {
        SubjectDataResponse.LessonDataResponse response = new SubjectDataResponse.LessonDataResponse();
        response.setId(lesson.getId());
        response.setTitle(lesson.getTitle());
        response.setDescription(lesson.getDescription());
        response.setLessonOrder(lesson.getLessonOrder());

        // Get question count for this lesson
        Long questionCount = questionRepository.countByLessonId(lesson.getId());
        response.setQuestionCount(questionCount.intValue());

        // Convert learning objectives
        if (lesson.getLearningObjectives() != null) {
            response.setLearningObjectives(lesson.getLearningObjectives().stream()
                    .map(obj -> {
                        com.agai.examgen.dto.response.LearningObjectiveResponse objResponse =
                            new com.agai.examgen.dto.response.LearningObjectiveResponse();
                        objResponse.setId(obj.getId());
                        objResponse.setDescription(obj.getDescription());
                        objResponse.setIsCustom(obj.getIsCustom());
                        objResponse.setCreatedAt(obj.getCreatedAt());
                        objResponse.setUpdatedAt(obj.getUpdatedAt());
                        return objResponse;
                    })
                    .collect(Collectors.toList()));
        }

        return response;
    }
}