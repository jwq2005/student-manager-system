package com.teach.javafx.controller;

import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.LocalDateStringConverter;
import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;
import com.teach.javafx.controller.base.MessageDialog;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PreschoolController extends ToolController {
    @FXML
    private TableView<Map> dataTableView;  //学生信息表
    @FXML
    private TableColumn<Map, String> numColumn;   //学生信息表 编号列
    @FXML
    private TableColumn<Map, String> nameColumn; //学生信息表 名称列
    @FXML
    private TableColumn<Map, String> provinceColumn;
    @FXML
    private TableColumn<Map, String> entranceExamColumn; //学生信息表 高考成绩列
    @FXML
    private TableColumn<Map, String> rankColumn; //学生信息表 排名列
    @FXML
    private TableColumn<Map, String> primColumn; //学生信息表 中学
    @FXML
    private TableColumn<Map, String> juniorColumn; //学生信息表 初中
    @FXML
    private TableColumn<Map, String> seniorColumn; //学生信息表 高中
    @FXML
    private TableColumn<Map, String> phoneColumn; //学生信息表 电话列

    @FXML
    private TableColumn<Map, String> addressColumn;//学生信息表 地址列


    @FXML
    private TextField numField; //学生信息  学号输入域
    @FXML
    private TextField nameField;  //学生信息  名称输入域
    @FXML
    private TextField provinceField; //学生信息  院系输入域
    @FXML
    private TextField entranceExamField; //学生信息  专业输入域
    @FXML
    private TextField rankField; //学生信息  班级输入域
    @FXML
    private TextField primField;

    @FXML
    private TextField juniorField; //学生信息  证件号码输入域

    @FXML
    private TextField seniorField;  //学生信息  邮箱输入域
    @FXML
    private TextField phoneField;   //学生信息  电话输入域
    @FXML
    private TextField addressField;  //学生信息  地址输入域
    @FXML
    private TextField numNameTextField;
    @FXML
    private ComboBox<OptionItem> studentComboBox;

    private Stage stage = null;
    private Integer preschoolId = null;  //当前编辑修改的学生的主键

    private ArrayList<Map> preschoolList = new ArrayList();  // 学生信息列表数据

    public ArrayList<Map> getPreschoolList() {
        return preschoolList;
    }

    private ObservableList<Map> observableList = FXCollections.observableArrayList();  // TableView渲染列表

    private List<OptionItem> studentList;

    public List<OptionItem> getStudentList() {
        return studentList;
    }


    private void setTableViewData() {
        observableList.clear();
        for (int j = 0; j < preschoolList.size(); j++) {
            observableList.addAll(FXCollections.observableArrayList(preschoolList.get(j)));
        }
        dataTableView.setItems(observableList);
    }
    public void onTableRowSelect(ListChangeListener.Change<? extends Integer> change){
        changePreschoolInfo();
    }

/*
    @FXML
    public void initialize() {
        DataResponse res;
        DataRequest req = new DataRequest();
        req.add("numName", "");
        res = HttpRequestUtil.request("/api/preschool/getPreschoolList", req); //从后台获取所有学生信息列表集合
        if (res != null && res.getCode() == 0) {
            preschoolList = (ArrayList<Map>) res.getData();
        }
        numColumn.setCellValueFactory(new MapValueFactory("num"));  //设置列值工程属性
        nameColumn.setCellValueFactory(new MapValueFactory<>("name"));
        provinceColumn.setCellValueFactory(new MapValueFactory<>("province"));
        entranceExamColumn.setCellValueFactory(new MapValueFactory<>("entranceExam"));
        rankColumn.setCellValueFactory(new MapValueFactory<>("rank"));
        primColumn.setCellValueFactory(new MapValueFactory<>("prim"));
        juniorColumn.setCellValueFactory(new MapValueFactory<>("junior"));
        seniorColumn.setCellValueFactory(new MapValueFactory<>("senior"));
        phoneColumn.setCellValueFactory(new MapValueFactory<>("phone"));
        addressColumn.setCellValueFactory(new MapValueFactory<>("address"));
        TableView.TableViewSelectionModel<Map> tsm = dataTableView.getSelectionModel();
        ObservableList<Integer> list = tsm.getSelectedIndices();
        list.addListener(this::onTableRowSelect);
        setTableViewData();

    }*/
@FXML
public void initialize() {
    numColumn.setCellValueFactory(new MapValueFactory("num"));  //设置列值工程属性
    nameColumn.setCellValueFactory(new MapValueFactory<>("name"));
    provinceColumn.setCellValueFactory(new MapValueFactory<>("province"));
    entranceExamColumn.setCellValueFactory(new MapValueFactory<>("entranceExam"));
    rankColumn.setCellValueFactory(new MapValueFactory<>("rank"));
    primColumn.setCellValueFactory(new MapValueFactory<>("prim"));
    juniorColumn.setCellValueFactory(new MapValueFactory<>("junior"));
    seniorColumn.setCellValueFactory(new MapValueFactory<>("senior"));
    phoneColumn.setCellValueFactory(new MapValueFactory<>("phone"));
    addressColumn.setCellValueFactory(new MapValueFactory<>("address"));
    TableView.TableViewSelectionModel<Map> tsm = dataTableView.getSelectionModel();
    ObservableList<Integer> list = tsm.getSelectedIndices();
    list.addListener(this::onTableRowSelect);
    DataRequest req =new DataRequest();
    studentList = HttpRequestUtil.requestOptionItemList("/api/preschool/getStudentItemOptionList",req); //从后台获取所有学生信息列表集合

    OptionItem item = new OptionItem(null,"0","请选择");
    studentComboBox.getItems().addAll(item);
    studentComboBox.getItems().addAll(studentList);
    //dataTableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
    onQueryButtonClick();
}


    public void clearPanel() {
        preschoolId = null;
        numField.setText("");
        nameField.setText("");
        provinceField.setText("");
        entranceExamField.setText("");
        rankField.setText("");
        primField.setText("");
        juniorField.setText("");
        phoneField.setText("");
        addressField.setText("");
        seniorField.setText("");

    }

    protected void changePreschoolInfo() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) {
            clearPanel();
            return;
        }
        preschoolId = CommonMethod.getInteger(form, "preschoolId");
        DataRequest req = new DataRequest();
        req.add("preschoolId", preschoolId);
        DataResponse res = HttpRequestUtil.request("/api/preschool/getPreschoolInfo", req);
        if (res.getCode() != 0) {
            MessageDialog.showDialog(res.getMsg());
            return;
        }
        form = (Map) res.getData();
        numField.setText(CommonMethod.getString(form, "num"));
        nameField.setText(CommonMethod.getString(form, "name"));
        provinceField.setText(CommonMethod.getString(form, "province"));
        entranceExamField.setText(CommonMethod.getString(form, "entranceExam"));
        rankField.setText(CommonMethod.getString(form, "rank"));
        // gradeField.setText(CommonMethod.getString(form, "grade"));
        primField.setText(CommonMethod.getString(form, "prim"));
        juniorField.setText(CommonMethod.getString(form, "junior"));
        phoneField.setText(CommonMethod.getString(form, "phone"));
        addressField.setText(CommonMethod.getString(form, "address"));
        seniorField.setText(CommonMethod.getString(form, "senior"));

    }


    /*
    protected void changeStudentInfo() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if(form == null) {
            clearPanel();
            return;
        }
        preschoolId = CommonMethod.getInteger(form," preschool");
        DataRequest req = new DataRequest();
        req.add(" preschoolId", preschoolId);
        DataResponse res = HttpRequestUtil.request("/api/ preschool/getPreschoolInfo",req);
        if(res.getCode() != 0){
            MessageDialog.showDialog(res.getMsg());
            return;
        }
        form = (Map)res.getData();
        numField.setText(CommonMethod.getString(form, "num"));
        nameField.setText(CommonMethod.getString(form, "name"));
        primField.setText(CommonMethod.getString(form, "prim"));
        juniorField.setText(CommonMethod.getString(form, "junior"));
        seniorField.setText(CommonMethod.getString(form, "senior"));
        // gradeField.setText(CommonMethod.getString(form, "grade"));
        provinceField.setText(CommonMethod.getString(form, "province"));

      entranceExamField.setText(CommonMethod.getString(form, "entranceExam"));
        phoneField.setText(CommonMethod.getString(form, "phone"));
        addressField.setText(CommonMethod.getString(form, "address"));
        rankField.setText(CommonMethod.getString(form, "rank"));

    }

*//*
@FXML
    protected void onQueryButtonClick() {
        String numName = numNameTextField.getText();
        DataRequest req = new DataRequest();
        req.add("numName", numName);
        DataResponse res = HttpRequestUtil.request("/api/Preschool/getPreschoolList", req);
        if (res != null && res.getCode() == 0)
            preschoolList = (ArrayList<Map>) res.getData();
            setTableViewData();
        }
    }
*/
   @FXML
    private void onQueryButtonClick(){
       Integer studentId = 0;
       OptionItem op;
       op = studentComboBox.getSelectionModel().getSelectedItem();
       if(op != null)
           studentId = Integer.parseInt(op.getValue());
        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("studentId",studentId);

        res = HttpRequestUtil.request("/api/preschool/getPreschoolList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            preschoolList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();
    }


    @FXML
    protected void onAddButtonClick() {
        clearPanel();
    }




    @FXML
    protected void onDeleteButtonClick() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) {
            MessageDialog.showDialog("没有选择，不能删除");
            return;
        }
        int ret = MessageDialog.choiceDialog("确认要删除吗?");
        if (ret != MessageDialog.CHOICE_YES) {
            return;
        }
        Integer preschoolId = CommonMethod.getInteger(form, "preschoolId");
        DataRequest req = new DataRequest();
        req.add("preschool", preschoolId);
        DataResponse res = HttpRequestUtil.request("/api/preschool/preschoolDelete", req);
        if (res.getCode() == 0) {
            MessageDialog.showDialog("删除成功！");
            onQueryButtonClick();
        } else {
            MessageDialog.showDialog(res.getMsg());
        }
    }

    @FXML
    protected void onSaveButtonClick() {
        if (numField.getText().equals("")) {
            MessageDialog.showDialog("学号为空，不能修改");
            return;
        }
        Map form = new HashMap();
//        form.put("num", numField.getText());
//        form.put("name", nameField.getText());
//        form.put("province", provinceField.getText());
//        form.put("entranceExam", entranceExamField.getText());
//        form.put("rank", rankField.getText());
//
//        form.put("prim", primField.getText());
//        form.put("junior", juniorField.getText());
//        form.put("senior", seniorField.getText());
//        form.put("phone", phoneField.getText());
//        form.put("address", addressField.getText());

        DataRequest req = new DataRequest();
        req.add("preschoolId", preschoolId);
        //req.add("form", form);
        req.add("num", numField.getText());
        req.add("name", nameField.getText());
        req.add("province", provinceField.getText());
        req.add("entranceExam", entranceExamField.getText());
        req.add("rank", rankField.getText());

        req.add("prim", primField.getText());
        req.add("junior", juniorField.getText());
        req.add("senior", seniorField.getText());

        DataResponse res = HttpRequestUtil.request("/api/preschool/preschoolSave", req);
        if (res.getCode() == 0) {
            preschoolId = CommonMethod.getIntegerFromObject(res.getData());
            MessageDialog.showDialog("提交成功！");
            onQueryButtonClick();
        } else {
            MessageDialog.showDialog(res.getMsg());
        }
    }


    public void doNew() {
        clearPanel();
    }

    public void doSave() {
        onSaveButtonClick();
    }

    public void doDelete() {
        onDeleteButtonClick();
    }
}

  /*  public void doExport(){
        String numName = numNameTextField.getText();
        DataRequest req = new DataRequest();
        req.add("numName",numName);
        byte[] bytes = HttpRequestUtil.requestByteData("/api/student/getStudentListExcl", req);
        if (bytes != null) {
            try {
                FileChooser fileDialog = new FileChooser();
                fileDialog.setTitle("前选择保存的文件");
                fileDialog.setInitialDirectory(new File("C:/"));
                fileDialog.getExtensionFilters().addAll(
                        new FileChooser.ExtensionFilter("XLSX 文件", "*.xlsx"));
                File file = fileDialog.showSaveDialog(null);
                if(file != null) {
                    FileOutputStream out = new FileOutputStream(file);
                    out.write(bytes);
                    out.close();
                }
            }catch(Exception e){
                e.printStackTrace();
            }
        }

    }
    @FXML
    protected void onImportButtonClick() {
        FileChooser fileDialog = new FileChooser();
        fileDialog.setTitle("前选择学生数据表");
        fileDialog.setInitialDirectory(new File("D:/"));
        fileDialog.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("XLSX 文件", "*.xlsx"));
        File file = fileDialog.showOpenDialog(null);
        String paras = "";
        DataResponse res =HttpRequestUtil.importData("/api/term/importStudentData",file.getPath(),paras);
        if(res.getCode() == 0) {
            MessageDialog.showDialog("上传成功！");
        }
        else {
            MessageDialog.showDialog(res.getMsg());
        }
    }

}
*/