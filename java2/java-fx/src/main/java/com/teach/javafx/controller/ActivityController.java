package com.teach.javafx.controller;


import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.HttpRequestUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.MapValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ActivityController extends ToolController {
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
    private TableColumn<Map,String> activityCoordinatorColumn;
    @FXML
    private TableColumn<Map,String> placeColumn;
    @FXML
    private TableColumn<Map,String> participantLimitColumn;
    @FXML
    private TableColumn<Map,String> availableSlotsColumn;
    @FXML
    private TableColumn<Map,String> editColumn;

    private Integer activityId=null;
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表
    private Stage stage = null;
    private List<Map> activityList = new ArrayList();  // 学生信息列表数据//list里面可以存放map
    private ActivityStatisticsController activityStatisticsController;
    private ActivityEditController activityEditController;
    public void editItem(String name){
        if(name == null)
            return;
        int j = Integer.parseInt(name.substring(4,name.length()));
        Map data = activityList.get(j);
        initDialog();
        activityEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();

    }
    @FXML
    public void initialize() {
        DataResponse res;
        DataRequest req =new DataRequest();

        req.add("num","");
        res = HttpRequestUtil.request("/api/activity/getActivityList",req); //从后台获取所有考勤信息列表集合
        if(res != null && res.getCode()== 0) {
            activityList = (ArrayList<Map>)res.getData();
        }
        //设置列值工程属性
        activityNumColumn.setCellValueFactory(new MapValueFactory("activityNum"));
        dateColumn.setCellValueFactory(new MapValueFactory("date"));
        typeColumn.setCellValueFactory(new MapValueFactory("type"));
        activityNameColumn.setCellValueFactory(new MapValueFactory("activityName"));
        placeColumn.setCellValueFactory(new MapValueFactory("place"));
        activityCoordinatorColumn.setCellValueFactory(new MapValueFactory("activityCoordinator"));
        participantLimitColumn.setCellValueFactory(new MapValueFactory("participantLimit"));
        availableSlotsColumn.setCellValueFactory(new MapValueFactory("availableSlots"));
        editColumn.setCellValueFactory(new MapValueFactory<>("edit"));

        onQueryButtonClick();
    }

    @FXML
    private void onQueryButtonClick(){

        DataResponse res;
        DataRequest req =new DataRequest();
        res = HttpRequestUtil.request("/api/activity/getActivityList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            activityList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();
    }
    private void setTableViewData() {
        observableList.clear();
        Map map;
        Button editButton;
        for (int j = 0; j < activityList.size(); j++) {
            map = activityList.get(j);
            editButton = new Button("编辑");
            editButton.setId("edit"+j);
            editButton.setStyle("-fx-background-color:#C89871; -fx-text-fill:white;");
            editButton.setOnAction(e->{
                editItem(((Button)e.getSource()).getId());
            });
            map.put("edit",editButton);
            observableList.addAll(FXCollections.observableArrayList(map));
        }
        dataTableView.setItems(observableList);
    }

    private void initDialog() {
//        if(stage!= null)
//            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("activity-edit.fxml"));
            scene = new Scene(fxmlLoader.load(), 460, 340);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("活动录入对话框");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            activityEditController = (ActivityEditController) fxmlLoader.getController();
            activityEditController.setActivityController(this);
            activityEditController.init();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    private void initDialog1() {
//        if(stage!= null)
//            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("activity-statistics-panel.fxml"));
            scene = new Scene(fxmlLoader.load(), 460, 340);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("活动统计数据");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            activityStatisticsController = (ActivityStatisticsController) fxmlLoader.getController();
            activityStatisticsController.setActivityController(this);
            activityStatisticsController.init();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @FXML
    protected void onDeleteButtonClick() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if(form == null) {
            MessageDialog.showDialog("没有选择，不能删除");
            return;
        }
        int ret = MessageDialog.choiceDialog("确认要删除吗?");
        if(ret != MessageDialog.CHOICE_YES) {
            return;
        }
        activityId = CommonMethod.getInteger(form,"activityId");
        DataRequest req = new DataRequest();
        req.add("activityId", activityId);
        DataResponse res = HttpRequestUtil.request("/api/activity/activityDelete",req);
        if(res.getCode() == 0) {
            MessageDialog.showDialog("删除成功！");
            onQueryButtonClick();
        }
        else {
            MessageDialog.showDialog(res.getMsg());
        }
    }
    @FXML
    private void onCheckClick() {
        initDialog1();
        activityStatisticsController.showDialog(null);
        MainApplication.setCanClose(false);
        stage.showAndWait();
    }
    @FXML
    private void onAddButtonClick() {
        initDialog();
        activityEditController.showDialog(null);
        MainApplication.setCanClose(false);
        stage.showAndWait();
    }
    @FXML
    private void onEditButtonClick() {
//        dataTableView.getSelectionModel().getSelectedItems();
        Map data = dataTableView.getSelectionModel().getSelectedItem();
        if(data == null) {
            MessageDialog.showDialog("没有选中，不能修改！");
            return;
        }
        initDialog();
        activityEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();
    }
    public void doClose(String cmd, Map data) {
        MainApplication.setCanClose(true);
        stage.close();
        if(!"ok".equals(cmd))
            return;
        DataResponse res;

        DataRequest req =new DataRequest();
        req.add("activityId",CommonMethod.getInteger(data,"activityId"));
        req.add("date",CommonMethod.getString(data,"date"));
        req.add("activity type",CommonMethod.getString(data,"activity type"));
        req.add("activityName",CommonMethod.getString(data,"activityName"));
        req.add("place",CommonMethod.getString(data,"place"));
        req.add("activityCoordinator",CommonMethod.getString(data,"activityCoordinator"));
        req.add("participantLimit",CommonMethod.getInteger(data,"participantLimit"));
        req.add("availableSlots",CommonMethod.getInteger(data,"availableSlots"));
        req.add("activityNum",CommonMethod.getString(data,"activityNum"));
        res = HttpRequestUtil.request("/api/activity/activitySave",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            onQueryButtonClick();
        }
        else{
            MessageDialog.showDialog("修改名额不得少于已报名人数，操作失败!");
            onQueryButtonClick();
        }
    }

}
