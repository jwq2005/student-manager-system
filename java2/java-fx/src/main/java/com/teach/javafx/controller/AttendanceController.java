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

public class AttendanceController {
    @FXML
    private TableView<Map> dataTableView;
    @FXML
    private TableColumn<Map,String> studentNumColumn;
    @FXML
    private TableColumn<Map,String> studentNameColumn;


    @FXML
    private TableColumn<Map,String> courseNameColumn;
    @FXML
    private TableColumn<Map,String> courseNumberColumn;
    @FXML
    private TableColumn<Map,String> absenceNumColumn;
    @FXML
    private TableColumn<Map,String> leaveNumColumn;
    @FXML
    private TableColumn<Map,String> editColumn;
    @FXML
    private TableColumn<Map,String> presentAllColumn;


    private ArrayList<Map> attendanceList = new ArrayList();  // 学生信息列表数据
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表
    @FXML
    private ComboBox<OptionItem> studentComboBox;


    private List<OptionItem> studentList;
    @FXML
    private ComboBox<OptionItem> teacherCourseComboBox;



    private List<OptionItem> teacherCourseList;
    private Integer attendanceId = null;

    private AttendanceEditController attendanceEditController = null;
    private Stage stage = null;
    public List<OptionItem> getStudentList() {
        return studentList;
    }
    public List<OptionItem> getTeacherCourseList(){return teacherCourseList;
    }



    @FXML
    private void onQueryButtonClick(){
        Integer teacherCourseId = 0;
        Integer studentId = 0;
        OptionItem op;
        op = studentComboBox.getSelectionModel().getSelectedItem();
        if(op != null)
            studentId = Integer.parseInt(op.getValue());
        op = teacherCourseComboBox.getSelectionModel().getSelectedItem();
        if(op != null)
            teacherCourseId = Integer.parseInt(op.getValue());
        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("studentId",studentId);
        req.add("teacherCourseId",teacherCourseId);
        res = HttpRequestUtil.request("/api/attendance/getAttendanceList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            attendanceList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();
    }

    private void setTableViewData() {
        observableList.clear();
        Map map;
        Button editButton;
        for (int j = 0; j < attendanceList.size(); j++) {
            map = attendanceList.get(j);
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
        Map data = attendanceList.get(j);
        initDialog();
        attendanceEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();

    }
    @FXML
    public void initialize() {
        studentNumColumn.setCellValueFactory(new MapValueFactory<>("studentNum"));
        studentNameColumn.setCellValueFactory(new MapValueFactory<>("studentName"));
        leaveNumColumn.setCellValueFactory(new MapValueFactory("leaveNum"));  //设置列值工程属性
        absenceNumColumn.setCellValueFactory(new MapValueFactory<>("absenceNum"));
        presentAllColumn.setCellValueFactory(new MapValueFactory<>("presentAll"));
        courseNameColumn.setCellValueFactory(new MapValueFactory<>("courseName"));
        courseNumberColumn.setCellValueFactory(new MapValueFactory<>("courseNumber"));


        editColumn.setCellValueFactory(new MapValueFactory<>("edit"));

        DataRequest req =new DataRequest();
        studentList = HttpRequestUtil.requestOptionItemList("/api/score/getStudentItemOptionList",req);
        teacherCourseList = HttpRequestUtil.requestOptionItemList("/api/attendance/getTeacherCourseItemOptionList",req); //从后台获取所有学生信息列表集合//从后台获取所有学生信息列表集合
        OptionItem item = new OptionItem(null,"0","请选择");
        studentComboBox.getItems().addAll(item);
        studentComboBox.getItems().addAll(studentList);
        teacherCourseComboBox.getItems().addAll(item);
        teacherCourseComboBox.getItems().addAll(teacherCourseList);
        dataTableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        onQueryButtonClick();
    }

    private void initDialog() {
        if(stage!= null)
            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("attendance-edit.fxml"));
            scene = new Scene(fxmlLoader.load(), 460, 340);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("出勤录入对话框");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            attendanceEditController = (AttendanceEditController) fxmlLoader.getController();
            attendanceEditController.setAttendanceController(this);
            attendanceEditController.init();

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
        Integer studentId = CommonMethod.getInteger(data,"studentId");
        if(studentId == null) {
            MessageDialog.showDialog("没有选中学生不能添加保存！");
            return;
        }
        Integer teacherCourseId = CommonMethod.getInteger(data,"teacherCourseId");
        if(teacherCourseId == null) {
            MessageDialog.showDialog("没有选中课程不能添加保存！");
            return;
        }
        DataRequest req =new DataRequest();
        req.add("teacherCourseId",teacherCourseId);
        req.add("studentId",studentId);
        req.add("studentName",CommonMethod.getInteger(data,"studentName"));
        req.add("studentNum",CommonMethod.getInteger(data,"studentNum"));
        req.add("attendanceId",CommonMethod.getInteger(data,"attendanceId"));
        req.add("absenceNum",CommonMethod.getInteger(data,"absenceNum"));
        req.add("leaveNum",CommonMethod.getInteger(data,"leaveNum"));
        req.add("presentAll",CommonMethod.getString(data,"presentAll"));

        res = HttpRequestUtil.request("/api/attendance/attendanceSave",req); //从后台获取所有学生信息列表集合

        if(res != null && res.getCode()== 0) {
            attendanceId = CommonMethod.getIntegerFromObject(res.getData());
            MessageDialog.showDialog("提交成功！");
            onQueryButtonClick();
        }
        else if (res != null) {
            MessageDialog.showDialog(res.getMsg());
        }
    }
    @FXML
    private void onAddButtonClick() {
        initDialog();
        attendanceEditController.showDialog(null);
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
        attendanceEditController.showDialog(data);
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
        Integer attendanceId = CommonMethod.getInteger(form,"attendanceId");
        DataRequest req = new DataRequest();
        req.add("attendanceId", attendanceId);
        DataResponse res = HttpRequestUtil.request("/api/attendance/attendanceDelete",req);
        if(res.getCode() == 0) {
            onQueryButtonClick();
        }
        else {
            MessageDialog.showDialog(res.getMsg());
        }
    }

}
