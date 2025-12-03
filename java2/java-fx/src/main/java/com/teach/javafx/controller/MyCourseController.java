package com.teach.javafx.controller;

import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.MapValueFactory;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.ArrayList;
import java.util.Map;

public class MyCourseController extends ToolController {
    @FXML
    private TableView<Map> dataTableView;
    @FXML
    private TableColumn<Map, String> courseNameColumn;
    @FXML
    private TableColumn<Map, String> openingUnitColumn;
    @FXML
    private TableColumn<Map, String> courseNumColumn;
    @FXML
    private TableColumn<Map, String> numberColumn;
    @FXML
    private TableColumn<Map, String> teacherNameColumn;
    @FXML
    private TableColumn<Map, Integer> totalHoursColumn;
    @FXML
    private TableColumn<Map, Integer> creditColumn;
    @FXML
    private TableColumn<Map, String> coursePropertyColumn;
    @FXML
    private TableColumn<Map, String> courseNatureColumn;
    @FXML
    private TableColumn<Map, String> timeColumn;
    @FXML
    private TableColumn<Map, String> placeColumn;
    @FXML
    private TableColumn<Map, String> materialColumn;
    @FXML
    private TableColumn<Map, String> courseWareColumn;
    @FXML
    private TableColumn<Map, String> referenceColumn;
    @FXML
    private TableColumn<Map, String> editColumn;
    private Integer scoreId = null;  //当前编辑修改的学生的主键

    private ArrayList<Map> myCourseList = new ArrayList();
    private ObservableList<Map> observableList = FXCollections.observableArrayList();  // TableView渲染列表

    @FXML
    public void initialize() {
        Integer userId = 0;
        DataResponse res;
        DataRequest req = new DataRequest();
        req.add("userId", userId);
        req.add("num", "");
        res = HttpRequestUtil.request("/api/score/getMyTeacherCourseList", req); //从后台获取所有考勤信息列表集合
        if (res != null && res.getCode() == 0) {
            myCourseList = (ArrayList<Map>) res.getData();
        }

        courseNameColumn.setCellValueFactory(new MapValueFactory<>("courseName"));
        openingUnitColumn.setCellValueFactory(new MapValueFactory<>("openingUnit"));
        courseNumColumn.setCellValueFactory(new MapValueFactory<>("courseNum"));
        numberColumn.setCellValueFactory(new MapValueFactory<>("number"));
        teacherNameColumn.setCellValueFactory(new MapValueFactory<>("teacherName"));
        totalHoursColumn.setCellValueFactory(new MapValueFactory<>("totalHours"));
        creditColumn.setCellValueFactory(new MapValueFactory<>("credit"));
        coursePropertyColumn.setCellValueFactory(new MapValueFactory<>("courseProperty"));
        courseNatureColumn.setCellValueFactory(new MapValueFactory<>("courseNature"));
        timeColumn.setCellValueFactory(new MapValueFactory<>("time"));
        placeColumn.setCellValueFactory(new MapValueFactory<>("place"));
        materialColumn.setCellValueFactory(new MapValueFactory<>("material"));
        courseWareColumn.setCellValueFactory(new MapValueFactory<>("courseWare"));
        referenceColumn.setCellValueFactory(new MapValueFactory<>("reference"));
        editColumn.setCellValueFactory(new MapValueFactory<>("edit"));

        setTableViewData();
    }

    private void setTableViewData() {
        observableList.clear();
        Map map;
        Button editButton;
        for (int j = 0; j < myCourseList.size(); j++) {
            map = myCourseList.get(j);
            editButton = new Button("退选");
            editButton.setId("edit" + j);
            editButton.setStyle("-fx-background-color:#C89871; -fx-text-fill:white;");

            editButton.setOnAction(e -> {
                editItem(((Button) e.getSource()).getId());
            });
            map.put("edit", editButton);
            observableList.addAll(FXCollections.observableArrayList(map));
        }
        dataTableView.setItems(observableList);
    }

    public void editItem(String name) {
        if (name == null)
            return;
        int j = Integer.parseInt(name.substring(4, name.length()));
        Map data = myCourseList.get(j);
        scoreId = CommonMethod.getInteger(data, "scoreId");
        int ret = MessageDialog.choiceDialog("确认要退选吗?");
        if (ret != MessageDialog.CHOICE_YES) {
            return;
        }
        DataRequest req = new DataRequest();
        req.add("scoreId", scoreId);
        DataResponse res = HttpRequestUtil.request("/api/score/scoreDelete", req);
        if (res.getCode() == 0) {
            MessageDialog.showDialog("退选成功！");
            onQueryButtonClick();
        } else {
            MessageDialog.showDialog(res.getMsg());
        }
    }
    @FXML
    protected void onQueryButtonClick() {
        DataResponse res;
        DataRequest req =new DataRequest();

        res = HttpRequestUtil.request("/api/score/getMyTeacherCourseList",req); //从后台获取所有学生信息列表集合
        if(res != null && res.getCode()== 0) {
            myCourseList = (ArrayList<Map>)res.getData();
        }
        setTableViewData();
    }
}
