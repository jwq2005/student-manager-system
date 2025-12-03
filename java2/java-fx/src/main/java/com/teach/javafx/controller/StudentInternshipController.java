package com.teach.javafx.controller;

import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.MapValueFactory;
import javafx.stage.Stage;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class StudentInternshipController extends ToolController {
    @FXML
    private TableView<Map> dataTableView;  //社会实践信息表
//    @FXML
//    private TableColumn<Map,String> studentNumColumn;   //学生信息表 编号列
//    @FXML
//    private TableColumn<Map,String> studentNameColumn; //学生信息表 名称列
    @FXML
    private TableColumn<Map,String> numColumn;  //社会实践信息表 实践名称列
    @FXML
    private TableColumn<Map,String> nameColumn;  //社会实践信息表 实践名称列
    @FXML
    private TableColumn<Map,String> unitColumn; //社会实践信息表 实践编号列
    @FXML
    private TableColumn<Map,String> positionColumn; //社会实践信息表 社会实践类型列
    @FXML
    private TableColumn<Map,String> time1Column; //社会实践信息表 时间列
    @FXML
    private TableColumn<Map,String> endTimeColumn;
    @FXML
    private TableColumn<Map,String> placeColumn; //社会实践信息表 地点列
    @FXML
    private TableColumn<Map,String> assessmentColumn; //社会实践信息表 地点列
//    @FXML
//    private TableColumn<Map, Button> editColumn;
//
//    @FXML
//    private ComboBox<OptionItem> studentComboBox;
    private List<OptionItem> studentList;


    @FXML
    private TextField numUnitTextField;

    private InternshipEditController internshipEditController = null;
    private Stage stage = null;


    private Integer internshipId = null;  //当前编辑修改的学生的主键

    private ArrayList<Map> internshipList = new ArrayList();  // 学生信息列表数据
    private List<OptionItem> positionList;   //类别选择列表数据
    private List<OptionItem> assessmentList;   //类别选择列表数据

    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表

    public List<OptionItem> getStudentList() {
        return studentList;
    }
    public List<OptionItem> getPositionList() {
        return positionList;
    }
    public List<OptionItem> getAssessmentList() {
        return assessmentList;
    }


    private void setTableViewData() {
        observableList.clear();
        Map map;
//        Button editButton;
        for (int j = 0; j < internshipList.size(); j++) {
            map = internshipList.get(j);
//            editButton = new Button("编辑");
//            editButton.setId("edit"+j);
//            editButton.setOnAction(e->{
//                editItem(((Button)e.getSource()).getId());
//            });
//            map.put("edit",editButton);
            observableList.addAll(FXCollections.observableArrayList(map));
        }
        dataTableView.setItems(observableList);
    }
//    public void editItem(String name){
//        if(name == null)
//            return;
//        int j = Integer.parseInt(name.substring(4,name.length()));
//        Map data = internshipList.get(j);
//        initDialog();
//        internshipEditController.showDialog(data);
//        MainApplication.setCanClose(false);
//        stage.showAndWait();
//
//    }
//    private void initDialog() {
//        if(stage!= null)
//            return;
//        FXMLLoader fxmlLoader ;
//        Scene scene = null;
//        try {
//            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("internship-edit-dialog.fxml"));
//            scene = new Scene(fxmlLoader.load(), 460, 200);
//            stage = new Stage();
//            stage.initOwner(MainApplication.getMainStage());
//            stage.initModality(Modality.NONE);
//            stage.setAlwaysOnTop(true);
//            stage.setScene(scene);
//            stage.setTitle("社会实践信息修改对话框！");
//            stage.setOnCloseRequest(event ->{
//                MainApplication.setCanClose(true);
//            });
//            internshipEditController = (InternshipEditController) fxmlLoader.getController();
//            internshipEditController.setInternshipController(this);
//            internshipEditController.init();
//
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }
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
        Integer num = CommonMethod.getInteger(data,"num");
        if(num == null) {
            MessageDialog.showDialog("没有实习编号不能添加保存！");
            return;
        }
        String unit = CommonMethod.getString(data,"unit");
        if(unit.isEmpty()) {
            MessageDialog.showDialog("没有实习单位不能添加保存！");
            return;
        }
        try {
            Date date1 = CommonMethod.getStringD(data, "time1");
            Date date2 = CommonMethod.getStringD(data, "endTime");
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
        req.add("studentId",studentId);
        req.add("internshipId",CommonMethod.getInteger(data,"internshipId"));
        req.add("num",CommonMethod.getString(data,"num"));
        req.add("name",CommonMethod.getString(data,"name"));
        req.add("unit",CommonMethod.getString(data,"unit"));
        req.add("position",CommonMethod.getString(data,"position"));
        req.add("time1",CommonMethod.getString(data,"time1"));
        req.add("endTime",CommonMethod.getString(data,"endTime"));
        req.add("place",CommonMethod.getString(data,"place"));
        req.add("assessment",CommonMethod.getString(data,"assessment"));
        res = HttpRequestUtil.request("/api/internship/internshipEditSave",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            internshipId = CommonMethod.getIntegerFromObject(res.getData());
            MessageDialog.showDialog("提交成功！");
            onQueryButtonClick();
        }
        else if (res != null) {
            MessageDialog.showDialog(res.getMsg());
        }
    }
//    @FXML
//    private void onAddButtonClick() {
//        initDialog();
//        internshipEditController.showDialog(null);
//        MainApplication.setCanClose(false);
//        stage.showAndWait();
//
//    }
//    @FXML
//    private void onEditButtonClick() {
////        dataTableView.getSelectionModel().getSelectedItems();
//        Map data = dataTableView.getSelectionModel().getSelectedItem();
//        if(data == null) {
//            MessageDialog.showDialog("没有选中，不能修改！");
//            return;
//        }
//        initDialog();
//        internshipEditController.showDialog(data);
//        MainApplication.setCanClose(false);
//        stage.showAndWait();
//    }
    @FXML
    public void initialize() {

//        studentNumColumn.setCellValueFactory(new MapValueFactory("studentNum"));  //设置列值工程属性
//        studentNameColumn.setCellValueFactory(new MapValueFactory<>("studentName"));

        numColumn.setCellValueFactory(new MapValueFactory<>("num"));
        nameColumn.setCellValueFactory(new MapValueFactory<>("name"));
        unitColumn.setCellValueFactory(new MapValueFactory<>("unit"));


        positionColumn.setCellValueFactory(new MapValueFactory<>("positionName"));
        time1Column.setCellValueFactory(new MapValueFactory<>("time1"));
        endTimeColumn.setCellValueFactory(new MapValueFactory<>("endTime"));
        placeColumn.setCellValueFactory(new MapValueFactory<>("place"));
        assessmentColumn.setCellValueFactory(new MapValueFactory<>("assessmentName"));
//        editColumn.setCellValueFactory(new MapValueFactory<>("edit"));
        DataRequest req =new DataRequest();
        studentList = HttpRequestUtil.requestOptionItemList("/api/internship/getStudentItemOptionList",req);
        OptionItem item = new OptionItem(null,"0","请选择");
//        studentComboBox.getItems().addAll(item);
//        studentComboBox.getItems().addAll(studentList);

        onQueryButtonClick();
    }
    @FXML
    protected void onQueryButtonClick(){
        Integer userId = 0;
        String numUnit = numUnitTextField.getText();
        OptionItem op;
//        op = studentComboBox.getSelectionModel().getSelectedItem();
//        if(op != null)
//            studentId = Integer.parseInt(op.getValue());

        DataRequest req = new DataRequest();
        req.add("numUnit",numUnit);
        req.add("userId",userId);

        DataResponse res = HttpRequestUtil.request("/api/internship/getSelfInternshipList",req);
        if(res != null && res.getCode()== 0) {
            internshipList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();
    }
//    @FXML
//    protected void onDeleteButtonClick() {
//        Map form = dataTableView.getSelectionModel().getSelectedItem();
//        if(form == null) {
//            MessageDialog.showDialog("没有选择，不能删除");
//            return;
//        }
//        int ret = MessageDialog.choiceDialog("确认要删除吗?");
//        if(ret != MessageDialog.CHOICE_YES) {
//            return;
//        }
//        Integer internshipId = CommonMethod.getInteger(form,"internshipId");
//        DataRequest req = new DataRequest();
//        req.add("internshipId", internshipId);
//        DataResponse res = HttpRequestUtil.request("/api/internship/internshipDelete",req);
//        if(res.getCode() == 0) {
//            MessageDialog.showDialog("删除成功！");
//            onQueryButtonClick();
//        }
//        else {
//            MessageDialog.showDialog(res.getMsg());
//        }
//    }
}
