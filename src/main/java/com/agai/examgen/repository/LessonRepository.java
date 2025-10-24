package com.agai.examgen.repository;

import com.agai.examgen.entity.Lesson;
import com.agai.examgen.entity.Subject;
import com.agai.examgen.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findBySubjectId(Long subjectId);
    List<Lesson> findByGradeId(Long gradeId);
    List<Lesson> findByGradeIdOrderByLessonOrder(Long gradeId);

    @Query("SELECT l FROM Lesson l WHERE l.subject.id = :subjectId AND l.grade.id = :gradeId ORDER BY l.lessonOrder")
    List<Lesson> findBySubjectIdAndGradeIdOrderByLessonOrder(@Param("subjectId") Long subjectId, @Param("gradeId") Long gradeId);

    @Query("SELECT l FROM Lesson l WHERE l.subject.id = :subjectId AND l.grade.id = :gradeId")
    List<Lesson> findBySubjectIdAndGradeId(@Param("subjectId") Long subjectId, @Param("gradeId") Long gradeId);

    Optional<Lesson> findByTitleAndSubjectAndGrade(String title, Subject subject, Grade grade);
}
