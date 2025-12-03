package org.fatmansoft.teach.models;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import javax.validation.constraints.Size;


@Entity
@Table(	name = "project",
        uniqueConstraints = {
        })
public class Project {


        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer projectId;

        @OneToOne
        @JoinColumn(name="practice_id")
        @JsonIgnore
        private Practice practice;


        @ManyToOne
        @JoinColumn(name = "student_id")
        private Student student;
        @ManyToOne
        @JoinColumn(name = "teacher_id")
        private Teacher teacher;


        @Size(max = 20)
        private String teamName;








        public Integer getProjectId() {return projectId;}

        public void setProjectId(Integer projectId) {this.projectId = projectId;}

        public Practice getPractice() {return practice;}

        public void setPractice(Practice practice) {this.practice = practice;}

        public Student getStudent() {return student;}

        public void setStudent(Student student) {this.student = student;}


        public String getTeamName() {return teamName;}

        public void setTeamName(String teamName) {this.teamName = teamName;}

        public Teacher getTeacher() {
                return teacher;
        }

        public void setTeacher(Teacher teacher) {
                this.teacher = teacher;
        }
}

