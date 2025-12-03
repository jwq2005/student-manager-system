package org.fatmansoft.teach.repository;

import org.fatmansoft.teach.models.Practice;
import org.fatmansoft.teach.models.Score;
import org.fatmansoft.teach.models.Technology;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TechnologyRepository extends JpaRepository<Technology,Integer> {
    List<Technology> findByStudentStudentId(Integer studentId);
    @Query(value = "from Technology where (?1='' or practice.name like %?1% or practice.num like %?1%) and (?2=0 or student.studentId=?2 )")
    List<Technology> findByStudentNumName(String numName, Integer studentId);
}