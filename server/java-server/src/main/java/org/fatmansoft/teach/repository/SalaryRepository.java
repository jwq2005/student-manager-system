package org.fatmansoft.teach.repository;

import org.fatmansoft.teach.models.Salary;
import org.fatmansoft.teach.models.StudentFamily;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalaryRepository extends JpaRepository<Salary,Integer> {
    @Query(value="from Salary where (?1=0 or teacher.teacherId=?1) ")
    List<Salary> findByTeacherId(Integer teacherId);
    List<Salary> findByTeacherTeacherId(Integer teacherId);

}
