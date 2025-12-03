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

public class InternshipEditController extends ToolController {
    @FXML
    private ComboBox<OptionItem> studentComboBox;
    private List<OptionItem> studentList;
    @FXML
    private ComboBox<OptionItem> positionComboBox;
    private List<OptionItem> positionList;
    @FXML
    private TextField unitField; //社会实践信息  社会实践名称输入域
    @FXML
    private TextField numField; //社会实践信息  实践编号输入域
    @FXML
    private TextField nameField; //社会实践信息  实践编号输入域
    @FXML
    private DatePicker timePick1;  //社会实践信息  实践日期选择域
    @FXML
    private DatePicker endTimePick;  //社会实践信息  实践日期选择域
    @FXML
    private TextField placeField;  //社会实践信息  实践日期选择域
    @FXML
    private ComboBox<OptionItem> assessmentComboBox;
    private List<OptionItem> assessmentList;

    private InternshipController internshipController = null;
    private Integer internshipId = null;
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

        if(positionComboBox.getSelectionModel() != null && positionComboBox.getSelectionModel().getSelectedItem() != null)
            data.put("position",positionComboBox.getSelectionModel().getSelectedItem().getValue());

        data.put("internshipId", internshipId);
        data.put("time1",timePick1.getEditor().getText());
        data.put("endTime",endTimePick.getEditor().getText());
        if(assessmentComboBox.getSelectionModel() != null && assessmentComboBox.getSelectionModel().getSelectedItem() != null)
            data.put("assessment",assessmentComboBox.getSelectionModel().getSelectedItem().getValue());
        data.put("num",numField.getText());
        data.put("name",nameField.getText());
        data.put("place",placeField.getText());
        data.put("unit",unitField.getText());

        internshipController.doClose("ok",data);
    }
    @FXML
    public void cancelButtonClick(){
        internshipController.doClose("cancel",null);
    }

    public void setInternshipController(InternshipController internshipController) {
        this.internshipController = internshipController;
    }
    public void init(){
        studentList =internshipController.getStudentList();
        positionList = internshipController.getPositionList();
        assessmentList = internshipController.getAssessmentList();


        studentComboBox.getItems().addAll(studentList);
        positionList = HttpRequestUtil.getDictionaryOptionItemList("POS");
        positionComboBox.getItems().addAll(positionList);
        assessmentList = HttpRequestUtil.getDictionaryOptionItemList("ASS");
        assessmentComboBox.getItems().addAll(assessmentList);
    }
    public void showDialog(Map data){
        if(data == null) {
            internshipId = null;
            studentComboBox.getSelectionModel().select(-1);
            studentComboBox.setDisable(false);
            numField.setText("");
            numField.setDisable(false);

            nameField.setText("");
            placeField.setText("");
            unitField.setText("");
            positionComboBox.getSelectionModel().select(-1);
            timePick1.getEditor().setText("");
            endTimePick.getEditor().setText("");
            assessmentComboBox.getSelectionModel().select(-1);


        }else {
            internshipId = CommonMethod.getInteger(data,"internshipId");
            studentComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(studentList, CommonMethod.getString0(data, "studentId")));
            positionComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(positionList, CommonMethod.getString(data, "position")));
            assessmentComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(assessmentList, CommonMethod.getString(data, "assessment")));

            studentComboBox.setDisable(true);

            numField.setText(CommonMethod.getString(data, "num"));
            nameField.setText(CommonMethod.getString(data, "name"));
            unitField.setText(CommonMethod.getString(data, "unit"));
            timePick1.getEditor().setText(CommonMethod.getString(data, "time1"));
            endTimePick.getEditor().setText(CommonMethod.getString(data, "endTime"));
            placeField.setText(CommonMethod.getString(data, "place"));
            numField.setDisable(true);
        }
    }
}
