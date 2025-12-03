package org.fatmansoft.teach.models;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import javax.validation.constraints.Size;

@Entity
@Table(	name = "lecture",
        uniqueConstraints = {
        })
public class Lecture {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer lectureId;

        @OneToOne
        @JoinColumn(name="practice_id")
        @JsonIgnore
        private Practice practice;


        @ManyToOne
        @JoinColumn(name = "student_id")
        private Student student;



        @Size(max = 20)
        private String lecturer;




        public Integer getLectureId() {return lectureId;}

        public void setLectureId(Integer lectureId) {this.lectureId = lectureId;}




        public Practice getPractice() {return practice;}

        public void setPractice(Practice practice) {
                this.practice = practice;
        }

        public Student getStudent() {
                return student;
        }

        public void setStudent(Student student) {
                this.student = student;
        }

        public String getLecturer() {return lecturer;}

        public void setLecturer(String lecturer) {this.lecturer = lecturer;}





}

