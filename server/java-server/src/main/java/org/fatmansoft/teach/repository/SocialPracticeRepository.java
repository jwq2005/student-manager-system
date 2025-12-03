package org.fatmansoft.teach.repository;

import org.fatmansoft.teach.models.Score;
import org.fatmansoft.teach.models.SocialPractice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SocialPracticeRepository  extends JpaRepository<SocialPractice,Integer>{
    List<SocialPractice> findByStudentStudentId(Integer studentId);
    @Query(value = "from SocialPractice where (?1='' or practice.name like %?1% or practice.num like %?1%) and (?2=0 or student.studentId=?2 )")
    List<SocialPractice> findByStudentNumName(String numName, Integer studentId);
}
