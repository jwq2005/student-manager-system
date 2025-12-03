package com.teach.javafx.controller;

import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.controller.base.ToolController;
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

public class HonorController extends ToolController {
    @FXML
    private TableView<Map> dataTableView;
    @FXML
    private TableColumn<Map, String> studentNumColumn;
    @FXML
    private TableColumn<Map, String> studentNameColumn;
    @FXML
    private TableColumn<Map, String> nameColumn;
    @FXML
    private TableColumn<Map, String> numColumn;
    @FXML
    private TableColumn<Map, String> categoryColumn;
    @FXML
    private TableColumn<Map, String> timeColumn;
    @FXML
    private TableColumn<Map, String> unitColumn;
    @FXML
    private TableColumn<Map, String> gradeColumn;
    @FXML
    private TableColumn<Map, Button> editColumn;
    @FXML
    private ComboBox<OptionItem> studentComboBox;
    private List<OptionItem> studentList;
    @FXML
    private TextField numNameTextField;
    private HonorEditController honorEditController = null;
    private Stage stage = null;
    private Integer honorId = null;
    private ArrayList<Map> honorList = new ArrayList();
    private List<OptionItem> categoryList;
    private List<OptionItem> gradeList;

    private ObservableList<Map> observableList = FXCollections.observableArrayList();


    public List<OptionItem> getStudentList() {
        return studentList;
    }

    public List<OptionItem> getCategoryList() {
        return categoryList;
    }
    public List<OptionItem> getGradeList() {
        return gradeList;
    }

    private void setTableViewData() {
        observableList.clear();
        Map map;
        Button editButton;
        for (int j = 0; j < honorList.size(); j++) {
            map = honorList.get(j);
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
        Map data = honorList.get(j);
        initDialog();
        honorEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();

    }

    private void initDialog() {
        if(stage!= null)
            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("honor-edit-dialog.fxml"));
            scene = new Scene(fxmlLoader.load(), 460, 200);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("荣誉信息修改对话框！");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            honorEditController = (HonorEditController) fxmlLoader.getController();
            honorEditController.setHonorController(this);
            honorEditController.init();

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
        Integer studentId = CommonMethod.getInteger(data,"studentId");
        if(studentId == null) {
            MessageDialog.showDialog("没有选中学生不能添加保存！");
            return;
        }
        String num = CommonMethod.getString(data,"num");
        if(num == null) {
            MessageDialog.showDialog("没有荣誉编号不能添加保存！");
            return;
        }
        DataRequest req =new DataRequest();
        req.add("studentId",studentId);
        req.add("honorId",CommonMethod.getInteger(data,"honorId"));
        req.add("num",CommonMethod.getString(data,"num"));
        req.add("name",CommonMethod.getString(data,"name"));
        req.add("category",CommonMethod.getString(data,"category"));
        req.add("time",CommonMethod.getString(data,"time"));
        req.add("unit",CommonMethod.getString(data,"unit"));
        req.add("grade",CommonMethod.getString(data,"grade"));
        res = HttpRequestUtil.request("/api/honor/honorEditSave",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            honorId = CommonMethod.getIntegerFromObject(res.getData());
            MessageDialog.showDialog("提交成功！");
            onQueryButtonClick();
        }
        else if (res != null) {
            MessageDialog.showDialog(res.getMsg());
        }
    }

    @FXML
    private void onAddButtonClick() {
        this.initDialog();
        this.honorEditController.showDialog(null);
        MainApplication.setCanClose(false);
        this.stage.showAndWait();
    }

    @FXML
    private void onEditButtonClick() {
        Map data = dataTableView.getSelectionModel().getSelectedItem();
        if (data == null) {
            MessageDialog.showDialog("没有选中，不能修改！");
            return;
        }
        initDialog();
        honorEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();

    }

    @FXML
    public void initialize() {
        studentNumColumn.setCellValueFactory(new MapValueFactory("studentNum"));
        studentNameColumn.setCellValueFactory(new MapValueFactory("studentName"));
        nameColumn.setCellValueFactory(new MapValueFactory("name"));
        numColumn.setCellValueFactory(new MapValueFactory("num"));
        categoryColumn.setCellValueFactory(new MapValueFactory("categoryName"));
        timeColumn.setCellValueFactory(new MapValueFactory("time"));
        unitColumn.setCellValueFactory(new MapValueFactory("unit"));
        gradeColumn.setCellValueFactory(new MapValueFactory("gradeName"));
        editColumn.setCellValueFactory(new MapValueFactory("edit"));
        DataRequest req = new DataRequest();
        studentList = HttpRequestUtil.requestOptionItemList("/api/honor/getStudentItemOptionList", req);
        OptionItem item = new OptionItem(null, "0", "请选择");
        studentComboBox.getItems().addAll(item);
        studentComboBox.getItems().addAll(studentList);
        onQueryButtonClick();
    }

    @FXML
    protected void onQueryButtonClick() {
        Integer studentId = 0;
        String numName = this.numNameTextField.getText();
        OptionItem op = studentComboBox.getSelectionModel().getSelectedItem();
        if (op != null) {
            studentId = Integer.parseInt(op.getValue());
        }

        DataRequest req = new DataRequest();
        req.add("numName", numName);
        req.add("studentId", studentId);
        DataResponse res = HttpRequestUtil.request("/api/honor/getHonorList", req);
        if (res != null && res.getCode() == 0) {
            honorList = (ArrayList)res.getData();
        }
        setTableViewData();
    }

    @FXML
    protected void onDeleteButtonClick() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) {
            MessageDialog.showDialog("没有选择，不能删除");
            return;
        }
        int ret = MessageDialog.choiceDialog("确认要删除吗?");
        if(ret != MessageDialog.CHOICE_YES) {
            return;
        }
        Integer honorId = CommonMethod.getInteger(form,"honorId");
        DataRequest req = new DataRequest();
        req.add("honorId", honorId);
        DataResponse res = HttpRequestUtil.request("/api/honor/honorDelete",req);
        if(res.getCode() == 0) {
            MessageDialog.showDialog("删除成功！");
            onQueryButtonClick();
        }
        else {
            MessageDialog.showDialog(res.getMsg());
        }
    }
}