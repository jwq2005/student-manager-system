package com.teach.javafx.controller;

import com.teach.javafx.request.HttpRequestUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.MapValueFactory;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ScoreStatisticsDetailsController {
    @FXML
    private TableView<Map> dataTableView;  //社会实践信息表
    @FXML
    private PieChart pieChart;   //成绩分布饼图控件
    @FXML
    private Label _1; //电话标签
    @FXML
    private Label _2; //电话标签
    @FXML
    private Label _3; //电话标签
    @FXML
    private Label _4; //电话标签
    @FXML
    private Label _5; //电话标签
    @FXML
    private TableColumn<Map,String> courseNameColumn;   //学生信息表 编号列
    @FXML
    private TableColumn<Map,String> teacherColumn; //学生信息表 名称列
    @FXML
    private TableColumn<Map,String> averMColumn;  //学生信息表 院系列
    @FXML
    private TableColumn<Map,String> averGPAColumn;  //学生信息表 院系列

    @FXML
    private TableColumn<Map,String> highestColumn; //学生信息表 专业列
    @FXML
    private TableColumn<Map,String> lowestColumn; //学生信息表 班级列

    private ScoreStatisticsController scoreStatisticsController = null;

    private ArrayList<Map> List = new ArrayList();
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表
    public void setScoreStatisticsController(ScoreStatisticsController scoreStatisticsController) {
        this.scoreStatisticsController = scoreStatisticsController;
    }

    private void setTableViewData() {
//        observableList.clear();
//        for (int j = 0; j < List.size(); j++) {
//            observableList.addAll(FXCollections.observableArrayList(List.get(j)));
//        }
        dataTableView.setItems(observableList);
    }
    @FXML
    public void initialize(Map data) {
//        data = dataTableView.getSelectionModel().getSelectedItem();
//        if(form == null) {
//            return;
//        }
        observableList.clear();

        Integer courseId = CommonMethod.getInteger(data,"courseId");
        DataRequest req = new DataRequest();
        req.add("courseId",courseId);
        DataResponse res;
        res = HttpRequestUtil.request("/api/score/getScoreIntroduceData",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {

        }
        Map data1 =(Map)res.getData();

        List<Map> scoreList= (List)data1.get("list");
        List<Map> List= (List)data1.get("distribution");
        String[] a=new String[5];
        int i=0;
            for(Map m:List) {
                a[i] =m.get("value").toString();
                i++;
            }

        for (Map m: List) {
            observableList.addAll(FXCollections.observableArrayList(m));
        }
        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        for(Map m:List) {
            chartData.add(new PieChart.Data(m.get("title").toString(),Double.parseDouble(m.get("value").toString())));
        }
        pieChart.setData(chartData);
        for (Map m: scoreList) {

            observableList.addAll(FXCollections.observableArrayList(m));

        }
        _1.setText(a[0]);
        _2.setText(a[1]);
        _3.setText(a[2]);
        _4.setText(a[3]);
        _5.setText(a[4]);

        courseNameColumn.setCellValueFactory(new MapValueFactory<>("courseName"));
        teacherColumn.setCellValueFactory(new MapValueFactory<>("teacher"));
        averMColumn.setCellValueFactory(new MapValueFactory<>("averM"));
        averGPAColumn.setCellValueFactory(new MapValueFactory<>("averGPA"));
        highestColumn.setCellValueFactory(new MapValueFactory<>("max"));//设置column要显示的值，从map中取得
        lowestColumn.setCellValueFactory(new MapValueFactory<>("min"));

        setTableViewData();
    }

}
