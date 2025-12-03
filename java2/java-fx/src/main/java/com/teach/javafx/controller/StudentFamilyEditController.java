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

public class StudentFamilyEditController extends ToolController {

    @FXML
    private ComboBox<OptionItem> genderComboBox;
    private List<OptionItem> genderList;
    @FXML
    private TextField nameField; //社会实践信息  社会实践名称输入域
    @FXML
    private TextField ageField; //社会实践信息  实践编号输入域
    @FXML
    private TextField cardField; //社会实践信息  实践编号输入域
    @FXML
    private TextField unitField; //社会实践信息  实践编号输入域
    @FXML
    private TextField telephoneField; //社会实践信息  实践编号输入域
    @FXML
    private TextField relationField; //社会实践信息  实践编号输入域

    private StudentFamilyTableController studentFamilyTableController = null;
    private Integer studentFamilyId = null;
    @FXML
    public void initialize() {
    }
    @FXML
    public void okButtonClick(){
        Map data = new HashMap();
        OptionItem op;
        if(genderComboBox.getSelectionModel() != null && genderComboBox.getSelectionModel().getSelectedItem() != null)
            data.put("gender",genderComboBox.getSelectionModel().getSelectedItem().getValue());

        data.put("studentFamilyId", studentFamilyId);
        data.put("name",nameField.getText());
        data.put("relation",relationField.getText());
        data.put("age",ageField.getText());
        data.put("telephone",telephoneField.getText());
        data.put("unit",unitField.getText());
        data.put("card",cardField.getText());

        studentFamilyTableController.doClose("ok",data);
    }
    @FXML
    public void cancelButtonClick(){
        studentFamilyTableController.doClose("cancel",null);
    }

    public void setStudentFamilyTableController(StudentFamilyTableController studentFamilyTableController) {
        this.studentFamilyTableController = studentFamilyTableController;
    }
    public void init(){

        genderList = HttpRequestUtil.getDictionaryOptionItemList("XBM");
        genderComboBox.getItems().addAll(genderList);
    }
    public void showDialog(Map data){
        studentFamilyId = CommonMethod.getInteger(data,"studentFamilyId");
        genderComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(genderList, CommonMethod.getString(data, "gender")));
        ageField.setText(CommonMethod.getString(data, "age"));
        nameField.setText(CommonMethod.getString(data, "name"));
        telephoneField.setText(CommonMethod.getString(data, "telephone"));
        cardField.setText(CommonMethod.getString(data, "card"));
        unitField.setText(CommonMethod.getString(data, "unit"));
        relationField.setText(CommonMethod.getString(data, "relation"));

    }
}
