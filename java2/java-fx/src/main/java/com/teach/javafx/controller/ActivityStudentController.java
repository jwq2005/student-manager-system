package com.teach.javafx.controller;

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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
//这个是学生看到的自己已经报名的活动
public class ActivityStudentController {
    @FXML
private TableView<Map> dataTableView;

    @FXML
    private TableColumn<Map,String> activityNameColumn;
    @FXML
    private TableColumn<Map,String> activityNumColumn;

    @FXML
    private TableColumn<Map,String> dateColumn;
    @FXML
    private TableColumn<Map,String> typeColumn;

    @FXML
    private TableColumn<Map,String> participantLimitColumn;
    @FXML
    private TableColumn<Map,String> availableSlotsColumn;


    private ArrayList<Map> activityStudentList = new ArrayList();  // 学生信息列表数据
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表





    private List<OptionItem> activityList;


    private ActivityStudentEditController activityStudentEditController = null;
    private Stage stage = null;

    public List<OptionItem> getActivityList(){return activityList;
    }
    @FXML
    protected void onRefreshButtonClick() {
        initialize();
    }
    @FXML
    public void initialize() {

        activityNameColumn.setCellValueFactory(new MapValueFactory("activityName"));  //设置列值工程属性
        activityNumColumn.setCellValueFactory(new MapValueFactory<>("activityNum"));
        availableSlotsColumn.setCellValueFactory(new MapValueFactory<>("availableSlots"));
        participantLimitColumn.setCellValueFactory(new MapValueFactory<>("participantLimit"));
        dateColumn.setCellValueFactory(new MapValueFactory("date"));  //设置列值工程属性
        typeColumn.setCellValueFactory(new MapValueFactory<>("type"));


        DataRequest req =new DataRequest();




        dataTableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        onQueryButtonClick();
    }


    @FXML
    private void onQueryButtonClick(){
        Integer activityId = 0;
        Integer userId = 0;

        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("userId",userId);
        req.add("activityId",activityId);
        res = HttpRequestUtil.request("/api/activityStudent/getSelfActivityStudentList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            activityStudentList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();
    }

    private void setTableViewData() {
        observableList.clear();
        Map map;
        for (int j = 0; j < activityStudentList.size(); j++) {
            map = activityStudentList.get(j);

            observableList.addAll(FXCollections.observableArrayList(map));
        }
        dataTableView.setItems(observableList);
    }





}
