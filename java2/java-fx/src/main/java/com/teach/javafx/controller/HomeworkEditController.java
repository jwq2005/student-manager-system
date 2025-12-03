package com.teach.javafx.controller;

import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.request.OptionItem;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeworkEditController {
    @FXML
    private ComboBox<OptionItem> teacherCourseComboBox;


    private List<OptionItem> teacherCourseList;

    @FXML
    private TextField contentField;

    @FXML
    private TextField classTimeField;
    private HomeworkController homeworkController= null;
    private Integer homeworkId= null;
    @FXML
    public void initialize() {
    }

    @FXML
    public void okButtonClick(){
        Map data = new HashMap();
        OptionItem op;
        op = teacherCourseComboBox.getSelectionModel().getSelectedItem();
        if(op != null) {
            data.put("teacherCourseId", Integer.parseInt(op.getValue()));
        }
        data.put("homeworkId",homeworkId);
        data.put("content",contentField.getText());

        data.put("class time",classTimeField.getText());
        homeworkController.doClose("ok",data);
    }
    @FXML
    public void cancelButtonClick(){
        homeworkController.doClose("cancel",null);
    }

    public void setHomeworkController(HomeworkController homeworkController) {
        this.homeworkController = homeworkController;
    }
    public void init(){
        if(teacherCourseComboBox == null){
            MessageDialog.showDialog("暂无教授课程，不能添加作业！");
            return;
        }
        teacherCourseList = homeworkController.getTeacherCourseList();
        teacherCourseComboBox.getItems().addAll(teacherCourseList);
    }
    public void showDialog(Map data){

        if(data == null) {
            homeworkId = null;

            teacherCourseComboBox.getSelectionModel().select(-1);

            teacherCourseComboBox.setDisable(false);
            classTimeField.setText("");

            contentField.setText("");
        }else {
            homeworkId = CommonMethod.getInteger(data,"homeworkId");

            teacherCourseComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(teacherCourseList, CommonMethod.getString0(data, "teacherCourseId")));

            teacherCourseComboBox.setDisable(true);
            contentField.setText(CommonMethod.getString(data, "content"));

            classTimeField.setText(CommonMethod.getString(data, "class time"));

        }
    }
}

