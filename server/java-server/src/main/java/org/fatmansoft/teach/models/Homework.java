package org.fatmansoft.teach.models;

import javax.persistence.*;

@Entity
@Table( name="homework",
       uniqueConstraints= {
       })
public class Homework {
    @Id
    @GeneratedValue(strategy =GenerationType.IDENTITY)
    private Integer homeworkId;

    @ManyToOne
    @JoinColumn(name ="teacherCourse_id")
    private TeacherCourse teacherCourse;

    public TeacherCourse getTeacherCourse() {
        return teacherCourse;
    }

    public void setTeacherCourse(TeacherCourse teacherCourse) {
        this.teacherCourse = teacherCourse;
    }

    private String content;//作业内容

    private String classTime;//课次


    public String getClassTime() {
        return classTime;
    }

    public void setClassTime(String classTime) {
        this.classTime = classTime;
    }

    public Integer getHomeworkId() {
        return homeworkId;
    }

    public void setHomeworkId(Integer homeworkId) {
        this.homeworkId = homeworkId;
    }


    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }




}
