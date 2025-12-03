package org.fatmansoft.teach.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.fatmansoft.teach.models.Project;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository  extends JpaRepository<Project,Integer>{

    List<Project> findByStudentStudentId(Integer studentId);
    @Query(value = "from Project where (?1='' or practice.name like %?1% or practice.num like %?1%) and (?2=0 or student.studentId=?2 )")
    List<Project> findByStudentNumName(String numName, Integer studentId);


}
