package org.fatmansoft.teach.controllers;

import org.apache.poi.xssf.usermodel.*;
import org.fatmansoft.teach.models.*;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.payload.response.OptionItem;
import org.fatmansoft.teach.payload.response.OptionItemList;
import org.fatmansoft.teach.repository.*;
import org.fatmansoft.teach.service.BaseService;
import org.fatmansoft.teach.service.SystemService;
import org.fatmansoft.teach.util.CommonMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import javax.validation.Valid;
import java.util.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/teacherCourse")
public class TeacherCourseController {
    @Autowired
    private TeacherCourseRepository teacherCourseRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private ScoreRepository scoreRepository;  //成绩数据操作自动注入


    @PostMapping("/getTeacherItemOptionList")
    public OptionItemList getTeacherItemOptionList(@Valid @RequestBody DataRequest dataRequest) {
        List<Teacher> tList = teacherRepository.findTeacherListByNumName("");  //数据库查询操作
        OptionItem item;
        List<OptionItem> itemList = new ArrayList();
        for (Teacher t : tList) {
            itemList.add(new OptionItem( t.getTeacherId(),t.getTeacherId()+"", t.getPerson().getNum()+"-"+t.getPerson().getName()));
        }
        return new OptionItemList(0, itemList);
    }
    @PostMapping("/getCourseItemOptionList")
    public OptionItemList getCourseItemOptionList(@Valid @RequestBody DataRequest dataRequest) {
        List<Course> sList = courseRepository.findAll();  //数据库查询操作
        OptionItem item;
        List<OptionItem> itemList = new ArrayList();
        for (Course c : sList) {
            itemList.add(new OptionItem(c.getCourseId(),c.getCourseId()+"", c.getCourseNum()+"-"+c.getCourseName()));
        }
        return new OptionItemList(0, itemList);
    }


    @PostMapping("/getTeacherCourseList")
    public DataResponse getTeacherCourseList(@Valid @RequestBody DataRequest dataRequest) {
        Integer teacherId = dataRequest.getInteger("teacherId");
        if(teacherId == null)
            teacherId = 0;
        Integer courseId = dataRequest.getInteger("courseId");
        if(courseId == null)
            courseId = 0;
        List<TeacherCourse> sList = teacherCourseRepository.findByTeacherCourse(teacherId, courseId);  //数据库查询操作
        List dataList = new ArrayList();
        Map m;
        for (TeacherCourse s : sList) {
            m = new HashMap();
            m.put("teacherCourseId", s.getTeacherCourseId()+"");
            m.put("teacherId",s.getTeacher().getTeacherId()+"");
            m.put("courseId",s.getCourse().getCourseId()+"");
            m.put("teacherNum",s.getTeacher().getPerson().getNum());
            m.put("teacherName",s.getTeacher().getPerson().getName());
            m.put("courseName",s.getCourse().getCourseName());
            m.put("courseNum",s.getCourse().getCourseNum());
            m.put("number",s.getNumber());
            m.put("courseProperty",s.getCourse().getCourseProperty());
            m.put("courseNature",s.getCourse().getCourseNature());
            m.put("totalHours",s.getCourse().getTotalHours());
            m.put("time",s.getTime());
            m.put("place",s.getPlace());
            m.put("openingUnit",s.getCourse().getOpeningUnit());
            m.put("credit",s.getCourse().getCredit());
            if(s.getCourse().getPreCourse() != null){
                m.put("preCourseName",s.getCourse().getPreCourse().getCourseName());
            }
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);

    }

    @PostMapping("/getSelfTeacherCourseList")
    public DataResponse getSelfTeacherCourseList(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Teacher> tOp = teacherRepository.findByUserId(userId);
        Teacher teacher = tOp.get();
        Integer teacherId=teacher.getTeacherId();
        List<TeacherCourse> sList = teacherCourseRepository.findByTeacherTeacherId(teacherId);  //数据库查询操作
        List dataList = new ArrayList();
        Map m;
        for (TeacherCourse s : sList) {
            m = new HashMap();
            m.put("teacherCourseId", s.getTeacherCourseId()+"");
            m.put("teacherId",s.getTeacher().getTeacherId()+"");
            m.put("courseId",s.getCourse().getCourseId()+"");
            m.put("courseName",s.getCourse().getCourseName());
            m.put("courseNum",s.getCourse().getCourseNum());
            m.put("number",s.getNumber());
            m.put("courseProperty",s.getCourse().getCourseProperty());
            m.put("courseNature",s.getCourse().getCourseNature());
            m.put("totalHours",s.getCourse().getTotalHours());
            m.put("time",s.getTime());
            m.put("place",s.getPlace());
            m.put("openingUnit",s.getCourse().getOpeningUnit());
            m.put("credit",s.getCourse().getCredit());
            if(s.getCourse().getPreCourse() != null){
                m.put("preCourseName",s.getCourse().getPreCourse().getCourseName());
            }
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);

    }



    @PostMapping("/teacherCourseSave")
    public DataResponse teacherCourseSave(@Valid @RequestBody DataRequest dataRequest) {
        Integer teacherId = dataRequest.getInteger("teacherId");
        Integer courseId = dataRequest.getInteger("courseId");
        String number = dataRequest.getString("number");
        String time = dataRequest.getString("time");
        String place = dataRequest.getString("place");
        Integer teacherCourseId = dataRequest.getInteger("teacherCourseId");
        Optional<TeacherCourse> op;
        TeacherCourse s = null;
        Optional<TeacherCourse> nOp = teacherCourseRepository.findByNumber(number); //查询是否存在num的人员
        if(nOp.isPresent()){
            TeacherCourse c1 = nOp.get();
            if(!(number.equals(c1.getNumber()))){
                return CommonMethod.getReturnMessageError("课序号已经存在，不能添加或修改！");
            }
        }

        if(teacherCourseId != null) {
            op= teacherCourseRepository.findById(teacherCourseId);
            if(op.isPresent())
                s = op.get();
        }
        if(s == null) {
            s = new TeacherCourse();
            s.setTeacher(teacherRepository.findById(teacherId).get());
            s.setCourse(courseRepository.findById(courseId).get());
        }
        s.setNumber(number);
        s.setTime(time);
        s.setPlace(place);
        teacherCourseRepository.save(s);
        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/teacherCourseDelete")
    public DataResponse teacherCourseDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer teacherCourseId = dataRequest.getInteger("teacherCourseId");
        Optional<TeacherCourse> op;
        TeacherCourse s = null;
        if(teacherCourseId != null) {
            op= teacherCourseRepository.findById(teacherCourseId);
            if(op.isPresent()) {
                s = op.get();
                List<Score> score = scoreRepository.findByTeacherCourseId(s.getTeacherCourseId()); //查询对应该学生的账户
                if(score != null){
                    for (Score ss : score){
                        scoreRepository.delete(ss);
                    }
                }
                teacherCourseRepository.delete(s);
            }
        }
        return CommonMethod.getReturnMessageOK();
    }

}
