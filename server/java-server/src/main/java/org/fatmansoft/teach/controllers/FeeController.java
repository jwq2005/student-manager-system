package org.fatmansoft.teach.controllers;

import org.fatmansoft.teach.models.Fee;
import org.fatmansoft.teach.models.Student;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.payload.response.OptionItem;
import org.fatmansoft.teach.payload.response.OptionItemList;
import org.fatmansoft.teach.repository.FeeRepository;
import org.fatmansoft.teach.repository.StudentRepository;
import org.fatmansoft.teach.util.CommonMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/fee")//路由
public class FeeController {
    @Autowired
    private FeeRepository feeRepository;  //消费数据操作自动注入
    @Autowired
    private StudentRepository studentRepository;
   // public synchronized Integer getNewFeeId() {
     //   Integer id = feeRepository.getMaxId();  // 查询最大的id
       // if (id == null)
         //   id = 1;
        //else
          //  id = id + 1;
        //return id;
  //  }
    @PostMapping("/getFeeList")
    public DataResponse getScoreList(@Valid @RequestBody DataRequest dataRequest) {
        Integer studentId = dataRequest.getInteger("studentId");
        if(studentId == null)
            studentId = 0;
        List<Fee> sList = feeRepository.findListByStudent(studentId);  //数据库查询操作
        List dataList = new ArrayList();
        Map m;
        for (Fee s : sList) {
            m = new HashMap();
            m.put("feeId", s.getFeeId()+"");
            m.put("studentId",s.getStudent().getStudentId()+"");
            m.put("studentNum",s.getStudent().getPerson().getNum());
            m.put("studentName",s.getStudent().getPerson().getName());
            m.put("day",""+s.getDay());
            m.put("type",""+s.getType());
            m.put("money",""+s.getMoney());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }
    @PostMapping("/feeSave")
    public DataResponse scoreSave(@Valid @RequestBody DataRequest dataRequest) {
        Integer studentId = dataRequest.getInteger("studentId");

        double money = dataRequest.getDouble("money");
        String day=dataRequest.getString("day");
        String type=dataRequest.getString("type");
        Integer feeId = dataRequest.getInteger("feeId");
        Optional<Fee> op;
        Fee s = null;
        if(feeId != null) {
            op= feeRepository.findById(feeId);
            if(op.isPresent())
                s = op.get();
        }
        if(s == null) {
            s = new Fee();
            s.setStudent(studentRepository.findById(studentId).get());
        }
        s.setMoney(money);
        s.setDay(day);
        s.setType(type);
        feeRepository.save(s);
        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/feeDelete")
    public DataResponse feeDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer feeId = dataRequest.getInteger("feeId");
        Optional<Fee> op;
        Fee s = null;
        if(feeId != null) {
            op= feeRepository.findById(feeId);
            if(op.isPresent()) {
                s = op.get();
                feeRepository.delete(s);
            }
        }
        return CommonMethod.getReturnMessageOK();
    }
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
    @PostMapping("/getSelfFeeList")
    public DataResponse getSelfFeeList(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId == null)
            studentId = 0;
        List<Fee> sList = feeRepository.findListByStudent(studentId);  //数据库查询操作
        List dataList = new ArrayList();
        Map m;
        for (Fee s : sList) {
            m = new HashMap();
            m.put("feeId", s.getFeeId()+"");
            m.put("studentId",s.getStudent().getStudentId()+"");
            m.put("studentNum",s.getStudent().getPerson().getNum());
            m.put("studentName",s.getStudent().getPerson().getName());
            m.put("day",""+s.getDay());
            m.put("type",""+s.getType());
            m.put("money",""+s.getMoney());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }
}
