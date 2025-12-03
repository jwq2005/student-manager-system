package org.fatmansoft.teach.controllers;
import org.fatmansoft.teach.models.Preschool;
import org.fatmansoft.teach.models.Student;

import org.fatmansoft.teach.models.*;

import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.payload.response.OptionItem;
import org.fatmansoft.teach.payload.response.OptionItemList;
import org.fatmansoft.teach.repository.PreschoolRepository;
import org.fatmansoft.teach.repository.StudentRepository;
import org.fatmansoft.teach.util.CommonMethod;
import org.fatmansoft.teach.util.DateTimeTool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.fatmansoft.teach.service.BaseService;
import org.fatmansoft.teach.service.StudentService;
import org.fatmansoft.teach.service.SystemService;

import javax.validation.Valid;
import java.util.*;


@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/preschool")
public class PreschoolController {

    @Autowired
    private PreschoolRepository preschoolRepository;
    @Autowired
    private StudentRepository studentRepository;


/*
    public List getPreschoolMapList(String numName) {
        List dataList = new ArrayList();
        List<Preschool> sList = preschoolRepository.findPreschoolListByNumName(numName);  //数据库查询操作
        if (sList == null || sList.size() == 0)
            return dataList;
        for (int i = 0; i < sList.size(); i++) {
            dataList.add(getMapFromPreschool(sList.get(i)));
        }
        return dataList;
    }
*/
/*
    @PostMapping("/getPreschoolList")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse getPreschoolList(@Valid @RequestBody DataRequest dataRequest) {
        String numName = dataRequest.getString("numName");
        List dataList = getPreschoolMapList(numName);
        return CommonMethod.getReturnData(dataList);  //按照测试框架规范会送Map的list
    }*/

    @PostMapping("/getStudentItemOptionList")
    public OptionItemList getStudentItemOptionList(@Valid @RequestBody DataRequest dataRequest) {
        List<Student> sList = studentRepository.findStudentListByNumName(""); //数据库查询操作
        OptionItem item;
        List<OptionItem> itemList = new ArrayList();
        for (Student s : sList) {
            itemList.add(new OptionItem( s.getStudentId(),s.getStudentId()+"", s.getPerson().getNum()+"-"+s.getPerson().getName()));
        }
        return new OptionItemList(0, itemList);
    }
/*
    @PostMapping("/preschoolDelete")
    public DataResponse preschoolDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer preschoolId = dataRequest.getInteger("preschoolId");  //获取student_id值
        preschoolId = null;
        Preschool s = null;
        Optional<Preschool> op;
        if (preschoolId != null) {
            op = preschoolRepository.findById(preschoolId);   //查询获得实体对象
            if (op.isPresent()) {
                s = op.get();
            }
        }
        if (s != null) {
            Optional<User> uOp = userRepository.findByPersonPersonId(s.getPerson().getPersonId()); //查询对应该学生的账户
            if (uOp.isPresent()) {
                userRepository.delete(uOp.get()); //删除对应该学生的账户
            }

        }
        return CommonMethod.getReturnMessageOK();  //通知前端操作正常
    }
*/

    @PostMapping("/getPreschoolList")
    public DataResponse getPreschoolList(@Valid @RequestBody DataRequest dataRequest) {
//        Integer preschoolId = dataRequest.getInteger("preschoolId");
//        if(preschoolId == null)
//            preschoolId = 0;
        Integer studentId = dataRequest.getInteger("studentId");
        if(studentId == null)
            studentId = 0;
        List<Preschool> sList = preschoolRepository.findByStudentId(studentId);
        //List<Preschool> sList = preschoolRepository.findAll();  //数据库查询操作
        List dataList = new ArrayList();
        Map m;
        for (Preschool s : sList) {
            m = new HashMap();
            m.put("preschoolId", s.getPreschoolId()+"");
            m.put("studentId",s.getStudent().getStudentId()+"");
            m.put("num",s.getStudent().getPerson().getNum());
            m.put("name",s.getStudent().getPerson().getName());

            m.put("phone",s.getStudent().getPerson().getPhone());
            m.put("address",s.getStudent().getPerson().getAddress());

            m.put("prim",""+s.getPrim());
            m.put("junior",""+s.getJunior());
            m.put("senior",""+s.getSenior());
            m.put("province",""+s.getProvince());
            m.put("entranceExam",""+s.getEntranceExam());
            m.put("rank",""+s.getRank());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }
//    @PostMapping("/getPreschoolList")
//    public DataResponse getPreschoolList(@Valid @RequestBody DataRequest dataRequest) {
////        Integer preschoolId = dataRequest.getInteger("preschoolId");
////        if(preschoolId == null)
////            preschoolId = 0;
//
//        Integer studentId = dataRequest.getInteger("studentId");
//        if(studentId == null)
//            studentId = 0;
//        List<Preschool> sList = preschoolRepository.findByPreschoolId(studentId);  //数据库查询操作
//        List dataList = new ArrayList();
//        Map m;
//        for (Preschool s : sList) {
//            m = new HashMap();
//            m.put("preschoolId", s.getPreschoolId()+"");
//            m.put("studentId",s.getStudent().getStudentId()+"");
//            m.put("num",s.getStudent().getPerson().getNum());
//            m.put("name",s.getStudent().getPerson().getName());
//
//            // m.put("phone",s.getStudent().getPerson().getPhone());
//            m.put("phone",s.getStudent().getPerson().getPhone());
//            m.put("address",s.getStudent().getPerson().getAddress());
//
//            m.put("prim",""+s.getPrim());
//            m.put("junior",""+s.getJunior());
//            m.put("senior",""+s.getSenior());
//            m.put("province",""+s.getProvince());
//            m.put("entranceExam",""+s.getEntranceExam());
//            m.put("rank",""+s.getRank());
//            dataList.add(m);
//        }
//        return CommonMethod.getReturnData(dataList);
//    }


    @PostMapping("/preschoolSave")
    public DataResponse preschoolSave(@Valid @RequestBody DataRequest dataRequest) {

        String prim = dataRequest.getString("prim");
        String junior = dataRequest.getString("junior");
        String senior = dataRequest.getString("senior");
        String province = dataRequest.getString("province");
        String entranceExam = dataRequest.getString("entranceExam");
        String rank = dataRequest.getString("rank");
        String num = dataRequest.getString("num");



        Integer preschoolId = dataRequest.getInteger("preschoolId");
        Optional<Preschool> op;
        Preschool s = null;
        if(preschoolId != null) {
            op= preschoolRepository.findById(preschoolId);
            if(op.isPresent())
                s = op.get();
        }
        Optional<Student> nOp = studentRepository.findByPersonNum(num); //查询是否存在num的人员
        if (!(nOp.isPresent())) {
            return CommonMethod.getReturnMessageError("学生不存在，不能添加或修改！");

        }
        Student student = nOp.get();
//        Integer studentId = student.getStudentId();
//        Optional<Student> sOp = studentRepository.findById(studentId); //查询是否存在num的人员
//        if (sOp.isPresent()) {
//            return CommonMethod.getReturnMessageError("学生不存在，不能添加或修改！");
//
//        }
        if(s == null) {
            s = new Preschool();
            s.setStudent(student);

        }
        s.setPrim(prim);
        s.setJunior(junior);
        s.setSenior(senior);
        s.setProvince(province);
        s.setEntranceExam(entranceExam);
        s.setRank(rank);
        preschoolRepository.save(s);
        return CommonMethod.getReturnMessageOK();
    }


    @PostMapping("/preschoolDelete")
    public DataResponse preschoolDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer preschoolId = dataRequest.getInteger("preschoolId");
        Optional<Preschool> op;
        Preschool s = null;
        if(preschoolId != null) {
            op= preschoolRepository.findById(preschoolId);
            if(op.isPresent()) {
                s = op.get();
                preschoolRepository.delete(s);
            }
        }
        return CommonMethod.getReturnMessageOK();
    }

    @PostMapping("/getPreschoolInfo")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse getPreschoolInfo(@Valid @RequestBody DataRequest dataRequest) {
        Integer preschoolId = dataRequest.getInteger("preschoolId");
        Preschool s = null;
        Optional<Preschool> op;
        if (preschoolId != null) {
            op = preschoolRepository.findById(preschoolId); //根据学生主键从数据库查询学生的信息
            if (op.isPresent()) {
                s = op.get();
            }
        }
        return CommonMethod.getReturnData(getMapFromPreschool(s)); //这里回传包含学生信息的Map对象
    }
/*
    @PostMapping("/getPreschoolInfo")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse getPreschoolInfo(@Valid @RequestBody DataRequest dataRequest) {
        Integer preschoolId = dataRequest.getInteger("preschoolId");
        Preschool s = null;
        Optional<Preschool> op;
        if (preschoolId != null) {
            op = preschoolRepository.findById(preschoolId); //根据学生主键从数据库查询学生的信息
            if (op.isPresent()) {
                s = op.get();
            }
        }
        return CommonMethod.getReturnData(getMapFromPreschool(s)); //这里回传包含学生信息的Map对象
    }*/
    public Map getMapFromPreschool(Preschool s) {
        Map m = new HashMap();
        if(s == null)
            return m;
        m.put("num",s.getStudent().getPerson().getNum());
        m.put("name",s.getStudent().getPerson().getName());
        m.put("prim",s.getPrim());
        m.put("junior",s.getJunior());
        m.put("senior",s.getSenior());
        m.put("province",s.getProvince());
        m.put("preschoolId", s.getPreschoolId());
        m.put("phone",s.getStudent().getPerson().getPhone());
        m.put("address",s.getStudent().getPerson().getAddress());
        m.put("entranceExam",s.getEntranceExam());
        m.put("rank",s.getRank());

        return m;
    }
}
