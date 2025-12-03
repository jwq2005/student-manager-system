package com.teach.javafx.controller;

import com.teach.javafx.request.HttpRequestUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;

import java.util.List;
import java.util.Map;

public class ActivityStatisticsController {

    private ObservableList<Map> observableList= FXCollections.observableArrayList();
    @FXML
    private PieChart pieChart;   //成绩分布饼图控件
    private Integer activityId = null;  //学生主键
    private ActivityController activityController= null;
    public void setActivityController(ActivityController activityController) {
        this.activityController = activityController;
    }
    @FXML
    public void init(){
        DataRequest req = new DataRequest();
        DataResponse res;
        res = HttpRequestUtil.request("/api/activity/getActivityIntroduceData",req);
        if(res.getCode() != 0)
            return;
        Map data =(Map)res.getData();
        List<Map> typeList = (List)data.get("typeList");
        for (Map m: typeList) {
            observableList.addAll(FXCollections.observableArrayList(m));
        }



        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        for(Map m:typeList) {
            chartData.add(new PieChart.Data(m.get("title").toString(),Double.parseDouble(m.get("value").toString())));
        }
        pieChart.setData(chartData);  //成绩分类表显示
    }
    @FXML
    public void cancelButtonClick(){
        activityController.doClose("cancel",null);
    }
    public void showDialog(Map data){

    }
}
