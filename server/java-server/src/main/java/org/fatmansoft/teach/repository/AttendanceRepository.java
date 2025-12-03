package org.fatmansoft.teach.repository;

import org.fatmansoft.teach.models.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance,Integer> {
//    @Query(value="from Attendance where (?1=0 or student.studentId=?1) and (?2=0 or course.courseId=?2)" )
//    List<Attendance> findByStudentTeacherCourseId(Integer studentId, Integer teacherCourseId);

    Optional<Attendance> findByAttendanceId(Integer AttendanceId);
    @Query(value="from Attendance where student.studentId=?1")
    List<Attendance> findByStudentId(Integer studentId);
}
