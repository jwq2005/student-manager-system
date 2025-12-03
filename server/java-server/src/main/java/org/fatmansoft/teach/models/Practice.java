package org.fatmansoft.teach.models;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Entity
@Table(	name = "practice",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "num"),
        })

public class Practice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer practiceId;


    @Size(max = 20)
    private String time;

    @Size(max = 20)
    private String place;

    @Size(max = 50)
    private String name;

    @NotBlank    // 字段非空
    @Size(max = 50)
    private String num;


    public Practice(){

    }



    public Integer getPracticeId() {return practiceId;}

    public void setPracticeId(Integer practiceId) {this.practiceId = practiceId;}



    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }


    public String getPlace() {
        return place;
    }

    public void setPlace(String place) {
        this.place = place;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNum() {
        return num;
    }

    public void setNum(String num) {
        this.num = num;
    }
}
