package com.teach.javafx.controller;

import com.teach.javafx.request.HttpRequestUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.MapValueFactory;
import javafx.stage.Stage;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.ArrayList;
import java.util.Map;

public class TeacherTeacherCourseRankController {
    @FXML
    private TableView<Map> dataTableView;  //学生信息表

    @FXML
    private TableColumn<Map,String> gradeColumn;   //学生信息表 编号列
    @FXML
    private TableColumn<Map,String> numColumn; //学号
    @FXML
    private TableColumn<Map,String> genderColumn;
    @FXML
    private TableColumn<Map,String> nameColumn;  //学生信息表 院系列
    @FXML
    private TableColumn<Map,String> markColumn; //学生信息表 专业列
    @FXML
    private TableColumn<Map,String> classRankColumn; //班级排名
    @FXML
    private TableColumn<Map,String> allClassRankColumn; //年级排名

    private ObservableList<Map> observableList= FXCollections.observableArrayList();// TableView渲染列表
    private TeacherTeacherCourseController teacherTeacherCourseController= null;
    private Stage stage = null;
    private ArrayList<Map> classRankList = new ArrayList();




    //    private ArrayList<Map> dataList = new ArrayList();  // 学生信息列表数据
    public ArrayList<Map> getClassRankList() {
        return classRankList;
    }
    public void setTeacherTeacherCourseController(TeacherTeacherCourseController teacherTeacherCourseController) {
        this.teacherTeacherCourseController = teacherTeacherCourseController;
    }
    private void setTableViewData() {
        observableList.clear();
        for (int j = 0; j < classRankList.size(); j++) {
            observableList.addAll(FXCollections.observableArrayList(classRankList.get(j)));
        }
        dataTableView.setItems(observableList);
    }

    @FXML
    public void initialize(Map data) {

        Integer teacherCourseId = CommonMethod.getInteger(data,"teacherCourseId");
       Integer courseId = CommonMethod.getInteger(data,"courseId");
        DataRequest req = new DataRequest();
        req.add("teacherCourseId",teacherCourseId);
       req.add("courseId",courseId);
        DataResponse res;
        res = HttpRequestUtil.request("/api/score/getClassRankList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            classRankList = (ArrayList<Map>)res.getData();
        }
       //设置column要显示的值，从map中取得
        nameColumn.setCellValueFactory(new MapValueFactory<>("name"));

        numColumn.setCellValueFactory(new MapValueFactory<>("num"));
        genderColumn.setCellValueFactory(new MapValueFactory<>("gender"));
        gradeColumn.setCellValueFactory(new MapValueFactory<>("gradeName"));
        markColumn.setCellValueFactory(new MapValueFactory<>("mark"));
        classRankColumn.setCellValueFactory(new MapValueFactory<>("classRank"));//设置column要显示的值，从map中取得
        allClassRankColumn.setCellValueFactory(new MapValueFactory<>("gradeRank"));
        setTableViewData();
    }


    public void showDialog(){
        setTableViewData();
    }
}
