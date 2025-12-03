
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

    public class LeaveTableController {
        @FXML
        private TableView<Map> dataTableView;
        @FXML
        private TableColumn<Map,String> studentNumColumn;
        @FXML
        private TableColumn<Map,String> studentNameColumn;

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
        private TableColumn<Map, Button> editColumn;
        @FXML
        private TableColumn<Map, Button> editStatusColumn;

        private Integer leaveId = null;
        private ArrayList<Map> leaveList = new ArrayList();  // 学生信息列表数据
        private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表

        @FXML
        private ComboBox<OptionItem> studentComboBox;


        private List<OptionItem> studentList;

        private List<OptionItem> editStatusList;
        private LeaveEditController leaveEditController = null;
        private Stage stage = null;
        public List<OptionItem> getStudentList() {
            return studentList;
        }
        @FXML
        protected void onRefreshButtonClick() {
            initialize();
        }
        @FXML
        private void onQueryButtonClick(){
            String numName = "";

            DataRequest req = new DataRequest();
            req.add("numName",numName);

            DataResponse res = HttpRequestUtil.request("/api/leave/getLeaveList2",req);
            if(res != null && res.getCode()== 0) {
                leaveList = (ArrayList<Map>)res.getData();
            }
            setTableViewData();

        }

        private void setTableViewData() {
            observableList.clear();
            Map map;
            Button editButton;
            for (int j = 0; j < leaveList.size(); j++) {
                map = leaveList.get(j);
                editButton = new Button("审核");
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
        public void editItem(String name){
            if(name == null)
                return;
            int j = Integer.parseInt(name.substring(4,name.length()));
            Map data = leaveList.get(j);
            initDialog();
            leaveEditController.showDialog(data);
            MainApplication.setCanClose(false);
            stage.showAndWait();

        }
        @FXML
        public void initialize() {

            DataRequest req =new DataRequest();
//            DataResponse res;
//            res = HttpRequestUtil.request("/api/leave/getLeaveList2",req); //从后台获取所有学生信息列表集合
//            if(res != null && res.getCode()== 0) {
//                leaveList = (ArrayList<Map>)res.getData();
//            }
            studentNumColumn.setCellValueFactory(new MapValueFactory("studentNum"));  //设置列值工程属性
            studentNameColumn.setCellValueFactory(new MapValueFactory<>("studentName"));
            day1Column.setCellValueFactory(new MapValueFactory<>("day1"));
            day2Column.setCellValueFactory(new MapValueFactory<>("day2"));
            time1Column.setCellValueFactory(new MapValueFactory<>("time1"));
            time2Column.setCellValueFactory(new MapValueFactory<>("time2"));
            reasonColumn.setCellValueFactory(new MapValueFactory<>("reason"));
            phoneColumn.setCellValueFactory(new MapValueFactory<>("phone"));
            editColumn.setCellValueFactory(new MapValueFactory<>("edit"));
            editStatusColumn.setCellValueFactory(new MapValueFactory<>("editStatusName"));
            editStatusList = HttpRequestUtil.getDictionaryOptionItemList("XBMagree");
            studentList = HttpRequestUtil.requestOptionItemList("/api/leave/getStudentItemOptionList",req); //从后台获取所有学生信息列表集合
            OptionItem item = new OptionItem(null,"0","请选择");
            studentComboBox.getItems().addAll(item);
            studentComboBox.getItems().addAll(studentList);
            dataTableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
            onQueryButtonClick();
        }

        private void initDialog() {
            if(stage!= null)
                return;
            FXMLLoader fxmlLoader ;
            Scene scene = null;
            try {
                fxmlLoader = new FXMLLoader(MainApplication.class.getResource("leave-edit-dialog.fxml"));
                scene = new Scene(fxmlLoader.load(), 260, 300);
                stage = new Stage();
                stage.initOwner(MainApplication.getMainStage());
                stage.initModality(Modality.NONE);
                stage.setAlwaysOnTop(true);
                stage.setScene(scene);
                stage.setTitle("请假信息审核！");
                stage.setOnCloseRequest(event ->{
                    MainApplication.setCanClose(true);
                });
                leaveEditController = (LeaveEditController) fxmlLoader.getController();
                leaveEditController.setLeaveTableController(this);
                leaveEditController.init();

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        //传递editStatuscombox里的东西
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
            String editStatus = CommonMethod.getString(data,"editStatus");
            if(editStatus == null) {
                MessageDialog.showDialog("没有审批不能添加保存！");
                return;
            }
            DataRequest req =new DataRequest();
            req.add("studentId",studentId);
            req.add("leaveId",CommonMethod.getInteger(data,"leaveId"));
            req.add("day1",CommonMethod.getInteger(data,"day1"));
            req.add("day2",CommonMethod.getInteger(data,"day2"));
            req.add("time1",CommonMethod.getInteger(data,"time1"));
            req.add("time2",CommonMethod.getInteger(data,"time2"));

            req.add("reason",CommonMethod.getInteger(data,"reason"));
            req.add("phone",CommonMethod.getInteger(data,"phone"));
            req.add("editStatus",CommonMethod.getInteger(data,"editStatus"));

            res = HttpRequestUtil.request("/api/leave/leaveSave2",req); //从后台获取所有学生信息列表集合

            if(res != null && res.getCode()== 0) {
                leaveId = CommonMethod.getIntegerFromObject(res.getData());
                MessageDialog.showDialog("提交成功！");
                onQueryButtonClick();
            }
            else if (res != null) {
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
            leaveEditController.showDialog(data);
            MainApplication.setCanClose(false);
            stage.showAndWait();
        }

    }

