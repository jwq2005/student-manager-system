package org.fatmansoft.teach.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.fatmansoft.teach.util.ComDataUtil;

import javax.persistence.*;
import javax.validation.constraints.Size;

/**
 * Student学生表实体类 保存每个学生的信息，
 * Integer studentId 用户表 student 主键 student_id
 * Person person 关联到该用户所用的Person对象，账户所对应的人员信息 person_id 关联 person 表主键 person_id
 * String major 专业
 * String className 班级
 *年级
 */
@Entity
@Table(	name = "student",
        uniqueConstraints = {
        })
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer studentId;

    @OneToOne
    @JoinColumn(name="person_id")
    @JsonIgnore
    private Person person;

    @Size(max = 20)
    private String major;

    @Size(max = 50)
    private String className;

    @Size(max = 20)
    private String grade;

    @Size(max = 50)
    private String politicalProfile;

    @Size(max = 50)
    private String maritalStatus;

    @Size(max = 50)
    private String readingStatus;


    @Size(max = 50)
    private String nation;

    @Size(max = 50)
    private String ethnicGroup;

    public String getNation() {
        return nation;
    }

    public void setNation(String nation) {
        this.nation = nation;
    }

    public String getEthnicGroup() {
        return ethnicGroup;
    }

    public void setEthnicGroup(String ethnicGroup) {
        this.ethnicGroup = ethnicGroup;
    }

    public String getNativePlace() {
        return nativePlace;
    }

    public void setNativePlace(String nativeSpace) {
        this.nativePlace = nativeSpace;
    }

    @Size(max = 100)
    private String nativePlace;

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getGradeName() {
        return  ComDataUtil.getInstance().getDictionaryLabelByValue("XBM", grade);
    }

    public void setGradeName(String gradeName) {
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public Person getPerson() {
        return person;
    }

    public void setPerson(Person person) {
        this.person = person;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getNumName(){
        return person.getNum()+"-" + person.getName();
    }

    public String getPoliticalProfile() {
        return politicalProfile;
    }

    public void setPoliticalProfile(String politicalProfile) {
        this.politicalProfile = politicalProfile;
    }

    public String getPoliticalProfileName() {
        return  ComDataUtil.getInstance().getDictionaryLabelByValue("POL", politicalProfile);
    }

    public void setPoliticalProfileName(String politicalProfileName) {
    }

    public String getMaritalStatus() {
        return maritalStatus;
    }

    public void setMaritalStatus(String maritalStatus) {
        this.maritalStatus = maritalStatus;
    }

    public String getMaritalStatusName() {
        return  ComDataUtil.getInstance().getDictionaryLabelByValue("MAR", maritalStatus);
    }

    public void setMaritalStatusName(String maritalStatusName) {
    }

    public String getReadingStatus() {
        return readingStatus;
    }

    public void setReadingStatus(String readingStatus) {
        this.readingStatus = readingStatus;
    }

    public String getReadingStatusName() {
        return  ComDataUtil.getInstance().getDictionaryLabelByValue("REA", readingStatus);
    }

    public void setReadingStatusName(String readingStatusName) {
    }
}
