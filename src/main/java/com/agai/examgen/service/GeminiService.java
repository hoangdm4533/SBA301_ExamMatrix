package com.agai.examgen.service;

import com.agai.examgen.dto.request.ExamGenerationRequest;
import com.agai.examgen.dto.response.ExamGenerationResponse;
import com.agai.examgen.entity.LearningObjective;
import com.agai.examgen.entity.QuestionType;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service for generating exam questions
 * Note: This is a simplified version without AI integration
 * Questions are generated using templates based on subject and lesson
 */
@Service
public class GeminiService {

    public List<ExamGenerationResponse.QuestionDto> generateStructuredQuestions(
            ExamGenerationRequest request,
            String subjectName,
            String gradeName,
            String lessonTitle,
            List<LearningObjective> objectives) {

        List<ExamGenerationResponse.QuestionDto> questions = new ArrayList<>();

        for (int i = 1; i <= request.getNumberOfQuestions(); i++) {
            ExamGenerationResponse.QuestionDto question = new ExamGenerationResponse.QuestionDto();
            question.setQuestionNumber(i);
            question.setQuestionType(request.getQuestionType().name());
            question.setDifficultyLevel(request.getDifficultyLevel().name());

            // Generate question based on type
            if (request.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
                generateMultipleChoiceQuestion(question, subjectName, lessonTitle, i);
            } else if (request.getQuestionType() == QuestionType.TRUE_FALSE) {
                generateTrueFalseQuestion(question, subjectName, lessonTitle, i);
            } else if (request.getQuestionType() == QuestionType.ESSAY) {
                generateEssayQuestion(question, subjectName, lessonTitle, i);
            } else if (request.getQuestionType() == QuestionType.SHORT_ANSWER) {
                generateShortAnswerQuestion(question, subjectName, lessonTitle, i);
            }

            if (request.getIncludeExplanations()) {
                question.setExplanation("Giải thích: Đây là đáp án đúng dựa trên nội dung bài học " + lessonTitle);
            }

            questions.add(question);
        }

        return questions;
    }

    private void generateMultipleChoiceQuestion(ExamGenerationResponse.QuestionDto question,
                                                 String subjectName, String lessonTitle, int number) {
        question.setQuestionText("Câu " + number + ": Theo nội dung bài " + lessonTitle + " trong môn " +
                                subjectName + ", phát biểu nào sau đây là đúng?");
        question.setOptions(Arrays.asList(
            "A. Đáp án A - Nội dung liên quan đến " + lessonTitle,
            "B. Đáp án B - Khái niệm cơ bản về " + lessonTitle,
            "C. Đáp án C - Ứng dụng thực tế của " + lessonTitle,
            "D. Đáp án D - Mở rộng kiến thức về " + lessonTitle
        ));
        question.setCorrectAnswer("A");
    }

    private void generateTrueFalseQuestion(ExamGenerationResponse.QuestionDto question,
                                           String subjectName, String lessonTitle, int number) {
        question.setQuestionText("Câu " + number + ": Phát biểu: \"Nội dung cơ bản của bài " +
                                lessonTitle + " trong môn " + subjectName + " là...\" - Đúng hay Sai?");
        question.setOptions(Arrays.asList("Đúng", "Sai"));
        question.setCorrectAnswer("Đúng");
    }

    private void generateEssayQuestion(ExamGenerationResponse.QuestionDto question,
                                       String subjectName, String lessonTitle, int number) {
        question.setQuestionText("Câu " + number + ": Trình bày hiểu biết của em về nội dung chính của bài " +
                                lessonTitle + " trong môn " + subjectName + "?");
        question.setOptions(null);
        question.setCorrectAnswer("Học sinh cần trình bày được các nội dung chính: [Điểm 1], [Điểm 2], [Điểm 3]");
    }

    private void generateShortAnswerQuestion(ExamGenerationResponse.QuestionDto question,
                                             String subjectName, String lessonTitle, int number) {
        question.setQuestionText("Câu " + number + ": Trong bài " + lessonTitle + " của môn " +
                                subjectName + ", khái niệm _____ được định nghĩa là _____.");
        question.setOptions(null);
        question.setCorrectAnswer("[khái niệm chính], [định nghĩa]");
    }

    public String generateExamContent(String prompt) {
        return "Nội dung đề thi được tạo tự động.\n\n" + prompt;
    }

    public String generateAnswerKey(String examContent) {
        return "Đáp án: Xem trong danh sách câu hỏi chi tiết";
    }

    public String generateExamMatrix(ExamGenerationRequest request, List<LearningObjective> objectives) {
        StringBuilder matrix = new StringBuilder("MA TRẬN ĐỀ KIỂM TRA\n\n");
        matrix.append("Số câu hỏi: ").append(request.getNumberOfQuestions()).append("\n");
        matrix.append("Mức độ: ").append(request.getDifficultyLevel().name()).append("\n");
        matrix.append("Loại câu hỏi: ").append(request.getQuestionType().name()).append("\n");

        if (objectives != null && !objectives.isEmpty()) {
            matrix.append("\nMục tiêu học tập:\n");
            for (LearningObjective obj : objectives) {
                matrix.append("- ").append(obj.getDescription()).append("\n");
            }
        }

        return matrix.toString();
    }

    public String generateExamSpecification(ExamGenerationRequest request, List<LearningObjective> objectives) {
        StringBuilder spec = new StringBuilder("ĐẶC TẢ ĐỀ KIỂM TRA\n\n");
        spec.append("Tiêu đề: ").append(request.getExamTitle()).append("\n");
        spec.append("Thời gian: ").append(request.getDuration()).append(" phút\n");
        spec.append("Tổng số câu: ").append(request.getNumberOfQuestions()).append("\n");
        spec.append("Hình thức: ").append(request.getQuestionType().name()).append("\n");

        if (request.getDescription() != null) {
            spec.append("\nMô tả: ").append(request.getDescription()).append("\n");
        }

        return spec.toString();
    }
}

