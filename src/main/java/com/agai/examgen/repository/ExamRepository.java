package com.agai.examgen.repository;

import com.agai.examgen.entity.Exam;
import com.agai.examgen.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByTeacherId(Long teacherId);
    List<Exam> findByTeacher(Teacher teacher);
    List<Exam> findBySubjectId(Long subjectId);
    List<Exam> findByGradeId(Long gradeId);
}

