package org.fatmansoft.teach.repository;

import org.fatmansoft.teach.models.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Course 数据操作接口，主要实现Course数据的查询操作
 */

@Repository
public interface CourseRepository extends JpaRepository<Course,Integer> {
    @Query(value = "from Course where ?1='' or courseNum like %?1% or courseName like %?1% ")
    List<Course> findCourseListByNumName(String numName);

    @Query(value = "select max(courseId) from Course")
    Integer getMaxId();
    @Query(value = "from Course where ?1='' or courseName like %?1% ")
    Optional<Course> findCourseListByCourseName(String courseName);
    @Query(value="from Course where courseId=?1" )
    List<Course> findByCourseId(Integer courseId);
    @Query(value="from Course where ?1='' or courseNum like %?1% ")
    Optional<Course> findCourseListByCourseNum(String num);
    @Query(value="from Course where courseNum like %?1% ")
    Optional<Course> findByCourseNum(String courseNum);
}
