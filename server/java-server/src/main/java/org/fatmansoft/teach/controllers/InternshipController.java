package org.fatmansoft.teach.controllers;

import org.fatmansoft.teach.models.Internship;
import org.fatmansoft.teach.models.Practice;

import org.fatmansoft.teach.models.Student;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.payload.response.OptionItem;
import org.fatmansoft.teach.payload.response.OptionItemList;
import org.fatmansoft.teach.repository.InternshipRepository;
import org.fatmansoft.teach.repository.PracticeRepository;
import org.fatmansoft.teach.repository.StudentRepository;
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
@RequestMapping("/api/internship")
public class InternshipController {
    @Autowired
    private PracticeRepository practiceRepository;  //人员数据操作自动注入
    @Autowired
    private SystemService systemService;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private BaseService baseService;   //基本数据处理数据操作自动注入
    @Autowired
    private InternshipRepository internshipRepository;

    @PostMapping("/getStudentItemOptionList")
    public OptionItemList getStudentItemOptionList(@Valid @RequestBody DataRequest dataRequest) {
        List<Student> sList = studentRepository.findStudentListByNumName("");  //数据库查询操作
        OptionItem item;
        List<OptionItem> itemList = new ArrayList();
        for (Student s : sList) {
            itemList.add(new OptionItem( s.getStudentId(),s.getStudentId()+"", s.getPerson().getNum()+"-"+s.getPerson().getName()));
        }
        return new OptionItemList(0, itemList);
    }

    public Map getMapFromInternship(Internship i) {
        Map m = new HashMap();
        Practice p;
        if(i == null)
            return m;
        m.put("studentNum", i.getStudent().getPerson().getNum());
        m.put("studentName", i.getStudent().getPerson().getName());
        m.put("studentId", i.getStudent().getStudentId());
        p = i.getPractice();
        if(p == null)
            return m;
        m.put("internshipId", i.getInternshipId());
        m.put("unit", i.getUnit());

        m.put("practiceId", p.getPracticeId());
        m.put("num",p.getNum());
        m.put("name",p.getName());
        m.put("time1",p.getTime());
        m.put("endTime",i.getEndTime());
        m.put("place",p.getPlace());
        String position = i.getPosition();
        m.put("position",position);
        m.put("positionName", ComDataUtil.getInstance().getDictionaryLabelByValue("POS", position));
        String assessment = i.getAssessment();
        m.put("assessment",assessment);
        m.put("assessmentName", ComDataUtil.getInstance().getDictionaryLabelByValue("ASS", assessment)); //性别类型的值转换成数据类型名

        return m;
    }

    @PostMapping("/getInternshipList")
    public DataResponse getInternshipList(@Valid @RequestBody DataRequest dataRequest) {
        Integer studentId = dataRequest.getInteger("studentId");
        if (studentId == null)
            studentId = 0;
        String numUnit = dataRequest.getString("numUnit");
        List<Internship> sList = internshipRepository.findByStudentNumUnit(numUnit, studentId);  //数据库查询操作
        List dataList = new ArrayList();

        if (sList == null || sList.size() == 0)
            return CommonMethod.getReturnData(dataList);
        for (int i = 0; i < sList.size(); i++) {

            dataList.add(getMapFromInternship(sList.get(i)));

        }
        return CommonMethod.getReturnData(dataList);
    }
    @PostMapping("/internshipDelete")
    @PreAuthorize(" hasRole('ADMIN')")
    public DataResponse socialPracticeDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer internshipId = dataRequest.getInteger("internshipId");//获取socialPractice—_id值
        Optional<Internship> op;
        Internship i = null;
        if ((internshipId != null)) {
            op = internshipRepository.findById(internshipId);//查询获得实体对象
            if (op.isPresent()) {
                i = op.get();
            }
        }
        if (i != null) {
            Practice p = i.getPractice();
            internshipRepository.delete(i);
            practiceRepository.delete(p);
        }
        return CommonMethod.getReturnMessageOK();//通知前端操作正常
    }
    @PostMapping("/internshipEditSave")
    @PreAuthorize(" hasRole('ADMIN')")
    public DataResponse internshipEditSave(@Valid @RequestBody DataRequest dataRequest) {
        Integer internshipId  = dataRequest.getInteger("internshipId");
        Map form = dataRequest.getMap("form"); //参数获取Map对象
        Integer studentId = dataRequest.getInteger("studentId");
        String num = dataRequest.getString("num");
        String name = dataRequest.getString("name");
        String unit = dataRequest.getString("unit");
        String time1 = dataRequest.getString("time1");
        String endTime = dataRequest.getString("endTime");
        String place = dataRequest.getString("place");
        String assessment = dataRequest.getString("assessment");
        String position = dataRequest.getString("position");

        Optional<Student> students = studentRepository.findByStudentStudentId(studentId);
        Student student = students.get();
        Internship i = null;
        Practice p;
        Optional<Internship> oi;
        Integer practiceId;
        boolean isNew = false;
        if (internshipId != null) {
            oi = internshipRepository.findById(internshipId);  //查询对应数据库中主键为id的值的实体对象
            if (oi.isPresent()) {
                i = oi.get();
            }
        }
        Optional<Practice> nOp = practiceRepository.findByNum(num); //查询是否存在num的人员
        if (nOp.isPresent()) {
            if (i == null || !i.getPractice().getNum().equals(num)) {
                return CommonMethod.getReturnMessageError("编号已经存在，不能添加或修改！");
            }
        }
        if (i == null) {
            p = new Practice();
            p.setNum(num);

            practiceRepository.saveAndFlush(p);  //插入新的Person记录

            i = new Internship();   // 创建实体对象
            i.setPractice(p);
            internshipRepository.saveAndFlush(i);  //插入新的Student记录
            isNew = true;
        } else {
            p = i.getPractice();
            isNew = false;
        }
        if (!num.equals(p.getNum())) {   //如果人员编号变化，修改人员编号和登录账号
            p.setNum(num);  //设置属性
        }
        i.setStudent(student);
        p.setNum(num);
        p.setName(name);
        p.setTime(time1);
        p.setPlace(place);
        practiceRepository.save(p);
        i.setPosition(position);
        i.setUnit(unit);
        i.setAssessment(assessment);
        i.setEndTime(endTime);
        internshipRepository.save(i);
        systemService.modifyLog(i, isNew);

        return CommonMethod.getReturnData(i.getInternshipId());  // 将studentId返回前端
    }
    @PostMapping("/getSelfInternshipList")
    public DataResponse getSelfInternshipList(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if (studentId == null)
            studentId = 0;
        String numUnit = dataRequest.getString("numUnit");
        List<Internship> sList = internshipRepository.findByStudentNumUnit(numUnit, studentId);  //数据库查询操作
        List dataList = new ArrayList();

        if (sList == null || sList.size() == 0)
            return CommonMethod.getReturnData(dataList);
        for (int i = 0; i < sList.size(); i++) {

            dataList.add(getMapFromInternship(sList.get(i)));

        }
        return CommonMethod.getReturnData(dataList);
    }
}
