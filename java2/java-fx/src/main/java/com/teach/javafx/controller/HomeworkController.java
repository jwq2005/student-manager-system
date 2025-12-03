package com.teach.javafx.controller;

import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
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

public class HomeworkController {
    @FXML
    private TableView<Map> dataTableView;

    @FXML
    private TableColumn<Map,String> courseNameColumn;

    @FXML
    private TableColumn<Map,String> contentColumn;

    @FXML
    private TableColumn<Map,String> classTimeColumn;
    @FXML
    private TableColumn<Map, Button> editColumn;
    private Integer homeworkId = null;

    private ArrayList<Map> homeworkList = new ArrayList();  // 学生信息列表数据
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表

    @FXML
    private ComboBox<OptionItem> teacherCourseComboBox;



    private List<OptionItem> teacherCourseList;


    private HomeworkEditController homeworkEditController = null;
    private Stage stage = null;

    public List<OptionItem> getTeacherCourseList(){return teacherCourseList;}



    @FXML
    private void onQueryButtonClick(){
        Integer teacherCourseId = 0;
        OptionItem op;
        op = teacherCourseComboBox.getSelectionModel().getSelectedItem();
        if(op != null)
            teacherCourseId = Integer.parseInt(op.getValue());
        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("teacherCourseId",teacherCourseId);
        res = HttpRequestUtil.request("/api/homework/getHomeworkList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            homeworkList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();
    }

    private void setTableViewData() {
        observableList.clear();
        Map map;
        Button editButton;
        for (int j = 0; j < homeworkList.size(); j++) {
            map = homeworkList.get(j);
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
    public void editItem(String name){
        if(name == null)
            return;
        int j = Integer.parseInt(name.substring(4,name.length()));
        Map data = homeworkList.get(j);
        initDialog();
        homeworkEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();

    }
    @FXML
    public void initialize() {
        DataRequest req =new DataRequest();
        teacherCourseList = HttpRequestUtil.requestOptionItemList("/api/homework/getTeacherCourseItemOptionList",req); //从后台获取所有学生信息列表集合//从后台获取所有学生信息列表集合
        OptionItem item = new OptionItem(null,"0","请选择");
        teacherCourseComboBox.getItems().addAll(item);
        teacherCourseComboBox.getItems().addAll(teacherCourseList);
        dataTableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        onQueryButtonClick();

        classTimeColumn.setCellValueFactory(new MapValueFactory<>("class time"));
        courseNameColumn.setCellValueFactory(new MapValueFactory<>("courseName"));
        contentColumn.setCellValueFactory(new MapValueFactory<>("content"));
        editColumn.setCellValueFactory(new MapValueFactory<>("edit"));


    }

    private void initDialog() {
        if(stage!= null)
            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("homework-edit.fxml"));
            scene = new Scene(fxmlLoader.load(), 450, 376);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("作业录入对话框");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            homeworkEditController = (HomeworkEditController) fxmlLoader.getController();
            homeworkEditController.setHomeworkController(this);
            homeworkEditController.init();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public void doClose(String cmd, Map data) {
        MainApplication.setCanClose(true);
        stage.close();
        if(!"ok".equals(cmd))
            return;
        DataResponse res;
        Integer teacherCourseId = CommonMethod.getInteger(data,"teacherCourseId");
        if(teacherCourseId == null) {
            MessageDialog.showDialog("没有选中课程不能添加保存！");
            return;
        }
        DataRequest req =new DataRequest();
        req.add("teacherCourseId",teacherCourseId);
        req.add("homeworkId",CommonMethod.getInteger(data,"homeworkId"));
        req.add("content",CommonMethod.getString(data,"content"));

        req.add("class time",CommonMethod.getString(data,"class time"));

        res = HttpRequestUtil.request("/api/homework/homeworkSave",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            onQueryButtonClick();
        }
    }
    @FXML
    private void onAddButtonClick() {
        if(teacherCourseComboBox == null){
            MessageDialog.showDialog("暂无教授课程，不能添加作业！");
            return;
        }
        initDialog();
        homeworkEditController.showDialog(null);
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
        homeworkEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();
    }
    @FXML
    private void onDeleteButtonClick() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if(form == null) {
            MessageDialog.showDialog("没有选择，不能删除");
            return;
        }
        int ret = MessageDialog.choiceDialog("确认要删除吗?");
        if(ret != MessageDialog.CHOICE_YES) {
            return;
        }
        Integer homeworkId = CommonMethod.getInteger(form,"homeworkId");
        DataRequest req = new DataRequest();
        req.add("homeworkId", homeworkId);
        DataResponse res = HttpRequestUtil.request("/api/homework/homeworkDelete",req);
        if(res.getCode() == 0) {
            onQueryButtonClick();
        }
        else {
            MessageDialog.showDialog(res.getMsg());
        }
    }

}
