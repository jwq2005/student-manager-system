package org.fatmansoft.teach.models;

import org.fatmansoft.teach.util.ComDataUtil;

import javax.persistence.*;

@Entity
@Table(	name = "leave"
)
public class Leave {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer leaveId;
    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;
    private String day1;
    private String day2;
    private String time1;
    private String time2;
    private String editStatus;

    public String getEditStatus() {
        return editStatus;
    }

    public void setEditStatus(String editStatus) {
        this.editStatus = editStatus;
    }

    public String getEditStatusName() {
        return  ComDataUtil.getInstance().getDictionaryLabelByValue("XBMagree", editStatus);
    }

    public void setEditStatusName(String editStatusName) {
    }

    private String phone;





    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }



    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }


    public Integer getLeaveId() {
        return leaveId;
    }

    public void setLeaveId(Integer leaveId) {
        this.leaveId = leaveId;
    }

    public String getDay1() {
        return day1;
    }

    public void setDay1(String day1) {
        this.day1 = day1;
    }

    public String getDay2() {
        return day2;
    }

    public void setDay2(String day2) {
        this.day2 = day2;
    }

    public String getTime1() {
        return time1;
    }

    public void setTime1(String time1) {
        this.time1 = time1;
    }

    public String getTime2() {
        return time2;
    }

    public void setTime2(String time2) {
        this.time2 = time2;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }


    private String reason;

}
