package org.fatmansoft.teach.models;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * Course 课程表实体类  保存课程的的基本信息信息，
 * Integer courseId 人员表 course 主键 course_id
 * String num 课程编号
 * String name 课程名称
 * Integer credit 学分
 * Course preCourse 前序课程 pre_course_id 关联前序课程的主键 course_id
 */
@Entity
@Table(	name = "course",
        uniqueConstraints = {
        })
public class Course implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer courseId;


    @Size(max = 50)
    private String courseName;//课程名称
    @Size(max = 50)
    private String openingUnit;//开课单位
    @Size(max = 20)
    private String courseNum;//课程编号

    @Size(max = 20)
    private String totalHours;//总学时
    @Size(max = 20)
    private String credit;//学分
    @Size(max = 50)
    private String courseProperty;//课程属性
    @Size(max = 50)
    private String courseNature;//课程性质

    @ManyToOne
    @JoinColumn(name="pre_course_id")
    private Course preCourse;

    @Size(max = 50)
    private String material;//教材
    @Size(max = 50)
    private String courseWare;//课件
    @Size(max = 50)
    private String reference;//参考资料

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public String getCourseWare() {
        return courseWare;
    }

    public void setCourseWare(String courseWare) {
        this.courseWare = courseWare;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getOpeningUnit() {
        return openingUnit;
    }

    public void setOpeningUnit(String openingUnit) {
        this.openingUnit = openingUnit;
    }

    public String getTotalHours() {
        return totalHours;
    }

    public void setTotalHours(String totalHours) {
        this.totalHours = totalHours;
    }

    public void setCredit(String credit) {
        this.credit = credit;
    }

    public String getCourseProperty() {
        return courseProperty;
    }

    public String getCredit() {
        return credit;
    }

    public void setCourseProperty(String courseProperty) {
        this.courseProperty = courseProperty;
    }

    public String getCourseNature() {
        return courseNature;
    }

    public void setCourseNature(String courseNature) {
        this.courseNature = courseNature;
    }

    public Integer getCourseId() {
        return courseId;
    }

    public void setCourseId(Integer courseId) {
        this.courseId = courseId;
    }

    public String getCourseNum() {
        return courseNum;
    }

    public void setCourseNum(String courseNum) {
        this.courseNum = courseNum;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }



    public Course getPreCourse() {
        return preCourse;
    }

    public void setPreCourse(Course preCourse) {
        this.preCourse = preCourse;
    }

//    public String getPreCourseId() {
//        return preCourseId;
//    }
//
//    public void setPreCourseId(String preCourseId) {
//        this.preCourseId = preCourseId;
//    }

}
