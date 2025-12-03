package org.fatmansoft.teach.repository;

import org.fatmansoft.teach.models.ActivityStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityStudentRepository extends JpaRepository<ActivityStudent,Integer> {
    List<ActivityStudent> findByStudentStudentId(Integer studentId);
    @Query(value="from ActivityStudent where (?1=0 or student.studentId=?1) and (?2=0 or activity.activityId=?2)" )
    List<ActivityStudent> findByStudentActivity(Integer studentId, Integer activityId);

    @Query(value="from ActivityStudent where student.studentId=?1 and (?2=0 or activity.activityName like %?2%)" )
    List<ActivityStudent> findByStudentActivityName(Integer studentId, String activityName);

    @Query(value = "select max(activityStudentId) from ActivityStudent ")
    Integer getMaxId();
}
