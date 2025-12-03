package org.fatmansoft.teach.models;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import javax.validation.constraints.Size;

@Entity
@Table(	name = "technology",
        uniqueConstraints = {
        })
public class Technology {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer technologyId;

    @OneToOne
    @JoinColumn(name="practice_id")
    @JsonIgnore
    private Practice practice;


    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;


    @Size(max = 20)
    private String isApply;






    public Integer getTechnologyId() {return technologyId;}

    public void setTechnologyId(Integer technology) {this.technologyId = technologyId;}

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


    public String getIsApply() {return isApply;}

    public void setIsApply(String isApply) {this.isApply = isApply;}





}

