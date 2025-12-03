package com.teach.javafx.controller;

import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.LocalDateStringConverter;
import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.fatmansoft.teach.util.CommonMethod;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentIntroduceEditController {
    private Stage stage = null;
    private Integer studentId = null;
    @FXML
    private TextField numField; //学生信息  学号输入域
    @FXML
    private TextField nameField;  //学生信息  名称输入域
    @FXML
    private TextField deptField; //学生信息  院系输入域
    @FXML
    private TextField majorField; //学生信息  专业输入域
    @FXML
    private TextField classNameField; //学生信息  班级输入域
    // @FXML
    //private TextField gradeField;
    @FXML
    private ComboBox<OptionItem> gradeComboBox;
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
    private List<OptionItem> politicalProfileList;
    private List<OptionItem> maritalStatusList;
    private List<OptionItem> readingStatusList;
    private List<OptionItem> genderList;   //性别选择列表数据
    private List<OptionItem> gradeList;
    @FXML
    private TextField nationField;
    @FXML
    private TextField ethnicGroupField;
    @FXML
    private TextField nativePlaceField;
    @FXML
    private ComboBox<OptionItem> politicalProfileComboBox;
    @FXML
    private ComboBox<OptionItem> maritalStatusComboBox;

    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表
    private StudentIntroduceController studentIntroduceController = null;
    @FXML
    public void okButtonClick(){
        Map data = new HashMap();


        data.put("studentId", studentId);
        data.put("num",numField.getText());
        data.put("name",nameField.getText());
        data.put("dept",deptField.getText());
        data.put("major",majorField.getText());
        data.put("className",classNameField.getText());
        data.put("card",cardField.getText());
        if(genderComboBox.getSelectionModel() != null && genderComboBox.getSelectionModel().getSelectedItem() != null)
            data.put("gender",genderComboBox.getSelectionModel().getSelectedItem().getValue());
        if(gradeComboBox.getSelectionModel() != null && gradeComboBox.getSelectionModel().getSelectedItem() != null)
            data.put("grade",gradeComboBox.getSelectionModel().getSelectedItem().getValue());
        if(politicalProfileComboBox.getSelectionModel() != null && politicalProfileComboBox.getSelectionModel().getSelectedItem() != null)
            data.put("politicalProfile",politicalProfileComboBox.getSelectionModel().getSelectedItem().getValue());
        if(maritalStatusComboBox.getSelectionModel() != null && maritalStatusComboBox.getSelectionModel().getSelectedItem() != null)
            data.put("maritalStatus",maritalStatusComboBox.getSelectionModel().getSelectedItem().getValue());

        data.put("birthday",birthdayPick.getEditor().getText());
        data.put("email",emailField.getText());
        data.put("phone",phoneField.getText());
        data.put("address",addressField.getText());
        data.put("nation",nationField.getText());
        data.put("ethnicGroup",ethnicGroupField.getText());
        data.put("nativePlace",nativePlaceField.getText());

        studentIntroduceController.doClose("ok",data);
    }
    public void showDialog(Map data){

            studentId = CommonMethod.getInteger(data,"studentId");
        numField.setText(CommonMethod.getString(data, "num"));
        numField.setEditable(false);
        nameField.setText(CommonMethod.getString(data, "name"));
        deptField.setText(CommonMethod.getString(data, "dept"));
        majorField.setText(CommonMethod.getString(data, "major"));
        classNameField.setText(CommonMethod.getString(data, "className"));
        // gradeField.setText(CommonMethod.getString(form, "grade"));
        cardField.setText(CommonMethod.getString(data, "card"));
        genderComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(genderList, CommonMethod.getString(data, "gender")));
        birthdayPick.getEditor().setText(CommonMethod.getString(data, "birthday"));
        emailField.setText(CommonMethod.getString(data, "email"));
        phoneField.setText(CommonMethod.getString(data, "phone"));
        addressField.setText(CommonMethod.getString(data, "address"));
        nationField.setText(CommonMethod.getString(data, "nation"));
        ethnicGroupField.setText(CommonMethod.getString(data, "ethnicGroup"));
        nativePlaceField.setText(CommonMethod.getString(data, "nativePlace"));
        gradeComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(gradeList, CommonMethod.getString(data, "grade")));
        politicalProfileComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(politicalProfileList, CommonMethod.getString(data, "politicalProfile")));
        maritalStatusComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(maritalStatusList, CommonMethod.getString(data, "maritalStatus")));


    }
    public void setStudentIntroduceController(StudentIntroduceController studentIntroduceController) {
        this.studentIntroduceController = studentIntroduceController;
    }
    public void init(){
        genderList = HttpRequestUtil.getDictionaryOptionItemList("XBM");

        genderComboBox.getItems().addAll(genderList);

        gradeList = HttpRequestUtil.getDictionaryOptionItemList("GRA");
        gradeComboBox.getItems().addAll(gradeList);


        politicalProfileList = HttpRequestUtil.getDictionaryOptionItemList("POL");
        politicalProfileComboBox.getItems().addAll( politicalProfileList);


        maritalStatusList = HttpRequestUtil.getDictionaryOptionItemList("MAR");
        maritalStatusComboBox.getItems().addAll(maritalStatusList);



        birthdayPick.setConverter(new LocalDateStringConverter("yyyy-MM-dd"));
    }
    @FXML
    public void cancelButtonClick(){
        studentIntroduceController.doClose("cancel",null);
    }

}
