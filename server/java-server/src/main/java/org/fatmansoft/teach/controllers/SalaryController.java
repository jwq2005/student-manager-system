package org.fatmansoft.teach.controllers;

import org.fatmansoft.teach.models.Salary;
import org.fatmansoft.teach.models.Teacher;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.payload.response.OptionItem;
import org.fatmansoft.teach.payload.response.OptionItemList;
import org.fatmansoft.teach.repository.SalaryRepository;
import org.fatmansoft.teach.repository.TeacherRepository;
import org.fatmansoft.teach.util.CommonMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/salary")
public class SalaryController {
    @Autowired
    private SalaryRepository salaryRepository;
    @Autowired
    private TeacherRepository teacherRepository;


    @PostMapping("/getTeacherItemOptionList")
    public OptionItemList getTeacherItemOptionList(@Valid @RequestBody DataRequest dataRequest) {
        List<Teacher> sList = teacherRepository.findTeacherListByNumName("");  //数据库查询操作
        OptionItem item;
        List<OptionItem> itemList = new ArrayList();
        for (Teacher s : sList) {
            itemList.add(new OptionItem( s.getTeacherId(),s.getTeacherId()+"", s.getPerson().getNum()+"-"+s.getPerson().getName()));
        }
        return new OptionItemList(0, itemList);
    }
    @PostMapping("/getSalaryList")
    public DataResponse getSalaryList(@Valid @RequestBody DataRequest dataRequest){

        Integer teacherId=dataRequest.getInteger("teacherId");
        if(teacherId==null)
            teacherId=0;
        List<Salary> sList =salaryRepository.findByTeacherId(teacherId);
        List dataList=new ArrayList();
        Map m;
        for(Salary s: sList){
            m = new HashMap();
            m.put("salaryId",s.getSalaryId()+"");
            m.put("teacherId",s.getTeacher().getTeacherId()+"");
            m.put("teacherNum",s.getTeacher().getPerson().getNum()+"");
            m.put("teacherName",s.getTeacher().getPerson().getName()+"");
            m.put("date",s.getDate()+"");
            m.put("basicSalary",s.getBasicSalary()+"");
            m.put("deductedWage",s.getDeductedWage()+"");
            m.put("bonus",""+s.getBonus());
            m.put("fax",""+s.getFax());
            m.put("finalWage",""+s.getFinalWage());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }
    @PostMapping("/salarySave")
    public DataResponse salarySave(@Valid @RequestBody DataRequest dataRequest) {

        Integer teacherId=dataRequest.getInteger("teacherId");
        String date = dataRequest.getString("date");
        Integer basicSalary= dataRequest.getInteger("basicSalary");
        Integer deductedWage= dataRequest.getInteger("deductedWage");
        Integer bonus = dataRequest.getInteger("bonus");
        Double fax = dataRequest.getDouble("fax");
        Double finalWage = dataRequest.getDouble("finalWage");
        Integer salaryId = dataRequest.getInteger("salaryId");
        Optional<Salary> op;
        Salary s = null;
        if(salaryId != null) {
            op=salaryRepository.findById(salaryId);
            if(op.isPresent())
                s = op.get();
        }
        if(s == null) {
            s = new Salary();

            s.setTeacher(teacherRepository.findById(teacherId).get());
        }
        s.setDate(date);
        s.setBasicSalary(basicSalary);
        s.setDeductedWage(deductedWage);
        s.setBonus(bonus);
        salaryRepository.save(s);
        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/salaryDelete")
    public DataResponse salaryDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer salaryId = dataRequest.getInteger("salaryId");
        Optional<Salary> op;
        Salary s = null;
        if(salaryId != null) {
            op= salaryRepository.findById(salaryId);
            if(op.isPresent()) {
                s = op.get();
                salaryRepository.delete(s);
            }
        }
        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/getSelfSalaryList")
    public DataResponse getSelfSalaryList(@Valid @RequestBody DataRequest dataRequest){
        Integer userId = CommonMethod.getUserId();
        Optional<Teacher> tOp = teacherRepository.findByUserId(userId);
        Teacher teacher = tOp.get();
        Integer teacherId=teacher.getTeacherId();
        if(teacherId==null)
            teacherId=0;
        List<Salary> sList =salaryRepository.findByTeacherId(teacherId);
        List dataList=new ArrayList();
        Map m;
        for(Salary s: sList){
            m = new HashMap();
            m.put("salaryId",s.getSalaryId()+"");
            m.put("teacherId",s.getTeacher().getTeacherId()+"");
            m.put("date",s.getDate()+"");
            m.put("basicSalary",s.getBasicSalary()+"");
            m.put("deductedWage",s.getDeductedWage()+"");
            m.put("bonus",""+s.getBonus());
            m.put("fax",""+s.getFax());
            m.put("finalWage",""+s.getFinalWage());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

}
