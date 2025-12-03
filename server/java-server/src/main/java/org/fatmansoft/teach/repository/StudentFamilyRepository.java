package org.fatmansoft.teach.repository;

import org.fatmansoft.teach.models.Fee;
import org.fatmansoft.teach.models.SocialPractice;
import org.fatmansoft.teach.models.Student;
import org.fatmansoft.teach.models.StudentFamily;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentFamilyRepository extends JpaRepository<StudentFamily,Integer> {
    @Query(value="from StudentFamily where (card like %?1%) and (student.studentId=?2)")
    Optional<StudentFamily> findByCardStudentId(String card, Integer studentId);
    @Query(value="from StudentFamily where student.studentId=?1")
    List<StudentFamily> findByStudentId(Integer studentId);
    List<StudentFamily> findByStudentStudentId(Integer studentId);
}
