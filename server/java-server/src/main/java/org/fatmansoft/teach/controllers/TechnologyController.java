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
@RequestMapping("/api/technology")
public class TechnologyController {

    @Autowired
    private PracticeRepository practiceRepository;  //人员数据操作自动注入
    @Autowired
    private SystemService systemService;  //人员数据操作自动注入
    @Autowired
    private StudentRepository studentRepository;  //学生数据操作自动注入
    @Autowired
    private UserRepository userRepository;  //学生数据操作自动注入
    @Autowired
    private UserTypeRepository userTypeRepository; //用户类型数据操作自动注入
    @Autowired
    private BaseService baseService;   //基本数据处理数据操作自动注入
    @Autowired
    private TechnologyRepository technologyRepository;//创新实践数据自动注入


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

    public Map getMapFromTechnology(Technology s) {
        Map m = new HashMap();
        Practice p;
        if(s == null)
            return m;
        m.put("studentNum", s.getStudent().getPerson().getNum());
        m.put("studentName", s.getStudent().getPerson().getName());
        m.put("studentId", s.getStudent().getStudentId());

        p = s.getPractice();
        if(p == null)
            return m;
        m.put("technologyId", s.getTechnologyId());
        m.put("practiceId", p.getPracticeId());
        m.put("num",p.getNum());
        m.put("name",p.getName());
        m.put("time",p.getTime());
        m.put("place",p.getPlace());
        String isApply = s.getIsApply();
        m.put("isApply",isApply);
        m.put("isApplyName", ComDataUtil.getInstance().getDictionaryLabelByValue("BM3", isApply)); //性别类型的值转换成数据类型名

        return m;
    }

    @PostMapping("/getTechnologyList")
    public DataResponse getTechnologyList(@Valid @RequestBody DataRequest dataRequest) {
        Integer studentId = dataRequest.getInteger("studentId");
        if(studentId == null)
            studentId = 0;
        String numName = dataRequest.getString("numName");
        List<Technology> sList = technologyRepository.findByStudentNumName(numName, studentId);  //数据库查询操作
        List dataList = new ArrayList();

        if (sList == null || sList.size() == 0)
            return CommonMethod.getReturnData(dataList);
        for (int i = 0; i < sList.size(); i++) {

            dataList.add(getMapFromTechnology(sList.get(i)));

        }
        return CommonMethod.getReturnData(dataList);
    }

    /**
     * getTechnologyList 创新实践管理 点击查询按钮请求
     * 前台请求参数 numName 查询串
     * 返回前端 存储创新实践信息的 MapList 框架会自动将Map转换程用于前后台传输数据的Json对象，Map的嵌套结构和Json的嵌套结构类似
     *
     * @return
     */
    @PostMapping("/technologyDelete")
    @PreAuthorize(" hasRole('ADMIN')")
    public DataResponse technologyDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer technologyId = dataRequest.getInteger("technologyId");//获取technology—_id值
        Optional<Technology> op;
        Technology ip = null;
        if ((technologyId != null)) {
            op = technologyRepository.findById(technologyId);//查询获得实体对象
            if (op.isPresent()) {
                ip = op.get();
            }
        }
        if (ip != null) {
            Practice p = ip.getPractice();
            technologyRepository.delete(ip);
            practiceRepository.delete(p);
        }
        return CommonMethod.getReturnMessageOK();//通知前端操作正常
    }




    @PostMapping("/technologyEditSave")
    @PreAuthorize(" hasRole('ADMIN')")
    public DataResponse technologyEditSave(@Valid @RequestBody DataRequest dataRequest) {
        Integer technologyId  = dataRequest.getInteger("technologyId");
        Map form = dataRequest.getMap("form"); //参数获取Map对象
        Integer studentId = dataRequest.getInteger("studentId");
        String num = dataRequest.getString("num");
        String name = dataRequest.getString("name");
        String time = dataRequest.getString("time");
        String place = dataRequest.getString("place");
        String isApply = dataRequest.getString("isApply");

        Optional<Student> students = studentRepository.findByStudentStudentId(studentId);
        Student student = students.get();
        Technology s = null;
        Practice p;
        Optional<Technology> os;
        Integer practiceId;
        boolean isNew = false;
        if (technologyId != null) {
            os = technologyRepository.findById(technologyId);  //查询对应数据库中主键为id的值的实体对象
            if (os.isPresent()) {
                s = os.get();
            }
        }
        Optional<Practice> nOp = practiceRepository.findByNum(num); //查询是否存在num的人员
        if (nOp.isPresent()) {
            if (s == null || !s.getPractice().getNum().equals(num)) {
                return CommonMethod.getReturnMessageError("编号已经存在，不能添加或修改！");
            }
        }
        if (s == null) {
            p = new Practice();
            p.setNum(num);

            practiceRepository.saveAndFlush(p);  //插入新的Person记录

            s = new Technology();   // 创建实体对象
            s.setPractice(p);
            technologyRepository.saveAndFlush(s);  //插入新的Student记录
            isNew = true;
        } else {
            p = s.getPractice();
            isNew = false;
        }
        if (!num.equals(p.getNum())) {   //如果人员编号变化，修改人员编号和登录账号
            p.setNum(num);  //设置属性
        }
        s.setStudent(student);
        p.setNum(num);
        p.setName(name);
        p.setTime(time);
        p.setPlace(place);
        practiceRepository.save(p);
        s.setIsApply(isApply);
        technologyRepository.save(s);
        systemService.modifyLog(s, isNew);

        return CommonMethod.getReturnData(s.getTechnologyId());  // 将studentId返回前端
    }
    @PostMapping("/getSelfTechnologyList")
    public DataResponse getSelfTechnologyList(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId == null)
            studentId = 0;
        String numName = dataRequest.getString("numName");
        List<Technology> sList = technologyRepository.findByStudentNumName(numName, studentId);  //数据库查询操作
        List dataList = new ArrayList();

        if (sList == null || sList.size() == 0)
            return CommonMethod.getReturnData(dataList);
        for (int i = 0; i < sList.size(); i++) {

            dataList.add(getMapFromTechnology(sList.get(i)));

        }
        return CommonMethod.getReturnData(dataList);
    }
}





