package com.agai.examgen.repository;

import com.agai.examgen.entity.KnowledgeSource;
import com.agai.examgen.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KnowledgeSourceRepository extends JpaRepository<KnowledgeSource, Long> {

    List<KnowledgeSource> findByLessonId(Long lessonId);

    List<KnowledgeSource> findByUploadedBy(Teacher teacher);

    List<KnowledgeSource> findBySourceType(KnowledgeSource.SourceType sourceType);

    @Query("SELECT ks FROM KnowledgeSource ks WHERE ks.lesson.subject.id = :subjectId")
    List<KnowledgeSource> findBySubjectId(@Param("subjectId") Long subjectId);

    @Query("SELECT ks FROM KnowledgeSource ks WHERE ks.lesson.grade.id = :gradeId")
    List<KnowledgeSource> findByGradeId(@Param("gradeId") Long gradeId);

    List<KnowledgeSource> findByContentTypeContaining(String contentType);

    @Query("SELECT ks FROM KnowledgeSource ks WHERE ks.fileName LIKE %:filename% OR ks.originalFileName LIKE %:filename%")
    List<KnowledgeSource> findByFileNameContaining(@Param("filename") String filename);
}