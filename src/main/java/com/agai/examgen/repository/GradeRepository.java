package com.agai.examgen.repository;

import com.agai.examgen.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {

    @Query("SELECT g FROM Grade g JOIN g.lessons l WHERE l.subject.id = :subjectId")
    List<Grade> findBySubjectId(@Param("subjectId") Long subjectId);

    Optional<Grade> findByName(String name);
}
