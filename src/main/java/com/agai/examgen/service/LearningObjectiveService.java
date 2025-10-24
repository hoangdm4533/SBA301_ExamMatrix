package com.agai.examgen.service;

import com.agai.examgen.dto.request.LearningObjectiveRequest;
import com.agai.examgen.dto.response.LearningObjectiveResponse;
import com.agai.examgen.entity.LearningObjective;
import com.agai.examgen.entity.Lesson;
import com.agai.examgen.repository.LearningObjectiveRepository;
import com.agai.examgen.repository.LessonRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class LearningObjectiveService {

    private final LearningObjectiveRepository learningObjectiveRepository;
    private final LessonRepository lessonRepository;
    private final ModelMapper modelMapper;

    public List<LearningObjectiveResponse> getObjectivesByLessonId(Long lessonId) {
        List<LearningObjective> objectives = learningObjectiveRepository.findByLessonId(lessonId);
        return objectives.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<LearningObjectiveResponse> getObjectivesBySubjectId(Long subjectId) {
        List<LearningObjective> objectives = learningObjectiveRepository.findBySubjectId(subjectId);
        return objectives.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<LearningObjectiveResponse> getCustomObjectives() {
        List<LearningObjective> objectives = learningObjectiveRepository.findByIsCustomTrue();
        return objectives.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public LearningObjectiveResponse createObjective(LearningObjectiveRequest request) {
        Lesson lesson = lessonRepository.findById(request.getLessonId())
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        LearningObjective objective = new LearningObjective();
        objective.setDescription(request.getDescription());
        objective.setLesson(lesson);
        objective.setIsCustom(request.getIsCustom());

        LearningObjective saved = learningObjectiveRepository.save(objective);
        return convertToResponse(saved);
    }

    public LearningObjectiveResponse updateObjective(Long id, LearningObjectiveRequest request) {
        LearningObjective objective = learningObjectiveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Learning objective not found"));

        objective.setDescription(request.getDescription());
        if (request.getLessonId() != null) {
            Lesson lesson = lessonRepository.findById(request.getLessonId())
                    .orElseThrow(() -> new RuntimeException("Lesson not found"));
            objective.setLesson(lesson);
        }

        LearningObjective updated = learningObjectiveRepository.save(objective);
        return convertToResponse(updated);
    }

    public void deleteObjective(Long id) {
        learningObjectiveRepository.deleteById(id);
    }

    public List<LearningObjectiveResponse> searchObjectives(String keyword) {
        List<LearningObjective> objectives = learningObjectiveRepository.findByDescriptionContaining(keyword);
        return objectives.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private LearningObjectiveResponse convertToResponse(LearningObjective objective) {
        LearningObjectiveResponse response = modelMapper.map(objective, LearningObjectiveResponse.class);
        if (objective.getLesson() != null) {
            response.setLessonId(objective.getLesson().getId());
            response.setLessonTitle(objective.getLesson().getTitle());
        }
        return response;
    }
}