package com.teach.javafx.controller;

import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.OptionItem;
import javafx.collections.ListChangeListener;
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;
import com.teach.javafx.request.HttpRequestUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CourseController 登录交互控制类 对应 course-panel.fxml
 *  @FXML  属性 对应fxml文件中的
 *  @FXML 方法 对应于fxml文件中的 on***Click的属性
 */
public class CourseController extends ToolController {
    @FXML
    private TableView<Map> dataTableView;
    @FXML
    private TableColumn<Map,String> courseNumColumn;
    @FXML
    private TableColumn<Map,String> courseNameColumn;
    @FXML
    private TableColumn<Map,String> openingUnitColumn;
    @FXML
    private TableColumn<Map,String> totalHoursColumn;
    @FXML
    private TableColumn<Map,String> creditColumn;
    @FXML
    private TableColumn<Map,String> coursePropertyColumn;
    @FXML
    private TableColumn<Map,Integer> courseNatureColumn;

    @FXML
    private TableColumn<Map,String> preCourseNameColumn;
    @FXML
    private TableColumn<Map,String> materialColumn;
    @FXML
    private TableColumn<Map,String> courseWareColumn;
    @FXML
    private TableColumn<Map,String> referenceColumn;

    @FXML
    private TextField courseNumField; //学生信息  学号输入域
    @FXML
    private TextField courseNameField;  //学生信息  名称输入域
    @FXML
    private TextField openingUnitField;
    @FXML
    private TextField totalHoursField; //学生信息  学号输入域
    @FXML
    private TextField creditField;  //学生信息  名称输入域
    @FXML
    private TextField coursePropertyField; //荣誉信息  编号输入域
    @FXML
    private TextField courseNatureField;
    @FXML
    private ComboBox<OptionItem> preCourseComboBox; //荣誉信息  编号输入域
    private List<OptionItem> preCourseList;
    @FXML
    private TextField materialField;
    @FXML
    private TextField courseWareField;
    @FXML
    private TextField referenceField;
    @FXML
    private TextField numNameTextField;
    private Integer courseId = null;

    private List<Map> courseList = new ArrayList();  // 学生信息列表数据
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表

    @FXML
    private void onQueryButtonClick(){
        String numName = numNameTextField.getText();
        DataRequest req =new DataRequest();
        req.add("numName",numName);
        DataResponse res = HttpRequestUtil.request("/api/course/getCourseList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            courseList = (ArrayList<Map>)res.getData();
            setTableViewData();

        }
    }

    private void setTableViewData() {
        observableList.clear();
        for (int j = 0; j < courseList.size(); j++) {
            observableList.addAll(FXCollections.observableArrayList(courseList.get(j)));
        }
        dataTableView.setItems(observableList);
    }
    @FXML
    public void initialize() {
        DataResponse res;
        DataRequest req = new DataRequest();
        preCourseList = HttpRequestUtil.requestOptionItemList("/api/course/getCourseItemOptionList",req);
        OptionItem item = new OptionItem(null,"0","请选择");
        preCourseComboBox.getItems().addAll(item);
        preCourseComboBox.getItems().addAll(preCourseList);
        req.add("numName", "");
        res = HttpRequestUtil.request("/api/course/getCourseList", req); //从后台获取所有学生信息列表集合
        if (res != null && res.getCode() == 0) {
            courseList = (ArrayList<Map>) res.getData();
        }
        courseNumColumn.setCellValueFactory(new MapValueFactory("courseNum"));  //设置列值工程属性
        courseNameColumn.setCellValueFactory(new MapValueFactory("courseName"));  //设置列值工程属性
        openingUnitColumn.setCellValueFactory(new MapValueFactory("openingUnit"));  //设置列值工程属性
        totalHoursColumn.setCellValueFactory(new MapValueFactory("totalHours"));  //设置列值工程属性
        creditColumn.setCellValueFactory(new MapValueFactory("credit"));  //设置列值工程属性
        coursePropertyColumn.setCellValueFactory(new MapValueFactory("courseProperty"));  //设置列值工程属性
        courseNatureColumn.setCellValueFactory(new MapValueFactory("courseNature"));  //设置列值工程属性
        preCourseNameColumn.setCellValueFactory(new MapValueFactory("preCourseName"));
        materialColumn.setCellValueFactory(new MapValueFactory("material"));
        courseWareColumn.setCellValueFactory(new MapValueFactory("courseWare"));
        referenceColumn.setCellValueFactory(new MapValueFactory("reference"));
        TableView.TableViewSelectionModel<Map> tsm = dataTableView.getSelectionModel();
        ObservableList<Integer> list = tsm.getSelectedIndices();
        list.addListener(this::onTableRowSelect);

        onQueryButtonClick();
    }
    public void clearPanel() {
        courseId = null;
        courseNumField.setText("");
        courseNameField.setText("");
        openingUnitField.setText("");
        totalHoursField.setText("");
        creditField.setText("");
        coursePropertyField.setText("");
        courseNatureField.setText("");
        preCourseComboBox.getSelectionModel().select(-1);
        materialField.setText("");
        courseWareField.setText("");
        referenceField.setText("");
    }
    protected void changeCourseInfo() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) {
            clearPanel();
            return;
        }
        courseId = CommonMethod.getInteger(form, "courseId");
        DataRequest req = new DataRequest();
        req.add("courseId", courseId);
        DataResponse res = HttpRequestUtil.request("/api/course/getCourseInfo", req);
        if (res.getCode() != 0) {
            MessageDialog.showDialog(res.getMsg());
            return;
        }
        form = (Map) res.getData();
        courseNumField.setText(CommonMethod.getString(form, "courseNum"));
        courseNameField.setText(CommonMethod.getString(form, "courseName"));
        openingUnitField.setText(CommonMethod.getString(form, "openingUnit"));
        totalHoursField.setText(CommonMethod.getString(form, "totalHours"));
        creditField.setText(CommonMethod.getString(form, "credit"));
        coursePropertyField.setText(CommonMethod.getString(form, "courseProperty"));
        courseNatureField.setText(CommonMethod.getString(form, "courseNature"));
        preCourseComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(preCourseList, CommonMethod.getString01(form, "preCourseId")));
        materialField.setText(CommonMethod.getString(form, "material"));
        courseWareField.setText(CommonMethod.getString(form, "courseWare"));
        referenceField.setText(CommonMethod.getString(form, "reference"));
    }
    public void onTableRowSelect(ListChangeListener.Change<? extends Integer> change) {
        changeCourseInfo();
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
        courseId = CommonMethod.getInteger(form, "courseId");
        DataRequest req = new DataRequest();
        req.add("courseId", courseId);
        DataResponse res = HttpRequestUtil.request("/api/course/courseDelete", req);
        if (res.getCode() == 0) {
            MessageDialog.showDialog("删除成功！");
            onQueryButtonClick();
        } else {
            MessageDialog.showDialog(res.getMsg());
        }
    }
    @FXML
    protected void onSaveButtonClick() {
        if (courseNumField.getText().equals("")) {
            MessageDialog.showDialog("课程编号为空，不能修改");
            return;
        }
        Map form = new HashMap();
        form.put("courseNum", courseNumField.getText());
        form.put("courseName", courseNameField.getText());
        form.put("openingUnit",openingUnitField.getText());
        form.put("totalHours", totalHoursField.getText());
        form.put("credit", creditField.getText());
        form.put("courseProperty", coursePropertyField.getText());
        form.put("courseNature", courseNatureField.getText());
        OptionItem op;
        op = preCourseComboBox.getSelectionModel().getSelectedItem();
        if(op != null) {
            form.put("preCourseId",Integer.parseInt(op.getValue()));
        }
        form.put("material", materialField.getText());
        form.put("courseWare", courseWareField.getText());
        form.put("reference", referenceField.getText());

        DataRequest req = new DataRequest();
        req.add("courseId", courseId);
        req.add("form", form);
        DataResponse res = HttpRequestUtil.request("/api/course/courseEditSave", req);
        if (res.getCode() == 0) {
            courseId = CommonMethod.getIntegerFromObject(res.getData());
            MessageDialog.showDialog("提交成功！");
            onQueryButtonClick();
        } else {
            MessageDialog.showDialog(res.getMsg());
        }
    }

    /**
     * doNew() doSave() doDelete() 重写 ToolController 中的方法， 实现选择 新建，保存，删除 对学生的增，删，改操作
     */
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
