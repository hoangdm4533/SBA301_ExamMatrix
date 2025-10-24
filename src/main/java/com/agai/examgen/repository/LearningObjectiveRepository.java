package com.agai.examgen.repository;

import com.agai.examgen.entity.LearningObjective;
import com.agai.examgen.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LearningObjectiveRepository extends JpaRepository<LearningObjective, Long> {

    List<LearningObjective> findByLessonId(Long lessonId);

    List<LearningObjective> findByLesson(Lesson lesson);

    List<LearningObjective> findByIsCustomTrue();

    List<LearningObjective> findByIsCustomFalse();

    @Query("SELECT lo FROM LearningObjective lo WHERE lo.lesson.id = :lessonId AND lo.isCustom = :isCustom")
    List<LearningObjective> findByLessonIdAndIsCustom(@Param("lessonId") Long lessonId, @Param("isCustom") Boolean isCustom);

    @Query("SELECT lo FROM LearningObjective lo WHERE lo.lesson.subject.id = :subjectId")
    List<LearningObjective> findBySubjectId(@Param("subjectId") Long subjectId);

    @Query("SELECT lo FROM LearningObjective lo WHERE lo.lesson.grade.id = :gradeId")
    List<LearningObjective> findByGradeId(@Param("gradeId") Long gradeId);

    @Query("SELECT lo FROM LearningObjective lo WHERE lo.description LIKE %:keyword%")
    List<LearningObjective> findByDescriptionContaining(@Param("keyword") String keyword);
}