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

/**
 * StudentController 登录交互控制类 对应 student_panel.fxml  对应于学生管理的后台业务处理的控制器，主要获取数据和保存数据的方法不同
 *  @FXML  属性 对应fxml文件中的
 *  @FXML 方法 对应于fxml文件中的 on***Click的属性
 */
public class StudentController extends ToolController {
    @FXML
    private TableView<Map> dataTableView;  //学生信息表
    @FXML
    private TableColumn<Map,String> numColumn;   //学生信息表 编号列
    @FXML
    private TableColumn<Map,String> nameColumn; //学生信息表 名称列
    @FXML
    private TableColumn<Map,String> deptColumn;  //学生信息表 院系列
    @FXML
    private TableColumn<Map,String> majorColumn; //学生信息表 专业列
    @FXML
    private TableColumn<Map,String> classNameColumn; //学生信息表 班级列
    @FXML
    private TableColumn<Map,String> cardColumn; //学生信息表 证件号码列
    @FXML
    private TableColumn<Map,String> genderColumn; //学生信息表 性别列
    @FXML
    private TableColumn<Map,String> birthdayColumn; //学生信息表 出生日期列
    @FXML
    private TableColumn<Map,String> emailColumn; //学生信息表 邮箱列
    @FXML
    private TableColumn<Map,String> phoneColumn; //学生信息表 电话列
    @FXML
    private TableColumn<Map,String> addressColumn;//学生信息表 地址列
    @FXML
    private TableColumn<Map,String> gradeColumn; //学生信息表 班级列
    @FXML
    private TableColumn<Map, Button> editColumn;
    @FXML
    private TableColumn<Map, Button> nationColumn;
    @FXML
    private TableColumn<Map, Button> ethnicGroupColumn;
    @FXML
    private TableColumn<Map, Button> nativePlaceColumn;
    @FXML
    private TableColumn<Map, Button> politicalProfileColumn;
    @FXML
    private TableColumn<Map, Button> maritalStatusColumn;
    @FXML
    private TableColumn<Map, Button> readingStatusColumn;

    @FXML
    private TextField numField; //学生信息  学号输入域
    @FXML
    private TextField nameField;  //学生信息  名称输入域
    @FXML
    private TextField deptField; //学生信息  院系输入域
    @FXML
    private TextField majorField; //学生信息  专业输入域
    @FXML
    private TextField classNameField; //学生信息  班级输入域
   // @FXML
    //private TextField gradeField;
   @FXML
   private ComboBox<OptionItem> gradeComboBox;
    @FXML
    private TextField cardField; //学生信息  证件号码输入域
    @FXML
    private ComboBox<OptionItem> genderComboBox;  //学生信息  性别输入域
    @FXML
    private DatePicker birthdayPick;  //学生信息  出生日期选择域
    @FXML
    private TextField emailField;  //学生信息  邮箱输入域
    @FXML
    private TextField phoneField;   //学生信息  电话输入域
    @FXML
    private TextField addressField;  //学生信息  地址输入域
    @FXML
    private TextField nationField;
    @FXML
    private TextField ethnicGroupField;
    @FXML
    private TextField nativePlaceField;
    @FXML
    private TextField numNameTextField;  //查询 姓名学号输入域
    @FXML
    private ComboBox<OptionItem> politicalProfileComboBox;
    @FXML
    private ComboBox<OptionItem> maritalStatusComboBox;
    @FXML
    private ComboBox<OptionItem> readingStatusComboBox;


    private AdminFamilyTableController adminFamilyTableController = null;
    private Stage stage = null;
    private Integer studentId = null;  //当前编辑修改的学生的主键
    private GenderStatisticsController genderStatisticsController= null;
    private ArrayList<Map> numList = new ArrayList();  // 学生信息列表数据
    public ArrayList<Map> getNumList() {
        return numList;
    }

    private ArrayList<Map> studentList = new ArrayList();  // 学生信息列表数据
    public ArrayList<Map> getStudentList() {
        return studentList;
    }
    private ArrayList<Map> studentFamilyList = new ArrayList();  // 学生信息列表数据
    public ArrayList<Map> getStudentFamilyList() {
        return studentFamilyList;
    }
    private List<OptionItem> genderList;   //性别选择列表数据
    private List<OptionItem> gradeList;
    private List<OptionItem> politicalProfileList;
    private List<OptionItem> maritalStatusList;
    private List<OptionItem> readingStatusList;
    private ObservableList<Map> observableList= FXCollections.observableArrayList();  // TableView渲染列表


    /**
     * 页面加载对象创建完成初始化方法，页面中控件属性的设置，初始数据显示等初始操作都在这里完成，其他代码都事件处理方法里
     */
    private void setTableViewData() {
        observableList.clear();
        Map map;
        Button editButton;
        for (int j = 0; j < studentList.size(); j++) {
            map = studentList.get(j);
            editButton = new Button("查看");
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
        Map data = studentList.get(j);
        initDialog();
//        adminFamilyTableController.showDialog(data);
        adminFamilyTableController.initialize(data);
        MainApplication.setCanClose(false);
        stage.showAndWait();

    }
    private void initDialog() {
//        if(stage!= null)
//            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("admin-family-table-panel.fxml"));
            scene = new Scene(fxmlLoader.load(), 1000, 800);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("学生家庭信息！");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            adminFamilyTableController = (AdminFamilyTableController) fxmlLoader.getController();
            adminFamilyTableController.setStudentController(this);
            //adminFamilyTableController.initialize(data);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    public void initialize() {
        DataResponse res;
        DataRequest req =new DataRequest();
        req.add("numName","");
        res = HttpRequestUtil.request("/api/student/getStudentList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            studentList = (ArrayList<Map>)res.getData();
        }
        numColumn.setCellValueFactory(new MapValueFactory("num"));  //设置列值工程属性
        nameColumn.setCellValueFactory(new MapValueFactory<>("name"));
        deptColumn.setCellValueFactory(new MapValueFactory<>("dept"));
        majorColumn.setCellValueFactory(new MapValueFactory<>("major"));
        classNameColumn.setCellValueFactory(new MapValueFactory<>("className"));
        gradeColumn.setCellValueFactory(new MapValueFactory<>("gradeName"));
        cardColumn.setCellValueFactory(new MapValueFactory<>("card"));
        genderColumn.setCellValueFactory(new MapValueFactory<>("genderName"));
        birthdayColumn.setCellValueFactory(new MapValueFactory<>("birthday"));
        emailColumn.setCellValueFactory(new MapValueFactory<>("email"));
        phoneColumn.setCellValueFactory(new MapValueFactory<>("phone"));
        addressColumn.setCellValueFactory(new MapValueFactory<>("address"));
        editColumn.setCellValueFactory(new MapValueFactory<>("edit"));
        nationColumn.setCellValueFactory(new MapValueFactory<>("nation"));
        ethnicGroupColumn.setCellValueFactory(new MapValueFactory<>("ethnicGroup"));
        nativePlaceColumn.setCellValueFactory(new MapValueFactory<>("nativePlace"));
        politicalProfileColumn.setCellValueFactory(new MapValueFactory<>("politicalProfileName"));
        maritalStatusColumn.setCellValueFactory(new MapValueFactory<>("maritalStatusName"));
        readingStatusColumn.setCellValueFactory(new MapValueFactory<>("readingStatusName"));
        dataTableView.getStyleClass().add("my-table-view");

        TableView.TableViewSelectionModel<Map> tsm = dataTableView.getSelectionModel();
        ObservableList<Integer> list = tsm.getSelectedIndices();

        list.addListener(this::onTableRowSelect);
        setTableViewData();
        genderList = HttpRequestUtil.getDictionaryOptionItemList("XBM");

        genderComboBox.getItems().addAll(genderList);

        gradeList = HttpRequestUtil.getDictionaryOptionItemList("GRA");
        gradeComboBox.getItems().addAll(gradeList);


        politicalProfileList = HttpRequestUtil.getDictionaryOptionItemList("POL");
        politicalProfileComboBox.getItems().addAll( politicalProfileList);


        maritalStatusList = HttpRequestUtil.getDictionaryOptionItemList("MAR");
        maritalStatusComboBox.getItems().addAll(maritalStatusList);


        readingStatusList = HttpRequestUtil.getDictionaryOptionItemList("REA");
        readingStatusComboBox.getItems().addAll(readingStatusList);
        birthdayPick.setConverter(new LocalDateStringConverter("yyyy-MM-dd"));
    }

    /**
     * 清除学生表单中输入信息
     */
    public void clearPanel(){
        studentId = null;
        numField.setText("");
        nameField.setText("");
        deptField.setText("");
        majorField.setText("");
        classNameField.setText("");
        gradeComboBox.getSelectionModel().select(-1);
        cardField.setText("");
        genderComboBox.getSelectionModel().select(-1);
        birthdayPick.getEditor().setText("");
        emailField.setText("");
        phoneField.setText("");
        addressField.setText("");
        nationField.setText("");
        ethnicGroupField.setText("");
        nativePlaceField.setText("");
        politicalProfileComboBox.getSelectionModel().select(-1);
        maritalStatusComboBox.getSelectionModel().select(-1);
        readingStatusComboBox.getSelectionModel().select(-1);

    }

    protected void changeStudentInfo() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if(form == null) {
            clearPanel();
            return;
        }
        studentId = CommonMethod.getInteger(form,"studentId");
        DataRequest req = new DataRequest();
        req.add("studentId",studentId);
        DataResponse res = HttpRequestUtil.request("/api/student/getStudentInfo",req);
        if(res.getCode() != 0){
            MessageDialog.showDialog(res.getMsg());
            return;
        }
        form = (Map)res.getData();
        numField.setText(CommonMethod.getString(form, "num"));
        nameField.setText(CommonMethod.getString(form, "name"));
        deptField.setText(CommonMethod.getString(form, "dept"));
        majorField.setText(CommonMethod.getString(form, "major"));
        classNameField.setText(CommonMethod.getString(form, "className"));
      // gradeField.setText(CommonMethod.getString(form, "grade"));
        cardField.setText(CommonMethod.getString(form, "card"));
        genderComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(genderList, CommonMethod.getString(form, "gender")));
        birthdayPick.getEditor().setText(CommonMethod.getString(form, "birthday"));
        emailField.setText(CommonMethod.getString(form, "email"));
        phoneField.setText(CommonMethod.getString(form, "phone"));
        addressField.setText(CommonMethod.getString(form, "address"));
         nationField.setText(CommonMethod.getString(form, "nation"));
         ethnicGroupField.setText(CommonMethod.getString(form, "ethnicGroup"));
        nativePlaceField.setText(CommonMethod.getString(form, "nativePlace"));
        gradeComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(gradeList, CommonMethod.getString(form, "grade")));
        politicalProfileComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(politicalProfileList, CommonMethod.getString(form, "politicalProfile")));
        maritalStatusComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(maritalStatusList, CommonMethod.getString(form, "maritalStatus")));
        readingStatusComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(readingStatusList, CommonMethod.getString(form, "readingStatus")));
    }
    /**
     * 点击学生列表的某一行，根据studentId ,从后台查询学生的基本信息，切换学生的编辑信息
     */

    public void onTableRowSelect(ListChangeListener.Change<? extends Integer> change){
        changeStudentInfo();
    }

    /**
     * 点击查询按钮，从从后台根据输入的串，查询匹配的学生在学生列表中显示
     */
    @FXML
    protected void onQueryButtonClick() {
        String numName = numNameTextField.getText();
        DataRequest req = new DataRequest();
        req.add("numName",numName);
        DataResponse res = HttpRequestUtil.request("/api/student/getStudentList",req);
        if(res != null && res.getCode()== 0) {
            studentList = (ArrayList<Map>)res.getData();
            setTableViewData();
        }
    }

    /**
     *  添加新学生， 清空输入信息， 输入相关信息，点击保存即可添加新的学生
     */
    @FXML
    protected void onAddButtonClick() {
        clearPanel();
    }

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
        studentId = CommonMethod.getInteger(form,"studentId");
        DataRequest req = new DataRequest();
        req.add("studentId", studentId);
        DataResponse res = HttpRequestUtil.request("/api/student/studentDelete",req);
        if(res.getCode() == 0) {
            MessageDialog.showDialog("删除成功！");
            onQueryButtonClick();
        }
        else {
            MessageDialog.showDialog(res.getMsg());
        }
    }
    /**
     * 点击保存按钮，保存当前编辑的学生信息，如果是新添加的学生，后台添加学生
     */
    @FXML
    protected void onSaveButtonClick() {
        if( numField.getText().equals("")) {
            MessageDialog.showDialog("学号为空，不能修改");
            return;
        }
        Map form = new HashMap();
        form.put("num",numField.getText());
        form.put("name",nameField.getText());
        form.put("dept",deptField.getText());
        form.put("major",majorField.getText());
        form.put("className",classNameField.getText());
        form.put("card",cardField.getText());
        if(genderComboBox.getSelectionModel() != null && genderComboBox.getSelectionModel().getSelectedItem() != null)
           form.put("gender",genderComboBox.getSelectionModel().getSelectedItem().getValue());
        if(gradeComboBox.getSelectionModel() != null && gradeComboBox.getSelectionModel().getSelectedItem() != null)
            form.put("grade",gradeComboBox.getSelectionModel().getSelectedItem().getValue());
        if(politicalProfileComboBox.getSelectionModel() != null && politicalProfileComboBox.getSelectionModel().getSelectedItem() != null)
            form.put("politicalProfile",politicalProfileComboBox.getSelectionModel().getSelectedItem().getValue());
        if(maritalStatusComboBox.getSelectionModel() != null && maritalStatusComboBox.getSelectionModel().getSelectedItem() != null)
            form.put("maritalStatus",maritalStatusComboBox.getSelectionModel().getSelectedItem().getValue());
        if(readingStatusComboBox.getSelectionModel() != null && readingStatusComboBox.getSelectionModel().getSelectedItem() != null)
            form.put("readingStatus",readingStatusComboBox.getSelectionModel().getSelectedItem().getValue());
        form.put("birthday",birthdayPick.getEditor().getText());
        form.put("email",emailField.getText());
        form.put("phone",phoneField.getText());
        form.put("address",addressField.getText());
        form.put("nation",nationField.getText());
        form.put("ethnicGroup",ethnicGroupField.getText());
        form.put("nativePlace",nativePlaceField.getText());

        DataRequest req = new DataRequest();
        req.add("studentId", studentId);
        req.add("form", form);
        DataResponse res = HttpRequestUtil.request("/api/student/studentEditSave",req);
        if(res.getCode() == 0) {
            studentId = CommonMethod.getIntegerFromObject(res.getData());
            MessageDialog.showDialog("提交成功！");
            onQueryButtonClick();
        }
        else {
            MessageDialog.showDialog(res.getMsg());
        }
    }


    /**
     * doNew() doSave() doDelete() 重写 ToolController 中的方法， 实现选择 新建，保存，删除 对学生的增，删，改操作
     */
    public void doNew(){
        clearPanel();
    }
    public void doSave(){
        onSaveButtonClick();
    }
    public void doDelete(){
        onDeleteButtonClick();
    }

    /**
     * 导出学生信息表的示例 重写ToolController 中的doExport 这里给出了一个导出学生基本信息到Excl表的示例， 后台生成Excl文件数据，传回前台，前台将文件保存到本地
     */
    public void doExport(){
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
    @FXML
    private void onGenderButtonClick() {//所有数据统计的按钮，为了不麻烦就不改名字了
        initDialog2();
        //    Map data = numList.;
        genderStatisticsController.showDialog();
        // genderStatisticsController.initialize(data);初始化是因为传map

        //  genderStatisticsController.showDialog(null);
        MainApplication.setCanClose(false);
        stage.showAndWait();
    }
    private void initDialog2() {
//        if(stage!= null)
//            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("genderStatistics-dialog.fxml"));
            scene = new Scene(fxmlLoader.load(), 400, 400);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("数据统计！");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            genderStatisticsController = ( GenderStatisticsController) fxmlLoader.getController();
            genderStatisticsController.setStudentController(this);
            genderStatisticsController.init();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
