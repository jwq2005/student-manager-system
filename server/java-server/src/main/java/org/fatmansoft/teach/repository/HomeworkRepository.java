package org.fatmansoft.teach.repository;

import org.fatmansoft.teach.models.Homework;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HomeworkRepository extends JpaRepository<Homework,Integer> {

    Optional<Homework> findByHomeworkId(Integer homeworkId);
    @Query(value="from Homework where teacherCourse.teacherCourseId=?1")
    List<Homework> findByTeacherCourseId(Integer teacherCourseId);
    @Query(value="from Homework where teacherCourse.teacher.teacherId=?1")
    List<Homework> findByTeacherId(Integer teacherId);
}
