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

public class HonorEditController extends ToolController {
    @FXML
    private ComboBox<OptionItem> studentComboBox;
    private List<OptionItem> studentList;
    @FXML
    private ComboBox<OptionItem> categoryComboBox;
    private List<OptionItem> categoryList;
    @FXML
    private TextField nameField;
    @FXML
    private TextField numField;

    @FXML
    private ComboBox<OptionItem> gradeComboBox;
    private List<OptionItem> gradeList;
    @FXML
    private DatePicker timePick;
    @FXML
    private TextField unitField;
    private HonorController honorController = null;
    private Integer honorId = null;


    @FXML
    public void initialize() {
    }

    @FXML
    public void okButtonClick() {
        Map data = new HashMap();
        OptionItem op = studentComboBox.getSelectionModel().getSelectedItem();
        if (op != null) {
            data.put("studentId", Integer.parseInt(op.getValue()));
        }

        if (this.categoryComboBox.getSelectionModel() != null && this.categoryComboBox.getSelectionModel().getSelectedItem() != null) {
            data.put("category", (categoryComboBox.getSelectionModel().getSelectedItem()).getValue());
        }
        data.put("honorId", honorId);
        data.put("time", timePick.getEditor().getText());
        data.put("unit", unitField.getText());
        data.put("num", numField.getText());
        data.put("name", nameField.getText());
        if (this.gradeComboBox.getSelectionModel() != null && this.gradeComboBox.getSelectionModel().getSelectedItem() != null) {
            data.put("grade", (gradeComboBox.getSelectionModel().getSelectedItem()).getValue());
        }
        honorController.doClose("ok", data);
    }

    @FXML
    public void cancelButtonClick() {
        honorController.doClose("cancel", null);
    }

    public void setHonorController(HonorController honorController) {
        this.honorController = honorController;
    }

    public void init() {
        studentList = honorController.getStudentList();
        categoryList = honorController.getCategoryList();
        gradeList = honorController.getGradeList();
        studentComboBox.getItems().addAll(studentList);
        categoryList = HttpRequestUtil.getDictionaryOptionItemList("HOR");
        categoryComboBox.getItems().addAll(categoryList);
        gradeList = HttpRequestUtil.getDictionaryOptionItemList("ORM");
        gradeComboBox.getItems().addAll(gradeList);
    }

    public void showDialog(Map data) {
        if (data == null) {
            honorId = null;
            studentComboBox.getSelectionModel().select(-1);
            studentComboBox.setDisable(false);
            numField.setText("");
            numField.setDisable(false);
            nameField.setText("");
            categoryComboBox.getSelectionModel().select(-1);
            gradeComboBox.getSelectionModel().select(-1);

            timePick.getEditor().setText("");
            unitField.setText("");

        } else {
            honorId = CommonMethod.getInteger(data, "honorId");
            studentComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(studentList, CommonMethod.getString0(data, "studentId")));
            categoryComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(categoryList, CommonMethod.getString(data, "category")));
            gradeComboBox.getSelectionModel().select(CommonMethod.getOptionItemIndexByValue(gradeList, CommonMethod.getString(data, "grade")));
            studentComboBox.setDisable(true);
            numField.setText(CommonMethod.getString(data, "num"));
            nameField.setText(CommonMethod.getString(data, "name"));
            timePick.getEditor().setText(CommonMethod.getString(data, "time"));
            unitField.setText(CommonMethod.getString(data, "unit"));
            numField.setDisable(true);
        }

    }
}