package org.fatmansoft.teach.models;

import javax.persistence.*;

@Entity
@Table( name="salary",
        uniqueConstraints= {
        })
public class Salary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer salaryId;
    @ManyToOne
    @JoinColumn(name ="teacher_id")
    private Teacher teacher;
    private String date;//日期
    private Integer basicSalary;//基础工资
    private Integer deductedWage;//扣除的工资
    private Integer bonus;//奖金





    public Integer getSalaryId() {
        return salaryId;
    }

    public void setSalaryId(Integer salaryId) {
        this.salaryId = salaryId;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Integer getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(Integer basicSalary) {
        this.basicSalary = basicSalary;
    }

    public Integer getDeductedWage() {
        return deductedWage;
    }

    public void setDeductedWage(Integer deductedWage) {
        this.deductedWage = deductedWage;
    }

    public Integer getBonus() {
        return bonus;
    }

    public void setBonus(Integer bonus) {
        this.bonus = bonus;
    }

    public Integer getSum() {
        return bonus+basicSalary-deductedWage;
    }



    public Double getFax() {
        return getSum()*0.03;
    }



    public Double getFinalWage() {
        return (getSum()-getFax());
    }


}
