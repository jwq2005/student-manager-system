package org.fatmansoft.teach.controllers;

import org.fatmansoft.teach.models.*;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.payload.response.OptionItem;
import org.fatmansoft.teach.payload.response.OptionItemList;
import org.fatmansoft.teach.repository.*;
import org.fatmansoft.teach.service.CourseService;
import org.fatmansoft.teach.service.StudentService;
import org.fatmansoft.teach.service.SystemService;
import org.fatmansoft.teach.util.CommonMethod;
import org.fatmansoft.teach.util.JsonConvertUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import javax.validation.Valid;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectOutputStream;
import java.util.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/course")

public class CourseController {
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private PersonRepository personRepository;
    @Autowired
    private TeacherCourseRepository teacherCourseRepository;  //学生数据操作自动注入
    @Autowired
    private CourseService courseService;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private ScoreRepository scoreRepository;
    @Autowired
    private SystemService systemService;
    @PostMapping("/getCourseItemOptionList")
    public OptionItemList getCourseItemOptionList(@Valid @RequestBody DataRequest dataRequest) {
        List<Course> sList = courseRepository.findAll();  //数据库查询操作

        OptionItem item;
        List<OptionItem> itemList = new ArrayList();
        for (Course s : sList) {
            itemList.add(new OptionItem( s.getCourseId(),s.getCourseId()+"", s.getCourseName()));
        }
        return new OptionItemList(0, itemList);
    }


    public List getCourseMapList(String numName) {//从数据库查到student数据并转成对象放入map
        List dataList = new ArrayList();
        List<Course> sList = courseRepository.findCourseListByNumName(numName);  //数据库查询操作
        if (sList == null || sList.size() == 0)
            return dataList;
        for (int i = 0; i < sList.size(); i++) {
            dataList.add(courseService.getMapFromCourse(sList.get(i)));
        }
        return dataList;
    }
    @PostMapping("/getCourseList")
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse getCourseList(@Valid @RequestBody DataRequest dataRequest) {
        String numName = dataRequest.getString("numName");
        List dataList = getCourseMapList(numName);
        return CommonMethod.getReturnData(dataList);  //按照测试框架规范会送Map的list
    }




    @PostMapping("/courseDelete")
    public DataResponse courseDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer courseId = dataRequest.getInteger("courseId");
        Optional<Course> op;
        Course c= null;
        if(courseId != null) {
            op = courseRepository.findById(courseId);
            if(op.isPresent()) {
                c = op.get();
                List<TeacherCourse> teacherCourse = teacherCourseRepository.findByCourseCourseId(c.getCourseId()); //查询对应该学生的账户
                if(teacherCourse != null){
                    for (TeacherCourse ss : teacherCourse){
                        teacherCourseRepository.delete(ss);
                    }
                }

                courseRepository.delete(c);
            }
        }
        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/getCourseInfo")//与getStudentMapList调同一个map
    @PreAuthorize("hasRole('ADMIN')")
    public DataResponse getCourseInfo(@Valid @RequestBody DataRequest dataRequest) {
        Integer courseId = dataRequest.getInteger("courseId");
        Course c = null;
        Optional<Course> op;
        if (courseId != null) {
            op = courseRepository.findById(courseId); //根据学生主键从数据库查询学生的信息
            if (op.isPresent()) {
                c = op.get();
            }
        }
        return CommonMethod.getReturnData(courseService.getMapFromCourse(c)); //这里回传包含学生信息的Map对象
    }
    @PostMapping("/courseEditSave")
    @PreAuthorize(" hasRole('ADMIN')")
    public DataResponse courseEditSave(@Valid @RequestBody DataRequest dataRequest) {
        Integer courseId = dataRequest.getInteger("courseId");
//        Integer preCourseId = dataRequest.getInteger("preCourseId");
        Map form = dataRequest.getMap("form"); //参数获取Map对象
        Integer preCourseId = CommonMethod.getInteger(form, "preCourseId");
        String name = CommonMethod.getString(form, "courseName");
        String courseNum = CommonMethod.getString(form, "courseNum");  //Map 获取属性的值
        Course c = null;
        Optional<Course> op;
        boolean isNew = false;
        Optional<Course> nOp = courseRepository.findByCourseNum(courseNum); //查询是否存在num的人员
        if(nOp.isPresent()){
            Course c1 = nOp.get();
            if(!(name.equals(c1.getCourseName()))){
                return CommonMethod.getReturnMessageError("课程编号已经存在，不能添加或修改！");
            }
        }

        if (courseId != null) {
            op = courseRepository.findById(courseId);  //查询对应数据库中主键为id的值的实体对象
            if (op.isPresent()) {
                c = op.get();
            }
        }



        if(c == null) {
            c = new Course();   // 创建实体对象
            courseRepository.saveAndFlush(c);  //插入新的Student记录
            isNew = true;
        }
        Course pc =null;
        if(preCourseId != null) {
            op = courseRepository.findById(preCourseId);
            if(op.isPresent()){
                pc = op.get();
                c.setPreCourse(pc);//从前端接受并存入map
//                pc.setCourseName(CommonMethod.getString(form, "preCourseName"));

            }

        }
        c.setCourseNum(CommonMethod.getString(form, "courseNum"));
        c.setCourseName(CommonMethod.getString(form, "courseName"));
        c.setOpeningUnit(CommonMethod.getString(form, "openingUnit"));//从前端接受并存入map
        c.setTotalHours(CommonMethod.getString(form, "totalHours"));//从前端接受并存入map
        c.setCredit(CommonMethod.getString(form, "credit"));//从前端接受并存入map
        c.setCourseProperty(CommonMethod.getString(form, "courseProperty"));//从前端接受并存入map
        c.setCourseNature(CommonMethod.getString(form, "courseNature"));//从前端接受并存入map
        c.setMaterial(CommonMethod.getString(form, "material"));//从前端接受并存入map
        c.setCourseWare(CommonMethod.getString(form, "courseWare"));//从前端接受并存入map
        c.setReference(CommonMethod.getString(form, "reference"));//从前端接受并存入map



        courseRepository.save(c);  //修改保存学生信息
        systemService.modifyLog(c,isNew);
        return CommonMethod.getReturnData(c.getCourseId());
    }

    @PostMapping("/getTotalCredits")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse getTotalCredits(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);  // 查询获得 Student对象
        Student student = sOp.get();
        Integer studentId = student.getStudentId();
        List<Map> gList = getChoosedCourseMapList(studentId);
        Double totalCredits = 0.0;
        System.out.println(gList);
        if (gList != null && !gList.isEmpty()) {
            for(int i =0;i< gList.size();i++){
                totalCredits += Double.parseDouble(CommonMethod.getString(gList.get(i),"credit"));  // 累加学分
            }
        }
        Map<String, String> resultMap = new HashMap<>();
        resultMap.put("totalCredits",totalCredits+"");  // 将学分总和放入结果Map
        return CommonMethod.getReturnData(resultMap);  // 返回包含学分总和的DataResponse对象
//        return CommonMethod.getReturnData(totalCredits);
    }
    public List getChoosedCourseMapList(Integer studentId){
        List dataList = new ArrayList();
        List<Score> scoreList=scoreRepository.findByStudentStudentId(studentId);
        List<TeacherCourse> teacherCourseList=new ArrayList<>();
        for(Score score:scoreList){
            TeacherCourse teacherCourse=score.getTeacherCourse();
            teacherCourseList.add(teacherCourse);
        }

        List<Course> courseList=new ArrayList<>();
        for(TeacherCourse teacherCourse:teacherCourseList){
            courseList.add(teacherCourse.getCourse());
        }
        for(Course course:courseList){
            Map data=new HashMap<>();
            data.put("studentId",studentId) ;
            data.put("credit",course.getCredit());
            data.put("totalHours",course.getTotalHours());
            data.put("courseName",course.getCourseName());
            dataList.add(data);
        }
        return dataList;
    }
    @PostMapping("/getChoosedCourseList")
    @PreAuthorize("hasRole('STUDENT')")
    public DataResponse getChoosedCourseList(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);  // 查询获得 Student对象
        Student student = sOp.get();
        Integer studentId = student.getStudentId();
        List dataList = getChoosedCourseMapList(studentId);
        return CommonMethod.getReturnData(dataList); // 按照测试框架规范返回课程列表
    }

}
