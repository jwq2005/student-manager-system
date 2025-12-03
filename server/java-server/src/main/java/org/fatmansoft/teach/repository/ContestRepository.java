package org.fatmansoft.teach.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.fatmansoft.teach.models.Contest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContestRepository  extends JpaRepository<Contest,Integer>{

    List<Contest> findByStudentStudentId(Integer studentId);
    @Query(value = "from Contest where (?1='' or practice.name like %?1% or practice.num like %?1%) and (?2=0 or student.studentId=?2 )")
    List<Contest> findByStudentNumName(String numName, Integer studentId);


}
