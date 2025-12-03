package com.teach.javafx.controller;

import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.MapValueFactory;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StudentFeeController {
    @FXML
private TableView<Map> dataTableView;


    @FXML
    private TableColumn<Map,String> dayColumn;
    @FXML
    private TableColumn<Map,String> typeColumn;
    @FXML
    private TableColumn<Map,Double> moneyColumn;
    private Integer feeId=null;


    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表

    private List<Map> feeList = new ArrayList();  // 学生信息列表数据//list里面可以存放map





    public void initialize() {
        Integer userId=0;
        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("userId",userId);
        req.add("num","");
        res = HttpRequestUtil.request("/api/fee/getSelfFeeList",req); //从后台获取所有考勤信息列表集合
        if(res != null && res.getCode()== 0) {
            feeList = (ArrayList<Map>)res.getData();
        }
        OptionItem item = new OptionItem(null,"0","请选择");


        //设置列值工程属性
        dayColumn.setCellValueFactory(new MapValueFactory("day"));
        typeColumn.setCellValueFactory(new MapValueFactory("type"));
        moneyColumn.setCellValueFactory(new MapValueFactory("money"));

        onQueryButtonClick();
    }
    @FXML
    private void onQueryButtonClick(){
        OptionItem op;
        Integer userId=0;
        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("userId",userId);
        res = HttpRequestUtil.request("/api/fee/getSelfFeeList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            feeList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();
    }
    private void setTableViewData() {
        observableList.clear();
        for (int j = 0; j < feeList.size(); j++) {
            observableList.addAll(FXCollections.observableArrayList(feeList.get(j)));
        }
        dataTableView.setItems(observableList);
    }






}
