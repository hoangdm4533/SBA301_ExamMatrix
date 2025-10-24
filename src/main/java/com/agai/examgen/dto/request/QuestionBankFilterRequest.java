package com.agai.examgen.dto.request;

import com.agai.examgen.entity.Level;
import com.agai.examgen.entity.QuestionType;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestionBankFilterRequest {

    private Long subjectId;
    private Long gradeId;
    private Long lessonId;
    private QuestionType questionType;
    private Level level;
    private List<Long> learningObjectiveIds;
    private String keyword;
    private Integer page = 0;
    private Integer size = 20;
    private String sortBy = "id";
    private String sortDirection = "asc";
}