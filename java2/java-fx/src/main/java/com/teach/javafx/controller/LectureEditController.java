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

public class LectureEditController extends ToolController {
    @FXML
    private ComboBox<OptionItem> studentComboBox;
    private List<OptionItem> studentList;

    @FXML
    private TextField nameField; //社会实践信息  社会实践名称输入域
    @FXML
    private TextField numField; //社会实践信息  实践编号输入域
    @FXML
    private DatePicker timePick;  //社会实践信息  实践日期选择域
    @FXML
    private TextField placeField;  //社会实践信息 实践地点输入域
    @FXML
    private TextField lecturerField;

    private LectureController lectureController = null;
    private Integer lectureId = null;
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
        data.put("lectureId", lectureId);
        data.put("time",timePick.getEditor().getText());
        data.put("place",placeField.getText());
        data.put("num",numField.getText());
        data.put("name",nameField.getText());
        data.put("lecturer",lecturerField.getText());

        lectureController.doClose("ok",data);
    }
    @FXML
    public void cancelButtonClick(){
        lectureController.doClose("cancel",null);
    }

    public void setLectureController(LectureController lectureController) {
        this.lectureController = lectureController;
    }
    public void init(){
        studentList =lectureController.getStudentList();


        studentComboBox.getItems().addAll(studentList);

    }
    public void showDialog(Map data){
        if(data == null) {
            lectureId = null;
            studentComboBox.getSelectionModel().select(-1);
            studentComboBox.setDisable(false);
            numField.setText("");
            numField.setDisable(false);

            nameField.setText("");
            timePick.getEditor().setText("");
            placeField.setText("");
            lecturerField.setText("");

        }else {
            lectureId = CommonMethod.getInteger(data,"lectureId");
            studentComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(studentList, CommonMethod.getString0(data, "studentId")));
            studentComboBox.setDisable(true);

            numField.setText(CommonMethod.getString(data, "num"));
            nameField.setText(CommonMethod.getString(data, "name"));
            timePick.getEditor().setText(CommonMethod.getString(data, "time"));
            placeField.setText(CommonMethod.getString(data, "place"));
            lecturerField.setText(CommonMethod.getString(data, "lecturer"));
            numField.setDisable(true);
        }
    }
}
