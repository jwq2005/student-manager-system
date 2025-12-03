package com.teach.javafx.controller;

import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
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

public class StudentAttendanceController {
    @FXML
    private TableView<Map> dataTableView;

    @FXML
    private TableColumn<Map,String> courseNameColumn;
    @FXML
    private TableColumn<Map,String> absenceNumColumn;
    @FXML
    private TableColumn<Map,String> leaveNumColumn;

    @FXML
    private TableColumn<Map,String> presentAllColumn;


    private ArrayList<Map> attendanceList = new ArrayList();  // 学生信息列表数据
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表
    @FXML
    private ComboBox<OptionItem> teacherCourseComboBox;



    private List<OptionItem> teacherCourseList;


    private AttendanceEditController attendanceEditController = null;
    private Stage stage = null;

    public List<OptionItem> getTeacherCourseList(){return teacherCourseList;
    }



    @FXML
    private void onQueryButtonClick(){
        Integer teacherCourseId = 0;
        Integer userId = 0;
        OptionItem op;
        op = teacherCourseComboBox.getSelectionModel().getSelectedItem();
        if(op != null)
            teacherCourseId = Integer.parseInt(op.getValue());
        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("userId",userId);
        req.add("teacherCourseId",teacherCourseId);
        res = HttpRequestUtil.request("/api/attendance/getSelfAttendanceList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            attendanceList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();
    }

    private void setTableViewData() {
        observableList.clear();
        for (int j = 0; j < attendanceList.size(); j++) {
            observableList.addAll(FXCollections.observableArrayList(attendanceList.get(j)));
        }
        dataTableView.setItems(observableList);
    }

    @FXML
    public void initialize() {

        leaveNumColumn.setCellValueFactory(new MapValueFactory("leaveNum"));  //设置列值工程属性
        absenceNumColumn.setCellValueFactory(new MapValueFactory<>("absenceNum"));
        presentAllColumn.setCellValueFactory(new MapValueFactory<>("presentAll"));
        courseNameColumn.setCellValueFactory(new MapValueFactory<>("courseName"));




        DataRequest req =new DataRequest();
        teacherCourseList = HttpRequestUtil.requestOptionItemList("/api/attendance/getTeacherCourseItemOptionList",req); //从后台获取所有学生信息列表集合//从后台获取所有学生信息列表集合
        OptionItem item = new OptionItem(null,"0","请选择");

        teacherCourseComboBox.getItems().addAll(item);
        teacherCourseComboBox.getItems().addAll(teacherCourseList);
        dataTableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        onQueryButtonClick();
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
        req.add("attendanceId",CommonMethod.getInteger(data,"attendanceId"));
        req.add("absenceNum",CommonMethod.getInteger(data,"absenceNum"));
        req.add("leaveNum",CommonMethod.getInteger(data,"leaveNum"));
        req.add("presentAll",CommonMethod.getInteger(data,"presentAll"));

        res = HttpRequestUtil.request("/api/attendance/attendanceSave",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            onQueryButtonClick();
        }
    }

}
