package com.teach.javafx.controller;

import com.teach.javafx.controller.base.LocalDateStringConverter;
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
public class MyLeaveEditController {

//    @FXML
//    private ComboBox<OptionItem> studentComboBox;
//    private List<OptionItem> studentList;

    @FXML
    private TextField time1Field;
    @FXML
    private TextField time2Field;
    @FXML
    private DatePicker day1Pick;
    @FXML
    private DatePicker day2Pick;
    @FXML
    private TextField reasonField;
    @FXML
    private TextField phoneField;

    private MyLeaveTableController myLeaveTableController= null;
    private Integer leaveId= null;
    @FXML
    public void initialize() {
    }

    @FXML
    public void okButtonClick(){
        Map data = new HashMap();

        data.put("leaveId",leaveId);
        data.put("day1",day1Pick.getEditor().getText());
        data.put("day2",day2Pick.getEditor().getText());
        data.put("time1",time1Field.getText());
        data.put("time2",time2Field.getText());
        data.put("reason",reasonField.getText());
        data.put("phone",phoneField.getText());
        data.put("editStatus", "审批中");
        myLeaveTableController.doClose("ok",data);
    }
    @FXML
    public void cancelButtonClick(){
        myLeaveTableController.doClose("cancel",null);
    }

    public void setMyLeaveTableController(MyLeaveTableController myLeaveTableController) {
        this.myLeaveTableController = myLeaveTableController;
    }
    public void init(){


    }
    public void showDialog(Map data){

            leaveId = CommonMethod.getInteger(data,"leaveId");
            day1Pick.getEditor().setText("");
            day2Pick.getEditor().setText("");
            time1Field.setText("");
            time2Field.setText("");
            reasonField.setText("");
            phoneField.setText("");

    }
}
