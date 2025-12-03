package com.teach.javafx.controller;

import com.teach.javafx.request.OptionItem;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActivityStudentEditController {

        @FXML
        private ComboBox<OptionItem> studentComboBox;
        private List<OptionItem> studentList;
        @FXML
        private ComboBox<OptionItem> activityComboBox;
        private List<OptionItem> activityList;
        @FXML
        private TextField activityNameField;
        @FXML
        private TextField activityNumField;
        @FXML
        private TextField dateField;
        @FXML
        private TextField typeField;

        @FXML
        private TextField participantLimitField;
        @FXML
        private TextField availableSlotsField;
        private StudentActivityController studentActivityController= null;
        private Integer activityId= null;
        private Integer activityStudentId=null;
        @FXML
        public void initialize() {
        }

        @FXML
        public void okButtonClick(){
            Map data = new HashMap();
            data.put("activityId",activityId);
            data.put("activityStudentId",activityStudentId);
            data.put("activityNum", activityNumField.getText());
            data.put("activityName",activityNameField.getText());
            data.put("date",dateField.getText());
            data.put("type",typeField.getText());
            data.put("participantLimit",participantLimitField.getText());
            data.put("availableSlots",availableSlotsField.getText());
            studentActivityController.doClose("ok",data);
        }
        @FXML
        public void cancelButtonClick(){
            studentActivityController.doClose("cancel",null);
        }

        public void setActivityStudentController(StudentActivityController activityStudentController) {
            this.studentActivityController = activityStudentController;
        }
        public void init(){

        }
        public void showDialog(Map data){
            if(data == null) {
                activityId = null;
                activityNumField.setEditable(true);
                activityNameField.setText("");
                activityNumField.setText("");
                dateField.setText("");
                typeField.setText("");
                participantLimitField.setText("");
                availableSlotsField.setText("");
            }else {
                activityId = CommonMethod.getInteger(data,"activityId");
                activityStudentId=CommonMethod.getInteger(data,"activityStudentId");
                activityNumField.setText(CommonMethod.getString(data, "activityNum"));
                activityNumField.setEditable(false);
                activityNameField.setText(CommonMethod.getString(data, "activityName"));
                activityNumField.setEditable(false);
                dateField.setText(CommonMethod.getString(data, "date"));
                dateField.setEditable(false);
                typeField.setText(CommonMethod.getString(data, "type"));
                typeField.setEditable(false);
                availableSlotsField.setText(CommonMethod.getString(data, "availableSlots"));
                availableSlotsField.setEditable(false);
                participantLimitField.setText(CommonMethod.getString(data, "participantLimit"));
                participantLimitField.setEditable(false);

            }
        }
    }




