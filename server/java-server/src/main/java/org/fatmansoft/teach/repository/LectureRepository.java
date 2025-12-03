package org.fatmansoft.teach.repository;

import org.fatmansoft.teach.models.Lecture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LectureRepository extends JpaRepository<Lecture,Integer> {
    List<Lecture> findByStudentStudentId(Integer studentId);
    @Query(value = "from Lecture where (?1='' or practice.name like %?1% or practice.num like %?1%) and (?2=0 or student.studentId=?2 )")
    List<Lecture> findByStudentNumName(String numName, Integer studentId);
}
