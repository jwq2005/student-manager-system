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
@RequestMapping("/api/homework")
public class HomeworkController {

    @Autowired
    private HomeworkRepository homeworkRepository;

    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private ScoreRepository scoreRepository;
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private TeacherCourseRepository teacherCourseRepository;


    @PostMapping("/getTeacherCourseItemOptionList")
    public OptionItemList getTeacherCourseItemOptionList(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Teacher> sOp = teacherRepository.findByUserId(userId);  // 查询获得 Student对象
        Teacher teacher = sOp.get();
        Integer teacherId = teacher.getTeacherId();
        List<TeacherCourse> sList = teacherCourseRepository.findByTeacherTeacherId(teacherId);  //数据库查询操作
        OptionItem item;
        List<OptionItem> itemList = new ArrayList();
        for (TeacherCourse c : sList) {
            itemList.add(new OptionItem(c.getTeacherCourseId(),c.getTeacherCourseId()+"", c.getCourse().getCourseName()));
        }
        return new OptionItemList(0, itemList);
    }

    @PostMapping("/getHomeworkList")
    public DataResponse getHomeworkList(@Valid @RequestBody DataRequest dataRequest){
        Integer userId = CommonMethod.getUserId();
        Optional<Teacher> sOp = teacherRepository.findByUserId(userId);  // 查询获得 Student对象
        Teacher teacher = sOp.get();
        Integer teacherId = teacher.getTeacherId();

        List<Homework> sList =homeworkRepository.findByTeacherId(teacherId);
        List dataList=new ArrayList();
        Map m;
        for(Homework s: sList){
            m = new HashMap();
            m.put("homeworkId",s.getHomeworkId()+"");

            m.put("courseName",s.getTeacherCourse().getCourse().getCourseName()+"");
            m.put("teacherCourseId",s.getTeacherCourse().getTeacherCourseId()+"");

            m.put("content",""+s.getContent());

            m.put("class time",""+s.getClassTime());
            dataList.add(m);
        }
                return CommonMethod.getReturnData(dataList);
    }
    @PostMapping("/homeworkSave")
    public DataResponse homeworkSave(@Valid @RequestBody DataRequest dataRequest) {

        Integer teacherCourseId=dataRequest.getInteger("teacherCourseId");
        String content = dataRequest.getString("content");
        String classTime=dataRequest.getString("class time");
        Integer homeworkId = dataRequest.getInteger("homeworkId");
        Optional<Homework> op;
        Homework s = null;
        if(homeworkId != null) {
            op= homeworkRepository.findById(homeworkId);
            if(op.isPresent())
                s = op.get();
        }
        if(s == null) {
            s = new Homework();
            s.setTeacherCourse(teacherCourseRepository.findById(teacherCourseId).get());

        }
        s.setContent(content);
        s.setClassTime(classTime);
        homeworkRepository.save(s);
        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/homeworkDelete")
    public DataResponse homeworkDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer homeworkId = dataRequest.getInteger("homeworkId");
        Optional<Homework> op;
        Homework s = null;
        if(homeworkId != null) {
            op= homeworkRepository.findByHomeworkId(homeworkId);
            if(op.isPresent()) {
                s = op.get();
                homeworkRepository.delete(s);
            }
        }
        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/getSelfHomeworkList")
    public DataResponse getSelfHomeworkList(@Valid @RequestBody DataRequest dataRequest){
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        List<TeacherCourse> teacherCourseS0p = new ArrayList<>();
        List<Score> scoresOp = scoreRepository.findByStudentStudentId(studentId);
        for (int i = 0; i < scoresOp.size(); i++) {
            teacherCourseS0p.add(scoresOp.get(i).getTeacherCourse());

        }
        List<Homework> sList =new ArrayList<>();
        for (int i = 0; i < teacherCourseS0p.size(); i++) {
            sList.addAll(homeworkRepository.findByTeacherCourseId(teacherCourseS0p.get(i).getTeacherCourseId()));

        }
        List dataList=new ArrayList();
        Map m;
        for(Homework s: sList){
            m = new HashMap();
            m.put("homeworkId",s.getHomeworkId()+"");

            m.put("courseName",s.getTeacherCourse().getCourse().getCourseName()+"");
            m.put("teacherCourseId",s.getTeacherCourse().getTeacherCourseId()+"");

            m.put("content",""+s.getContent());

            m.put("class time",""+s.getClassTime());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }



}
