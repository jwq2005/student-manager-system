package org.fatmansoft.teach.models;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import javax.validation.constraints.Size;

@Entity
@Table(	name = "social_practice",
        uniqueConstraints = {
        })
public class SocialPractice {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer socialPracticeId;

        @OneToOne
        @JoinColumn(name="practice_id")
        @JsonIgnore
        private Practice practice;


        @ManyToOne
        @JoinColumn(name = "student_id")
        private Student student;


        @Size(max = 20)
        private String category;






        public Integer getSocialPracticeId() {return socialPracticeId;}

        public void setSocialPracticeId(Integer socialPractice) {this.socialPracticeId = socialPracticeId;}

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




}

