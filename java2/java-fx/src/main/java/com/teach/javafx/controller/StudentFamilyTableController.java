package com.teach.javafx.controller;

import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.LocalDateStringConverter;
import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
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

public class StudentFamilyTableController extends ToolController {
    @FXML
    private TableView<Map> dataTableView;  //学生信息表

    @FXML
    private TableColumn<Map,String> nameColumn;   //学生信息表 编号列
    @FXML
    private TableColumn<Map,String> genderColumn; //学生信息表 名称列
    @FXML
    private TableColumn<Map,String> ageColumn;  //学生信息表 院系列
    @FXML
    private TableColumn<Map,String> cardColumn;  //学生信息表 院系列

    @FXML
    private TableColumn<Map,String> telephoneColumn; //学生信息表 专业列
    @FXML
    private TableColumn<Map,String> unitColumn; //学生信息表 班级列
    @FXML
    private TableColumn<Map,String> relationColumn; //学生信息表 证件号码列
    @FXML
    private TableColumn<Map, Button> editColumn;
    private Stage stage = null;
    private Integer studentFamilyId = null;  //当前编辑修改的学生的主键
    private ArrayList<Map> studentFamilyList = new ArrayList();
    private StudentFamilyEditController studentFamilyEditController = null;
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表
    private List<OptionItem> genderList;   //性别选择列表数据
    private void setTableViewData() {
        observableList.clear();
        Map map;
        Button editButton;
        for (int j = 0; j < studentFamilyList.size(); j++) {
            map = studentFamilyList.get(j);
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
    public void editItem(String name){
        if(name == null)
            return;
        int j = Integer.parseInt(name.substring(4,name.length()));
        Map data = studentFamilyList.get(j);
        initDialog();
        studentFamilyEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();

    }
    private void initDialog() {
        if(stage!= null)
            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("student-family-edit-dialog.fxml"));
            scene = new Scene(fxmlLoader.load(), 460, 260);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("家庭信息修改！");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            studentFamilyEditController = (StudentFamilyEditController) fxmlLoader.getController();
            studentFamilyEditController.setStudentFamilyTableController(this);
            studentFamilyEditController.init();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @FXML
    public void initialize() {
        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("numName","");
        res = HttpRequestUtil.request("/api/studentFamily/getStudentFamilyList1",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            studentFamilyList = (ArrayList<Map>)res.getData();
        }
        nameColumn.setCellValueFactory(new MapValueFactory<>("name"));
        ageColumn.setCellValueFactory(new MapValueFactory<>("age"));
        telephoneColumn.setCellValueFactory(new MapValueFactory<>("telephone"));
        unitColumn.setCellValueFactory(new MapValueFactory<>("unit"));
        relationColumn.setCellValueFactory(new MapValueFactory<>("relation"));//设置column要显示的值，从map中取得
        cardColumn.setCellValueFactory(new MapValueFactory<>("card"));
        editColumn.setCellValueFactory(new MapValueFactory<>("edit"));
        genderColumn.setCellValueFactory(new MapValueFactory<>("genderName"));
        genderList = HttpRequestUtil.getDictionaryOptionItemList("XBM");
        onQueryButtonClick();

    }
    public void doClose(String cmd, Map data) {
        MainApplication.setCanClose(true);
        stage.close();
        if(!"ok".equals(cmd))
            return;
        DataResponse res;
        String name = CommonMethod.getString(data,"name");
        if(name == null) {
            MessageDialog.showDialog("没有姓名不能添加保存！");
            return;
        }
        String card = CommonMethod.getString(data,"card");
        if(card == null) {
            MessageDialog.showDialog("没有身份证号不能添加保存！");
            return;
        }
        DataRequest req =new DataRequest();
        req.add("studentFamilyId",CommonMethod.getInteger(data,"studentFamilyId"));
        req.add("name",CommonMethod.getString(data,"name"));
        req.add("age",CommonMethod.getString(data,"age"));
        req.add("card",CommonMethod.getString(data,"card"));
        req.add("gender",CommonMethod.getString(data,"gender"));
        req.add("telephone",CommonMethod.getString(data,"telephone"));
        req.add("unit",CommonMethod.getString(data,"unit"));
        req.add("relation",CommonMethod.getString(data,"relation"));
        res = HttpRequestUtil.request("/api/studentFamily/studentFamilyEditSave",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            studentFamilyId = CommonMethod.getIntegerFromObject(res.getData());
            MessageDialog.showDialog("提交成功！");
            onQueryButtonClick();
        }
        else if (res != null) {
            MessageDialog.showDialog(res.getMsg());
        }
    }
    @FXML
    private void onAddButtonClick() {
        initDialog();
        studentFamilyEditController.showDialog(null);
        MainApplication.setCanClose(false);
        stage.showAndWait();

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
        studentFamilyEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();
    }
    @FXML
    protected void onQueryButtonClick(){
        String numName = "";

        DataRequest req = new DataRequest();
        req.add("numName",numName);

        DataResponse res = HttpRequestUtil.request("/api/studentFamily/getStudentFamilyList1",req);
        if(res != null && res.getCode()== 0) {
            studentFamilyList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();
    }


    /**
     *  添加新学生， 清空输入信息， 输入相关信息，点击保存即可添加新的学生
     //     */


    /**
     * 点击删除按钮 删除当前编辑的学生的数据
     */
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
        Integer studentFamilyId = CommonMethod.getInteger(form,"studentFamilyId");
        DataRequest req = new DataRequest();
        req.add("studentFamilyId", studentFamilyId);
        DataResponse res = HttpRequestUtil.request("/api/studentFamily/studentFamilyDelete",req);
        if(res.getCode() == 0) {
            MessageDialog.showDialog("删除成功！");
            onQueryButtonClick();
        }
        else {
            MessageDialog.showDialog(res.getMsg());
        }
    }


}
