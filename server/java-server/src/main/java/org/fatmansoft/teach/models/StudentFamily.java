package org.fatmansoft.teach.models;

import javax.persistence.*;
import javax.validation.constraints.Size;

@Entity
@Table(	name = "student_family",
        uniqueConstraints = {
        })
public class StudentFamily {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer studentFamilyId;

    @ManyToOne
    @JoinColumn(name="student_id")
    private Student student;
    @Size(max=10)
    private String relation;
    @Size(max=30)
    private String name;
    @Size(max=10)
    private String gender;
    @Size(max=10)
    private String age;
    @Size(max=50)
    private String unit;
    @Size(max=50)
    private String telephone;
    @Size(max=50)
    private String card;

    public String getCard() {
        return card;
    }

    public void setCard(String card) {
        this.card = card;
    }

    public Integer getStudentFamilyId() {
        return studentFamilyId;
    }

    public void setStudentFamilyId(Integer studentFamilyId) {
        this.studentFamilyId = studentFamilyId;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public String getRelation() {
        return relation;
    }

    public void setRelation(String relation) {
        this.relation = relation;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
}