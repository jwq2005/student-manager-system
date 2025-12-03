package org.fatmansoft.teach.controllers;

import org.fatmansoft.teach.models.Honor;
import org.fatmansoft.teach.models.Leave;
import org.fatmansoft.teach.models.Student;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.payload.response.OptionItem;
import org.fatmansoft.teach.payload.response.OptionItemList;
import org.fatmansoft.teach.repository.LeaveRepository;
import org.fatmansoft.teach.repository.StudentRepository;
import org.fatmansoft.teach.repository.UserRepository;
import org.fatmansoft.teach.util.ComDataUtil;
import org.fatmansoft.teach.util.CommonMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/leave")
public class LeaveController {

    @Autowired
    private LeaveRepository leaveRepository;
    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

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

//两个存两个取
//学生页面申请请假
    @PostMapping("/getLeaveList1")
    public DataResponse getLeaveList1(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId == null)
            studentId = 0;
        List<Leave> sList = leaveRepository.findByStudentId(studentId);  //数据库查询操作
        List dataList = new ArrayList();
        Map m;
        for (Leave s : sList) {
            m = new HashMap();
            m.put("leaveId", s.getLeaveId());
            m.put("day1",s.getDay1());
            m.put("day2",s.getDay2());
            m.put("time1",s.getTime1());
            m.put("time2",s.getTime2());
            m.put("reason",s.getReason());
            m.put("phone",s.getPhone());
            String editStatus = s.getEditStatus();
            m.put("editStatus",editStatus);
            m.put("editStatusName", ComDataUtil.getInstance().getDictionaryLabelByValue("XBMagree", editStatus)); //性别类型的值转换成数据类型名

            dataList.add(m);
        }
    return CommonMethod.getReturnData(dataList);
    }
    @PostMapping("/getLeaveList2")
    public DataResponse getLeaveList2(@Valid @RequestBody DataRequest dataRequest) {
        Integer studentId = dataRequest.getInteger("studentId");
        if(studentId == null)
            studentId = 0;
        String numName = dataRequest.getString("numName");
        List<Leave> sList = leaveRepository.findByStudentNumName(numName, studentId);  //数据库查询操作
        List dataList = new ArrayList();

        if (sList == null || sList.size() == 0)
            return CommonMethod.getReturnData(dataList);

        Map m;
        for (Leave s : sList) {
            m = new HashMap();
            m.put("leaveId", s.getLeaveId()+"");
            m.put("studentId", s.getStudent().getStudentId()+"");
            m.put("studentNum",""+s.getStudent().getPerson().getNum());
            m.put("studentName",""+s.getStudent().getPerson().getName());
            m.put("day1",""+s.getDay1());
            m.put("day2",""+s.getDay2());
            m.put("time1",""+s.getTime1());
            m.put("time2",""+s.getTime2());
            m.put("reason",""+s.getReason());
            m.put("phone",""+s.getPhone());
            String editStatus = s.getEditStatus();
            m.put("editStatus",editStatus);
            m.put("editStatusName", ComDataUtil.getInstance().getDictionaryLabelByValue("XBMagree", editStatus));
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }
    @PostMapping("/leaveSave1")
    @PreAuthorize(" hasRole('STUDENT')")
    public DataResponse leaveSave1(@Valid @RequestBody DataRequest dataRequest) {
        Integer leaveId = dataRequest.getInteger("leaveId");
        Leave s=null;
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);  // 查询获得 Student对象
        Student student = sOp.get();
        Integer studentId = student.getStudentId();
       // Integer studentId = dataRequest.getInteger("studentId");
        Map form = dataRequest.getMap("form"); //参数获取Map对象
        String time1= dataRequest.getString("time1");
        String time2= dataRequest.getString("time2");
        String day1= dataRequest.getString("day1");
        String day2= dataRequest.getString("day2");
        String reason= dataRequest.getString("reason");
        String phone = dataRequest.getString("phone");
        String editStatus ="审批中";
        Optional<Leave> op;
        if(leaveId != null) {
            op= leaveRepository.findById(leaveId);
            if(op.isPresent())
                s = op.get();
        }
        if(s == null) {
            s = new Leave();
            s.setStudent(studentRepository.findById(studentId).get());
        }
        s.setDay1(day1);
        s.setDay2(day2);
        s.setTime1(time1);
        s.setTime2(time2);
        s.setReason(reason);
        s.setPhone(phone);
        s.setEditStatus(editStatus);
        leaveRepository.save(s);
        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/leaveSave2")
    public DataResponse leaveSave2(@Valid @RequestBody DataRequest dataRequest) {
        Integer studentId = dataRequest.getInteger("studentId");
        String time1= dataRequest.getString("time1");
        String time2= dataRequest.getString("time2");
        String day1= dataRequest.getString("day1");
        String day2= dataRequest.getString("day2");
        String reason= dataRequest.getString("reason");
        String phone = dataRequest.getString("phone");
        String editStatus = dataRequest.getString("editStatus");
        Integer leaveId = dataRequest.getInteger("leaveId");
        Optional<Student> students = studentRepository.findByStudentStudentId(studentId);
        Student student = students.get();
        Optional<Leave> op;
        Leave s = null;
        if(leaveId != null) {
            op= leaveRepository.findById(leaveId);
            if(op.isPresent())
                s = op.get();
        }

        s.setStudent(studentRepository.findById(studentId).get());
        s.setEditStatus(editStatus);
        leaveRepository.save(s);
        return CommonMethod.getReturnData(s.getLeaveId());  // 将studentId返回前端

    }
    @PostMapping("/leaveDelete")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse leaveDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer leaveId = dataRequest.getInteger("leaveId");
        Optional<Leave> op;
        Leave s = null;
        if(leaveId != null) {
            op= leaveRepository.findById(leaveId);
            if(op.isPresent()) {
                s = op.get();
                leaveRepository.delete(s);
            }
        }
        return CommonMethod.getReturnMessageOK();
    }

//    @PostMapping("add")
//    public Leave add(@RequestParam("student") String student,@RequestParam("day1") String day1,
//                     @RequestParam("time1") String time1,@RequestParam("day2") String day2,
//                     @RequestParam("time2") String time2,@RequestParam("reason") String reason,@RequestParam("phone") String phone) {
//        Leave leave = new Leave();
//       // leave.setStudent(student);
//        leave.setDay1(day1);
//        leave.setDay2(day2);
//        leave.setTime1(time1);
//        leave.setTime2(time2);
//        leave.setReason(reason);
//        leave.setPhone(phone);
//        leave.setEditStatus("");
//        leaveRepository.save(leave);
//        return leave;
//
//    }


//    @GetMapping( "add")
//    public Leave exportVisitorInfoList(Student student,String day1,String time1,String day2,String time2,String reason,String phone){
//        Leave leave = new Leave();
//        leave.setStudent(student);
//        leave.setDay1(day1);
//        leave.setDay1(time1);
//        leave.setDay1(day2);
//        leave.setDay1(time2);
//        leave.setReason(reason);
//        leave.setPhone(phone);
//        leave.setAgreeStatus("");
//        leaveRepository.save(leave);
//
//        return leave;
//    }
//    @PostMapping("/add")//管理员获取学生的申请信息学生（在选课界面点击申请后管理员看到的leavetable里就多出一条leave）
//    protected void doPost(HttpServletRequest request)
//            throws ServletException, IOException {
//        Leave leave = new Leave();
//        leave.setDay1(httpServletRequest.getParameter("day1"));
//
//    }
//    public Student postFrom(HttpServletRequest httpServletRequest) {
//        Student student = new Student();
//        student.setName(httpServletRequest.getParameter("name"));
//        student.setAge(httpServletRequest.getParameter("age"));
//        return student;
//    }
//    @PostMapping("/add")//管理员获取学生的申请信息学生（在选课界面点击申请后管理员看到的leavetable里就多出一条leave）
//    public DataResponse add(@Valid @RequestParam DataRequest dataRequest){
//        Integer userId = CommonMethod.getUserId();
//        Optional<Student> sOp = studentRepository.findByUserId(userId);  // 查询获得 Student对象
//        Student student = sOp.get();
//
//
//        Integer studentId = student.getStudentId();
//
//        List<Leave> leavesOp = leaveRepository.findByStudentId(studentId);  // 查询获得 Student对象
//
//     Leave leave = new Leave();
////        leave.setStudent(student);
////        leave.setDay1(httpServletRequest.getParameter("day1"));
////        student.setAge(httpServletRequest.getParameter("age"));
////        return student;
////管理员要接收到学生填的信息
//
//        String day1=@RequestParam("day1");
//        leave.setStudent(student);
//        leave.setDay1(day1);
//        leave.setDay2("");
//        leave.setTime1("");
//        leave.setTime2("");
//        leave.setAgreeStatus("");
//        leaveRepository.save(leave);
//        return CommonMethod.getReturnMessageOK();
//    }


}

