package org.fatmansoft.teach.models;

import javax.persistence.*;

@Entity
@Table(	name = "activity",
        uniqueConstraints= {
}
)
public class Activity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer activityId;

    private String activityName;
    private String date;
    private String type;
    private String Num;
    private String activityCoordinator;
    private String place;
    private Integer participantLimit;
    private Integer availableSlots;

    public Integer getActivityId() {
        return activityId;
    }

    public void setActivityId(Integer activityId) {
        this.activityId = activityId;
    }



    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getActivityCoordinator() {
        return activityCoordinator;
    }

    public void setActivityCoordinator(String activityCoordinator) {
        this.activityCoordinator = activityCoordinator;
    }

    public String getPlace() {
        return place;
    }

    public void setPlace(String place) {
        this.place = place;
    }

    public Integer getParticipantLimit() {
        return participantLimit;
    }

    public void setParticipantLimit(Integer participantLimit) {
        this.participantLimit = participantLimit;
    }

    public Integer getAvailableSlots() {
        return availableSlots;
    }
    public String getAvailableSlotsString() {
        int a=getAvailableSlots();
        String line=String.valueOf(a);
        return line;
    }
    public String getParticipantLimitString(){int a=getParticipantLimit();
    String line=String.valueOf(a);
    return line;}

    public void setAvailableSlots(Integer availableSlots) {
        this.availableSlots = availableSlots;
    }

    public String getNum() {
        return Num;
    }

    public void setNum(String num) {
        Num = num;
    }
}
