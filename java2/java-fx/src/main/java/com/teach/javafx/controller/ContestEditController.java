package com.teach.javafx.controller;

import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.OptionItem;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ContestEditController extends ToolController {
    @FXML
    private ComboBox<OptionItem> studentComboBox;
    private List<OptionItem> studentList;
    @FXML
    private ComboBox<OptionItem> categoryComboBox;
    private List<OptionItem> categoryList;
    @FXML
    private TextField nameField; //社会实践信息  社会实践名称输入域
    @FXML
    private TextField numField; //社会实践信息  实践编号输入域
    @FXML
    private DatePicker timePick;  //社会实践信息  实践日期选择域
    @FXML
    private TextField placeField;  //社会实践信息 实践地点输入域

    @FXML
    private TextField awardField;
    private ContestController contestController = null;
    private Integer contestId = null;
    @FXML
    public void initialize() {
    }
    @FXML
    public void okButtonClick(){
        Map data = new HashMap();
        OptionItem op;
        op = studentComboBox.getSelectionModel().getSelectedItem();
        if(op != null) {
            data.put("studentId",Integer.parseInt(op.getValue()));
        }
        if(categoryComboBox.getSelectionModel() != null && categoryComboBox.getSelectionModel().getSelectedItem() != null)
            data.put("category",categoryComboBox.getSelectionModel().getSelectedItem().getValue());

        data.put("contestId", contestId);
        data.put("time",timePick.getEditor().getText());
        data.put("place",placeField.getText());
        data.put("num",numField.getText());
        data.put("name",nameField.getText());
        data.put("award",awardField.getText());

        contestController.doClose("ok",data);
    }
    @FXML
    public void cancelButtonClick(){
        contestController.doClose("cancel",null);
    }

    public void setContestController(ContestController contestController) {
        this.contestController = contestController;
    }
    public void init(){
        studentList =contestController.getStudentList();
        categoryList = contestController.getCategoryList();

        studentComboBox.getItems().addAll(studentList);
        categoryList = HttpRequestUtil.getDictionaryOptionItemList("BM4");
        categoryComboBox.getItems().addAll(categoryList);
    }
    public void showDialog(Map data){
        if(data == null) {
            contestId = null;
            studentComboBox.getSelectionModel().select(-1);
            studentComboBox.setDisable(false);
            numField.setText("");
            numField.setDisable(false);

            nameField.setText("");
            categoryComboBox.getSelectionModel().select(-1);
            timePick.getEditor().setText("");
            placeField.setText("");
            awardField.setText("");

        }else {
            contestId = CommonMethod.getInteger(data,"contestId");
            studentComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(studentList, CommonMethod.getString0(data, "studentId")));
            categoryComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(categoryList, CommonMethod.getString(data, "category")));
            studentComboBox.setDisable(true);

            numField.setText(CommonMethod.getString(data, "num"));
            nameField.setText(CommonMethod.getString(data, "name"));
            timePick.getEditor().setText(CommonMethod.getString(data, "time"));
            placeField.setText(CommonMethod.getString(data, "place"));
            awardField.setText(CommonMethod.getString(data, "award"));
            numField.setDisable(true);
        }
    }
}
