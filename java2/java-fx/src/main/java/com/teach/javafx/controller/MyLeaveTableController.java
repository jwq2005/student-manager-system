package com.teach.javafx.controller;

import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.MapValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
public class MyLeaveTableController {
    @FXML
    private TableView<Map> dataTableView;

    @FXML
    private TableColumn<Map,String> day1Column;
    @FXML
    private TableColumn<Map,String> day2Column;

    @FXML
    private TableColumn<Map,String> time1Column;
    @FXML
    private TableColumn<Map,String> time2Column;
    @FXML
    private TableColumn<Map,String> reasonColumn;
    @FXML
    private TableColumn<Map,String> phoneColumn;
    @FXML
    private TableColumn<Map,String> editStatusColumn;
    private List<OptionItem> editStatusList;



    private Stage stage = null;
    private ArrayList<Map> leaveList = new ArrayList();  // 学生信息列表数据
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表




    private MyLeaveEditController myLeaveEditController = null;
    private Integer leaveId=null;


//改，list1


    @FXML
    private void onQueryButtonClick(){
        OptionItem op;
        Integer userId=0;

        DataRequest req =new DataRequest();
        req.add("userId",userId);

        DataResponse res = HttpRequestUtil.request("/api/leave/getLeaveList1",req);
        if(res != null && res.getCode()== 0) {
            leaveList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();
    }

    private void setTableViewData() {
        observableList.clear();
        Map map;
        for (int j = 0; j < leaveList.size(); j++) {
            map = leaveList.get(j);
            observableList.addAll(FXCollections.observableArrayList(leaveList.get(j)));
        }
        dataTableView.setItems(observableList);
    }

    @FXML
    public void initialize() {
        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("numName","");
        res = HttpRequestUtil.request("/api/leave/getLeaveList1",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            leaveList = (ArrayList<Map>)res.getData();
        }
        day1Column.setCellValueFactory(new MapValueFactory("day1"));
        day2Column.setCellValueFactory(new MapValueFactory<>("day2"));
        time1Column.setCellValueFactory(new MapValueFactory<>("time1"));
        time2Column.setCellValueFactory(new MapValueFactory<>("time2"));
        reasonColumn.setCellValueFactory(new MapValueFactory<>("reason"));
        phoneColumn.setCellValueFactory(new MapValueFactory<>("phone"));

        editStatusColumn.setCellValueFactory(new MapValueFactory<>("editStatusName"));
        editStatusList = HttpRequestUtil.getDictionaryOptionItemList("XBMagree");
        setTableViewData();
    }

    private void initDialog() {
        if(stage!= null)
            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("my-leave-edit-dialog.fxml"));
            scene = new Scene(fxmlLoader.load(), 260, 400);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("请假信息录入对话框！");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            myLeaveEditController = (MyLeaveEditController) fxmlLoader.getController();
            myLeaveEditController.setMyLeaveTableController(this);
            myLeaveEditController.init();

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

        String day1 = CommonMethod.getString(data,"day1");
        if(day1 == null) {
            MessageDialog.showDialog("没有填写离校日期不能添加保存！");
            return;
        }
        String day2 = CommonMethod.getString(data,"day2");
        if(day2 == null) {
            MessageDialog.showDialog("没有填写返校日期不能添加保存！");
            return;
        }
        String reason = CommonMethod.getString(data,"reason");
        if(reason == null) {
            MessageDialog.showDialog("没有填写请假原因不能添加保存！");
            return;
        }
        String phone = CommonMethod.getString(data,"phone");
        if(phone == null) {
            MessageDialog.showDialog("没有填写联系方式不能添加保存！");
            return;
        }
        try {
            Date date1 = CommonMethod.getStringD(data, "day1");
            Date date2 = CommonMethod.getStringD(data, "day2");
            if(date1 != null && date2 != null){
                if(date1.after(date2)){
                    MessageDialog.showDialog("结束时间须不早于开始时间！");
                    return;
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        DataRequest req =new DataRequest();
       // req.add("studentId",studentId);
        req.add("leaveId",CommonMethod.getInteger(data,"leaveId"));
        req.add("day1",CommonMethod.getString(data,"day1"));
        req.add("day2",CommonMethod.getString(data,"day2"));
        req.add("time1",CommonMethod.getString(data,"time1"));
        req.add("time2",CommonMethod.getString(data,"time2"));

        req.add("reason",CommonMethod.getString(data,"reason"));
        req.add("phone",CommonMethod.getString(data,"phone"));
        req.add("editStatus",CommonMethod.getString(data,"editStatus"));

        res = HttpRequestUtil.request("/api/leave/leaveSave1",req); //从后台获取所有学生信息列表集合

        if(res != null && res.getCode()== 0) {
            leaveId = CommonMethod.getIntegerFromObject(res.getData());
            MessageDialog.showDialog("申请成功！");
            onQueryButtonClick();
        }
        else if (res != null) {
            MessageDialog.showDialog(res.getMsg());
        }
    }
    @FXML
    private void onAddButtonClick() {
        this.initDialog();
        this.myLeaveEditController.showDialog(null);
        MainApplication.setCanClose(false);
        this.stage.showAndWait();
    }


}