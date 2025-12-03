package com.teach.javafx.controller;

import com.teach.javafx.controller.base.LocalDateStringConverter;
import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TeacherIntroduceEditController {
    private Stage stage = null;
    private Integer teacherId = null;
    @FXML
    private TextField numField; //学生信息  学号输入域
    @FXML
    private TextField nameField;  //学生信息  名称输入域
    @FXML
    private TextField deptField; //学生信息  院系输入域


    // @FXML
    //private TextField gradeField;

    @FXML
    private TextField cardField; //学生信息  证件号码输入域
    @FXML
    private ComboBox<OptionItem> genderComboBox;  //学生信息  性别输入域
    @FXML
    private DatePicker birthdayPick;  //学生信息  出生日期选择域
    @FXML
    private TextField emailField;  //学生信息  邮箱输入域
    @FXML
    private TextField phoneField;   //学生信息  电话输入域
    @FXML
    private TextField addressField;  //学生信息  地址输入域
    private List<OptionItem> genderList;   //性别选择列表数据



    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表
    private TeacherIntroduceController teacherIntroduceController = null;
    @FXML
    public void okButtonClick(){
        Map data = new HashMap();


        data.put("teacherId", teacherId);
        data.put("num",numField.getText());
        data.put("name",nameField.getText());
        data.put("dept",deptField.getText());

        data.put("card",cardField.getText());
        if(genderComboBox.getSelectionModel() != null && genderComboBox.getSelectionModel().getSelectedItem() != null)
            data.put("gender",genderComboBox.getSelectionModel().getSelectedItem().getValue());

        data.put("birthday",birthdayPick.getEditor().getText());
        data.put("email",emailField.getText());
        data.put("phone",phoneField.getText());
        data.put("address",addressField.getText());


        teacherIntroduceController.doClose("ok",data);
    }
    public void showDialog(Map data){

        teacherId = CommonMethod.getInteger(data,"teacherId");
        numField.setText(CommonMethod.getString(data, "num"));
        numField.setEditable(false);
        nameField.setText(CommonMethod.getString(data, "name"));
        deptField.setText(CommonMethod.getString(data, "dept"));

        // gradeField.setText(CommonMethod.getString(form, "grade"));
        cardField.setText(CommonMethod.getString(data, "card"));
        genderComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(genderList, CommonMethod.getString(data, "gender")));
        birthdayPick.getEditor().setText(CommonMethod.getString(data, "birthday"));
        emailField.setText(CommonMethod.getString(data, "email"));
        phoneField.setText(CommonMethod.getString(data, "phone"));
        addressField.setText(CommonMethod.getString(data, "address"));



    }
    public void setTeacherIntroduceController(TeacherIntroduceController teacherIntroduceController) {
        this.teacherIntroduceController = teacherIntroduceController;
    }
    public void init(){
        genderList = HttpRequestUtil.getDictionaryOptionItemList("XBM");

        genderComboBox.getItems().addAll(genderList);

        birthdayPick.setConverter(new LocalDateStringConverter("yyyy-MM-dd"));
    }
    @FXML
    public void cancelButtonClick(){
        teacherIntroduceController.doClose("cancel",null);
    }

}
