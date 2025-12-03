package com.teach.javafx.controller;

import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.HttpRequestUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.MapValueFactory;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MyCourseScoreController extends ToolController {
    @FXML
    private TableView<Map> dataTableView;

    @FXML
    private TableColumn<Map,String> courseNameColumn;

    @FXML
    private TableColumn<Map,String> averMColumn;
    @FXML
    private TableColumn<Map,String> averGPAColumn;

    @FXML
    private TableColumn<Map,String> highestColumn;
    @FXML
    private TableColumn<Map,String> lowestColumn;



    private TeacherTeacherCourseController teacherTeacherCourseController = null;

    private ArrayList<Map> List = new ArrayList();
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表
    public void setTeacherTeacherCourseController(TeacherTeacherCourseController teacherTeacherCourseController) {
        this.teacherTeacherCourseController = teacherTeacherCourseController;
    }

    private void setTableViewData() {

        dataTableView.setItems(observableList);
    }
    public void showDialog(){
        setTableViewData();
    }
    @FXML
    public void initialize(Map data) {
        Integer teacherCourseId = CommonMethod.getInteger(data,"teacherCourseId");
        DataRequest req = new DataRequest();
        req.add("teacherCourseId",teacherCourseId);
        DataResponse res;
        res = HttpRequestUtil.request("/api/score/getMyStudentScoreData",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {

        }
        Map data1 =(Map)res.getData();
        List<Map> scoreList= (List)data1.get("list");
        for (Map m: scoreList) {

            observableList.addAll(FXCollections.observableArrayList(m));

        }
        courseNameColumn.setCellValueFactory(new MapValueFactory<>("courseName"));
        averMColumn.setCellValueFactory(new MapValueFactory<>("averM"));
        averGPAColumn.setCellValueFactory(new MapValueFactory<>("averGPA"));
        highestColumn.setCellValueFactory(new MapValueFactory<>("max"));//设置column要显示的值，从map中取得
        lowestColumn.setCellValueFactory(new MapValueFactory<>("min"));

        setTableViewData();
    }

}
