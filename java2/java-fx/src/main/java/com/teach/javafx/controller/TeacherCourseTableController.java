package com.teach.javafx.controller;

import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.controller.base.ToolController;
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

public class TeacherCourseTableController {
    @FXML
    private TableView<Map> dataTableView;
    @FXML
    private TableColumn<Map,String> courseNameColumn;
    @FXML
    private TableColumn<Map,String> openingUnitColumn;
    @FXML
    private TableColumn<Map, String> courseNumColumn;
    @FXML
    private TableColumn<Map,String> numberColumn;
    @FXML
    private TableColumn<Map,String> teacherNameColumn;
    @FXML
    private TableColumn<Map,String> teacherNumColumn;


    @FXML
    private TableColumn<Map,Integer> totalHoursColumn;
    @FXML
    private TableColumn<Map,Integer> creditColumn;
    @FXML
    private TableColumn<Map,String> coursePropertyColumn;
    @FXML
    private TableColumn<Map,String> courseNatureColumn;
    @FXML
    private TableColumn<Map,String> timeColumn;
    @FXML
    private TableColumn<Map,String> placeColumn;
    @FXML
    private TableColumn<Map, Button> editColumn;

    private ArrayList<Map> teacherCourseList = new ArrayList();
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表
    @FXML
    private ComboBox<OptionItem> teacherComboBox;


    private List<OptionItem> teacherList;
    @FXML
    private ComboBox<OptionItem> courseComboBox;


    private List<OptionItem> courseList;

    private Stage stage = null;
    public List<OptionItem> getTeacherList() {
        return teacherList;
    }
    public List<OptionItem> getCourseList() {
        return courseList;
    }
    private TeacherCourseEditController teacherCourseEditController = null;

    @FXML
    protected void onQueryButtonClick() {
        Integer teacherId = 0;
        Integer courseId = 0;
        OptionItem op;
        op = teacherComboBox.getSelectionModel().getSelectedItem();
        if(op != null)
            teacherId = Integer.parseInt(op.getValue());
        op = courseComboBox.getSelectionModel().getSelectedItem();
        if(op != null)
            courseId = Integer.parseInt(op.getValue());
        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("teacherId",teacherId);
        req.add("courseId",courseId);
        res = HttpRequestUtil.request("/api/teacherCourse/getTeacherCourseList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            teacherCourseList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();

    }
    private void setTableViewData() {
        observableList.clear();
        Map map;
        Button editButton;
        for (int j = 0; j < teacherCourseList.size(); j++) {
            map = teacherCourseList.get(j);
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
        Map data = teacherCourseList.get(j);
        initDialog();
        teacherCourseEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();

    }
    @FXML
    public void initialize() {
//        DataResponse response;
//        DataRequest request =new DataRequest();
//        request.add("numName","");
//        response = HttpRequestUtil.request("/api/teacherCourse/getTeacherCourseList",request); //从后台获取所有学生信息列表集合
//        if(response != null && response.getCode()== 0) {
//            teacherCourseList = (ArrayList<Map>)response.getData();
//        }
        //设置列值工程属性
        courseNameColumn.setCellValueFactory(new MapValueFactory<>("courseName"));
        openingUnitColumn.setCellValueFactory(new MapValueFactory<>("openingUnit"));
        courseNumColumn.setCellValueFactory(new MapValueFactory<>("courseNum"));
        numberColumn.setCellValueFactory(new MapValueFactory<>("number"));
        teacherNameColumn.setCellValueFactory(new MapValueFactory<>("teacherName"));
        teacherNumColumn.setCellValueFactory(new MapValueFactory<>("teacherNum"));
        totalHoursColumn.setCellValueFactory(new MapValueFactory<>("totalHours"));
        creditColumn.setCellValueFactory(new MapValueFactory<>("credit"));
        coursePropertyColumn.setCellValueFactory(new MapValueFactory<>("courseProperty"));
        courseNatureColumn.setCellValueFactory(new MapValueFactory<>("courseNature"));
        timeColumn.setCellValueFactory(new MapValueFactory<>("time"));
        placeColumn.setCellValueFactory(new MapValueFactory<>("place"));
        editColumn.setCellValueFactory(new MapValueFactory<>("edit"));


        DataRequest req =new DataRequest();
        teacherList = HttpRequestUtil.requestOptionItemList("/api/teacherCourse/getTeacherItemOptionList",req); //从后台获取所有学生信息列表集合
        courseList = HttpRequestUtil.requestOptionItemList("/api/teacherCourse/getCourseItemOptionList",req); //从后台获取所有学生信息列表集合
        OptionItem item = new OptionItem(null,"0","请选择");
        teacherComboBox.getItems().addAll(item);
        teacherComboBox.getItems().addAll(teacherList);
        courseComboBox.getItems().addAll(item);
        courseComboBox.getItems().addAll(courseList);
        dataTableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        onQueryButtonClick();
    }
    private void initDialog() {
        if(stage!= null)
            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("teacher-course-edit-dialog.fxml"));
            scene = new Scene(fxmlLoader.load(), 300, 260);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("教师课程录入对话框！");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            teacherCourseEditController = (TeacherCourseEditController) fxmlLoader.getController();
            teacherCourseEditController.setTeacherCourseTableController(this);
            teacherCourseEditController.init();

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
        Integer teacherId = CommonMethod.getInteger(data,"teacherId");
        if(teacherId == null) {
            MessageDialog.showDialog("没有选中教师不能添加保存！");
            return;
        }
        Integer courseId = CommonMethod.getInteger(data,"courseId");
        if(courseId == null) {
            MessageDialog.showDialog("没有选中课程不能添加保存！");
            return;
        }
        DataRequest req =new DataRequest();
        req.add("teacherId",teacherId);
        req.add("courseId",courseId);
        req.add("teacherCourseId",CommonMethod.getInteger(data,"teacherCourseId"));
        req.add("number",CommonMethod.getString(data,"number"));
        req.add("time",CommonMethod.getString(data,"time"));
        req.add("place",CommonMethod.getString(data,"place"));
        res = HttpRequestUtil.request("/api/teacherCourse/teacherCourseSave",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            onQueryButtonClick();
        }
    }
    @FXML
    private void onRefreshButtonClick() {initialize();}
    @FXML
    private void onAddButtonClick() {
        initDialog();
        teacherCourseEditController.showDialog(null);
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
        teacherCourseEditController.showDialog(data);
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
        Integer teacherCourseId = CommonMethod.getInteger(form,"teacherCourseId");
        DataRequest req = new DataRequest();
        req.add("teacherCourseId", teacherCourseId);
        DataResponse res = HttpRequestUtil.request("/api/teacherCourse/teacherCourseDelete",req);
        if(res.getCode() == 0) {
            onQueryButtonClick();
        }
        else {
            MessageDialog.showDialog(res.getMsg());
        }
    }





}
