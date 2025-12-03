package com.teach.javafx.controller;

import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.MapValueFactory;
import javafx.stage.Stage;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GenderStatisticsController {
    @FXML
    private TableView<Map> dataTableView;  //学生信息表
    @FXML
    private TableColumn<Map,String> gradeColumn;   //学生信息表 编号列
    @FXML
    private TableColumn<Map,String> maleColumn; //学生信息表 名称列
    @FXML
    private TableColumn<Map,String> femaleColumn;  //学生信息表 院系列
    @FXML
    private TableColumn<Map,String> massColumn; //学生信息表 专业列
    @FXML
    private TableColumn<Map,String> tuanColumn; //学生信息表 班级列
    @FXML
    private TableColumn<Map,String> dangColumn; //学生信息表 证件号码列
    @FXML
    private TableColumn<Map,String> singleColumn; //学生信息表 性别列
    @FXML
    private TableColumn<Map,String> marriedColumn; //学生信息表 出生日期列
    @FXML
    private TableColumn<Map,String> divorcedColumn; //学生信息表 邮箱列
    @FXML
    private TableColumn<Map,String> widowedColumn; //学生信息表 电话列

//    @FXML
//    private ComboBox<OptionItem> gradeComboBox;


    private ObservableList<Map> observableList= FXCollections.observableArrayList();// TableView渲染列表
    private StudentController studentController= null;
    private Stage stage = null;
    private ArrayList<Map> numList = new ArrayList();

    private List<OptionItem> gradeList;


//    private ArrayList<Map> dataList = new ArrayList();  // 学生信息列表数据
    public ArrayList<Map> getNumList() {
        return numList;
    }
    public void setStudentController(StudentController studentController) {
        this.studentController = studentController;
    }
    private void setTableViewData() {
        observableList.clear();
        for (int j = 0; j < numList.size(); j++) {
            observableList.addAll(FXCollections.observableArrayList(numList.get(j)));
        }
        dataTableView.setItems(observableList);
    }

    @FXML
    private PieChart pieChart;   //性别分布饼图控件
    @FXML
    public void initialize(){
        DataResponse res;
        DataRequest req =new DataRequest();
        // req.add("numName","");
        res = HttpRequestUtil.request("/api/student/getNumList",req); //从后台获取所有（大一数据）学生信息列表集合
        if(res != null && res.getCode()== 0) {
            numList = (ArrayList<Map>)res.getData();
        }
        gradeColumn.setCellValueFactory(new MapValueFactory<>("gradeName"));  //设置列值工程属性
//        gradeList = HttpRequestUtil.getDictionaryOptionItemList("XBMgrade");
//        gradeComboBox.getItems().addAll(gradeList);

        maleColumn.setCellValueFactory(new MapValueFactory<>("maleNum"));
        femaleColumn.setCellValueFactory(new MapValueFactory<>("femaleNum"));
        massColumn.setCellValueFactory(new MapValueFactory<>("massNum"));
        tuanColumn.setCellValueFactory(new MapValueFactory<>("tuanNum"));
        dangColumn.setCellValueFactory(new MapValueFactory<>("dangNum"));
        singleColumn.setCellValueFactory(new MapValueFactory<>("singleNum"));
        marriedColumn.setCellValueFactory(new MapValueFactory<>("marriedNum"));
        divorcedColumn.setCellValueFactory(new MapValueFactory<>("divorcedNum"));
        widowedColumn.setCellValueFactory(new MapValueFactory<>("widowedNum"));
        gradeList = HttpRequestUtil.getDictionaryOptionItemList("GRA");
        setTableViewData();
    }

    public void init(){
        DataResponse res;
        DataRequest req =new DataRequest();
        // req.add("numName","");
        res = HttpRequestUtil.request("/api/student/getNumList",req); //从后台获取所有（大一数据）学生信息列表集合
        if(res != null && res.getCode()== 0) {
            numList = (ArrayList<Map>)res.getData();
        }
        gradeColumn.setCellValueFactory(new MapValueFactory<>("gradeName"));  //设置列值工程属性
//        gradeList = HttpRequestUtil.getDictionaryOptionItemList("XBMgrade");
//        gradeComboBox.getItems().addAll(gradeList);

        maleColumn.setCellValueFactory(new MapValueFactory<>("maleNum"));
        femaleColumn.setCellValueFactory(new MapValueFactory<>("femaleNum"));
        massColumn.setCellValueFactory(new MapValueFactory<>("massNum"));
        tuanColumn.setCellValueFactory(new MapValueFactory<>("tuanNum"));
        dangColumn.setCellValueFactory(new MapValueFactory<>("dangNum"));
        singleColumn.setCellValueFactory(new MapValueFactory<>("singleNum"));
        marriedColumn.setCellValueFactory(new MapValueFactory<>("marriedNum"));
        divorcedColumn.setCellValueFactory(new MapValueFactory<>("divorcedNum"));
        widowedColumn.setCellValueFactory(new MapValueFactory<>("widowedNum"));
        gradeList = HttpRequestUtil.getDictionaryOptionItemList("GRA");
        //gradeComboBox.getItems().addAll(gradeList);
    }
    public void showDialog(){
        setTableViewData();
    }

//    public void getGenderData(){
//        DataRequest req = new DataRequest();
//        DataResponse res;
//        res = HttpRequestUtil.request("/api/student/getStudentGenderData",req);
//        if(res.getCode() != 0)
//            return;
//        Map data =(Map)res.getData();
//        Map info = (Map)data.get("info");
//
//        List<Map> studentList= (List)data.get("studentList");
//        List<Map>genderList = (List)data.get("genderList");
//
//        for (Map m: studentList) {
//            observableList.addAll(FXCollections.observableArrayList(m));
//        }
//       // scoreTable.setItems(observableList);  // 成绩表数据显示
//
//
//        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
//        for(Map m:genderList) {
//            chartData.add(new PieChart.Data(m.get("title").toString(),Double.parseDouble(m.get("value").toString())));
//        }
//        pieChart.setData(chartData);  //成绩分类表显示
//
////        XYChart.Series<String, Number> seriesFee = new XYChart.Series<>();
////        seriesFee.setName("日常消费");
////        for(Map m:feeList)
////            seriesFee.getData().add(new XYChart.Data<>(m.get("title").toString(),Double.parseDouble(m.get("value").toString())));
////        ObservableList<XYChart.Series<String, Number>> barData =
////                FXCollections.<XYChart.Series<String, Number>>observableArrayList();
////        barData.add(seriesFee);
////        barChart.setData(barData); //消费数据直方图展示
////        displayPhoto();
//
//    }
}
