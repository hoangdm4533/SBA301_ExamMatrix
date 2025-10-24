package com.agai.examgen.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubjectDataResponse {

    private Long id;
    private String name;
    private String description;
    private List<GradeDataResponse> grades;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GradeDataResponse {
        private Long id;
        private String name;
        private String description;
        private List<LessonDataResponse> lessons;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LessonDataResponse {
        private Long id;
        private String title;
        private String description;
        private Integer lessonOrder;
        private List<LearningObjectiveResponse> learningObjectives;
        private Integer questionCount;
    }
}