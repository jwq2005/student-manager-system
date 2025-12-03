package org.fatmansoft.teach.repository;

import org.fatmansoft.teach.models.Internship;
import org.fatmansoft.teach.models.SocialPractice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InternshipRepository  extends JpaRepository<Internship,Integer> {
    List<Internship> findByStudentStudentId(Integer studentId);
    @Query(value = "from Internship where (?1='' or unit like %?1% or practice.num like %?1%) and (?2=0 or student.studentId=?2 )")
    List<Internship> findByStudentNumUnit(String numUnit, Integer studentId);

}
