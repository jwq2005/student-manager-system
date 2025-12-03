package org.fatmansoft.teach.controllers;

import org.fatmansoft.teach.models.*;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.payload.response.OptionItem;
import org.fatmansoft.teach.payload.response.OptionItemList;
import org.fatmansoft.teach.repository.*;
import org.fatmansoft.teach.service.BaseService;
import org.fatmansoft.teach.service.SystemService;
import org.fatmansoft.teach.util.ComDataUtil;
import org.fatmansoft.teach.util.CommonMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/studentFamily")
public class StudentFamilyController {


    @Autowired
    private SystemService systemService;  //人员数据操作自动注入
    @Autowired
    private StudentRepository studentRepository;  //学生数据操作自动注入

    @Autowired
    private BaseService baseService;   //基本数据处理数据操作自动注入
    @Autowired
    private StudentFamilyRepository studentFamilyRepository;//创新实践数据自动注入




    @PostMapping("/getStudentFamilyList1")
    public DataResponse getStudentFamilyList1(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);  // 查询获得 Student对象
        Student student = sOp.get();
        Integer studentId = student.getStudentId();
        Integer studentFamilyId = dataRequest.getInteger("studentFamilyId");
        if(studentFamilyId == null)
            studentFamilyId = 0;
        List<StudentFamily> sList = studentFamilyRepository.findByStudentId(studentId);  //数据库查询操作
        List dataList = new ArrayList();
        if (sList == null || sList.size() == 0)
            return CommonMethod.getReturnData(dataList);
        for (int i = 0; i < sList.size(); i++) {
            dataList.add(getMapFromStudentFamily(sList.get(i)));
        }
        return CommonMethod.getReturnData(dataList);
    }
    @PostMapping("/getStudentFamilyList2")
    public DataResponse getStudentFamilyList2(@Valid @RequestBody DataRequest dataRequest) {
        Integer studentId = dataRequest.getInteger("studentId");
        List<StudentFamily> sList = studentFamilyRepository.findByStudentId(studentId);  //数据库查询操作
        List dataList = new ArrayList();
        if (sList == null || sList.size() == 0)
            return CommonMethod.getReturnData(dataList);
        for (int i = 0; i < sList.size(); i++) {
            dataList.add(getMapFromStudentFamily(sList.get(i)));
        }
        return CommonMethod.getReturnData(dataList);
    }
    public Map getMapFromStudentFamily(StudentFamily s) {
        Map m = new HashMap();
        if(s == null)
            return m;
        m.put("name", s.getName());
        m.put("age", s.getAge());
        m.put("card", s.getCard());
        m.put("studentFamilyId", s.getStudentFamilyId());
        m.put("unit", s.getUnit());
        m.put("telephone",s.getTelephone());
        m.put("relation",s.getRelation());

        String gender = s.getGender();
        m.put("gender",gender);
        m.put("genderName", ComDataUtil.getInstance().getDictionaryLabelByValue("XBM", gender)); //性别类型的值转换成数据类型名

        return m;
    }


    /**
     * getSocialPracticeList 创新实践管理 点击查询按钮请求
     * 前台请求参数 pnumPname 查询串
     * 返回前端 存储创新实践信息的 MapList 框架会自动将Map转换程用于前后台传输数据的Json对象，Map的嵌套结构和Json的嵌套结构类似
     *
     * @return
     */
    @PostMapping("/studentFamilyDelete")
    @PreAuthorize(" hasRole('STUDENT')")
    public DataResponse studentFamilyDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer studentFamilyId = dataRequest.getInteger("studentFamilyId");//获取socialPractice—_id值
        Optional<StudentFamily> op;
        StudentFamily s = null;
        if ((studentFamilyId != null)) {
            op = studentFamilyRepository.findById(studentFamilyId);//查询获得实体对象
            if (op.isPresent()) {
                s = op.get();
            }
        }
        if (s != null) {
            studentFamilyRepository.delete(s);
        }
        return CommonMethod.getReturnMessageOK();//通知前端操作正常
    }




    @PostMapping("/studentFamilyEditSave")
    @PreAuthorize(" hasRole('STUDENT')")
    public DataResponse studentFamilyEditSave(@Valid @RequestBody DataRequest dataRequest) {
        Integer studentFamilyId  = dataRequest.getInteger("studentFamilyId");

        Map form = dataRequest.getMap("form"); //参数获取Map对象
        String age = dataRequest.getString("age");
        String name = dataRequest.getString("name");
        String unit = dataRequest.getString("unit");
        String card = dataRequest.getString("card");
        String telephone = dataRequest.getString("telephone");
        String relation= dataRequest.getString("relation");
        String gender = dataRequest.getString("gender");
        StudentFamily s = null;
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);  // 查询获得 Student对象
        Student student = sOp.get();
        Integer studentId = student.getStudentId();


        Optional<StudentFamily> os;
        boolean isNew = false;
        if (studentFamilyId != null) {
            os = studentFamilyRepository.findById(studentFamilyId);  //查询对应数据库中主键为id的值的实体对象
            if (os.isPresent()) {
                s = os.get();
            }
        }
        Optional<StudentFamily> nOp = studentFamilyRepository.findByCardStudentId(card, studentId); //查询是否存在num的人员
        if (nOp.isPresent()) {
            if (s == null || !s.getCard().equals(card)) {
                return CommonMethod.getReturnMessageError("该成员已经存在，不能添加或修改！");
            }
        }
        if (s == null) {
            s = new StudentFamily();   // 创建实体对象
            studentFamilyRepository.saveAndFlush(s);  //插入新的Student记录
            isNew = true;
        } else {
            isNew = false;
        }
        if (!card.equals(s.getCard())) {   //如果人员编号变化，修改人员编号和登录账号
            s.setCard(card);  //设置属性
        }
        s.setStudent(student);
        s.setName(name);
        s.setAge(age);
        s.setCard(card);
        s.setUnit(unit);
        s.setTelephone(telephone);
        s.setRelation(relation);
        s.setGender(gender);
        studentFamilyRepository.save(s);
        systemService.modifyLog(s, isNew);

        return CommonMethod.getReturnData(s.getStudentFamilyId());  // 将studentId返回前端
    }

}