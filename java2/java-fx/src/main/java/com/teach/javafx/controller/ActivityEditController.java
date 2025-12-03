package com.teach.javafx.controller;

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

public class ActivityEditController {

    @FXML
    private TextField activityNameField;
    @FXML
    private TextField activityNumField;
    @FXML
    private DatePicker datePick;
//    @FXML
//    private TextField typeField;
    @FXML
    private ComboBox<OptionItem> typeComboBox;  //学生信息  年级输入域
    @FXML
    private TextField activityCoordinatorField;
    @FXML
    private TextField placeField;
    @FXML
    private TextField participantLimitField;

    private ActivityController activityController= null;
    private List<OptionItem> typeList;   //年级选择列表数据
    private Integer activityId= null;
    @FXML
    public void initialize() {

    }

    @FXML
    public void okButtonClick(){
        Map data = new HashMap();
        data.put("activityId",activityId);
        data.put("activityNum", activityNumField.getText());
        data.put("activityName",activityNameField.getText());
        data.put("date",datePick.getEditor().getText());
//        data.put("type",typeField.getText());
        data.put("activityCoordinator",activityCoordinatorField.getText());
        data.put("place",placeField.getText());
        data.put("participantLimit",participantLimitField.getText());
        if(typeComboBox.getSelectionModel() != null && typeComboBox.getSelectionModel().getSelectedItem() != null)
            data.put("activity type",typeComboBox.getSelectionModel().getSelectedItem().getValue());

        activityController.doClose("ok",data);
    }
    @FXML
    public void cancelButtonClick(){
        activityController.doClose("cancel",null);
    }

    public void setActivityController(ActivityController activityController) {
        this.activityController = activityController;
    }
    public void init(){
        typeList = HttpRequestUtil.getDictionaryOptionItemList("activity type");
        typeComboBox.getItems().addAll(typeList);

    }
    public void showDialog(Map data){
        if(data == null) {
            activityId = null;
            activityNumField.setEditable(true);
            typeComboBox.getSelectionModel().select(-1);
            activityNameField.setText("");
            activityNumField.setText("");
            datePick.getEditor().setText("");

//            typeField.setText("");
            activityCoordinatorField.setText("");
            placeField.setText("");
            participantLimitField.setText("");

        }else {
            activityId = CommonMethod.getInteger(data,"activityId");
            activityNumField.setText(CommonMethod.getString(data, "activityNum"));
            activityNumField.setEditable(false);
            activityNameField.setText(CommonMethod.getString(data, "activityName"));
            datePick.getEditor().setText(CommonMethod.getString(data, "date"));
//            typeField.setText(CommonMethod.getString(data, "type"));
            typeComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(typeList, CommonMethod.getString0(data, "activity type")));
            activityCoordinatorField.setText(CommonMethod.getString(data, "activityCoordinator"));
            placeField.setText(CommonMethod.getString(data, "place"));
            participantLimitField.setText(CommonMethod.getString(data, "participantLimit"));

        }
    }
}


