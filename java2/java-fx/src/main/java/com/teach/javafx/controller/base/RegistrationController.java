package com.teach.javafx.controller.base;

import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.LoginRequest;
import com.teach.javafx.request.OptionItem;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RegistrationController {
    @FXML
    private TextField usernameField;
    @FXML
    private TextField perNameField;
    @FXML
    private TextField passwordField;
    @FXML
    private TextField passwordConfirmationField;
    @FXML
    private TextField emailField;
    private LoginController loginController= null;

    @FXML
    private ComboBox<OptionItem> roleComboBox;
    private List<OptionItem>  roleList;
    @FXML
    public void initialize() {
    }
    @FXML
    public void cancelButtonClick(){
        loginController.doClose("cancel",null);
    }
    public void setLoginController(LoginController loginController) {
        this.loginController = loginController;
    }
    public void init(){
        String username = "admin";
        String password = "123456";
        LoginRequest loginRequest = new LoginRequest(username,password);
        String msg = HttpRequestUtil.login(loginRequest);//直接用
        if(msg != null) {
            MessageDialog.showDialog( msg);
            return;
        }
        roleList = HttpRequestUtil.getDictionaryOptionItemList("role");
        roleComboBox.getItems().addAll(roleList);

    }
    @FXML
    public void okButtonClick(){
        Map data = new HashMap();

        if( passwordField.getText().length() == 0  || usernameField.getText().length() == 0  || passwordConfirmationField.getText().length() == 0 ||emailField.getText().length()==0||perNameField.getText().length()==0) {
            MessageDialog.showDialog("必填信息不得为空！");
        return;}
        if(!passwordField.getText().equals(passwordConfirmationField.getText())) {
                MessageDialog.showDialog("密码和确认密码不同！");
                return;
            }
        OptionItem op;

        data.put("username",usernameField.getText());
        data.put("password", passwordField.getText());
        data.put("perName",perNameField.getText());
        data.put("email",emailField.getText());
        if(roleComboBox.getSelectionModel() != null && roleComboBox.getSelectionModel().getSelectedItem() != null)
            data.put("role",roleComboBox.getSelectionModel().getSelectedItem().getValue());
        //data.put("role","STUDENT");
        //data.put("role","TEACHER");
        loginController.doClose("ok",data);
    }

    public void showDialog(Map data) {
    }
}
