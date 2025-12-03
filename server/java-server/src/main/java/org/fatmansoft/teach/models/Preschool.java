package org.fatmansoft.teach.models;

import javax.persistence.*;
import javax.validation.constraints.Size;

@Entity
@Table(	name = "preschool",
        uniqueConstraints = {
        })
public class Preschool {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer preschoolId;
    @OneToOne
    @JoinColumn(name = "student_id")
    private Student student;

    @Size(max=100)
    private String prim;

    @Size(max=100)
    private String junior;

    @Size(max=100)
    private String senior;

    @Size(max=50)
    private String province;

    private String entranceExam;


    private String rank;

    public Integer getPreschoolId() {
        return preschoolId;
    }

    public void setPreschoolId(Integer preschoolId) {
        this.preschoolId = preschoolId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }


    public String getPrim() {
        return prim;
    }

    public void setPrim(String prim) {
        this.prim = prim;
    }

    public String getJunior() {
        return junior;
    }

    public void setJunior(String junior) {
        this.junior = junior;
    }

    public String getSenior() {
        return senior;
    }

    public void setSenior(String senior) {
        this.senior = senior;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getEntranceExam() {
        return entranceExam;
    }

    public void setEntranceExam(String entranceExam) {
        this.entranceExam = entranceExam;
    }

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }
}
