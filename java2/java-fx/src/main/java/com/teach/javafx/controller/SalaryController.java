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
import javafx.scene.control.*;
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

public class SalaryController {
    @FXML
    private TableView<Map> dataTableView;
    @FXML
    private TableColumn<Map, String> teacherNumColumn;
    @FXML
    private TableColumn<Map, String> teacherNameColumn;
    @FXML
    private TableColumn<Map, String> dateColumn;
    @FXML
    private TableColumn<Map, Integer> basicSalaryColumn;
    @FXML
    private TableColumn<Map, Integer> deductedWageColumn;
    @FXML
    private TableColumn<Map, Integer> bonusColumn;
    @FXML
    private TableColumn<Map, Double> faxColumn;
    @FXML
    private TableColumn<Map, Double> finalWageColumn;
    @FXML
    private TableColumn<Map, Button> editColumn;
    private Integer salaryId = null;

    private ArrayList<Map> salaryList = new ArrayList();  // 学生信息列表数据
    private ObservableList<Map> observableList = FXCollections.observableArrayList();  // TableView渲染列表

    @FXML
    private ComboBox<OptionItem> teacherComboBox;


    private List<OptionItem> teacherList;


    private SalaryEditController salaryEditController = null;
    private Stage stage = null;

    public List<OptionItem> getTeacherList() {
        return teacherList;
    }

    @FXML
    private void onQueryButtonClick() {
        Integer teacherId = 0;
        OptionItem op;
        op = teacherComboBox.getSelectionModel().getSelectedItem();
        if (op != null)
            teacherId = Integer.parseInt(op.getValue());
        DataResponse res;
        DataRequest req = new DataRequest();
        req.add("teacherId", teacherId);
        res = HttpRequestUtil.request("/api/salary/getSalaryList", req); //从后台获取所有学生信息列表集合
        if (res != null && res.getCode() == 0) {
            salaryList = (ArrayList<Map>) res.getData();
        }
        setTableViewData();
    }

    private void setTableViewData() {
        observableList.clear();
        Map map;
        Button editButton;
        for (int j = 0; j < salaryList.size(); j++) {
            map = salaryList.get(j);
            editButton = new Button("编辑");
            editButton.setId("edit" + j);
            editButton.setStyle("-fx-background-color:#C89871; -fx-text-fill:white;");

            editButton.setOnAction(e -> {
                editItem(((Button) e.getSource()).getId());
            });
            map.put("edit", editButton);
            observableList.addAll(FXCollections.observableArrayList(map));
        }
        dataTableView.setItems(observableList);
    }

    public void editItem(String name) {
        if (name == null)
            return;
        int j = Integer.parseInt(name.substring(4, name.length()));
        Map data = salaryList.get(j);
        initDialog();
        salaryEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();

    }

    @FXML
    public void initialize() {
        DataRequest req = new DataRequest();
        teacherList = HttpRequestUtil.requestOptionItemList("/api/salary/getTeacherItemOptionList", req); //从后台获取所有学生信息列表集合//从后台获取所有学生信息列表集合
        OptionItem item = new OptionItem(null, "0", "请选择");
        teacherComboBox.getItems().addAll(item);
        teacherComboBox.getItems().addAll(teacherList);
        dataTableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        onQueryButtonClick();
        teacherNumColumn.setCellValueFactory(new MapValueFactory<>("teacherNum"));
        teacherNameColumn.setCellValueFactory(new MapValueFactory<>("teacherName"));

        dateColumn.setCellValueFactory(new MapValueFactory("date"));  //设置列值工程属性
        basicSalaryColumn.setCellValueFactory(new MapValueFactory<>("basicSalary"));
        deductedWageColumn.setCellValueFactory(new MapValueFactory<>("deductedWage"));
        bonusColumn.setCellValueFactory(new MapValueFactory<>("bonus"));
        faxColumn.setCellValueFactory(new MapValueFactory<>("fax"));
        finalWageColumn.setCellValueFactory(new MapValueFactory<>("finalWage"));
        editColumn.setCellValueFactory(new MapValueFactory<>("edit"));


    }

    private void initDialog() {
        if (stage != null)
            return;
        FXMLLoader fxmlLoader;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("salary-edit.fxml"));
            scene = new Scene(fxmlLoader.load(), 450, 376);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("工资录入对话框");
            stage.setOnCloseRequest(event -> {
                MainApplication.setCanClose(true);
            });
            salaryEditController = (SalaryEditController) fxmlLoader.getController();
            salaryEditController.setSalaryController(this);
            salaryEditController.init();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void doClose(String cmd, Map data) {
        MainApplication.setCanClose(true);
        stage.close();
        if (!"ok".equals(cmd))
            return;
        DataResponse res;
        Integer teacherId = CommonMethod.getInteger(data, "teacherId");
        if (teacherId == null) {
            MessageDialog.showDialog("没有选中老师不能添加保存！");
            return;
        }
        DataRequest req = new DataRequest();
        req.add("teacherId", teacherId);
        req.add("salaryId",CommonMethod.getInteger(data,"salaryId"));
        req.add("date", CommonMethod.getString(data, "date"));
        req.add("basicSalary", CommonMethod.getInteger(data, "basicSalary"));
        req.add("deductedWage", CommonMethod.getInteger(data, "deductedWage"));
        req.add("bonus", CommonMethod.getInteger(data, "bonus"));
        req.add("fax", CommonMethod.getDouble(data, "fax"));
        req.add("finalWage", CommonMethod.getDouble(data, "finalWage"));

        res = HttpRequestUtil.request("/api/salary/salarySave", req); //从后台获取所有学生信息列表集合
        if (res != null && res.getCode() == 0) {
            onQueryButtonClick();
        }
    }

    @FXML
    private void onAddButtonClick() {
        initDialog();
        salaryEditController.showDialog(null);
        MainApplication.setCanClose(false);
        stage.showAndWait();
    }

    @FXML
    private void onEditButtonClick() {
//        dataTableView.getSelectionModel().getSelectedItems();
        Map data = dataTableView.getSelectionModel().getSelectedItem();
        if (data == null) {
            MessageDialog.showDialog("没有选中，不能修改！");
            return;
        }
        initDialog();
        salaryEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();
    }

    @FXML
    private void onDeleteButtonClick() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) {
            MessageDialog.showDialog("没有选择，不能删除");
            return;
        }
        int ret = MessageDialog.choiceDialog("确认要删除吗?");
        if (ret != MessageDialog.CHOICE_YES) {
            return;
        }
        Integer homeworkId = CommonMethod.getInteger(form, "salaryId");
        DataRequest req = new DataRequest();
        req.add("salaryId", homeworkId);
        DataResponse res = HttpRequestUtil.request("/api/salary/salaryDelete", req);
        if (res.getCode() == 0) {
            onQueryButtonClick();
        } else {
            MessageDialog.showDialog(res.getMsg());
        }
    }
}
