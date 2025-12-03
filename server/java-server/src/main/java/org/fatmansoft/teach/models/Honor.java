package org.fatmansoft.teach.models;

import javax.persistence.*;
import javax.validation.constraints.Size;
import java.io.Serializable;

//（4）学生荣誉信息管理（时间、荣誉类别、荣誉名称、单位、荣誉级别），
// 包括获得的各种称号奖励

@Entity
@Table(	name = "honor",
        uniqueConstraints = {
        })
public class Honor implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer honorId;
    @ManyToOne
    @JoinColumn(name="student_id")
    private Student student;

    @Size(max=10)
    private String num;
    @Size(max=10)
    private String time;

    @Size(max=10)
    private String category;
    @Size(max=30)
    private String name;
    @Size(max=10)
    private String unit;
    @Size(max=10)
    private String grade;

    public Integer getHonorId() {
        return honorId;
    }

    public void setHonorId(Integer honorId) {
        this.honorId = honorId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public String getNum() {
        return num;
    }

    public void setNum(String num) {
        this.num = num;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }
}




