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
import javafx.scene.control.Button;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FeeController {
    @FXML
    private TableView<Map> dataTableView;
    @FXML
    private ComboBox<OptionItem> studentComboBox;
    @FXML
    private TableColumn<Map,String> studentNumColumn;
    @FXML
    private TableColumn<Map,String> studentNameColumn;

    @FXML
    private TableColumn<Map,String> dayColumn;
    @FXML
    private TableColumn<Map,String> typeColumn;
    @FXML
    private TableColumn<Map,Double> moneyColumn;
    @FXML
    private TableColumn<Map,String> editColumn;
    private Integer feeId=null;
    private Integer studentId=null;

    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表

    private List<Map> feeList = new ArrayList();  // 学生信息列表数据//list里面可以存放map
private FeeEditController feeEditController=null;

    private Stage stage = null;

    private List<OptionItem> studentList;
    public List<OptionItem> getStudentList() {
        return studentList;
    }
    public void initialize() {
        DataResponse res;
        DataRequest req =new DataRequest();
        studentList = HttpRequestUtil.requestOptionItemList("/api/fee/getStudentItemOptionList",req); //从后台获取所有学生信息列表集合
        req.add("num","");
        res = HttpRequestUtil.request("/api/fee/getFeeList",req); //从后台获取所有考勤信息列表集合
        if(res != null && res.getCode()== 0) {
            feeList = (ArrayList<Map>)res.getData();
        }
        OptionItem item = new OptionItem(null,"0","请选择");
        studentComboBox.getItems().addAll(item);
        studentComboBox.getItems().addAll(studentList);
        studentNumColumn.setCellValueFactory(new MapValueFactory("studentNum"));  //设置列值工程属性
        studentNameColumn.setCellValueFactory(new MapValueFactory<>("studentName"));
        //设置列值工程属性
        dayColumn.setCellValueFactory(new MapValueFactory("day"));
        typeColumn.setCellValueFactory(new MapValueFactory("type"));
        moneyColumn.setCellValueFactory(new MapValueFactory("money"));
        editColumn.setCellValueFactory(new MapValueFactory<>("edit"));
        onQueryButtonClick();
    }
    private void initDialog() {
        if(stage!= null)
            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("fee-edit.fxml"));
            scene = new Scene(fxmlLoader.load(), 460, 340);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("学生费用录入对话框");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            feeEditController = (FeeEditController) fxmlLoader.getController();
            feeEditController.setFeeController(this);
            feeEditController.init();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public void editItem(String name){
        if(name == null)
            return;
        int j = Integer.parseInt(name.substring(4,name.length()));
        Map data = feeList.get(j);
        initDialog();
        feeEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();

    }
    @FXML
    private void onQueryButtonClick(){
        OptionItem op;
        op = studentComboBox.getSelectionModel().getSelectedItem();
        if(op != null)
            studentId = Integer.parseInt(op.getValue());

        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("studentId",studentId);
        res = HttpRequestUtil.request("/api/fee/getFeeList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            feeList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();
    }
    private void setTableViewData() {
        observableList.clear();
        Map map;
        Button editButton;
        for (int j = 0; j < feeList.size(); j++) {
            map = feeList.get(j);
            editButton = new Button("编辑");
            editButton.setId("edit"+j);
            editButton.setStyle("-fx-background-color:#C89871; -fx-text-fill:white;");

            editButton.setOnAction(e->{
                editItem(((Button)e.getSource()).getId());
            });
            map.put("edit",editButton);
            observableList.addAll(FXCollections.observableArrayList(map));
        }
        dataTableView.setItems(observableList);
    }


    public void doClose(String cmd, Map data) {
        MainApplication.setCanClose(true);
        stage.close();
        if(!"ok".equals(cmd))
            return;
        DataResponse res;
        Integer studentId = CommonMethod.getInteger(data,"studentId");
        if(studentId == null) {
            MessageDialog.showDialog("没有选中学生不能添加保存！");
            return;
        }

        DataRequest req =new DataRequest();
        req.add("studentId",studentId);
        req.add("feeId",CommonMethod.getInteger(data,"feeId"));
        req.add("money",CommonMethod.getInteger(data,"money"));
        req.add("type",CommonMethod.getString(data,"type"));
        req.add("day",CommonMethod.getInteger(data,"day"));

        res = HttpRequestUtil.request("/api/fee/feeSave",req); //从后台获取所有学生信息列表集合

        if(res != null && res.getCode()== 0) {
            feeId = CommonMethod.getIntegerFromObject(res.getData());
            MessageDialog.showDialog("提交成功！");
            onQueryButtonClick();
        }
        else if (res != null) {
            MessageDialog.showDialog(res.getMsg());
        }
    }
    @FXML
    protected void onDeleteButtonClick() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if(form == null) {
            MessageDialog.showDialog("没有选择，不能删除");
            return;
        }
        int ret = MessageDialog.choiceDialog("确认要删除吗?");
        if(ret != MessageDialog.CHOICE_YES) {
            return;
        }
        feeId = CommonMethod.getInteger(form,"feeId");
        DataRequest req = new DataRequest();
        req.add("feeId", feeId);
        DataResponse res = HttpRequestUtil.request("/api/fee/feeDelete",req);
        if(res.getCode() == 0) {
            MessageDialog.showDialog("删除成功！");
            onQueryButtonClick();
        }
        else {
            MessageDialog.showDialog(res.getMsg());
        }
    }
    @FXML
    private void onEditButtonClick() {
//        dataTableView.getSelectionModel().getSelectedItems();
        Map data = dataTableView.getSelectionModel().getSelectedItem();
        if(data == null) {
            MessageDialog.showDialog("没有选中，不能修改！");
            return;
        }
        initDialog();
        feeEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();
    }
    @FXML
    private void onAddButtonClick() {
        initDialog();
        feeEditController.showDialog(null);
        MainApplication.setCanClose(false);
        stage.showAndWait();
    }


}
