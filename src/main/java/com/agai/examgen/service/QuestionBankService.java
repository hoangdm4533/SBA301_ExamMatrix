package com.agai.examgen.service;

import com.agai.examgen.dto.request.QuestionBankFilterRequest;
import com.agai.examgen.dto.response.QuestionBankResponse;
import com.agai.examgen.dto.response.LearningObjectiveResponse;
import com.agai.examgen.entity.*;
import com.agai.examgen.repository.*;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class QuestionBankService {

    private final QuestionRepository questionRepository;
    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;
    private final LessonRepository lessonRepository;
    private final LearningObjectiveRepository learningObjectiveRepository;
    private final ModelMapper modelMapper;

    @Transactional(readOnly = true)
    public List<QuestionBankResponse> getFilteredQuestions(QuestionBankFilterRequest filterRequest) {
        List<Question> questions;

        if (filterRequest.getLearningObjectiveIds() != null && !filterRequest.getLearningObjectiveIds().isEmpty()) {
            questions = questionRepository.findByLearningObjectiveIds(filterRequest.getLearningObjectiveIds());
        } else {
            questions = questionRepository.findByFilters(
                filterRequest.getSubjectId(),
                filterRequest.getGradeId(),
                filterRequest.getLessonId(),
                filterRequest.getQuestionType(),
                filterRequest.getLevel()
            );
        }

        if (filterRequest.getKeyword() != null && !filterRequest.getKeyword().trim().isEmpty()) {
            String keyword = filterRequest.getKeyword().trim();
            questions = questions.stream()
                    .filter(q -> q.getQuestionText().toLowerCase().contains(keyword.toLowerCase()))
                    .collect(Collectors.toList());
        }

        return questions.stream()
                .map(this::convertToQuestionBankResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<QuestionBankResponse> getQuestionsBySubject(Long subjectId) {
        List<Question> questions = questionRepository.findBySubjectId(subjectId);
        return questions.stream()
                .map(this::convertToQuestionBankResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<QuestionBankResponse> getQuestionsByLesson(Long lessonId) {
        List<Question> questions = questionRepository.findByLessonId(lessonId);
        return questions.stream()
                .map(this::convertToQuestionBankResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<QuestionBankResponse> searchQuestions(String keyword) {
        List<Question> questions = questionRepository.findByQuestionTextContaining(keyword);
        return questions.stream()
                .map(this::convertToQuestionBankResponse)
                .collect(Collectors.toList());
    }

    public void incrementQuestionUsage(Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));
        question.setUsageCount(question.getUsageCount() + 1);
        questionRepository.save(question);
    }

    public void saveQuestionsToBank(List<Question> questions, Teacher teacher) {
        for (Question question : questions) {
            question.setCreatedBy(teacher);
            if (question.getUsageCount() == null) {
                question.setUsageCount(0);
            }
        }
        questionRepository.saveAll(questions);
    }

    @Transactional(readOnly = true)
    public Long getQuestionCountByLesson(Long lessonId) {
        return questionRepository.countByLessonId(lessonId);
    }

    @Transactional(readOnly = true)
    public List<QuestionBankResponse> getQuestionsByIds(List<Long> questionIds) {
        List<Question> questions = questionRepository.findAllById(questionIds);
        return questions.stream()
                .map(this::convertToQuestionBankResponse)
                .collect(Collectors.toList());
    }

    private QuestionBankResponse convertToQuestionBankResponse(Question question) {
        QuestionBankResponse response = new QuestionBankResponse();
        response.setId(question.getId());
        response.setQuestionText(question.getQuestionText());
        response.setQuestionType(question.getQuestionType());
        response.setLevel(question.getLevel());
        response.setCorrectAnswer(question.getCorrectAnswer());
        response.setExplanation(question.getExplanation());
        response.setUsageCount(question.getUsageCount());
        response.setDifficultyScore(question.getDifficultyScore());
        response.setCreatedAt(question.getCreatedAt());

        if (question.getLesson() != null) {
            response.setLessonId(question.getLesson().getId());
            response.setLessonTitle(question.getLesson().getTitle());

            if (question.getLesson().getSubject() != null) {
                response.setSubjectId(question.getLesson().getSubject().getId());
                response.setSubjectName(question.getLesson().getSubject().getName());
            }

            if (question.getLesson().getGrade() != null) {
                response.setGradeId(question.getLesson().getGrade().getId());
                response.setGradeName(question.getLesson().getGrade().getName());
            }
        }

        if (question.getCreatedBy() != null) {
            response.setCreatedByName(question.getCreatedBy().getFullName());
        }

        if (question.getLearningObjectives() != null) {
            response.setLearningObjectives(
                question.getLearningObjectives().stream()
                    .map(obj -> modelMapper.map(obj, LearningObjectiveResponse.class))
                    .collect(Collectors.toList())
            );
        }

        if (question.getOptions() != null) {
            QuestionBankResponse.OptionResponse optionResponse = new QuestionBankResponse.OptionResponse();
            optionResponse.setOptionA(question.getOptions().getOptionA());
            optionResponse.setOptionB(question.getOptions().getOptionB());
            optionResponse.setOptionC(question.getOptions().getOptionC());
            optionResponse.setOptionD(question.getOptions().getOptionD());
            response.setOptions(List.of(optionResponse));
        }

        return response;
    }
}