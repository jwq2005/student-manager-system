package com.teach.javafx.controller;

import com.teach.javafx.AppStore;
import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.LocalDateStringConverter;
import com.teach.javafx.controller.base.MainFrameController;
import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.LoginRequest;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class BackgroundController extends ToolController {

    @FXML
    private Label timeNameLabel;
    private MusicController musicController = new MusicController();

    @FXML
    public void initialize() throws Exception {
        LocalTime currentTime = LocalTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String formattedTime = currentTime.format(formatter);
        Integer hour = Integer.parseInt(formattedTime.substring(0,2));
        String greet = "";
        if((hour > 18 && hour < 24 )||(hour >= 0 && hour <= 3 )){
            greet = "晚上好 ，";
        }else if ((hour > 3 && hour <= 9 )){
            greet = "早上好，";
        }else if ((hour > 9 && hour <= 13 )){
            greet = "中午好，";
        }else if ((hour > 13 && hour <= 18 )){
            greet = "下午好，";
        }
        String name = "";
        String type = "";
        //String userName = CommonMethod.getString()
        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("name", name);
        req.add("type", type);
        res = HttpRequestUtil.request("/api/background/get",req); //从后台获取所有学生信息列表集合
        Map data = (Map)res.getData();
        name = CommonMethod.getString(data, "name");
        type = CommonMethod.getString(data, "type");
        if(type.equals("ROLE_ADMIN")){
            type = "";
        } else if (type.equals("ROLE_TEACHER")) {
            type = "老师";
        } else if (type.equals("ROLE_STUDENT")) {
            type = "同学";
        }
        String str = greet + name + type;
        timeNameLabel.setStyle("-fx-text-fill: #433D3B;");
        timeNameLabel.setText(str);

        musicController.start();
    }

    @FXML
    protected void onPauseButtonClick() throws Exception {
        musicController.pause();
    }
    @FXML
    protected void onStartButtonClick() throws Exception {
        musicController.start();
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
            onPauseButtonClick();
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
            onPauseButtonClick();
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
            onPauseButtonClick();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

}
