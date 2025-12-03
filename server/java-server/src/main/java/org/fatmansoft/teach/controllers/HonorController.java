package org.fatmansoft.teach.controllers;

import org.fatmansoft.teach.models.Honor;
import org.fatmansoft.teach.models.Student;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.payload.response.OptionItem;
import org.fatmansoft.teach.payload.response.OptionItemList;
import org.fatmansoft.teach.repository.HonorRepository;
import org.fatmansoft.teach.repository.StudentRepository;
import org.fatmansoft.teach.repository.UserRepository;
import org.fatmansoft.teach.repository.UserTypeRepository;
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
@RequestMapping("/api/honor")
public class HonorController {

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
    private HonorRepository honorRepository;//创新实践数据自动注入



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

    public Map getMapFromHonor(Honor h) {
        Map m = new HashMap();
        if(h == null)
            return m;
        m.put("studentNum", h.getStudent().getPerson().getNum());
        m.put("studentName", h.getStudent().getPerson().getName());
        m.put("studentId", h.getStudent().getStudentId());
        m.put("honorId", h.getHonorId());
        m.put("num",h.getNum());
        m.put("name",h.getName());
        m.put("time",h.getTime());
        m.put("unit",h.getUnit());

        String category = h.getCategory();
        m.put("category",category);
        m.put("categoryName", ComDataUtil.getInstance().getDictionaryLabelByValue("HOR", category)); //性别类型的值转换成数据类型名
        String grade = h.getGrade();
        m.put("grade",grade);
        m.put("gradeName", ComDataUtil.getInstance().getDictionaryLabelByValue("ORM", grade));
        return m;
    }

    @PostMapping("/getHonorList")
    public DataResponse getHonorList(@Valid @RequestBody DataRequest dataRequest) {
        Integer studentId = dataRequest.getInteger("studentId");
        if(studentId == null)
            studentId = 0;
        String numName = dataRequest.getString("numName");
        List<Honor> sList = honorRepository.findByStudentNumName(numName, studentId);  //数据库查询操作
        List dataList = new ArrayList();

        if (sList == null || sList.size() == 0)
            return CommonMethod.getReturnData(dataList);
        for (int i = 0; i < sList.size(); i++) {

            dataList.add(getMapFromHonor(sList.get(i)));

        }

        return CommonMethod.getReturnData(dataList);
    }

    @PostMapping("/honorDelete")
    @PreAuthorize(" hasRole('ADMIN')")
    public DataResponse honorDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer honorId = dataRequest.getInteger("honorId");//获取socialPractice—_id值
        Optional<Honor> op;
        Honor h = null;
        if ((honorId != null)) {
            op = honorRepository.findById(honorId);//查询获得实体对象
            if (op.isPresent()) {
                h = op.get();
            }
        }
        if (h != null) {
            honorRepository.delete(h);
        }
        return CommonMethod.getReturnMessageOK();//通知前端操作正常
    }




    @PostMapping("/honorEditSave")
    @PreAuthorize(" hasRole('ADMIN')")
    public DataResponse honorEditSave(@Valid @RequestBody DataRequest dataRequest) {
        Integer honorId  = dataRequest.getInteger("honorId");
        Map form = dataRequest.getMap("form"); //参数获取Map对象
        Integer studentId = dataRequest.getInteger("studentId");
        String num = dataRequest.getString("num");
        String name = dataRequest.getString("name");
        String time = dataRequest.getString("time");
        String unit = dataRequest.getString("unit");
        String grade = dataRequest.getString("grade");
        String category = dataRequest.getString("category");

        Optional<Student> students = studentRepository.findByStudentStudentId(studentId);
        Student student = students.get();
        Honor h = null;
        Optional<Honor> os;
        boolean isNew = false;
        if (honorId != null) {
            os = honorRepository.findById(honorId);  //查询对应数据库中主键为id的值的实体对象
            if (os.isPresent()) {
                h = os.get();
            }
        }

       Optional<Honor> nOp = honorRepository.findByNum(num); //查询是否存在num的人员
        if (nOp.isPresent() ) {
            if (h == null || !h.getNum().equals(num)) {
                return CommonMethod.getReturnMessageError("编号已经存在，不能添加或修改！");
            }
        }
        if (h == null) {

            h = new Honor();   // 创建实体对象
            honorRepository.saveAndFlush(h);  //插入新的Student记录
            isNew = true;
        } else {
            isNew = false;
        }
        if (!num.equals(h.getNum())) {   //如果人员编号变化，修改人员编号和登录账号
            h.setNum(num);  //设置属性
        }

        h.setStudent(student);
        h.setNum(num);
        h.setName(name);
        h.setTime(time);
        h.setUnit(unit);
        h.setGrade(grade);
        h.setCategory(category);
        honorRepository.save(h);
        systemService.modifyLog(h, isNew);

        return CommonMethod.getReturnData(h.getHonorId());  // 将studentId返回前端
    }
    @PostMapping("/getSelfHonorList")
    public DataResponse getSelfHonorList(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId == null)
            studentId = 0;
        String numName = dataRequest.getString("numName");
        List<Honor> sList = honorRepository.findByStudentNumName(numName, studentId);  //数据库查询操作
        List dataList = new ArrayList();

        if (sList == null || sList.size() == 0)
            return CommonMethod.getReturnData(dataList);
        for (int i = 0; i < sList.size(); i++) {

            dataList.add(getMapFromHonor(sList.get(i)));

        }

        return CommonMethod.getReturnData(dataList);
    }
}






