package com.teach.javafx.controller;

import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.MapValueFactory;
import javafx.stage.Stage;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StudentHomeworkController {
    @FXML
    private TableView<Map> dataTableView;

    @FXML
    private TableColumn<Map,String> courseNameColumn;

    @FXML
    private TableColumn<Map,String> contentColumn;

    @FXML
    private TableColumn<Map,String> classTimeColumn;
    private Integer homeworkId = null;

    private ArrayList<Map> homeworkList = new ArrayList();  // 学生信息列表数据
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表




    private List<OptionItem> teacherCourseList;


    private HomeworkEditController homeworkEditController = null;
    private Stage stage = null;
    public List<OptionItem> getTeacherCourseList(){return teacherCourseList;}



    @FXML
    private void onQueryButtonClick(){
        Integer courseId = 0;
        Integer userId=0;
        OptionItem op;

        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("userId",userId);
        res = HttpRequestUtil.request("/api/homework/getSelfHomeworkList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            homeworkList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();
    }
    private void setTableViewData() {
        observableList.clear();
        for (int j = 0; j < homeworkList.size(); j++) {
            observableList.addAll(FXCollections.observableArrayList(homeworkList.get(j)));
        }
        dataTableView.setItems(observableList);
    }
    @FXML
    public void initialize() {

        classTimeColumn.setCellValueFactory(new MapValueFactory<>("class time"));

        courseNameColumn.setCellValueFactory(new MapValueFactory<>("courseName"));
        contentColumn.setCellValueFactory(new MapValueFactory<>("content"));
        onQueryButtonClick();
    }

    @FXML
    protected void onRefreshButtonClick() {
        initialize();
    }
}
