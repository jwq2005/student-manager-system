package org.fatmansoft.teach.repository;

import org.fatmansoft.teach.models.Course;
import org.fatmansoft.teach.models.Score;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Score 数据操作接口，主要实现Score数据的查询操作
 * List<Score> findByStudentStudentId(Integer studentId);  根据关联的Student的student_id查询获得List<Score>对象集合,  命名规范
 */

@Repository
public interface ScoreRepository extends JpaRepository<Score,Integer> {
    List<Score> findByStudentStudentId(Integer studentId);
    @Query(value = "select max(scoreId) from Score")
    Integer getMaxId();

    @Query(value="from Score where (?1=0 or student.studentId=?1) and (?2=0 or teacherCourse.teacherCourseId=?2)" )
    List<Score> findByStudentTeacherCourse(Integer studentId, Integer teacherCourseId);

    @Query(value="from Score where (student.studentId=?1) and (teacherCourse.course.courseId=?2)" )
    List<Score> findByStudentCourseId(Integer studentId, Integer courseId);
    @Query(value="from Score where student.studentId=?1 and teacherCourse.teacherCourseId=?2" )
    List<Score> findByStudentTeacherCourseId(Integer studentId, Integer teacherCourseId);
    @Query(value="from Score where student.studentId=?1 and teacherCourse.teacherCourseId=?2" )
    Optional<Score> findByStudentTeacherCourseId2(Integer studentId, Integer teacherCourseId);
    @Query(value="from Score where student.studentId=?1 and (?2=0 or teacherCourse.course.courseName like %?2%)" )
    List<Score> findByStudentTeacherCourse(Integer studentId, String courseName);
    @Query(value="from Score where teacherCourse.teacherCourseId=?1" )
    List<Score> findByTeacherCourseId(Integer teacherCourseId);
    @Query(value="from Score where scoreId=?1" )
    List<Score> findByScoreId(Integer scoreId);
    @Query(value="from Score where teacherCourse.course.courseId=?1" )
    List<Score> findByTeacherCourseCourseId(Integer CourseId);

    @Query(value="from Score where teacherCourse.course.courseId=?1" )
    List<Score> findByCourseId(Integer courseId);
}
