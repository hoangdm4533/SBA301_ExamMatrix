package com.agai.examgen.service;

import com.agai.examgen.dto.request.QuestionRequest;
import com.agai.examgen.entity.Question;
import com.agai.examgen.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));
    }

    public Question createQuestion(QuestionRequest questionRequest) {
        Question question = new Question();
        question.setQuestionText(questionRequest.getQuestionText());
        question.setQuestionType(questionRequest.getQuestionType());
        question.setLevel(questionRequest.getLevel());
        question.setCorrectAnswer(questionRequest.getCorrectAnswer());

        return questionRepository.save(question);
    }

    public void deleteQuestion(Long id) {
        questionRepository.deleteById(id);
    }
}