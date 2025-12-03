package com.teach.javafx.controller;

import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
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

import java.util.Map;

public class AdminFamilyTableController {
    @FXML
    private TableView<Map> dataTableView;  //社会实践信息表

    @FXML
    private TableColumn<Map,String> nameColumn;   //学生信息表 编号列
    @FXML
    private TableColumn<Map,String> genderColumn; //学生信息表 名称列
    @FXML
    private TableColumn<Map,String> ageColumn;  //学生信息表 院系列
    @FXML
    private TableColumn<Map,String> cardColumn;  //学生信息表 院系列

    @FXML
    private TableColumn<Map,String> telephoneColumn; //学生信息表 专业列
    @FXML
    private TableColumn<Map,String> unitColumn; //学生信息表 班级列
    @FXML
    private TableColumn<Map,String> relationColumn; //学生信息表 证件号码列
    private StudentController studentController = null;

    private ArrayList<Map> studentFamilyList = new ArrayList();
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表
    public void setStudentController(StudentController studentController) {
        this.studentController = studentController;
    }

    private void setTableViewData() {
        observableList.clear();
        for (int j = 0; j < studentFamilyList.size(); j++) {
            observableList.addAll(FXCollections.observableArrayList(studentFamilyList.get(j)));
        }
        dataTableView.setItems(observableList);
    }
    @FXML
    public void initialize(Map data) {
//        data = dataTableView.getSelectionModel().getSelectedItem();
//        if(form == null) {
//            return;
//        }
        Integer studentId = CommonMethod.getInteger(data,"studentId");
        DataRequest req = new DataRequest();
        req.add("studentId",studentId);
        DataResponse res;
        res = HttpRequestUtil.request("/api/studentFamily/getStudentFamilyList2",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            studentFamilyList = (ArrayList<Map>)res.getData();
        }
        nameColumn.setCellValueFactory(new MapValueFactory<>("name"));
        ageColumn.setCellValueFactory(new MapValueFactory<>("age"));
        telephoneColumn.setCellValueFactory(new MapValueFactory<>("telephone"));
        unitColumn.setCellValueFactory(new MapValueFactory<>("unit"));
        relationColumn.setCellValueFactory(new MapValueFactory<>("relation"));//设置column要显示的值，从map中取得
        cardColumn.setCellValueFactory(new MapValueFactory<>("card"));
        genderColumn.setCellValueFactory(new MapValueFactory<>("genderName"));
        setTableViewData();
    }

}
