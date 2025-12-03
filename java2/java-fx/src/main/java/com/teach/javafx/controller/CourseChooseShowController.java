package com.teach.javafx.controller;

import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.HttpRequestUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.MapValueFactory;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.ArrayList;
import java.util.Map;

public class CourseChooseShowController extends ToolController {


    @FXML
    private TableView<Map> dataTableView;

    @FXML
    private TableColumn<Map,String> courseColumn;
    @FXML
    private TableColumn<Map,String> creditColumn;
    @FXML
    private TextField totalCreditField;
    @FXML
    private TableColumn<Map,String> totalHoursColumn;
    private ArrayList<Map> choosedCourseList; // 已选课程列表
    private CourseChooseTableController  courseChooseTableController = null;
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表

    @FXML
    public void initialize() {
    }

    public void setCourseChooseTableController(CourseChooseTableController courseChooseTableController) {
        this.courseChooseTableController = courseChooseTableController;
    }

    private void setTableViewData() {
        observableList.clear();//清除表格现有数据
        //将已选课程列表添加到表格中
        for (int j = 0; j < choosedCourseList.size(); j++) {
            observableList.addAll(FXCollections.observableArrayList(choosedCourseList.get(j)));
        }
        dataTableView.setItems(observableList);
    }

    public void init(){

        courseColumn.setCellValueFactory(new MapValueFactory<>("courseName"));
        creditColumn.setCellValueFactory(new MapValueFactory<>("credit"));
        totalHoursColumn.setCellValueFactory(new MapValueFactory<>("totalHours"));
        DataRequest req =new DataRequest();
        DataResponse res;
        res = HttpRequestUtil.request("/api/course/getChoosedCourseList", req);
        if(res!=null&&res.getCode()==0){
            choosedCourseList=(ArrayList<Map>) res.getData();
       }


    }
    public void showDialog(){
            DataRequest req = new DataRequest();
            DataResponse  res1;
            res1 = HttpRequestUtil.request("/api/course/getTotalCredits", req);
            if (res1 != null && res1.getCode() == 0) {
                Map data= (Map) res1.getData();

                totalCreditField.setText(CommonMethod.getString(data,"totalCredits"));
            }
            setTableViewData();
    }
}
