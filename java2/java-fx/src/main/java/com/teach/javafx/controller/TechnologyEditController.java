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

public class TechnologyEditController extends ToolController {
    @FXML
    private ComboBox<OptionItem> studentComboBox;
    private List<OptionItem> studentList;
    @FXML
    private ComboBox<OptionItem> isApplyComboBox;
    private List<OptionItem> isApplyList;
    @FXML
    private TextField nameField; //社会实践信息  社会实践名称输入域
    @FXML
    private TextField numField; //社会实践信息  实践编号输入域
    @FXML
    private DatePicker timePick;  //社会实践信息  实践日期选择域
    @FXML
    private TextField placeField;  //社会实践信息 实践地点输入域
    private TechnologyController technologyController = null;
    private Integer technologyId = null;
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
        if(isApplyComboBox.getSelectionModel() != null && isApplyComboBox.getSelectionModel().getSelectedItem() != null)
            data.put("isApply",isApplyComboBox.getSelectionModel().getSelectedItem().getValue());

        data.put("technologyId", technologyId);
        data.put("time",timePick.getEditor().getText());
        data.put("place",placeField.getText());
        data.put("num",numField.getText());
        data.put("name",nameField.getText());

        technologyController.doClose("ok",data);
    }
    @FXML
    public void cancelButtonClick(){
        technologyController.doClose("cancel",null);
    }

    public void setTechnologyController(TechnologyController technologyController) {
        this.technologyController = technologyController;
    }
    public void init(){
        studentList =technologyController.getStudentList();
        isApplyList = technologyController.getIsApplyList();

        studentComboBox.getItems().addAll(studentList);
        isApplyList = HttpRequestUtil.getDictionaryOptionItemList("BM3");
        isApplyComboBox.getItems().addAll(isApplyList);
    }
    public void showDialog(Map data){
        if(data == null) {
            technologyId = null;
            studentComboBox.getSelectionModel().select(-1);
            studentComboBox.setDisable(false);
            numField.setText("");
            numField.setDisable(false);

            nameField.setText("");
            isApplyComboBox.getSelectionModel().select(-1);
            timePick.getEditor().setText("");
            placeField.setText("");

        }else {
            technologyId = CommonMethod.getInteger(data,"technologyId");
            studentComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(studentList, CommonMethod.getString0(data, "studentId")));
            isApplyComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(isApplyList, CommonMethod.getString(data, "isApply")));
            studentComboBox.setDisable(true);

            numField.setText(CommonMethod.getString(data, "num"));
            nameField.setText(CommonMethod.getString(data, "name"));
            timePick.getEditor().setText(CommonMethod.getString(data, "time"));
            placeField.setText(CommonMethod.getString(data, "place"));
            numField.setDisable(true);
        }
    }
}
