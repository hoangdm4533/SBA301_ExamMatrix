package com.agai.examgen.service;

import com.agai.examgen.dto.request.ExamGenerationRequest;
import com.agai.examgen.dto.response.ExamGenerationResponse;
import com.agai.examgen.entity.*;
import com.agai.examgen.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ExamService {

    private final ExamRepository examRepository;
    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;
    private final LessonRepository lessonRepository;
    private final QuestionRepository questionRepository;
    private final LearningObjectiveRepository learningObjectiveRepository;
    private final GeminiService geminiService;
    private final QuestionBankService questionBankService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ExamGenerationResponse generateExam(ExamGenerationRequest request, Teacher teacher) {
        // Get entities
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        Grade grade = gradeRepository.findById(request.getGradeId())
                .orElseThrow(() -> new RuntimeException("Grade not found"));
        Lesson lesson = lessonRepository.findById(request.getLessonId())
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        // Get learning objectives if specified
        List<LearningObjective> learningObjectives = null;
        if (request.getLearningObjectiveIds() != null && !request.getLearningObjectiveIds().isEmpty()) {
            learningObjectives = learningObjectiveRepository.findAllById(request.getLearningObjectiveIds());
        }

        // Create exam entity
        Exam exam = new Exam();
        exam.setTitle(request.getExamTitle());
        exam.setDescription(request.getDescription());
        exam.setSubject(subject);
        exam.setGrade(grade);
        exam.setLesson(lesson);
        exam.setTeacher(teacher);
        exam.setDuration(request.getDuration());
        exam.setFormat(request.getFormat());
        exam.setTotalQuestions(request.getNumberOfQuestions());

        // Generate structured questions
        List<ExamGenerationResponse.QuestionDto> structuredQuestions = geminiService.generateStructuredQuestions(
                request, subject.getName(), grade.getName(), lesson.getTitle(), learningObjectives);

        // Generate exam content using AI
        String examPrompt = buildExamPrompt(request, subject, grade, lesson, learningObjectives);

        try {
            // Generate exam content
            String generatedContent = geminiService.generateExamContent(examPrompt);
            exam.setGeneratedContent(generatedContent);

            // Generate answer key
            String answerKey = geminiService.generateAnswerKey(generatedContent);
            exam.setAnswerKey(answerKey);

            // Generate matrix
            String matrixContent = geminiService.generateExamMatrix(request, learningObjectives);
            exam.setMatrixContent(matrixContent);

            // Generate specification
            String specContent = geminiService.generateExamSpecification(request, learningObjectives);
            exam.setSpecificationContent(specContent);

            // Save questions as JSON
            try {
                String questionsJson = objectMapper.writeValueAsString(structuredQuestions);
                exam.setQuestionsJson(questionsJson);
            } catch (JsonProcessingException e) {
                System.err.println("Failed to serialize questions to JSON: " + e.getMessage());
            }

            Exam savedExam = examRepository.save(exam);

            // Save to question bank if requested
            boolean savedToBank = false;
            if (request.getSaveToQuestionBank()) {
                try {
                    List<Question> generatedQuestions = parseQuestionsFromContent(generatedContent, lesson, teacher);
                    if (learningObjectives != null) {
                        // Associate questions with learning objectives
                        for (Question question : generatedQuestions) {
                            question.setLearningObjectives(learningObjectives);
                        }
                    }
                    questionBankService.saveQuestionsToBank(generatedQuestions, teacher);
                    savedToBank = true;
                } catch (Exception e) {
                    // Log error but don't fail the exam generation
                    System.err.println("Failed to save to question bank: " + e.getMessage());
                }
            }

            return convertToExamResponse(savedExam, savedToBank, structuredQuestions);

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate exam: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<ExamGenerationResponse> getAllExamsByTeacher(Teacher teacher) {
        List<Exam> exams = examRepository.findByTeacher(teacher);
        return exams.stream()
                .map(exam -> convertToExamResponse(exam, false, parseQuestionsFromJson(exam.getQuestionsJson())))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ExamGenerationResponse getExamById(Long id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        List<ExamGenerationResponse.QuestionDto> questions = parseQuestionsFromJson(exam.getQuestionsJson());
        return convertToExamResponse(exam, false, questions);
    }

    public void deleteExam(Long id) {
        examRepository.deleteById(id);
    }

    private String buildExamPrompt(ExamGenerationRequest request, Subject subject, Grade grade, Lesson lesson, List<LearningObjective> objectives) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Tạo đề kiểm tra cho:\n");
        prompt.append("Môn học: ").append(subject.getName()).append("\n");
        prompt.append("Lớp: ").append(grade.getName()).append("\n");
        prompt.append("Bài học: ").append(lesson.getTitle()).append("\n");
        prompt.append("Số câu hỏi: ").append(request.getNumberOfQuestions()).append("\n");
        prompt.append("Mức độ: ").append(request.getDifficultyLevel().name()).append("\n");
        prompt.append("Loại câu hỏi: ").append(request.getQuestionType().name()).append("\n");

        if (objectives != null && !objectives.isEmpty()) {
            prompt.append("Yêu cầu cần đạt:\n");
            for (LearningObjective obj : objectives) {
                prompt.append("- ").append(obj.getDescription()).append("\n");
            }
        }

        if (request.getWebLinks() != null && !request.getWebLinks().isEmpty()) {
            prompt.append("Nguồn tham khảo:\n");
            for (String link : request.getWebLinks()) {
                prompt.append("- ").append(link).append("\n");
            }
        }

        return prompt.toString();
    }

    private List<Question> parseQuestionsFromContent(String content, Lesson lesson, Teacher teacher) {
        // This is a simplified implementation
        // In a real application, you would parse the generated content more intelligently
        return List.of(); // Return empty list for now
    }

    private List<ExamGenerationResponse.QuestionDto> parseQuestionsFromJson(String questionsJson) {
        if (questionsJson == null || questionsJson.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(questionsJson,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, ExamGenerationResponse.QuestionDto.class));
        } catch (JsonProcessingException e) {
            System.err.println("Failed to parse questions from JSON: " + e.getMessage());
            return null;
        }
    }

    private ExamGenerationResponse convertToExamResponse(Exam exam, boolean savedToBank, List<ExamGenerationResponse.QuestionDto> questions) {
        ExamGenerationResponse response = new ExamGenerationResponse();
        response.setExamId(exam.getId());
        response.setTitle(exam.getTitle());
        response.setDescription(exam.getDescription());
        response.setGeneratedContent(exam.getGeneratedContent());
        response.setAnswerKey(exam.getAnswerKey());
        response.setMatrixContent(exam.getMatrixContent());
        response.setSpecificationContent(exam.getSpecificationContent());
        response.setTotalQuestions(exam.getTotalQuestions());
        response.setFormat(exam.getFormat());
        response.setDuration(exam.getDuration());
        response.setCreatedAt(exam.getCreatedAt());
        response.setSavedToQuestionBank(savedToBank);
        response.setQuestions(questions); // Add structured questions list

        if (exam.getSubject() != null) {
            response.setSubjectName(exam.getSubject().getName());
        }
        if (exam.getGrade() != null) {
            response.setGradeName(exam.getGrade().getName());
        }
        if (exam.getLesson() != null) {
            response.setLessonTitle(exam.getLesson().getTitle());
        }
        if (exam.getTeacher() != null) {
            response.setCreatedByName(exam.getTeacher().getFullName());
        }

        return response;
    }

    public ExamGenerationResponse createManualExam(com.agai.examgen.dto.request.ManualExamRequest request, Teacher teacher) {
        // Validate entities
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        Grade grade = gradeRepository.findById(request.getGradeId())
                .orElseThrow(() -> new RuntimeException("Grade not found"));
        Lesson lesson = lessonRepository.findById(request.getLessonId())
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        // Get selected questions from question bank with options eagerly loaded
        List<Question> selectedQuestions = questionRepository.findAllById(request.getQuestionIds());

        if (selectedQuestions.size() != request.getQuestionIds().size()) {
            throw new RuntimeException("Some questions not found. Please check question IDs.");
        }

        // Create exam entity
        Exam exam = new Exam();
        exam.setTitle(request.getExamTitle());
        exam.setDescription(request.getDescription());
        exam.setSubject(subject);
        exam.setGrade(grade);
        exam.setLesson(lesson);
        exam.setTeacher(teacher);
        exam.setDuration(request.getDuration());
        exam.setFormat(request.getFormat());
        exam.setTotalQuestions(selectedQuestions.size());

        // Build exam content from selected questions
        StringBuilder examContent = new StringBuilder();
        examContent.append("ĐỀ KIỂM TRA: ").append(request.getExamTitle()).append("\n");
        examContent.append("Môn: ").append(subject.getName()).append(" - Lớp: ").append(grade.getName()).append("\n");
        examContent.append("Bài: ").append(lesson.getTitle()).append("\n");
        examContent.append("Thời gian: ").append(request.getDuration()).append(" phút\n");
        examContent.append("Số câu hỏi: ").append(selectedQuestions.size()).append("\n\n");

        // Build answer key
        StringBuilder answerKey = new StringBuilder();
        answerKey.append("ĐÁP ÁN\n\n");

        // Convert questions to structured format
        List<ExamGenerationResponse.QuestionDto> structuredQuestions = new java.util.ArrayList<>();

        int questionNumber = 1;
        for (Question question : selectedQuestions) {
            // Debug logging
            System.out.println("Processing question " + questionNumber + ": " + question.getQuestionText());
            System.out.println("Question type: " + question.getQuestionType());
            System.out.println("Has options: " + (question.getOptions() != null));

            // Add to exam content
            examContent.append("Câu ").append(questionNumber).append(": ").append(question.getQuestionText()).append("\n");

            // Force load options if it's LAZY loaded
            Options options = question.getOptions();
            if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
                if (options != null) {
                    examContent.append("A. ").append(options.getOptionA()).append("\n");
                    examContent.append("B. ").append(options.getOptionB()).append("\n");
                    examContent.append("C. ").append(options.getOptionC()).append("\n");
                    examContent.append("D. ").append(options.getOptionD()).append("\n");
                } else {
                    System.err.println("WARNING: Question " + questionNumber + " is MULTIPLE_CHOICE but has no options!");
                    examContent.append("A. [Chưa có đáp án]\n");
                    examContent.append("B. [Chưa có đáp án]\n");
                    examContent.append("C. [Chưa có đáp án]\n");
                    examContent.append("D. [Chưa có đáp án]\n");
                }
            }
            examContent.append("\n");

            // Add to answer key
            if (request.getGenerateAnswerKey()) {
                answerKey.append("Câu ").append(questionNumber).append(": ");
                answerKey.append(question.getCorrectAnswer());
                if (question.getExplanation() != null && !question.getExplanation().isEmpty()) {
                    answerKey.append(" - ").append(question.getExplanation());
                }
                answerKey.append("\n");
            }

            // Create structured question DTO
            ExamGenerationResponse.QuestionDto questionDto = new ExamGenerationResponse.QuestionDto();
            questionDto.setQuestionNumber(questionNumber);
            questionDto.setQuestionText(question.getQuestionText());
            questionDto.setQuestionType(question.getQuestionType().name());
            questionDto.setDifficultyLevel(question.getLevel().name());
            questionDto.setCorrectAnswer(question.getCorrectAnswer());
            questionDto.setExplanation(question.getExplanation());

            if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
                if (options != null) {
                    // Convert options to List<String> format
                    List<String> optionsList = new java.util.ArrayList<>();
                    optionsList.add("A. " + options.getOptionA());
                    optionsList.add("B. " + options.getOptionB());
                    optionsList.add("C. " + options.getOptionC());
                    optionsList.add("D. " + options.getOptionD());
                    questionDto.setOptions(optionsList);
                } else {
                    // Create empty options list if options are missing
                    List<String> optionsList = new java.util.ArrayList<>();
                    optionsList.add("A. [Chưa có đáp án]");
                    optionsList.add("B. [Chưa có đáp án]");
                    optionsList.add("C. [Chưa có đáp án]");
                    optionsList.add("D. [Chưa có đáp án]");
                    questionDto.setOptions(optionsList);
                }
            }

            structuredQuestions.add(questionDto);
            questionNumber++;
        }

        exam.setGeneratedContent(examContent.toString());
        exam.setAnswerKey(request.getGenerateAnswerKey() ? answerKey.toString() : null);

        // Save questions as JSON
        try {
            String questionsJson = objectMapper.writeValueAsString(structuredQuestions);
            exam.setQuestionsJson(questionsJson);
        } catch (JsonProcessingException e) {
            System.err.println("Failed to serialize questions to JSON: " + e.getMessage());
        }

        // Generate matrix and specification based on selected questions
        String matrixContent = generateMatrixFromQuestions(selectedQuestions, subject, grade, lesson);
        exam.setMatrixContent(matrixContent);

        String specContent = generateSpecificationFromQuestions(selectedQuestions, subject, grade, lesson);
        exam.setSpecificationContent(specContent);

        // Save exam
        Exam savedExam = examRepository.save(exam);

        // Convert to response
        return convertToResponse(savedExam, structuredQuestions);
    }

    private String generateMatrixFromQuestions(List<Question> questions, Subject subject, Grade grade, Lesson lesson) {
        StringBuilder matrix = new StringBuilder();
        matrix.append("MA TRẬN ĐỀ KIỂM TRA\n\n");
        matrix.append("Môn: ").append(subject.getName()).append(" - Lớp: ").append(grade.getName()).append("\n");
        matrix.append("Bài: ").append(lesson.getTitle()).append("\n\n");

        // Count questions by level
        long nhanBiet = questions.stream().filter(q -> q.getLevel() == Level.NHAN_BIET).count();
        long thongHieu = questions.stream().filter(q -> q.getLevel() == Level.THONG_HIEU).count();
        long vanDung = questions.stream().filter(q -> q.getLevel() == Level.VAN_DUNG).count();
        long vanDungCao = questions.stream().filter(q -> q.getLevel() == Level.VAN_DUNG_CAO).count();

        matrix.append("Phân bổ theo mức độ:\n");
        matrix.append("- Nhận biết: ").append(nhanBiet).append(" câu\n");
        matrix.append("- Thông hiểu: ").append(thongHieu).append(" câu\n");
        matrix.append("- Vận dụng: ").append(vanDung).append(" câu\n");
        matrix.append("- Vận dụng cao: ").append(vanDungCao).append(" câu\n");

        return matrix.toString();
    }

    private String generateSpecificationFromQuestions(List<Question> questions, Subject subject, Grade grade, Lesson lesson) {
        StringBuilder spec = new StringBuilder();
        spec.append("ĐẶC TẢ ĐỀ KIỂM TRA\n\n");
        spec.append("Môn: ").append(subject.getName()).append(" - Lớp: ").append(grade.getName()).append("\n");
        spec.append("Bài: ").append(lesson.getTitle()).append("\n\n");
        spec.append("Tổng số câu hỏi: ").append(questions.size()).append("\n");

        // Count by question type
        long multipleChoice = questions.stream().filter(q -> q.getQuestionType() == QuestionType.MULTIPLE_CHOICE).count();
        long trueFalse = questions.stream().filter(q -> q.getQuestionType() == QuestionType.TRUE_FALSE).count();
        long shortAnswer = questions.stream().filter(q -> q.getQuestionType() == QuestionType.SHORT_ANSWER).count();
        long essay = questions.stream().filter(q -> q.getQuestionType() == QuestionType.ESSAY).count();

        spec.append("\nPhân loại câu hỏi:\n");
        if (multipleChoice > 0) spec.append("- Trắc nghiệm: ").append(multipleChoice).append(" câu\n");
        if (trueFalse > 0) spec.append("- Đúng/Sai: ").append(trueFalse).append(" câu\n");
        if (shortAnswer > 0) spec.append("- Trả lời ngắn: ").append(shortAnswer).append(" câu\n");
        if (essay > 0) spec.append("- Tự luận: ").append(essay).append(" câu\n");

        return spec.toString();
    }

    private ExamGenerationResponse convertToResponse(Exam exam, List<ExamGenerationResponse.QuestionDto> questions) {
        ExamGenerationResponse response = new ExamGenerationResponse();
        response.setExamId(exam.getId());
        response.setTitle(exam.getTitle());
        response.setDescription(exam.getDescription());
        response.setGeneratedContent(exam.getGeneratedContent());
        response.setAnswerKey(exam.getAnswerKey());
        response.setMatrixContent(exam.getMatrixContent());
        response.setSpecificationContent(exam.getSpecificationContent());
        response.setTotalQuestions(exam.getTotalQuestions());
        response.setFormat(exam.getFormat());
        response.setDuration(exam.getDuration());
        response.setCreatedAt(exam.getCreatedAt());
        response.setQuestions(questions);
        response.setSavedToQuestionBank(false);

        if (exam.getSubject() != null) {
            response.setSubjectName(exam.getSubject().getName());
        }
        if (exam.getGrade() != null) {
            response.setGradeName(exam.getGrade().getName());
        }
        if (exam.getLesson() != null) {
            response.setLessonTitle(exam.getLesson().getTitle());
        }
        if (exam.getTeacher() != null) {
            response.setCreatedByName(exam.getTeacher().getFullName());
        }

        return response;
    }
}
