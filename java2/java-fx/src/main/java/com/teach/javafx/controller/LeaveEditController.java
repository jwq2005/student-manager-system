package com.teach.javafx.controller;


import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class LeaveEditController {
    @FXML
    private ComboBox<OptionItem> studentComboBox;
    private List<OptionItem> studentList;
    @FXML
    private ComboBox<OptionItem> editStatusComboBox;
    private List<OptionItem> editStatusList;
    private LeaveTableController leaveTableController= null;
    private Integer leaveId= null;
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
        data.put("leaveId",leaveId);
        if(editStatusComboBox.getSelectionModel() != null && editStatusComboBox.getSelectionModel().getSelectedItem() != null)
            data.put("editStatus",(editStatusComboBox.getSelectionModel().getSelectedItem()).getValue());
        leaveTableController.doClose("ok",data);
    }
    @FXML
    public void cancelButtonClick(){
        leaveTableController.doClose("cancel",null);
    }

    public void setLeaveTableController(LeaveTableController leaveTableController) {
        this.leaveTableController = leaveTableController;
    }
    public void init(){
        studentList =leaveTableController.getStudentList();
        studentComboBox.getItems().addAll(studentList);
        editStatusList = HttpRequestUtil.getDictionaryOptionItemList("XBMagree");
        editStatusComboBox.getItems().addAll(editStatusList);

    }
    public void showDialog(Map data){
            leaveId = CommonMethod.getInteger(data,"leaveId");
            studentComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(studentList, CommonMethod.getString0(data, "studentId")));
            studentComboBox.setDisable(true);
            editStatusComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(editStatusList, CommonMethod.getString(data, "editStatus")));

    }
}
