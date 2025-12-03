package com.teach.javafx.controller;

import com.teach.javafx.request.OptionItem;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceEditController {

    @FXML
    private ComboBox<OptionItem> studentComboBox;
    private List<OptionItem> studentList;
    @FXML
    private ComboBox<OptionItem> teacherCourseComboBox;

    private List<OptionItem> teacherCourseList;

    @FXML
    private TextField leaveNumField;
    @FXML
    private TextField absenceNumField;
    @FXML
    private TextField presentAllField;
    private AttendanceController attendanceController= null;
    private Integer attendanceId= null;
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
            op = studentComboBox.getSelectionModel().getSelectedItem();
            if(op != null) {
                data.put("studentId",Integer.parseInt(op.getValue()));
            }
            data.put("attendanceId",attendanceId);
            data.put("absenceNum", absenceNumField.getText());
            data.put("leaveNum",leaveNumField.getText());
            data.put("presentAll",presentAllField.getText());

            attendanceController.doClose("ok",data);
        }
        @FXML
        public void cancelButtonClick(){
            attendanceController.doClose("cancel",null);
        }

        public void setAttendanceController(AttendanceController attendanceController) {
            this.attendanceController = attendanceController;
        }
        public void init(){
            studentList =attendanceController.getStudentList();
            teacherCourseList = attendanceController.getTeacherCourseList();
            teacherCourseComboBox.getItems().addAll(teacherCourseList);
            studentComboBox.getItems().addAll(studentList );
        }
        public void showDialog(Map data){
            if(data == null) {
                attendanceId = null;
                studentComboBox.getSelectionModel().select(-1);
                teacherCourseComboBox.getSelectionModel().select(-1);
                studentComboBox.setDisable(false);
                teacherCourseComboBox.setDisable(false);
                leaveNumField.setText("");
                absenceNumField.setText("");
               presentAllField.setText("");
            }else {
                attendanceId = CommonMethod.getInteger(data,"attendanceId");
                studentComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(studentList, CommonMethod.getString(data, "studentId")));
                teacherCourseComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(teacherCourseList, CommonMethod.getString(data, "teacherCourseId")));
                studentComboBox.setDisable(true);
                teacherCourseComboBox.setDisable(true);
                leaveNumField.setText(CommonMethod.getString(data, "leaveNum"));
                absenceNumField.setText(CommonMethod.getString(data, "absenceNum"));
                presentAllField.setText(CommonMethod.getString(data, "presentAll"));

            }
        }
    }


