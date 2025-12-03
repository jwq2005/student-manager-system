package org.fatmansoft.teach.repository;


import org.fatmansoft.teach.models.Honor;
import org.fatmansoft.teach.models.Leave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Leave 数据操作接口，主要实现Score数据的查询操作
 * List<Leave> findByStudentStudentId(Integer studentId);  根据关联的Student的student_id查询获得List<Leave>对象集合,  命名规范
 */

@Repository
public interface LeaveRepository extends JpaRepository<Leave,Integer> {
    List<Leave> findByStudentStudentId(Integer studentId);

    @Query(value="from Leave where student.studentId=?1" )
    List<Leave> findByStudentId(Integer studentId);
    @Query(value = "from Leave where (?1='' or student.person.name like %?1% or student.person.num like %?1%) and (?2=0 or student.studentId=?2 )")
    List<Leave> findByStudentNumName(String numName, Integer studentId);




}
