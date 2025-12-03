package org.fatmansoft.teach.models;

import javax.persistence.*;

@Entity
@Table(	name = "activityStudent",
        uniqueConstraints= {
        }
)
public class ActivityStudent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer activityStudentId;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne
    @JoinColumn(name = "activity_id")
    private Activity activity;

    public Integer getActivityStudentId() {
        return activityStudentId;
    }

    public void setActivityStudentId(Integer activityStudentId) {
        this.activityStudentId = activityStudentId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Activity getActivity() {
        return activity;
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
    }
}
