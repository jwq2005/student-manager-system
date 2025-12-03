package org.fatmansoft.teach.repository;


import org.fatmansoft.teach.models.Fee;
import org.fatmansoft.teach.models.Preschool;
import org.fatmansoft.teach.models.Score;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Preschool 数据操作接口，主要实现Preschool数据的查询操作
 * List<Preschool> findByStudentStudentId(Integer studentId);  根据关联的Student的student_id查询获得List<Preschool>对象集合,  命名规范
 */

@Repository
public interface PreschoolRepository extends JpaRepository<Preschool,Integer> {


    @Query(value="from Preschool where studentId=?1" )
    Optional<Preschool> findByStudentStudentId(Integer studentId);
    @Query(value="from Preschool where preschoolId=?1" )
    List<Preschool> findByPreschoolId(Integer studentId);
    @Query(value="from Preschool where ?1=0 or student.studentId=?1" )
    List<Preschool> findByStudentId(Integer studentId);

}
