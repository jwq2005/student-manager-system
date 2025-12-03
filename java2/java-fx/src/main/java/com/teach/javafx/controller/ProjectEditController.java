package com.teach.javafx.controller;

import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProjectEditController extends ToolController {
    @FXML
    private ComboBox<OptionItem> studentComboBox;
    private List<OptionItem> studentList;

    @FXML
    private TextField nameField; //社会实践信息  社会实践名称输入域
    @FXML
    private TextField numField; //社会实践信息  实践编号输入域
    @FXML
    private DatePicker timePick;  //社会实践信息  实践日期选择域
    @FXML
    private TextField placeField;  //社会实践信息 实践地点输入域
    @FXML
    private ComboBox<OptionItem> teacherComboBox;
    private List<OptionItem> teacherList;

    @FXML
    private TextField teamNameField;

    private ProjectController projectController = null;
    private Integer projectId = null;
    @FXML
    public void initialize() {
    }
    @FXML
    public void okButtonClick(){
        Map data = new HashMap();
        OptionItem op;
        op = studentComboBox.getSelectionModel().getSelectedItem();
        if(op != null) {
            data.put("studentId",Integer.parseInt(op.getValue()));
        }
        op = teacherComboBox.getSelectionModel().getSelectedItem();
        if(op != null) {
            data.put("teacherId",Integer.parseInt(op.getValue()));
        }
        data.put("projectId", projectId);
        data.put("time",timePick.getEditor().getText());
        data.put("place",placeField.getText());
        data.put("num",numField.getText());
        data.put("name",nameField.getText());
        data.put("teamName",teamNameField.getText());

        projectController.doClose("ok",data);
    }
    @FXML
    public void cancelButtonClick(){
        projectController.doClose("cancel",null);
    }

    public void setProjectController(ProjectController projectController) {
        this.projectController = projectController;
    }
    public void init(){
        studentList =projectController.getStudentList();
        studentComboBox.getItems().addAll(studentList);
        teacherList =projectController.getTeacherList();
        teacherComboBox.getItems().addAll(teacherList);
    }
    public void showDialog(Map data){
        if(data == null) {
            projectId = null;
            studentComboBox.getSelectionModel().select(-1);
            studentComboBox.setDisable(false);
            teacherComboBox.getSelectionModel().select(-1);
            teacherComboBox.setDisable(false);
            numField.setText("");
            numField.setDisable(false);

            nameField.setText("");
            timePick.getEditor().setText("");
            placeField.setText("");
            teamNameField.setText("");

        }else {
            projectId = CommonMethod.getInteger(data,"projectId");
            studentComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(studentList, CommonMethod.getString0(data, "studentId")));
            studentComboBox.setDisable(true);

            numField.setText(CommonMethod.getString(data, "num"));
            nameField.setText(CommonMethod.getString(data, "name"));
            timePick.getEditor().setText(CommonMethod.getString(data, "time"));
            teacherComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(teacherList, CommonMethod.getString0(data, "teacherId")));
            placeField.setText(CommonMethod.getString(data, "place"));
            teamNameField.setText(CommonMethod.getString(data, "teamName"));
            numField.setDisable(true);
        }
    }
}
