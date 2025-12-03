package org.fatmansoft.teach.models;

import javax.persistence.*;

@Entity
@Table(	name = "student_attendance",
        uniqueConstraints = {
        })
public class StudentAttendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer student_attendanceId;

    @ManyToOne
    @JoinColumn(name="score_id")
    private Score score;
}
