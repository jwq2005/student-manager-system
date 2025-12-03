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
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SocialPracticeController extends ToolController{
    @FXML
    private TableView<Map> dataTableView;  //社会实践信息表
    @FXML
    private TableColumn<Map,String> studentNumColumn;   //学生信息表 编号列
    @FXML
    private TableColumn<Map,String> studentNameColumn; //学生信息表 名称列
    @FXML
    private TableColumn<Map,String> nameColumn;  //社会实践信息表 实践名称列
    @FXML
    private TableColumn<Map,String> numColumn; //社会实践信息表 实践编号列
    @FXML
    private TableColumn<Map,String> categoryColumn; //社会实践信息表 社会实践类型列
    @FXML
    private TableColumn<Map,String> timeColumn; //社会实践信息表 时间列
    @FXML
    private TableColumn<Map,String> placeColumn; //社会实践信息表 地点列
    @FXML
    private TableColumn<Map, Button> editColumn;



    @FXML
    private ComboBox<OptionItem> studentComboBox;
    private List<OptionItem> studentList;


    @FXML
    private TextField numNameTextField;  //查询 姓名学号输入域


    private SocialPracticeEditController socialPracticeEditController = null;
    private Stage stage = null;


    private Integer socialPracticeId = null;  //当前编辑修改的学生的主键

    private ArrayList<Map> socialPracticeList = new ArrayList();  // 学生信息列表数据
    private List<OptionItem> categoryList;   //类别选择列表数据
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表


    public List<OptionItem> getStudentList() {
        return studentList;
    }
    public List<OptionItem> getCategoryList() {
        return categoryList;
    }

    /**
     * 将社会实践数据集合设置到面板上显示
     */
    private void setTableViewData() {
        observableList.clear();
        Map map;
        Button editButton;
        for (int j = 0; j < socialPracticeList.size(); j++) {
            map = socialPracticeList.get(j);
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
        Map data = socialPracticeList.get(j);
        initDialog();
        socialPracticeEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();

    }
    private void initDialog() {
        if(stage!= null)
            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("social-practice-edit-dialog.fxml"));
            scene = new Scene(fxmlLoader.load(), 460, 340);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("社会实践信息修改对话框！");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            socialPracticeEditController = (SocialPracticeEditController) fxmlLoader.getController();
            socialPracticeEditController.setSocialPracticeController(this);
            socialPracticeEditController.init();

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
            MessageDialog.showDialog("没有实践编号不能添加保存！");
            return;
        }
        DataRequest req =new DataRequest();
        req.add("studentId",studentId);
        req.add("socialPracticeId",CommonMethod.getInteger(data,"socialPracticeId"));
        req.add("num",CommonMethod.getString(data,"num"));
        req.add("name",CommonMethod.getString(data,"name"));
        req.add("category",CommonMethod.getString(data,"category"));
        req.add("time",CommonMethod.getString(data,"time"));
        req.add("place",CommonMethod.getString(data,"place"));
        res = HttpRequestUtil.request("/api/socialPractice/socialPracticeEditSave",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            socialPracticeId = CommonMethod.getIntegerFromObject(res.getData());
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
        socialPracticeEditController.showDialog(null);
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
        socialPracticeEditController.showDialog(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();
    }

    /**
     * 页面加载对象创建完成初始化方法，页面中控件属性的设置，初始数据显示等初始操作都在这里完成，其他代码都事件处理方法里
     */

    @FXML
    public void initialize() {

        studentNumColumn.setCellValueFactory(new MapValueFactory("studentNum"));  //设置列值工程属性
        studentNameColumn.setCellValueFactory(new MapValueFactory<>("studentName"));

        nameColumn.setCellValueFactory(new MapValueFactory<>("name"));
        numColumn.setCellValueFactory(new MapValueFactory<>("num"));

        categoryColumn.setCellValueFactory(new MapValueFactory<>("categoryName"));
        timeColumn.setCellValueFactory(new MapValueFactory<>("time"));
        placeColumn.setCellValueFactory(new MapValueFactory<>("place"));
        editColumn.setCellValueFactory(new MapValueFactory<>("edit"));
        DataRequest req =new DataRequest();
        studentList = HttpRequestUtil.requestOptionItemList("/api/socialPractice/getStudentItemOptionList",req);
        OptionItem item = new OptionItem(null,"0","请选择");
        studentComboBox.getItems().addAll(item);
        studentComboBox.getItems().addAll(studentList);

        onQueryButtonClick();
    }




    /**
     * 点击查询按钮，从从后台根据输入的串，查询匹配的学生在学生列表中显示
     */
    @FXML
    protected void onQueryButtonClick(){
        Integer studentId = 0;
        String numName = numNameTextField.getText();
        OptionItem op;
        op = studentComboBox.getSelectionModel().getSelectedItem();
        if(op != null)
            studentId = Integer.parseInt(op.getValue());

        DataRequest req = new DataRequest();
        req.add("numName",numName);
        req.add("studentId",studentId);

        DataResponse res = HttpRequestUtil.request("/api/socialPractice/getSocialPracticeList",req);
        if(res != null && res.getCode()== 0) {
            socialPracticeList = (ArrayList<Map>)res.getData();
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
        Integer socialPracticeId = CommonMethod.getInteger(form,"socialPracticeId");
        DataRequest req = new DataRequest();
        req.add("socialPracticeId", socialPracticeId);
        DataResponse res = HttpRequestUtil.request("/api/socialPractice/socialPracticeDelete",req);
        if(res.getCode() == 0) {
            MessageDialog.showDialog("删除成功！");
            onQueryButtonClick();
        }
        else {
            MessageDialog.showDialog(res.getMsg());
        }
    }


    /**
     * 导出学生信息表的示例 重写ToolController 中的doExport 这里给出了一个导出学生基本信息到Excl表的示例， 后台生成Excl文件数据，传回前台，前台将文件保存到本地
     */

}