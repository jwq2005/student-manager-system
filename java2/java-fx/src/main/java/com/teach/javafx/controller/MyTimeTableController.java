package com.teach.javafx.controller;

import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.HttpRequestUtil;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.MapValueFactory;

import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.ArrayList;
import java.util.Map;

import java.util.ArrayList;
import java.util.Map;

public class MyTimeTableController extends ToolController {
    @FXML
    private TableView<Map> table1;
    @FXML
    private TableColumn<Map,String> courseNameColumn1;
    @FXML
    private TableView<Map> table2;
    @FXML
    private TableColumn<Map,String> courseNameColumn2;
    @FXML
    private TableView<Map> table3;
    @FXML
    private TableColumn<Map,String> courseNameColumn3;
    @FXML
    private TableView<Map> table4;
    @FXML
    private TableColumn<Map,String> courseNameColumn4;
    @FXML
    private TableView<Map> table5;
    @FXML
    private TableColumn<Map,String> courseNameColumn5;
    @FXML
    private TableView<Map> table6;
    @FXML
    private TableColumn<Map,String> courseNameColumn6;
    @FXML
    private TableView<Map> table7;
    @FXML
    private TableColumn<Map,String> courseNameColumn7;
    @FXML
    private TextField courseNameField;
    @FXML
    private TextField courseNumField;
    @FXML
    private TextField courseNumberField;
    @FXML
    private TextField teacherNameField;
    @FXML
    private TextField totalHoursField;
    @FXML
    private TextField creditField;
    @FXML
    private TextField placeField;
    private Integer teacherCourseId=null;
    private ArrayList<Map> teacherCourseList1 = new ArrayList();
    private ArrayList<Map> teacherCourseList2 = new ArrayList();
    private ArrayList<Map> teacherCourseList3 = new ArrayList();
    private ArrayList<Map> teacherCourseList4 = new ArrayList();
    private ArrayList<Map> teacherCourseList5 = new ArrayList();
    private ArrayList<Map> teacherCourseList6 = new ArrayList();
    private ArrayList<Map> teacherCourseList7 = new ArrayList();
    private ObservableList<Map> observableList1= FXCollections.observableArrayList();
    private ObservableList<Map> observableList2= FXCollections.observableArrayList();
    private ObservableList<Map> observableList3= FXCollections.observableArrayList();
    private ObservableList<Map> observableList4= FXCollections.observableArrayList();
    private ObservableList<Map> observableList5= FXCollections.observableArrayList();
    private ObservableList<Map> observableList6= FXCollections.observableArrayList();
    private ObservableList<Map> observableList7= FXCollections.observableArrayList();
    private void setTable1Data() {
        observableList1.clear();
        for (int j = 0; j < teacherCourseList1.size(); j++) {
            observableList1.addAll(FXCollections.observableArrayList(teacherCourseList1.get(j)));
        }
        table1.setItems(observableList1);
        table1.setRowFactory(tv -> {
            TableRow<Map> row = new TableRow<>();
            row.setPrefHeight(129); // 设置行高为50像素
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) {
                    TableView.TableViewSelectionModel<Map> selectionModel = table1.getSelectionModel();
                    ObservableList<Integer> selectedIndices = selectionModel.getSelectedIndices();
                    if (selectedIndices.contains(row.getIndex())) {
                        // 如果要取消选择，请从选择模型中删除该索引
                        selectionModel.clearSelection(row.getIndex());
                    }
                }
            });
            return row;
        });
        table1.setStyle("-fx-font-size: 20px;");
    }
    private void setTable2Data() {
        observableList2.clear();
        for (int j = 0; j < teacherCourseList2.size(); j++) {
            observableList2.addAll(FXCollections.observableArrayList(teacherCourseList2.get(j)));
        }
        table2.setItems(observableList2);
        table2.setRowFactory(tv -> {
            TableRow<Map> row = new TableRow<>();
            row.setPrefHeight(129); // 设置行高为50像素
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) {
                    TableView.TableViewSelectionModel<Map> selectionModel = table2.getSelectionModel();
                    ObservableList<Integer> selectedIndices = selectionModel.getSelectedIndices();
                    if (selectedIndices.contains(row.getIndex())) {
                        // 如果要取消选择，请从选择模型中删除该索引
                        selectionModel.clearSelection(row.getIndex());
                    }
                }
            });
            return row;
        });
        table2.setStyle("-fx-font-size: 20px;");
    }
    private void setTable3Data() {
        observableList3.clear();
        for (int j = 0; j < teacherCourseList3.size(); j++) {
            observableList3.addAll(FXCollections.observableArrayList(teacherCourseList3.get(j)));
        }
        table3.setItems(observableList3);
        table3.setRowFactory(tv -> {
            TableRow<Map> row = new TableRow<>();
            row.setPrefHeight(129); // 设置行高为50像素
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) {
                    TableView.TableViewSelectionModel<Map> selectionModel = table3.getSelectionModel();
                    ObservableList<Integer> selectedIndices = selectionModel.getSelectedIndices();
                    if (selectedIndices.contains(row.getIndex())) {
                        // 如果要取消选择，请从选择模型中删除该索引
                        selectionModel.clearSelection(row.getIndex());
                    }
                }
            });
            return row;
        });
        table3.setStyle("-fx-font-size: 20px;");
    }
    private void setTable4Data() {
        observableList4.clear();
        for (int j = 0; j < teacherCourseList4.size(); j++) {
            observableList4.addAll(FXCollections.observableArrayList(teacherCourseList4.get(j)));
        }
        table4.setItems(observableList4);
        table4.setRowFactory(tv -> {
            TableRow<Map> row = new TableRow<>();
            row.setPrefHeight(129); // 设置行高为50像素
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) {
                    TableView.TableViewSelectionModel<Map> selectionModel = table4.getSelectionModel();
                    ObservableList<Integer> selectedIndices = selectionModel.getSelectedIndices();
                    if (selectedIndices.contains(row.getIndex())) {
                        // 如果要取消选择，请从选择模型中删除该索引
                        selectionModel.clearSelection(row.getIndex());
                    }
                }
            });
            return row;
        });
        table4.setStyle("-fx-font-size: 20px;");
    }
    private void setTable5Data() {
        observableList5.clear();
        for (int j = 0; j < teacherCourseList5.size(); j++) {
            observableList5.addAll(FXCollections.observableArrayList(teacherCourseList5.get(j)));
        }
        table5.setItems(observableList5);
        table5.setRowFactory(tv -> {
            TableRow<Map> row = new TableRow<>();
            row.setPrefHeight(129); // 设置行高为50像素
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) {
                    TableView.TableViewSelectionModel<Map> selectionModel = table5.getSelectionModel();
                    ObservableList<Integer> selectedIndices = selectionModel.getSelectedIndices();
                    if (selectedIndices.contains(row.getIndex())) {
                        // 如果要取消选择，请从选择模型中删除该索引
                        selectionModel.clearSelection(row.getIndex());
                    }
                }
            });
            return row;
        });
        table5.setStyle("-fx-font-size: 20px;");
    }
    private void setTable6Data() {
        observableList6.clear();
        for (int j = 0; j < teacherCourseList6.size(); j++) {
            observableList6.addAll(FXCollections.observableArrayList(teacherCourseList6.get(j)));
        }
        table6.setItems(observableList6);
        table6.setRowFactory(tv -> {
            TableRow<Map> row = new TableRow<>();
            row.setPrefHeight(129); // 设置行高为50像素
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) {
                    TableView.TableViewSelectionModel<Map> selectionModel = table6.getSelectionModel();
                    ObservableList<Integer> selectedIndices = selectionModel.getSelectedIndices();
                    if (selectedIndices.contains(row.getIndex())) {
                        // 如果要取消选择，请从选择模型中删除该索引
                        selectionModel.clearSelection(row.getIndex());
                    }
                }
            });
            return row;
        });
        table6.setStyle("-fx-font-size: 20px;");
    }
    private void setTable7Data() {
        observableList7.clear();
        for (int j = 0; j < teacherCourseList7.size(); j++) {
            observableList7.addAll(FXCollections.observableArrayList(teacherCourseList7.get(j)));
        }
        table7.setItems(observableList7);
        table7.setRowFactory(tv -> {
            TableRow<Map> row = new TableRow<>();
            row.setPrefHeight(129); // 设置行高为50像素
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2) {
                    TableView.TableViewSelectionModel<Map> selectionModel = table7.getSelectionModel();
                    ObservableList<Integer> selectedIndices = selectionModel.getSelectedIndices();
                    if (selectedIndices.contains(row.getIndex())) {
                        // 如果要取消选择，请从选择模型中删除该索引
                        selectionModel.clearSelection(row.getIndex());
                    }
                }
            });
            return row;
        });
        table7.setStyle("-fx-font-size: 20px;");
    }
    @FXML
    public void initialize() {
        DataResponse res;
        DataRequest req = new DataRequest();

        Integer studentId = 0;
        req.add("studentId", studentId);
        res = HttpRequestUtil.request("/api/score/getStudentCourseChoosesList1", req); //从后台获取所有考勤信息列表集合
        if (res != null && res.getCode() == 0) {
            teacherCourseList1 = (ArrayList<Map>) res.getData();
        }
        //设置列值工程属性
        courseNameColumn1.setCellValueFactory(new MapValueFactory<>("courseName"));
        courseNameColumn1.setStyle("-fx-alignment: center;");
        TableView.TableViewSelectionModel<Map> tsm1 = table1.getSelectionModel();
        ObservableList<Integer> list1 = tsm1.getSelectedIndices();
        list1.addListener(this::onTableRowSelect1);
        setTable1Data();


        res = HttpRequestUtil.request("/api/score/getStudentCourseChoosesList2", req); //从后台获取所有考勤信息列表集合
        if (res != null && res.getCode() == 0) {
            teacherCourseList2 = (ArrayList<Map>) res.getData();
        }
        courseNameColumn2.setCellValueFactory(new MapValueFactory<>("courseName"));
        courseNameColumn2.setStyle("-fx-alignment: center;");
        TableView.TableViewSelectionModel<Map> tsm2 = table2.getSelectionModel();
        ObservableList<Integer> list2=tsm2.getSelectedIndices();
        list2.addListener(this::onTableRowSelect2);
        setTable2Data();
        res = HttpRequestUtil.request("/api/score/getStudentCourseChoosesList3", req); //从后台获取所有考勤信息列表集合
        if (res != null && res.getCode() == 0) {
            teacherCourseList3 = (ArrayList<Map>) res.getData();
        }
        courseNameColumn3.setCellValueFactory(new MapValueFactory<>("courseName"));
        courseNameColumn3.setStyle("-fx-alignment: center;");
        TableView.TableViewSelectionModel<Map> tsm3 = table3.getSelectionModel();
        ObservableList<Integer> list3=tsm3.getSelectedIndices();
        list3.addListener(this::onTableRowSelect3);
        setTable3Data();
        res = HttpRequestUtil.request("/api/score/getStudentCourseChoosesList4", req); //从后台获取所有考勤信息列表集合
        if (res != null && res.getCode() == 0) {
            teacherCourseList4 = (ArrayList<Map>) res.getData();
        }
        courseNameColumn4.setCellValueFactory(new MapValueFactory<>("courseName"));
        courseNameColumn4.setStyle("-fx-alignment: center;");
        TableView.TableViewSelectionModel<Map> tsm4 = table4.getSelectionModel();
        ObservableList<Integer> list4=tsm4.getSelectedIndices();
        list4.addListener(this::onTableRowSelect4);
        setTable4Data();
        res = HttpRequestUtil.request("/api/score/getStudentCourseChoosesList5", req); //从后台获取所有考勤信息列表集合
        if (res != null && res.getCode() == 0) {
            teacherCourseList5 = (ArrayList<Map>) res.getData();
        }
        courseNameColumn5.setCellValueFactory(new MapValueFactory<>("courseName"));
        courseNameColumn5.setStyle("-fx-alignment: center;");
        TableView.TableViewSelectionModel<Map> tsm5 = table5.getSelectionModel();
        ObservableList<Integer> list5=tsm5.getSelectedIndices();
        list5.addListener(this::onTableRowSelect5);
        setTable5Data();
        res = HttpRequestUtil.request("/api/score/getStudentCourseChoosesList6", req); //从后台获取所有考勤信息列表集合
        if (res != null && res.getCode() == 0) {
            teacherCourseList6 = (ArrayList<Map>) res.getData();
        }
        courseNameColumn6.setCellValueFactory(new MapValueFactory<>("courseName"));
        courseNameColumn6.setStyle("-fx-alignment: center;");
        TableView.TableViewSelectionModel<Map> tsm6 = table6.getSelectionModel();
        ObservableList<Integer> list6=tsm6.getSelectedIndices();
        list6.addListener(this::onTableRowSelect6);
        setTable6Data();
        res = HttpRequestUtil.request("/api/score/getStudentCourseChoosesList7", req); //从后台获取所有考勤信息列表集合
        if (res != null && res.getCode() == 0) {
            teacherCourseList7 = (ArrayList<Map>) res.getData();
        }
        courseNameColumn7.setCellValueFactory(new MapValueFactory<>("courseName"));
        courseNameColumn7.setStyle("-fx-alignment: center;");
        TableView.TableViewSelectionModel<Map> tsm7 = table7.getSelectionModel();
        ObservableList<Integer> list7=tsm7.getSelectedIndices();
        list7.addListener(this::onTableRowSelect7);
        setTable7Data();
    }
    @FXML
    protected void onRefreshButtonClick() {
        initialize();
    }

    protected void changeCourseInfo1() {
        Map form = table1.getSelectionModel().getSelectedItem();
        if(form == null) {
            return;
        }
        teacherCourseId = CommonMethod.getInteger(form,"teacherCourseId");
        DataRequest req = new DataRequest();
        req.add("teacherCourseId",teacherCourseId);
        DataResponse res = HttpRequestUtil.request("/api/score/getTeacherCourseInfo",req);
        if(res.getCode() != 0){
            MessageDialog.showDialog(res.getMsg());
            return;
        }
        form = (Map)res.getData();
        courseNameField.setText(CommonMethod.getString(form, "courseName"));
        courseNumField.setText(CommonMethod.getString(form, "courseNum"));
        courseNumberField.setText(CommonMethod.getString(form, "courseNumber"));
        teacherNameField.setText(CommonMethod.getString(form, "teacherName"));
        totalHoursField.setText(CommonMethod.getString(form, "totalHours"));
        creditField.setText(CommonMethod.getString(form, "credit"));
        placeField.setText(CommonMethod.getString(form, "place"));
    }
    public void onTableRowSelect1(ListChangeListener.Change<? extends Integer> change){
        changeCourseInfo1();
    }
    protected void changeCourseInfo2() {
        Map form = table2.getSelectionModel().getSelectedItem();
        if(form == null) {
            return;
        }
        teacherCourseId = CommonMethod.getInteger(form,"teacherCourseId");
        DataRequest req = new DataRequest();
        req.add("teacherCourseId",teacherCourseId);
        DataResponse res = HttpRequestUtil.request("/api/score/getTeacherCourseInfo",req);
        if(res.getCode() != 0){
            MessageDialog.showDialog(res.getMsg());
            return;
        }
        form = (Map)res.getData();
        courseNameField.setText(CommonMethod.getString(form, "courseName"));
        courseNumField.setText(CommonMethod.getString(form, "courseNum"));
        courseNumberField.setText(CommonMethod.getString(form, "courseNumber"));
        teacherNameField.setText(CommonMethod.getString(form, "teacherName"));
        totalHoursField.setText(CommonMethod.getString(form, "totalHours"));
        creditField.setText(CommonMethod.getString(form, "credit"));
        placeField.setText(CommonMethod.getString(form, "place"));
    }
    public void onTableRowSelect2(ListChangeListener.Change<? extends Integer> change){
        changeCourseInfo2();
    }
    public void onTableRowSelect3(ListChangeListener.Change<? extends Integer> change){
        changeCourseInfo3();
    }
    protected void changeCourseInfo3() {
        Map form = table3.getSelectionModel().getSelectedItem();
        if(form == null) {
            return;
        }
        teacherCourseId = CommonMethod.getInteger(form,"teacherCourseId");
        DataRequest req = new DataRequest();
        req.add("teacherCourseId",teacherCourseId);
        DataResponse res = HttpRequestUtil.request("/api/score/getTeacherCourseInfo",req);
        if(res.getCode() != 0){
            MessageDialog.showDialog(res.getMsg());
            return;
        }
        form = (Map)res.getData();
        courseNameField.setText(CommonMethod.getString(form, "courseName"));
        courseNumField.setText(CommonMethod.getString(form, "courseNum"));
        courseNumberField.setText(CommonMethod.getString(form, "courseNumber"));
        teacherNameField.setText(CommonMethod.getString(form, "teacherName"));
        totalHoursField.setText(CommonMethod.getString(form, "totalHours"));
        creditField.setText(CommonMethod.getString(form, "credit"));
        placeField.setText(CommonMethod.getString(form, "place"));
    }
    public void onTableRowSelect4(ListChangeListener.Change<? extends Integer> change){
        changeCourseInfo4();
    }
    protected void changeCourseInfo4() {
        Map form = table4.getSelectionModel().getSelectedItem();
        if(form == null) {
            return;
        }
        teacherCourseId = CommonMethod.getInteger(form,"teacherCourseId");
        DataRequest req = new DataRequest();
        req.add("teacherCourseId",teacherCourseId);
        DataResponse res = HttpRequestUtil.request("/api/score/getTeacherCourseInfo",req);
        if(res.getCode() != 0){
            MessageDialog.showDialog(res.getMsg());
            return;
        }
        form = (Map)res.getData();
        courseNameField.setText(CommonMethod.getString(form, "courseName"));
        courseNumField.setText(CommonMethod.getString(form, "courseNum"));
        courseNumberField.setText(CommonMethod.getString(form, "courseNumber"));
        teacherNameField.setText(CommonMethod.getString(form, "teacherName"));
        totalHoursField.setText(CommonMethod.getString(form, "totalHours"));
        creditField.setText(CommonMethod.getString(form, "credit"));
        placeField.setText(CommonMethod.getString(form, "place"));
    }
    public void onTableRowSelect5(ListChangeListener.Change<? extends Integer> change){
        changeCourseInfo5();
    }
    protected void changeCourseInfo5() {
        Map form = table5.getSelectionModel().getSelectedItem();
        if(form == null) {
            return;
        }
        teacherCourseId = CommonMethod.getInteger(form,"teacherCourseId");
        DataRequest req = new DataRequest();
        req.add("teacherCourseId",teacherCourseId);
        DataResponse res = HttpRequestUtil.request("/api/score/getTeacherCourseInfo",req);
        if(res.getCode() != 0){
            MessageDialog.showDialog(res.getMsg());
            return;
        }
        form = (Map)res.getData();
        courseNameField.setText(CommonMethod.getString(form, "courseName"));
        courseNumField.setText(CommonMethod.getString(form, "courseNum"));
        courseNumberField.setText(CommonMethod.getString(form, "courseNumber"));
        teacherNameField.setText(CommonMethod.getString(form, "teacherName"));
        totalHoursField.setText(CommonMethod.getString(form, "totalHours"));
        creditField.setText(CommonMethod.getString(form, "credit"));
        placeField.setText(CommonMethod.getString(form, "place"));
    }
    public void onTableRowSelect6(ListChangeListener.Change<? extends Integer> change){
        changeCourseInfo6();
    }
    protected void changeCourseInfo6() {
        Map form = table6.getSelectionModel().getSelectedItem();
        if(form == null) {
            return;
        }
        teacherCourseId = CommonMethod.getInteger(form,"teacherCourseId");
        DataRequest req = new DataRequest();
        req.add("teacherCourseId",teacherCourseId);
        DataResponse res = HttpRequestUtil.request("/api/score/getTeacherCourseInfo",req);
        if(res.getCode() != 0){
            MessageDialog.showDialog(res.getMsg());
            return;
        }
        form = (Map)res.getData();
        courseNameField.setText(CommonMethod.getString(form, "courseName"));
        courseNumField.setText(CommonMethod.getString(form, "courseNum"));
        courseNumberField.setText(CommonMethod.getString(form, "courseNumber"));
        teacherNameField.setText(CommonMethod.getString(form, "teacherName"));
        totalHoursField.setText(CommonMethod.getString(form, "totalHours"));
        creditField.setText(CommonMethod.getString(form, "credit"));
        placeField.setText(CommonMethod.getString(form, "place"));
    }
    public void onTableRowSelect7(ListChangeListener.Change<? extends Integer> change){
        changeCourseInfo7();
    }
    protected void changeCourseInfo7() {
        Map form = table7.getSelectionModel().getSelectedItem();
        if(form == null) {
            return;
        }
        teacherCourseId = CommonMethod.getInteger(form,"teacherCourseId");
        DataRequest req = new DataRequest();
        req.add("teacherCourseId",teacherCourseId);
        DataResponse res = HttpRequestUtil.request("/api/score/getTeacherCourseInfo",req);
        if(res.getCode() != 0){
            MessageDialog.showDialog(res.getMsg());
            return;
        }
        form = (Map)res.getData();
        courseNameField.setText(CommonMethod.getString(form, "courseName"));
        courseNumField.setText(CommonMethod.getString(form, "courseNum"));
        courseNumberField.setText(CommonMethod.getString(form, "courseNumber"));
        teacherNameField.setText(CommonMethod.getString(form, "teacherName"));
        totalHoursField.setText(CommonMethod.getString(form, "totalHours"));
        creditField.setText(CommonMethod.getString(form, "credit"));
        placeField.setText(CommonMethod.getString(form, "place"));
    }

}
