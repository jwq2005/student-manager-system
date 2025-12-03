package com.teach.javafx.controller;

import com.teach.javafx.request.OptionItem;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SalaryEditController {
    @FXML
    private ComboBox<OptionItem> teacherComboBox;

    private List<OptionItem> teacherList;
    @FXML
    private DatePicker dayPick;
    @FXML
    private TextField basicSalaryField;
    @FXML
    private TextField deductedWageField;
    @FXML
    private TextField bonusField;

    private SalaryController salaryController= null;
    private Integer salaryId= null;
    @FXML
    public void initialize() {
    }

    @FXML
    public void okButtonClick(){
        Map data = new HashMap();
        OptionItem op;
        op = teacherComboBox.getSelectionModel().getSelectedItem();
        if(op != null) {
            data.put("teacherId", Integer.parseInt(op.getValue()));
        }
        data.put("salaryId",salaryId);
        data.put("date",dayPick.getEditor().getText());
        data.put("basicSalary",basicSalaryField.getText());
        data.put("deductedWage",deductedWageField.getText());
        data.put("bonus",bonusField.getText());

        salaryController.doClose("ok",data);
    }
    @FXML
    public void cancelButtonClick(){
        salaryController.doClose("cancel",null);
    }

    public void setSalaryController(SalaryController salaryController) {
        this.salaryController = salaryController;
    }
    public void init(){

        teacherList = salaryController.getTeacherList();
        teacherComboBox.getItems().addAll(teacherList);
    }
    public void showDialog(Map data){
        if(data == null) {
            salaryId = null;

            teacherComboBox.getSelectionModel().select(-1);
            dayPick.getEditor().setText("");
            teacherComboBox.setDisable(false);
            basicSalaryField.setText("");
            deductedWageField.setText("");
            bonusField.setText("");

        }else {
            salaryId = CommonMethod.getInteger(data,"salaryId");

            teacherComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(teacherList, CommonMethod.getString(data, "teacherId")));

            teacherComboBox.setDisable(true);
            basicSalaryField.setText(CommonMethod.getString(data, "basicSalary"));
            deductedWageField.setText(CommonMethod.getString(data, "deductedWage"));
            bonusField.setText(CommonMethod.getString(data, "bonus"));
            dayPick.getEditor().setText(CommonMethod.getString(data, "date"));


        }
    }
}
