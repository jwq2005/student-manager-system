package com.teach.javafx.controller;

import com.teach.javafx.request.OptionItem;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import org.fatmansoft.teach.util.CommonMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FeeEditController {
    @FXML
    private ComboBox<OptionItem> studentComboBox;
    private List<OptionItem> studentList;


    @FXML
    private TextField moneyField;
    @FXML
    private TextField dayField;
    @FXML
    private TextField typeField;
    private FeeController feeController= null;
    private Integer feeId= null;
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
        data.put("feeId",feeId);
        data.put("money", moneyField.getText());
        data.put("type",typeField.getText());
        data.put("day",dayField.getText());

        feeController.doClose("ok",data);
    }
    @FXML
    public void cancelButtonClick(){
        feeController.doClose("cancel",null);
    }

    public void setFeeController(FeeController feeController) {
        this.feeController = feeController;
    }
    public void init(){
        studentList =feeController.getStudentList();
        studentComboBox.getItems().addAll(studentList );
    }
    public void showDialog(Map data){
        if(data == null) {
            feeId = null;
            studentComboBox.getSelectionModel().select(-1);
            studentComboBox.setDisable(false);

            moneyField.setText("");
            dayField.setText("");
            typeField.setText("");
        }else {
            feeId = CommonMethod.getInteger(data,"feeId");
            studentComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(studentList, CommonMethod.getString(data, "studentId")));
            studentComboBox.setDisable(true);
            moneyField.setText(CommonMethod.getString(data, "money"));
            dayField.setText(CommonMethod.getString(data, "day"));
            typeField.setText(CommonMethod.getString(data, "type"));

        }
    }
}


