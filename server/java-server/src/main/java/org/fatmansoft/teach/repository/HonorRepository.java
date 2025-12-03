package org.fatmansoft.teach.repository;

import org.fatmansoft.teach.models.Honor;
import org.fatmansoft.teach.models.Score;
import org.fatmansoft.teach.models.SocialPractice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HonorRepository  extends JpaRepository<Honor,Integer>{
    List<Honor> findByStudentStudentId(Integer studentId);
    @Query(value = "from Honor where (?1='' or name like %?1% or num like %?1%) and (?2=0 or student.studentId=?2 )")
    List<Honor> findByStudentNumName(String numName, Integer studentId);
//    @Query(value = "from Honor where num like %?1%")
    Optional<Honor> findByNum(String num);
}