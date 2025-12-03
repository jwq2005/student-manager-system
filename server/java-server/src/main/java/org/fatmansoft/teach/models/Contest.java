package org.fatmansoft.teach.models;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import javax.validation.constraints.Size;

@Entity
@Table(	name = "contest",
        uniqueConstraints = {
        })
public class Contest {
        public Integer getContestId() {
                return contestId;
        }

        public void setContestId(Integer contestId) {
                this.contestId = contestId;
        }

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer contestId;

        @OneToOne
        @JoinColumn(name="practice_id")
        @JsonIgnore
        private Practice practice;


        @ManyToOne
        @JoinColumn(name = "student_id")
        private Student student;

        @Size(max = 20)
        private String category;


        @Size(max = 20)
        private String award;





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


        public String getCategory() {return category;}

        public void setCategory(String category) {this.category = category;}

        public String getAward() {return award;}

        public void setAward(String award) {this.award = award;}



}

