package com.agai.examgen.repository;

import com.agai.examgen.entity.QuestionBank;
import com.agai.examgen.entity.Subject;
import com.agai.examgen.entity.Grade;
import com.agai.examgen.entity.Lesson;
import com.agai.examgen.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionBankRepository extends JpaRepository<QuestionBank, Long> {

    List<QuestionBank> findBySubject(Subject subject);

    List<QuestionBank> findByGrade(Grade grade);

    List<QuestionBank> findByLesson(Lesson lesson);

    List<QuestionBank> findByCreatedBy(Teacher teacher);

    List<QuestionBank> findBySubjectAndGrade(Subject subject, Grade grade);

    List<QuestionBank> findBySubjectAndGradeAndLesson(Subject subject, Grade grade, Lesson lesson);

    @Query("SELECT qb FROM QuestionBank qb WHERE qb.subject.id = :subjectId AND qb.grade.id = :gradeId")
    List<QuestionBank> findBySubjectIdAndGradeId(@Param("subjectId") Long subjectId, @Param("gradeId") Long gradeId);

    @Query("SELECT qb FROM QuestionBank qb WHERE qb.name LIKE %:name%")
    List<QuestionBank> findByNameContaining(@Param("name") String name);

    @Query("SELECT COUNT(q) FROM Question q WHERE q.questionBank.id = :questionBankId")
    Long countQuestionsByQuestionBankId(@Param("questionBankId") Long questionBankId);

    List<QuestionBank> findBySubjectId(Long subjectId);
}