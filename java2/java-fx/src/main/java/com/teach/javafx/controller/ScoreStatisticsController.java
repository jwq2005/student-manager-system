package com.teach.javafx.controller;

import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.HttpRequestUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.MapValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class ScoreStatisticsController extends ToolController{
    @FXML
    private Label count; //电话标签
    private ObservableList<Map> observableList= FXCollections.observableArrayList();
    @FXML
    private TableView<Map> scoreTable;  //成绩表TableView
    @FXML
    private TableColumn<Map,String> courseNameColumn;
    @FXML
    private TableColumn<Map,String> allHighestColumn;

    @FXML
    private TableColumn<Map,String> allLowestColumn;
    @FXML
    private TableColumn<Map,String> allAverMarkColumn;
    @FXML
    private TableColumn<Map,String> allAverGPAColumn;
    @FXML
    private TableColumn<Map,String> detailsColumn;
    private ScoreStatisticsDetailsController scoreStatisticsDetailsController=null;
    private Stage stage = null;
    @FXML
    public void initialize() {

        courseNameColumn.setCellValueFactory(new MapValueFactory<>("courseName"));
        allHighestColumn.setCellValueFactory(new MapValueFactory("max"));
        allLowestColumn.setCellValueFactory(new MapValueFactory<>("min"));
        allAverMarkColumn.setCellValueFactory(new MapValueFactory<>("averM"));
        allAverGPAColumn.setCellValueFactory(new MapValueFactory<>("averGPA"));
        detailsColumn.setCellValueFactory(new MapValueFactory<>("details"));
        getIntroduceData();
    }
    public void getIntroduceData(){
        DataRequest req = new DataRequest();
        DataResponse res;
        Integer courseId = 0;
        req.add("courseId",courseId);
        res = HttpRequestUtil.request("/api/score/getScoreIntroduceData1",req);
        if(res.getCode() != 0)
            return;
        Map data =(Map)res.getData();
        count.setText(CommonMethod.getString(data,"count"));
        List<Map> scoreList= (List)data.get("scoreList");
        Map map;
        Button detailsButton;
        int j=0;
        for (Map m: scoreList) {
            detailsButton = new Button("查看详情");
            detailsButton.setId("details"+j);
            detailsButton.setStyle("-fx-background-color:#C89871; -fx-text-fill:white;");

            detailsButton.setOnAction(e->{
                detailsItem(((Button)e.getSource()).getId());
            });
            m.put("details",detailsButton);
            observableList.addAll(FXCollections.observableArrayList(m));
            j++;
        }
        scoreTable.setItems(observableList);

    }
    public void detailsItem(String name){
        if(name == null)
            return;
        int j = Integer.parseInt(name.substring(7,name.length()));
        DataRequest req = new DataRequest();
        DataResponse res;
        Integer courseId = 0;
        req.add("courseId",courseId);
        res = HttpRequestUtil.request("/api/score/getScoreIntroduceData1",req);
        if(res.getCode() != 0){return;}
        Map data =(Map)res.getData();
        List<Map> list= (List)data.get("scoreList");
        Map data1 =list.get(j);;
        initDialog();
        scoreStatisticsDetailsController.initialize(data1);
        MainApplication.setCanClose(false);
        stage.showAndWait();

    }
    private void initDialog() {
        if(stage!= null)
            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("score-statistics-detail.fxml"));
            scene = new Scene(fxmlLoader.load(), 600, 640);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("详情界面");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            scoreStatisticsDetailsController = (ScoreStatisticsDetailsController) fxmlLoader.getController();
            scoreStatisticsDetailsController.setScoreStatisticsController(this);


        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}