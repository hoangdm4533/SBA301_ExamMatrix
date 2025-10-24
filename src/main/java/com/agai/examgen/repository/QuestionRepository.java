package com.agai.examgen.repository;

import com.agai.examgen.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    // Existing methods
    List<Question> findByLessonId(Long lessonId);
    List<Question> findByLevel(Level level);
    List<Question> findByLessonIdAndLevel(Long lessonId, Level level);

    // Enhanced methods for question bank functionality
    List<Question> findByQuestionBank(QuestionBank questionBank);
    List<Question> findByQuestionBankId(Long questionBankId);
    List<Question> findByQuestionType(QuestionType questionType);
    List<Question> findByCreatedBy(Teacher teacher);

    // Complex queries for filtering
    @Query("SELECT q FROM Question q WHERE q.lesson.subject.id = :subjectId")
    List<Question> findBySubjectId(@Param("subjectId") Long subjectId);

    @Query("SELECT q FROM Question q WHERE q.lesson.grade.id = :gradeId")
    List<Question> findByGradeId(@Param("gradeId") Long gradeId);

    @Query("SELECT q FROM Question q WHERE q.lesson.id = :lessonId AND q.questionType = :questionType AND q.level = :level")
    List<Question> findByLessonIdAndQuestionTypeAndLevel(@Param("lessonId") Long lessonId,
                                                        @Param("questionType") QuestionType questionType,
                                                        @Param("level") Level level);

    // Learning objectives queries
    @Query("SELECT q FROM Question q JOIN q.learningObjectives lo WHERE lo.id = :objectiveId")
    List<Question> findByLearningObjectiveId(@Param("objectiveId") Long objectiveId);

    @Query("SELECT q FROM Question q JOIN q.learningObjectives lo WHERE lo.id IN :objectiveIds")
    List<Question> findByLearningObjectiveIds(@Param("objectiveIds") List<Long> objectiveIds);

    // Advanced filtering for question bank
    @Query("SELECT q FROM Question q WHERE " +
           "(:subjectId IS NULL OR q.lesson.subject.id = :subjectId) AND " +
           "(:gradeId IS NULL OR q.lesson.grade.id = :gradeId) AND " +
           "(:lessonId IS NULL OR q.lesson.id = :lessonId) AND " +
           "(:questionType IS NULL OR q.questionType = :questionType) AND " +
           "(:level IS NULL OR q.level = :level)")
    List<Question> findByFilters(@Param("subjectId") Long subjectId,
                                @Param("gradeId") Long gradeId,
                                @Param("lessonId") Long lessonId,
                                @Param("questionType") QuestionType questionType,
                                @Param("level") Level level);

    // Search functionality
    @Query("SELECT q FROM Question q WHERE q.questionText LIKE %:keyword%")
    List<Question> findByQuestionTextContaining(@Param("keyword") String keyword);

    // Statistics
    @Query("SELECT COUNT(q) FROM Question q WHERE q.lesson.id = :lessonId")
    Long countByLessonId(@Param("lessonId") Long lessonId);

    @Query("SELECT COUNT(q) FROM Question q WHERE q.questionBank.id = :questionBankId")
    Long countByQuestionBankId(@Param("questionBankId") Long questionBankId);
}

