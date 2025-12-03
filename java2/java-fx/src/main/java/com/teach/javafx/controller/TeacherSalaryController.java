package com.teach.javafx.controller;

import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.request.HttpRequestUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.MapValueFactory;
import javafx.stage.Stage;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.ArrayList;
import java.util.Map;

public class TeacherSalaryController {
    @FXML
private TableView<Map> dataTableView;
    @FXML
    private TableColumn<Map,String> dateColumn;
    @FXML
    private TableColumn<Map,Integer> basicSalaryColumn;
    @FXML
    private TableColumn<Map,Integer> deductedWageColumn;
    @FXML
    private TableColumn<Map,Integer> bonusColumn;
    @FXML
    private TableColumn<Map,Double> faxColumn;
    @FXML
    private TableColumn<Map,Double> finalWageColumn;
    @FXML
    private TableColumn<Map, Button> editColumn;
    private Integer salaryId = null;

    private ArrayList<Map> salaryList = new ArrayList();  // 学生信息列表数据
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表




    private SalaryEditController salaryEditController = null;
    private Stage stage = null;

    @FXML
    private void onQueryButtonClick(){
        Integer userId = 0;
        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("userId",userId);
        res = HttpRequestUtil.request("/api/salary/getSelfSalaryList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            salaryList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();
    }

    private void setTableViewData() {
        observableList.clear();
        for (int j = 0; j < salaryList.size(); j++) {
            observableList.addAll(FXCollections.observableArrayList(salaryList.get(j)));
        }
        dataTableView.setItems(observableList);
    }

    @FXML
    public void initialize() {
        DataRequest req =new DataRequest();
        dataTableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        onQueryButtonClick();

        dateColumn.setCellValueFactory(new MapValueFactory("date"));  //设置列值工程属性
        basicSalaryColumn.setCellValueFactory(new MapValueFactory<>("basicSalary"));
        deductedWageColumn.setCellValueFactory(new MapValueFactory<>("deductedWage"));
        bonusColumn.setCellValueFactory(new MapValueFactory<>("bonus"));
        faxColumn.setCellValueFactory(new MapValueFactory<>("fax"));
        finalWageColumn.setCellValueFactory(new MapValueFactory<>("finalWage"));


        setTableViewData();
    }


    public void doClose(String cmd, Map data) {
        MainApplication.setCanClose(true);
        stage.close();
        if(!"ok".equals(cmd))
            return;
        DataResponse res;
        Integer teacherId = CommonMethod.getInteger(data,"teacherId");
        if(teacherId == null) {
            MessageDialog.showDialog("没有选中老师不能添加保存！");
            return;
        }
        DataRequest req =new DataRequest();
        req.add("teacherId",teacherId);

        req.add("date",CommonMethod.getInteger(data,"date"));
        req.add("basicSalary",CommonMethod.getInteger(data,"basicSalary"));
        req.add("deductedWage",CommonMethod.getInteger(data,"deductedWage"));
        req.add("bonus",CommonMethod.getInteger(data,"bonus"));
        req.add("fax",CommonMethod.getInteger(data,"fax"));
        req.add("finalWage",CommonMethod.getInteger(data,"finalWage"));

        res = HttpRequestUtil.request("/api/salary/salarySave",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            onQueryButtonClick();
        }
    }


}
