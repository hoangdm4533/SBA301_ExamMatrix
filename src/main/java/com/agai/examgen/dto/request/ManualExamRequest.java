package com.agai.examgen.dto.request;

import com.agai.examgen.entity.Exam;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Data
public class ManualExamRequest {

    @NotBlank(message = "Exam title is required")
    private String examTitle;

    private String description;

    @NotNull(message = "Subject ID is required")
    private Long subjectId;

    @NotNull(message = "Grade ID is required")
    private Long gradeId;

    @NotNull(message = "Lesson ID is required")
    private Long lessonId;

    @NotNull(message = "Question IDs are required")
    private List<Long> questionIds; // Danh sách ID câu hỏi giáo viên chọn

    @NotNull(message = "Duration is required")
    private Integer duration; // Thời gian làm bài (phút)

    private Exam.ExamFormat format = Exam.ExamFormat.NORMAL;

    private Boolean generateAnswerKey = true; // Có tạo đáp án không
}
