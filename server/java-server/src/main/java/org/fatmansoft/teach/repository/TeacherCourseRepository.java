package org.fatmansoft.teach.repository;

import org.fatmansoft.teach.models.TeacherCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Course 数据操作接口，主要实现Course数据的查询操作
 */

@Repository
public interface TeacherCourseRepository extends JpaRepository<TeacherCourse,Integer> {

    List<TeacherCourse> findByTeacherTeacherId(Integer teacherId);
    @Query(value="from TeacherCourse where teacherCourseId=?1" )
    Optional<TeacherCourse> findByTeacherCourseId(Integer teacherId);

    List<TeacherCourse> findByCourseCourseId(Integer courseId);

    @Query(value="from TeacherCourse where (?1=0 or teacher.teacherId=?1) and (?2=0 or course.courseId=?2)" )
    List<TeacherCourse> findByTeacherCourse(Integer teacherId, Integer courseId);

    @Query(value="from TeacherCourse where teacher.teacherId=?1 and (?2=0 or course.courseName like %?2%)" )
    List<TeacherCourse> findByTeacherCourse(Integer teacherId, String courseName);
    @Query(value="from TeacherCourse where number=?1" )
    Optional<TeacherCourse> findByNumber(String number);
}
