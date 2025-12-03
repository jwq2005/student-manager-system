package com.teach.javafx.controller.base;

import com.teach.javafx.AppStore;
import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.MusicController;
import com.teach.javafx.request.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.io.IOException;
import java.util.Map;

/**
 * LoginController 登录交互控制类 对应 base/login-view.fxml
 *  @FXML  属性 对应fxml文件中的 fx:id 属性 如TextField usernameField 对应 fx:id="usernameField"
 *  @FXML 方法 对应于fxml文件中的 on***Click的属性  如onLoginButtonClick() 对应onAction="#onLoginButtonClick"
 */
public class LoginController {
    @FXML
    private TextField usernameField;
    @FXML
    private TextField passwordField;
    @FXML
    private VBox vbox;
    @FXML
    private Button loginButton;
    @FXML
    private Button registrationButton;
    private Stage stage = null;

    private RegistrationController registrationController=null;
    /**
     * 页面加载对象创建完成初始话方法，页面中控件属性的设置，初始数据显示等初始操作都在这里完成，其他代码都事件处理方法里
     */
    @FXML
    public void initialize() {
        usernameField.setText("2022030001");
        usernameField.setText("200799013517");
        usernameField.setText("admin");
        passwordField.setText("123456");
        vbox.setId("min");  // id选择器 #
        vbox.getStyleClass().add("min");  //类选择器 .
        //vbox.setStyle("-fx-background-image: url('hb.png'); -fx-background-repeat: no-repeat; -fx-background-size: cover;");  //inline选择器
        //loginButton.setStyle("-fx-background-color: red; -fx-text-fill: white;");
        //loginButton.setStyle("-fx-background-color: #840e0e; -fx-text-fill: white;");
        //registrationButton.setStyle("-fx-background-color: #840e0e; -fx-text-fill: white;");
    }

    /**
     *  点击登录按钮 执行onLoginButtonClick 方法 从面板上获取用户名和密码，请求后台登录服务，登录成功加载主框架，切换舞台到主框架，登录不成功，提示错误信息
     */
    @FXML
    protected void onLoginButtonClick() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        LoginRequest loginRequest = new LoginRequest(username,password);
        String msg = HttpRequestUtil.login(loginRequest);
        if(msg != null) {
            MessageDialog.showDialog( msg);
            return;
        }
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("base/main-frame.fxml"));
        try {
            Scene scene = new Scene(fxmlLoader.load(), -1, -1);
            AppStore.setMainFrameController((MainFrameController) fxmlLoader.getController());
            MainApplication.resetStage("教学管理系统", scene);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    @FXML
    protected void AdminLogin() {
        String username = "admin";
        String password = "123456";
        LoginRequest loginRequest = new LoginRequest(username,password);
        String msg = HttpRequestUtil.login(loginRequest);
        if(msg != null) {
            MessageDialog.showDialog( msg);
            return;
        }
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("base/main-frame.fxml"));
        try {
            Scene scene = new Scene(fxmlLoader.load(), -1, -1);
            AppStore.setMainFrameController((MainFrameController) fxmlLoader.getController());
            MainApplication.resetStage("教学管理系统", scene);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
    @FXML
    protected void StudentLogin() {
        String username = "2022030001";
        String password = "123456";
        LoginRequest loginRequest = new LoginRequest(username,password);
        String msg = HttpRequestUtil.login(loginRequest);
        if(msg != null) {
            MessageDialog.showDialog( msg);
            return;
        }
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("base/main-frame.fxml"));
        try {
            Scene scene = new Scene(fxmlLoader.load(), -1, -1);
            AppStore.setMainFrameController((MainFrameController) fxmlLoader.getController());
            MainApplication.resetStage("教学管理系统", scene);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
    @FXML
    protected void TeacherLogin() {
        String username = "200799013517";
        String password = "123456";
        LoginRequest loginRequest = new LoginRequest(username,password);
        String msg = HttpRequestUtil.login(loginRequest);
        if(msg != null) {
            MessageDialog.showDialog( msg);
            return;
        }
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("base/main-frame.fxml"));
        try {
            Scene scene = new Scene(fxmlLoader.load(), -1, -1);
            AppStore.setMainFrameController((MainFrameController) fxmlLoader.getController());
            MainApplication.resetStage("教学管理系统", scene);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
    private void initDialog() {
        if(stage!= null)
            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("base/registration.fxml"));
            scene = new Scene(fxmlLoader.load(), 460, 340);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("用户注册");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            registrationController = (RegistrationController) fxmlLoader.getController();
            registrationController.setLoginController(this);
            registrationController.init();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public void doClose(String cmd, Map data) {


        MainApplication.setCanClose(true);
        stage.close();
        if(!"ok".equals(cmd))
            return;
        DataResponse res;

        DataRequest req =new DataRequest();
        req.add("username", CommonMethod.getString(data,"username"));
        req.add("perName",CommonMethod.getString(data,"perName"));
        req.add("password",CommonMethod.getString(data,"password"));
        req.add("email",CommonMethod.getString(data,"email"));
        req.add("role",CommonMethod.getString(data,"role"));

        res = HttpRequestUtil.request("/auth/registerUser",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            initialize();
            MessageDialog.showDialog("注册成功！");

        }
    }

    @FXML
    private void onRegistrationButtonClick() {
        initDialog();
        registrationController.showDialog(null);
        MainApplication.setCanClose(false);
        stage.showAndWait();
    }
}