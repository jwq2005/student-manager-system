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

import java.util.ArrayList;
import java.util.Map;

public class MyScoreController extends ToolController {
    @FXML
    private TableView<Map> dataTableView;
    @FXML
    private TableColumn<Map,String> courseNumColumn;
    @FXML
    private TableColumn<Map,String> courseNameColumn;
    @FXML
    private TableColumn<Map,String> creditColumn;
    @FXML
    private TableColumn<Map,String> markColumn;
    @FXML
    private TableColumn<Map,String> gpaColumn;
    @FXML
    private TableColumn<Map,String> highestColumn;
    @FXML
    private TableColumn<Map,String> rankColumn;
    private ArrayList<Map> myCourseList = new ArrayList();

    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表
    private void setTableViewData() {
        observableList.clear();
        for (int j = 0; j < myCourseList.size(); j++) {
            observableList.addAll(FXCollections.observableArrayList(myCourseList.get(j)));
        }
        dataTableView.setItems(observableList);
    }
    @FXML
    protected void onRefreshButtonClick() {
        initialize();
    }
    @FXML
    public void initialize() {
        Integer userId=0;
        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("userId",userId);
        req.add("num","");
        res = HttpRequestUtil.request("/api/score/getMyCourseList",req); //从后台获取所有考勤信息列表集合
        if(res != null && res.getCode()== 0) {
            myCourseList = (ArrayList<Map>)res.getData();
        }



        courseNumColumn.setCellValueFactory(new MapValueFactory<>("courseNum"));
        courseNameColumn.setCellValueFactory(new MapValueFactory<>("courseName"));
        creditColumn.setCellValueFactory(new MapValueFactory<>("credit"));
        markColumn.setCellValueFactory(new MapValueFactory<>("mark"));
        gpaColumn.setCellValueFactory(new MapValueFactory<>("gpa"));
        highestColumn.setCellValueFactory(new MapValueFactory<>("highest"));

        setTableViewData();
    }
}
