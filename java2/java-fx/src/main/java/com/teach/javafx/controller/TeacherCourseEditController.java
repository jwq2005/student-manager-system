package com.teach.javafx.controller;

import com.teach.javafx.request.OptionItem;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TeacherCourseEditController {
    @FXML
    private ComboBox<OptionItem> teacherComboBox;
    private List<OptionItem> teacherList;
    @FXML
    private ComboBox<OptionItem> courseComboBox;
    private List<OptionItem> courseList;
    @FXML
    private TextField numberField;
    @FXML
    private TextField timeField;
    @FXML
    private TextField placeField;
    private TeacherCourseTableController teacherCourseTableController= null;
    private Integer teacherCourseId= null;
    @FXML
    public void initialize() {
    }
    @FXML
    public void okButtonClick(){
        Map data = new HashMap();
        OptionItem op;
        op = teacherComboBox.getSelectionModel().getSelectedItem();
        if(op != null) {
            data.put("teacherId",Integer.parseInt(op.getValue()));
        }
        op = courseComboBox.getSelectionModel().getSelectedItem();
        if(op != null) {
            data.put("courseId", Integer.parseInt(op.getValue()));
        }
        data.put("teacherCourseId",teacherCourseId);
        data.put("number",numberField.getText());
        data.put("time",timeField.getText());
        data.put("place",placeField.getText());
        teacherCourseTableController.doClose("ok",data);
    }
    @FXML
    public void cancelButtonClick(){
        teacherCourseTableController.doClose("cancel",null);
    }

    public void setTeacherCourseTableController(TeacherCourseTableController teacherCourseTableController) {
        this.teacherCourseTableController = teacherCourseTableController;
    }
    public void init(){
        teacherList =teacherCourseTableController.getTeacherList();
        courseList = teacherCourseTableController.getCourseList();
        teacherComboBox.getItems().addAll(teacherList);
        courseComboBox.getItems().addAll(courseList);
    }
    public void showDialog(Map data){
        if(data == null) {
            teacherCourseId = null;
            teacherComboBox.getSelectionModel().select(-1);
            courseComboBox.getSelectionModel().select(-1);
            teacherComboBox.setDisable(false);
            courseComboBox.setDisable(false);
            numberField.setText("");
            timeField.setText("");
            placeField.setText("");
        }else {
            teacherCourseId = CommonMethod.getInteger(data,"teacherCourseId");
            teacherComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(teacherList, CommonMethod.getString(data, "teacherId")));
            courseComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(courseList, CommonMethod.getString(data, "courseId")));
            teacherComboBox.setDisable(true);
            courseComboBox.setDisable(true);
            numberField.setText(CommonMethod.getString(data, "number"));
            timeField.setText(CommonMethod.getString(data, "time"));
            placeField.setText(CommonMethod.getString(data, "place"));
        }
    }
}
