package com.teach.javafx.controller;

import com.teach.javafx.MainApplication;
import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.request.HttpRequestUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.MapValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.web.HTMLEditor;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.util.CommonMethod;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TeacherIntroduceController {
    private ImageView photoImageView;
    private ObservableList<Map> observableList= FXCollections.observableArrayList();

    @FXML
    private HTMLEditor introduceHtml; //个人简历HTML编辑器
    @FXML
    private Button photoButton;  //照片显示和上传按钮
    @FXML
    private Label num;  //学号标签
    @FXML
    private Label name;//姓名标签
    @FXML
    private Label dept; //学院标签

    @FXML
    private Label card;  //证件号码标签
    @FXML
    private Label gender; //性别标签
    @FXML
    private Label birthday; //出生日期标签
    @FXML
    private Label email; //邮箱标签
    @FXML
    private Label phone; //电话标签
    @FXML
    private Label address; //地址标签

    @FXML
    private BarChart<String,Number> barChart;  //消费直方图控件

    private Integer teacherId = null;  //学生主键
    private Integer personId = null;  //学生关联人员主键
    private TeacherIntroduceEditController teacherIntroduceEditController;
    private Stage stage = null;

    /**
     * 页面加载对象创建完成初始话方法，页面中控件属性的设置，初始数据显示等初始操作都在这里完成，其他代码都事件处理方法里
     */
    @FXML
    public void initialize() {
        photoImageView = new ImageView();
        photoImageView.setFitHeight(130);
        photoImageView.setFitWidth(100);
        photoButton.setGraphic(photoImageView);
        getIntroduceData();
    }

    /**
     * getIntroduceData 从后天获取当前学生的所有信息，不传送的面板各个组件中
     */
    public void getIntroduceData(){
        DataRequest req = new DataRequest();
        DataResponse res;
        res = HttpRequestUtil.request("/api/teacher/getTeacherIntroduceData",req);
        if(res.getCode() != 0)
            return;
        Map data =(Map)res.getData();
        Map info = (Map)data.get("info");
        teacherId = CommonMethod.getInteger(info,"teacherId");
        personId = CommonMethod.getInteger(info,"personId");
        num.setText(CommonMethod.getString(info,"num"));
        name.setText(CommonMethod.getString(info,"name"));
        dept.setText(CommonMethod.getString(info,"dept"));
        card.setText(CommonMethod.getString(info,"card"));
        gender.setText(CommonMethod.getString(info,"genderName"));
        birthday.setText(CommonMethod.getString(info,"birthday"));
        email.setText(CommonMethod.getString(info,"email"));
        phone.setText(CommonMethod.getString(info,"phone"));
        address.setText(CommonMethod.getString(info,"address"));

        List<Map>salaryList = (List)data.get("salaryList");


        XYChart.Series<String, Number> seriesFee = new XYChart.Series<>();
        seriesFee.setName("工资");
        for(Map m:salaryList)
            seriesFee.getData().add(new XYChart.Data<>(m.get("title").toString(),Double.parseDouble(m.get("value").toString())));
        ObservableList<XYChart.Series<String, Number>> barData =
                FXCollections.<XYChart.Series<String, Number>>observableArrayList();
        barData.add(seriesFee);
        barChart.setData(barData); //消费数据直方图展示
        displayPhoto();

    }
    public void displayPhoto(){
        DataRequest req = new DataRequest();
        req.add("fileName", "photo/" + personId + ".jpg");  //个人照片显示
        byte[] bytes = HttpRequestUtil.requestByteData("/api/base/getFileByteData", req);
        if (bytes != null) {
            ByteArrayInputStream in = new ByteArrayInputStream(bytes);
            Image img = new Image(in);
            photoImageView.setImage(img);
        }

    }
    /**
     * 点击保存按钮 执行onSubmitButtonClick 调用doSave 实现个人简历保存
     */
    @FXML
    public void onChangeClick(){
        DataRequest req = new DataRequest();
        DataResponse res;
        res = HttpRequestUtil.request("/api/teacher/getTeacherIntroduceData",req);
        if(res.getCode() != 0)
            return;
        Map data =(Map)res.getData();
        Map info = (Map)data.get("info");
        initDialog();
        teacherIntroduceEditController.showDialog(info);
        MainApplication.setCanClose(false);
        stage.showAndWait();
    }

    /**
     * 显示生成的个人简历的PDF， 可以直接将PDF数据存入本地文件参见StudentController 中的doExpert 方法中的本地文件保存
     * 后台修改完善扩展PDF内容的生成方法，可以按照HTML语法生成PDF要展示的数据内容
     */
    @FXML
    public void onIntroduceDownloadClick(){
        DataRequest req = new DataRequest();
        req.add("teacherId",teacherId);
        byte[] bytes = HttpRequestUtil.requestByteData("/api/teacher/getTeacherIntroducePdf", req);
        if (bytes != null) {
            try {
                MessageDialog.pdfViewerDialog(bytes);
            }catch(Exception e){
                e.printStackTrace();
            }
        }
    }

    /**
     *  点击图片位置，可以重现上传图片，可在本地目录选择要上传的张片进行上传
     */
    @FXML
    public void onPhotoButtonClick(){
        FileChooser fileDialog = new FileChooser();
        fileDialog.setTitle("图片上传");
//        fileDialog.setInitialDirectory(new File("C:/"));
        fileDialog.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("JPG 文件", "*.jpg"));
        File file = fileDialog.showOpenDialog(null);
        if(file == null)
            return;
        DataResponse res =HttpRequestUtil.uploadFile("/api/base/uploadPhoto",file.getPath(),"photo/" + personId + ".jpg");
        if(res.getCode() == 0) {
            MessageDialog.showDialog("上传成功！");
            displayPhoto();
        }
        else {
            MessageDialog.showDialog(res.getMsg());
        }
    }
    /**
     * 保存个人简介数据到数据库里
     */

    public void doSave(){
        String introduce = introduceHtml.getHtmlText();
        DataRequest req = new DataRequest();
        req.add("teacherId",teacherId);
        req.add("introduce",introduce);
        DataResponse res = HttpRequestUtil.request("/api/teacher/saveTeacherIntroduce", req);
        if(res.getCode() == 0) {
            MessageDialog.showDialog("提交成功！");
        }else {
            MessageDialog.showDialog(res.getMsg());
        }
    }

    /**
     * 数据导入示例，点击编辑菜单中的导入菜单执行该方法， doImport 重写了 ToolController 中的doImport
     * 该方法从本地选择Excl文件，数据上传到后台，后台从Excl格式的数据流中解析出日期和金额添加更新学生的消费记录
     */



    public void doClose(String cmd, Map data) {
        MainApplication.setCanClose(true);
        stage.close();
        if(!"ok".equals(cmd))
            return;
        DataResponse res;
        Integer teacherId = CommonMethod.getInteger(data,"teacherId");
        if(teacherId == null) {
            MessageDialog.showDialog("没有选中老师不能添加保存！");
            return;
        }

        Map form = new HashMap();

        DataRequest req =new DataRequest();

        form.put("num",CommonMethod.getString(data,"num"));
        form.put("name",CommonMethod.getString(data,"name"));
        form.put("dept",CommonMethod.getString(data,"dept"));
        form.put("gender",CommonMethod.getString(data,"gender"));//
        form.put("card",CommonMethod.getString(data,"card"));
        form.put("birthday",CommonMethod.getString(data,"birthday"));
        form.put("email",CommonMethod.getString(data,"email"));
        form.put("phone",CommonMethod.getString(data,"phone"));
        form.put("address",CommonMethod.getString(data,"address"));
        req.add("teacherId", teacherId);
        req.add("form", form);
        res = HttpRequestUtil.request("/api/teacher/teacherEditSave",req);
        if(res.getCode() == 0) {
            teacherId = CommonMethod.getIntegerFromObject(res.getData());
            MessageDialog.showDialog("提交成功！");
            initialize();
        }
        else {
            MessageDialog.showDialog(res.getMsg());
        }
    }
    private void initDialog() {
        if(stage!= null)
            return;
        FXMLLoader fxmlLoader ;
        Scene scene = null;
        try {
            fxmlLoader = new FXMLLoader(MainApplication.class.getResource("teacher-introduce-edit.fxml"));
            scene = new Scene(fxmlLoader.load(), 600, 640);
            stage = new Stage();
            stage.initOwner(MainApplication.getMainStage());
            stage.initModality(Modality.NONE);
            stage.setAlwaysOnTop(true);
            stage.setScene(scene);
            stage.setTitle("个人信息对话框");
            stage.setOnCloseRequest(event ->{
                MainApplication.setCanClose(true);
            });
            teacherIntroduceEditController = (TeacherIntroduceEditController) fxmlLoader.getController();
            teacherIntroduceEditController.setTeacherIntroduceController(this);
            teacherIntroduceEditController.init();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
