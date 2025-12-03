package org.fatmansoft.teach.models;

import javax.persistence.*;

@Entity
@Table( name="attendance",
        uniqueConstraints= {
        })
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer attendanceId;
    @ManyToOne
    @JoinColumn(name ="student_id")
    private Student student;
    @ManyToOne
    @JoinColumn(name ="teacherCourse_id")
    private TeacherCourse teacherCourse;

    private String absenceNum;//缺勤次数
    private String leaveNum;//请假次数
    private String presentAll;//是否全勤

    public Integer getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(Integer attendanceId) {
        this.attendanceId = attendanceId;
    }

    public TeacherCourse getTeacherCourse() {
        return teacherCourse;
    }

    public void setTeacherCourse(TeacherCourse teacherCourse) {
        this.teacherCourse = teacherCourse;
    }

    public String getAbsenceNum() {
        return absenceNum;
    }

    public void setAbsenceNum(String absenceNum) {
        this.absenceNum = absenceNum;
    }

    public String getLeaveNum() {
        return leaveNum;
    }

    public void setLeaveNum(String leaveNum) {
        this.leaveNum = leaveNum;
    }

    public String getPresentAll() {
        return presentAll;
    }

    public void setPresentAll(String presentAll) {
        this.presentAll = presentAll;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }
}
