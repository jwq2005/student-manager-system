package org.fatmansoft.teach.controllers;

import org.fatmansoft.teach.models.*;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.payload.response.OptionItem;
import org.fatmansoft.teach.payload.response.OptionItemList;
import org.fatmansoft.teach.repository.*;
import org.fatmansoft.teach.util.CommonMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    @Autowired
    private AttendanceRepository attendanceRepository;
    @Autowired
    private ScoreRepository scoreRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private TeacherCourseRepository teacherCourseRepository;
    @Autowired
    private CourseRepository courseRepository;
    @PostMapping("/getTeacherCourseItemOptionList")
    public OptionItemList getCourseItemOptionList(@Valid @RequestBody DataRequest dataRequest) {
        List<TeacherCourse> sList = teacherCourseRepository.findAll();  //数据库查询操作
        OptionItem item;
        List<OptionItem> itemList = new ArrayList();
        for (TeacherCourse c : sList) {
            itemList.add(new OptionItem(c.getTeacherCourseId(),c.getTeacherCourseId()+"", c.getNumber()+"-"+c.getCourse().getCourseName()));
        }
        return new OptionItemList(0, itemList);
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
    @PostMapping("/getAttendanceList")
    public DataResponse getAttendanceList(@Valid @RequestBody DataRequest dataRequest){
        Integer teacherCourseId=dataRequest.getInteger("teacherCourseId");
        if(teacherCourseId==null)
            teacherCourseId=0;
        Integer studentId=dataRequest.getInteger("studentId");
        if(studentId==null)
            studentId=0;
        List<Attendance> sList =attendanceRepository.findAll();
        List dataList=new ArrayList();
        Map m;
        for(Attendance s: sList){
            m = new HashMap();
            m.put("attendanceId",s.getAttendanceId()+"");
            m.put("studentId",s.getStudent().getStudentId()+"");
            m.put("courseName",s.getTeacherCourse().getCourse().getCourseName()+"");
            m.put("courseNumber",s.getTeacherCourse().getNumber()+"");
            m.put("teacherCourseId",s.getTeacherCourse().getTeacherCourseId()+"");
            m.put("studentNum",s.getStudent().getPerson().getNum());
            m.put("studentName",s.getStudent().getPerson().getName());
            m.put("absenceNum",""+s.getAbsenceNum());
            m.put("leaveNum",""+s.getLeaveNum());
            m.put("presentAll",""+s.getPresentAll());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }
    @PostMapping("/attendanceSave")
    public DataResponse attendanceSave(@Valid @RequestBody DataRequest dataRequest) {
        Integer teacherCourseId=dataRequest.getInteger("teacherCourseId");
        Integer studentId=dataRequest.getInteger("studentId");
        List<Score> scoresOp = scoreRepository.findByStudentTeacherCourseId(studentId, teacherCourseId);
        if(scoresOp.isEmpty()){
            return CommonMethod.getReturnMessageError("该生尚未选择过此课程！");

        }
        String leaveNum = dataRequest.getString("leaveNum");
        String absenceNum= dataRequest.getString("absenceNum");
        String presentAll= dataRequest.getString("presentAll");
        Integer attendanceId = dataRequest.getInteger("attendanceId");
        Optional<Attendance> op;
        Attendance s = null;
        if(attendanceId != null) {
            op= attendanceRepository.findById(attendanceId);
            if(op.isPresent())
                s = op.get();
        }
        if(s == null) {
            s = new Attendance();
            s.setTeacherCourse(teacherCourseRepository.findById(teacherCourseId).get());
            s.setStudent(studentRepository.findById(studentId).get());
        }
        s.setAbsenceNum(absenceNum);
        s.setLeaveNum(leaveNum);
        s.setPresentAll(presentAll);
        attendanceRepository.save(s);
        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/attendanceDelete")
    public DataResponse attendanceDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer attendanceId = dataRequest.getInteger("attendanceId");
        Optional<Attendance> op;
        Attendance s = null;
        if(attendanceId != null) {
            op= attendanceRepository.findByAttendanceId(attendanceId);
            if(op.isPresent()) {
                s = op.get();
                attendanceRepository.delete(s);
            }
        }
        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/getSelfAttendanceList")
    public DataResponse getSelfAttendanceList(@Valid @RequestBody DataRequest dataRequest){
        Integer teacherCourseId=dataRequest.getInteger("teacherCourseId");
        if(teacherCourseId==null)
            teacherCourseId=0;
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId==null)
            studentId=0;
        List<Attendance> sList =attendanceRepository.findByStudentId(studentId);
        List dataList=new ArrayList();
        Map m;
        for(Attendance s: sList){
            m = new HashMap();
            m.put("attendanceId",s.getAttendanceId()+"");
            m.put("studentId",s.getStudent().getStudentId()+"");
            m.put("courseName",s.getTeacherCourse().getCourse().getCourseName()+"");
            m.put("teacherCourseId",s.getTeacherCourse().getTeacherCourseId()+"");

            m.put("absenceNum",""+s.getAbsenceNum());
            m.put("leaveNum",""+s.getLeaveNum());
            m.put("presentAll",""+s.getPresentAll());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }
}





