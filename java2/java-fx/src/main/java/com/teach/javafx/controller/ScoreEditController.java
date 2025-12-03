package com.teach.javafx.controller;

import com.teach.javafx.request.OptionItem;
import org.fatmansoft.teach.util.CommonMethod;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MessageController 登录交互控制类 对应 base/message-dialog.fxml
 *  @FXML  属性 对应fxml文件中的
 *  @FXML 方法 对应于fxml文件中的 on***Click的属性
 */

public class ScoreEditController {
    @FXML
    private ComboBox<OptionItem> studentComboBox;
    private List<OptionItem> studentList;
    @FXML
    private ComboBox<OptionItem> teacherCourseComboBox;
    private List<OptionItem> teacherCourseList;

    @FXML
    private TextField markField;

    private ScoreTableController scoreTableController= null;
    private Integer scoreId= null;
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
        op = teacherCourseComboBox.getSelectionModel().getSelectedItem();
        if(op != null) {
            data.put("teacherCourseId", Integer.parseInt(op.getValue()));
        }
        data.put("scoreId",scoreId);
        data.put("mark",markField.getText());

        scoreTableController.doClose("ok",data);
    }
    @FXML
    public void cancelButtonClick(){
        scoreTableController.doClose("cancel",null);
    }

    public void setScoreTableController(ScoreTableController scoreTableController) {
        this.scoreTableController = scoreTableController;
    }
    public void init(){
        studentList =scoreTableController.getStudentList();
        teacherCourseList = scoreTableController.getTeacherCourseList();
        studentComboBox.getItems().addAll(studentList );
        teacherCourseComboBox.getItems().addAll(teacherCourseList);
    }
    public void showDialog(Map data){
        if(data == null) {
            scoreId = null;
            studentComboBox.getSelectionModel().select(-1);
            teacherCourseComboBox.getSelectionModel().select(-1);
            studentComboBox.setDisable(false);
            teacherCourseComboBox.setDisable(false);
            markField.setText("");
        }else {
            scoreId = CommonMethod.getInteger(data,"scoreId");
            studentComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(studentList, CommonMethod.getString(data, "studentId")));
            teacherCourseComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(teacherCourseList, CommonMethod.getString(data, "teacherCourseId")));
            studentComboBox.setDisable(true);
            teacherCourseComboBox.setDisable(true);
            markField.setText(CommonMethod.getString(data, "mark"));
        }
    }
}
