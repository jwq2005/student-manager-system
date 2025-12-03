package org.fatmansoft.teach.controllers;

import org.fatmansoft.teach.models.*;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.payload.response.OptionItem;
import org.fatmansoft.teach.payload.response.OptionItemList;
import org.fatmansoft.teach.repository.*;
import org.fatmansoft.teach.service.BaseService;
import org.fatmansoft.teach.util.ComDataUtil;
import org.fatmansoft.teach.util.CommonMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


import javax.validation.Valid;
import java.text.DecimalFormat;
import java.util.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/score")
public class ScoreController {
    @Autowired
    private TeacherCourseRepository teacherCourseRepository;
    @Autowired
    private ScoreRepository scoreRepository;
    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;  //学生数据操作自动注入
    @Autowired
    private BaseService baseService;   //基本数据处理数据操作自动注入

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

    @PostMapping("/getTeacherCourseItemOptionList")
    public OptionItemList getTeacherCourseItemOptionList(@Valid @RequestBody DataRequest dataRequest) {
        List<TeacherCourse> sList = teacherCourseRepository.findAll();  //数据库查询操作
        OptionItem item;
        List<OptionItem> itemList = new ArrayList();
        for (TeacherCourse c : sList) {
                itemList.add(new OptionItem(c.getTeacherCourseId(),c.getTeacherCourseId()+"", c.getNumber()+"-"+c.getTeacher().getPerson().getName()+"-"+c.getCourse().getCourseName()));
        }
        return new OptionItemList(0, itemList);
    }

    @PostMapping("/getScoreList")
    public DataResponse getScoreList(@Valid @RequestBody DataRequest dataRequest) {
        Integer studentId = dataRequest.getInteger("studentId");
        if(studentId == null)
            studentId = 0;
        Integer teacherCourseId = dataRequest.getInteger("teacherCourseId");
        if(teacherCourseId == null)
            teacherCourseId = 0;
        List<Score> sList = scoreRepository.findByStudentTeacherCourse(studentId, teacherCourseId);  //数据库查询操作
        List dataList = new ArrayList();
        Map m;
        for (Score s : sList) {
            m = new HashMap();
            m.put("scoreId", s.getScoreId()+"");
            m.put("studentId",s.getStudent().getStudentId()+"");
            m.put("teacherCourseId",s.getTeacherCourse().getTeacherCourseId()+"");
            m.put("studentNum",s.getStudent().getPerson().getNum());
            m.put("studentName",s.getStudent().getPerson().getName());
            m.put("className",s.getStudent().getClassName());
            m.put("courseNum",s.getTeacherCourse().getCourse().getCourseNum());
            m.put("courseName",s.getTeacherCourse().getCourse().getCourseName());
            m.put("credit",""+s.getTeacherCourse().getCourse().getCredit());
            m.put("mark",""+s.getMark());
            m.put("gpa",""+s.getGpa());
            m.put("highest",""+s.getHighest());
            m.put("rank",""+s.getGradeRank());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }
    @PostMapping("/scoreSave")
    public DataResponse scoreSave(@Valid @RequestBody DataRequest dataRequest) {
        Integer studentId = dataRequest.getInteger("studentId");
        Integer teacherCourseId = dataRequest.getInteger("teacherCourseId");
        String mark = dataRequest.getString("mark");
        String gpa = String.valueOf((Double.parseDouble(mark)-50)/10.0);
        if((Double.parseDouble(mark)-50)/10.0<0){
            gpa="0";
        }
        String highest = dataRequest.getString("highest");
        String rank = dataRequest.getString("rank");
        Integer scoreId = dataRequest.getInteger("scoreId");
        Optional<Score> op;
        Score s = null;


        if(scoreId != null) {
            op= scoreRepository.findById(scoreId);
            if(op.isPresent())
                s = op.get();
        }

        if(s == null) {
            s = new Score();
            s.setStudent(studentRepository.findById(studentId).get());
            s.setTeacherCourse(teacherCourseRepository.findById(teacherCourseId).get());
        }
        s.setMark(mark + "");
        s.setGpa(gpa + "");
        s.setHighest(getHighest(teacherCourseId));
        s.setRank(rank + "");
        scoreRepository.save(s);
        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/scoreDelete")
    public DataResponse scoreDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);  // 查询获得 Student对象
        Student student = sOp.get();
        Integer studentId = student.getStudentId();
        List<Score> myScore = scoreRepository.findByStudentStudentId(studentId);
        Integer scoreId = dataRequest.getInteger("scoreId");
        Optional<Score> op;
        Score s = null;
        if(scoreId != null) {
            op= scoreRepository.findById(scoreId);
            Score rs = op.get();
            for (Score ss : myScore){
                if(ss.getTeacherCourse().getCourse().getPreCourse() != null){
                    if(ss.getTeacherCourse().getCourse().getPreCourse().getCourseId() == rs.getTeacherCourse().getCourse().getCourseId()){
                        return CommonMethod.getReturnMessageError("改课为已选课程的前序课，暂不能退选！");
                    }
                }
            }
            s = op.get();
            scoreRepository.delete(s);
        }
        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/add")
    public DataResponse add(@Valid @RequestBody DataRequest dataRequest){
        Integer teacherCourseId = dataRequest.getInteger("teacherCourseId");
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);  // 查询获得 Student对象
        Student student = sOp.get();

        Optional<TeacherCourse> tOp = teacherCourseRepository.findByTeacherCourseId(teacherCourseId);  // 查询获得 Student对象
        TeacherCourse teacherCourse = tOp.get();
        Integer studentId = student.getStudentId();
        List<Score> scoresOp = scoreRepository.findByStudentTeacherCourseId(studentId, teacherCourseId);  // 查询获得 Student对象
        if(!(scoresOp.isEmpty())){
            return CommonMethod.getReturnMessageError("已选择过此课！");
        }
        String str = teacherCourse.getTime();
        List<Score> myScore = scoreRepository.findByStudentStudentId(studentId);  // 查询获得 Student对象
        for(Score c : myScore){
            if((c.getTeacherCourse().getTime()).equals(str)){
                return CommonMethod.getReturnMessageError("与已选课时间冲突，不能选择！");
            }
        }
        if(teacherCourse.getCourse().getPreCourse() != null){
            Integer courseId = teacherCourse.getCourse().getPreCourse().getCourseId();
            List<Score> ms = scoreRepository.findByStudentCourseId(studentId, courseId);  // 查询获得 Student对象
            if(ms.isEmpty()){
                return CommonMethod.getReturnMessageError("未选择前序课，不能选择该课程！");
            }
        }
        Score score = new Score();
        score.setScoreId(getNewScoreId());
        score.setStudent(student);
        score.setTeacherCourse(teacherCourse);
        score.setMark("");
        score.setGpa("");
        score.setHighest("");
        score.setRank("");
        scoreRepository.save(score);
        return CommonMethod.getReturnMessageOK();
    }
    public synchronized Integer getNewScoreId() {
        Integer id = scoreRepository.getMaxId();  // 查询最大的id
        if (id == null)
            id = 1;
        else
            id = id + 1;
        return id;
    }
    @PostMapping("/getMyCourseList")
    public DataResponse getMyCourseList(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId == null)
            studentId = 0;
        List<Score> sList = scoreRepository.findByStudentStudentId(studentId);  //数据库查询操作

        List dataList = new ArrayList();
        Map m;
        for (Score s : sList) {
            m = new HashMap();
            m.put("scoreId", s.getScoreId()+"");
            m.put("studentId",s.getStudent().getStudentId()+"");
            m.put("courseNum",s.getTeacherCourse().getCourse().getCourseNum());
            m.put("courseName",s.getTeacherCourse().getCourse().getCourseName());
            m.put("credit",""+s.getTeacherCourse().getCourse().getCredit());
            m.put("mark",""+s.getMark());
            m.put("gpa",""+s.getGpa());
            m.put("highest",""+s.getHighest());
            m.put("rank",""+s.getGradeRank());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }
    @PostMapping("/getMyTeacherCourseList")
    public DataResponse getMyTeacherCourseList(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId == null)
            studentId = 0;
        List<Score> sList = scoreRepository.findByStudentStudentId(studentId);  //数据库查询操作
        List dataList = new ArrayList();
        Map m;
        for (Score s : sList) {
            m = new HashMap();
            m.put("scoreId", s.getScoreId()+"");
            m.put("studentId",s.getStudent().getStudentId()+"");
            m.put("courseName",s.getTeacherCourse().getCourse().getCourseName());
            m.put("openingUnit",s.getTeacherCourse().getCourse().getOpeningUnit());
            m.put("courseNum",""+s.getTeacherCourse().getCourse().getCourseNum());
            m.put("number",""+s.getTeacherCourse().getNumber());
            m.put("teacherName",""+s.getTeacherCourse().getTeacher().getPerson().getName());
            m.put("totalHours",""+s.getTeacherCourse().getCourse().getTotalHours());
            m.put("credit",""+s.getTeacherCourse().getCourse().getCredit());
            m.put("courseProperty",""+s.getTeacherCourse().getCourse().getCourseProperty());
            m.put("courseNature",""+s.getTeacherCourse().getCourse().getCourseNature());
            m.put("time",""+s.getTeacherCourse().getTime());
            m.put("place",""+s.getTeacherCourse().getPlace());
            m.put("material",""+s.getTeacherCourse().getCourse().getMaterial());
            m.put("courseWare",""+s.getTeacherCourse().getCourse().getCourseWare());
            m.put("reference",""+s.getTeacherCourse().getCourse().getReference());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    public static void bubbleSort(List<Score> scores) {
        for (int i = 0; i < scores.size() - 1; i++) {
            for (int j = 0; j < scores.size() - 1 - i; j++) {
                if(scores.get(j).getMark().isEmpty())
                    continue;
                int mark1=Integer.parseInt(scores.get(j).getMark());
                int mark2=Integer.parseInt(scores.get(j+1).getMark());
                if (mark1 < mark2) {
                    Score temp = scores.get(j);
                    scores.set(j, scores.get(j + 1));
                    scores.set(j + 1, temp);
                }
            }
        }
        for (int i = 0; i < scores.size() ; i++) {
            scores.get(i).setRank((i+1)+"");//设置排名
        }
    }
    public static void bubbleSortGrade(List<Score> scores) {
        for (int i = 0; i < scores.size() - 1; i++) {
            for (int j = 0; j < scores.size() - 1 - i; j++) {
                int mark1=Integer.parseInt(scores.get(j).getMark());
                int mark2=Integer.parseInt(scores.get(j+1).getMark());
                if (mark1 < mark2) {
                    Score temp = scores.get(j);
                    scores.set(j, scores.get(j + 1));
                    scores.set(j + 1, temp);
                }
            }
        }
        for (int i = 0; i < scores.size() ; i++) {
            scores.get(i).setGradeRank((i+1)+"");//设置排名
        }
    }


    public Map getMapFromRank(Score s) {
        Map m = new HashMap();
        if(s == null)
            return m;
        m.put("name", s.getStudent().getPerson().getName());
        //m.put("grade", s.getStudent().getGradeName());
        m.put("num", s.getStudent().getPerson().getNum());//学号
        m.put("gender", s.getStudent().getPerson().getGenderName());
        m.put("mark", s.getMark());
        m.put("classRank", s.getRank());
        m.put("gradeRank", s.getGradeRank());
        String grade = s.getStudent().getGrade();

        m.put("grade",grade);
        m.put("gradeName", ComDataUtil.getInstance().getDictionaryLabelByValue("GRA", grade));


        return m;
    }
    @PostMapping("/getClassRankList")
    public DataResponse getClassRankList(@Valid @RequestBody DataRequest dataRequest) {
        Integer teacherCourseId = dataRequest.getInteger("teacherCourseId");
        List<Score> tOp = scoreRepository.findByTeacherCourseId(teacherCourseId);
        bubbleSort(tOp);//从高分到低分排序的score

        Integer courseId = dataRequest.getInteger("courseId");
        List<Score> gradeScore = scoreRepository.findByCourseId(courseId);
        bubbleSortGrade(gradeScore);//设置年级排名

        List dataList = new ArrayList();
        if (tOp == null || tOp.size() == 0)
            return CommonMethod.getReturnData(dataList);
        for (int i = 0; i < tOp.size(); i++) {
            dataList.add(getMapFromRank(tOp.get(i)));
        }
        return CommonMethod.getReturnData(dataList);
    }

    public String getHighest(Integer teacherCourseId){
        Map m=new HashMap<>();
        List<Score> sOp=scoreRepository.findByTeacherCourseId(teacherCourseId);
        Score max= sOp.get(0);

        for (int i = 1; i < sOp.size() ; i++) {
            String s=sOp.get(i).getMark();
            double markNow;
            if(!sOp.get(i).getMark().isEmpty())
                markNow=Double.parseDouble(sOp.get(i).getMark());
            else
                markNow =0;
            double maxMark;
            if(max.getMark().isEmpty())
                maxMark=0;
            else
                maxMark=Double.parseDouble(max.getMark());
            if(sOp.get(i).getMark().isEmpty()){

                continue;
            }
            if(markNow>maxMark||max.getMark().isEmpty()){
                max=sOp.get(i);
            }


        }
        return max.getMark();
    }
    public List getScoreStatisticsList1(List<Course> clist) {


        List list = new ArrayList();
        if (clist == null || clist.size() == 0)
            return null;//如果没有课程表的话就返回空，返回空就得有个处理
        for (Course c:clist) {

            List<TeacherCourse> TClist = teacherCourseRepository.findByCourseCourseId(c.getCourseId());
            double sumM = 0;
            double sumGPA = 0;
            int count = 0;
            Map m;
            m = new HashMap();
            for (TeacherCourse tc : TClist) {

                List<Score> sOp = scoreRepository.findByTeacherCourseId(tc.getTeacherCourseId());
                //得到了课程的所有成绩

                for (Score s : sOp) {
                    if (!(s.getMark().isEmpty())) {
                        sumM += Double.parseDouble(s.getMark());
                        sumGPA += Double.parseDouble(s.getGpa());
                        count++;
                    }

                }
            }
            double averM ;
            double averGPA ;
            if(count!=0){
                averM = sumM / count;
                averGPA = sumGPA / count;
            }
            else{
                averM = 0;
                averGPA = 0;
            }
            List<Score> sOp=scoreRepository.findByTeacherCourseCourseId(c.getCourseId());
            if(!sOp.isEmpty()){
                Score max= sOp.get(0);
                Score min=sOp.get(0);
                for (int i = 1; i < sOp.size() ; i++) {
                    double markNow;
                    if(!sOp.get(i).getMark().isEmpty())
                    markNow=Double.parseDouble(sOp.get(i).getMark());
                    else
                        continue;
                    double maxMark;
                    if(max.getMark().isEmpty())
                        maxMark =0;
                    else
                        maxMark=Double.parseDouble(max.getMark());
                    double minMark;
                    if(min.getMark().isEmpty())
                        minMark=0;
                    else
                        minMark=Double.parseDouble(min.getMark());
                    if(markNow>maxMark){
                        max=sOp.get(i);
                    }
                    if(markNow<minMark){
                        min=sOp.get(i);
                    }
                }
                m.put("courseName",c.getCourseName());
                m.put("max",max.getMark());//String
                m.put("min",min.getMark());//String
                 }else{
                m.put("courseName",c.getCourseName());
                m.put("max",null);//String
                m.put("min",null);//String
            }

            DecimalFormat df = new DecimalFormat("#.##"); // 只保留两位小数
            String formattedNum = df.format(averM);
            if(averM==0){
                formattedNum=null;
            }
            m.put("averM", formattedNum);
            formattedNum = df.format(averGPA);
            if(averM==0){
                formattedNum=null;
            }
            m.put("averGPA", formattedNum);
            m.put("courseId", c.getCourseId());


            list.add(m);
        }

//参考studentIntroduce的score
        return list;
    }
    public List getScoreList(List<TeacherCourse> tclist) {


        List list=new ArrayList<>();
        if (tclist == null || tclist.size() == 0)
            return null;//如果没有课程表的话就返回空，返回空就得有个处理


        for (TeacherCourse c:tclist) {
            Map m;
            m = new HashMap();
            List<Score> sOp=scoreRepository.findByTeacherCourseId(c.getTeacherCourseId());
            //得到了课程的所有成绩
            double sumM=0;
            double sumGPA=0;
            int count=0;
            for (Score s:sOp) {
                if(!(s.getMark().isEmpty())){
                    sumM+=Double.parseDouble(s.getMark());
                    sumGPA+=Double.parseDouble(s.getGpa());
                    count++;
                }

            }
            double averM ;
            double averGPA ;
            if(count!=0){
                averM = sumM / count;
                averGPA = sumGPA / count;
            }
            else{
                averM = 0;
                averGPA = 0;
            }
            m.put("courseName",c.getCourse().getCourseName());
            m.put("teacher",c.getTeacher().getPerson().getName());
            m.put("courseId",c.getCourse().getCourseId());
            DecimalFormat df = new DecimalFormat("#.##"); // 只保留两位小数
            String formattedNum = df.format(averM);
            if(averM==0){
                formattedNum=null;
            }
            m.put("averM",formattedNum);
            formattedNum = df.format(averGPA);
            if(averM==0){
                formattedNum=null;
            }
            m.put("averGPA",formattedNum);
            if(!sOp.isEmpty()) {
                Score max = sOp.get(0);
                Score min = sOp.get(0);
                for (int i = 1; i < sOp.size(); i++) {
                    double markNow;
                    if(!sOp.get(i).getMark().isEmpty())
                       continue;
                    else
                        markNow=0;
                    double maxMark;
                    if(max.getMark().isEmpty())
                        maxMark =0;
                    else
                        maxMark=Double.parseDouble(max.getMark());
                    double minMark;
                    if(min.getMark().isEmpty())
                        minMark=0;
                    else
                        minMark=Double.parseDouble(min.getMark());
                    if (markNow > maxMark) {
                        max = sOp.get(i);
                    }
                    if (markNow < minMark) {
                        min = sOp.get(i);
                    }

                }
                m.put("max", max.getMark());//String
                m.put("min", min.getMark());//String
            }
            else{

                m.put("max",null);//String
                m.put("min",null);//String
            }

            list.add(m);


        }//这个方法可以得到某一个course下所有teacherCourse的最高成绩和最低成绩

//
        return list;
    }
    public String getCount(List<Course> clist){
        int n=clist.size();
        String count=String.valueOf(n);
        return count;
    }

    public List getMyStudentScoreList(Optional<TeacherCourse> tc) {
        List list=new ArrayList<>();
        Map m;
        m = new HashMap();
        if (tc == null )
            return null;
        List<Score> sOp=scoreRepository.findByTeacherCourseId(tc.get().getTeacherCourseId());
        //得到了课程的所有成绩
        TeacherCourse c=tc.get();
        double sumM=0;
        double sumGPA=0;
        int count=0;
        for (Score s:sOp) {
            if(s.getMark().isEmpty() || s.getGpa().isEmpty())
                continue;

            sumM+=Double.parseDouble(s.getMark());
            sumGPA+=Double.parseDouble(s.getGpa());
            count++;

        }
        double averM ;
        double averGPA ;
        if(count!=0){
            averM = sumM / count;
            averGPA = sumGPA / count;
        }
        else{
            averM = 0;
            averGPA = 0;
        }
        m.put("courseName",c.getCourse().getCourseName());
        m.put("teacher",c.getTeacher().getPerson().getName());
        m.put("courseId",c.getCourse().getCourseId());
        DecimalFormat df = new DecimalFormat("#.##"); // 只保留两位小数
        String formattedNum = df.format(averM);
        if(averM==0){
            formattedNum=null;
        }
        m.put("averM",formattedNum);
        formattedNum = df.format(averGPA);
        if(averM==0){
            formattedNum=null;
        }
        m.put("averGPA",formattedNum);
        if(!sOp.isEmpty()) {
            Score max = sOp.get(0);
            Score min = sOp.get(0);
            for (int i = 1; i < sOp.size(); i++) {
                if(sOp.get(i).getMark().isEmpty())
                    continue;
                double markNow = Double.parseDouble(sOp.get(i).getMark());
                double maxMark = Double.parseDouble(max.getMark());
                double minMark = Double.parseDouble(min.getMark());
                if (markNow > maxMark) {
                    max = sOp.get(i);
                }
                if (markNow < minMark) {
                    min = sOp.get(i);
                }

            }
            m.put("max", max.getMark());//String
            m.put("min", min.getMark());//String
        }
        else{

            m.put("max",null);//String
            m.put("min",null);//String
        }

        list.add(m);


        //这个方法可以得到某一个course下所有teacherCourse的最高成绩和最低成绩

//
        return list;
    }
    @PostMapping("/getMyStudentScoreData")
    public DataResponse getMyStudentScoreData(@Valid @RequestBody DataRequest dataRequest) {
        Integer TeacherCourseId = dataRequest.getInteger("teacherCourseId");
        Optional<TeacherCourse> tc ;
        if(TeacherCourseId==0){
            return CommonMethod.getReturnMessageError("课程号为空，请重新操作！");
        }
        else{
            tc=teacherCourseRepository.findByTeacherCourseId(TeacherCourseId);
        }
        Map data = new HashMap();
        data.put("list", getMyStudentScoreList(tc));

        return CommonMethod.getReturnData(data);//将前端所需数据保留Map对象里，返还前端
    }




    @PostMapping("/getScoreIntroduceData1")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    //构想是，前端一开始显示的是一类课的平均成绩、最高成绩最低成绩、、、(本方法
    //然后点击什么东西以后能看到这一类课里每一个编号的课有多少
    public DataResponse getScoreIntroduceData1(@Valid @RequestBody DataRequest dataRequest) {
        Integer courseId = dataRequest.getInteger("courseId");// 查询学生信息Map对象
        List<Course> tOp =new ArrayList<>();
        if(courseId==0){
            tOp = courseRepository.findAll(); //获得学生成绩对象集合
        }
        else{
            tOp=courseRepository.findByCourseId(courseId);
        }
        Map data = new HashMap();
        data.put("scoreList", getScoreStatisticsList1(tOp));
        data.put("count",getCount(tOp));
//        data.put("highestAndLowestList", getScoreHighestLowestList1(tOp));

        return CommonMethod.getReturnData(data);//将前端所需数据保留Map对象里，返还前端
    }
    @PostMapping("/getScoreIntroduceData")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    //构想是，前端一开始显示的是一类课的平均成绩、最高成绩最低成绩、、、(本方法
    //然后点击什么东西以后能看到这一类课里每一个编号的课有多少
    public DataResponse getScoreIntroduceData(@Valid @RequestBody DataRequest dataRequest) {
        Integer courseId = dataRequest.getInteger("courseId");// 查询学生信息Map对象
        List<TeacherCourse> tOp =new ArrayList<>();
        if(courseId==0){
            return CommonMethod.getReturnMessageError("课程号为空，请重新操作！");
        }
        else{
            tOp=teacherCourseRepository.findByCourseCourseId(courseId);
        }
        Map data = new HashMap();
        data.put("list", getScoreList(tOp));
        data.put("distribution",getStudentMarkList2(tOp));

        return CommonMethod.getReturnData(data);//将前端所需数据保留Map对象里，返还前端
    }
    //先要得到的是得到一个list，list罗列着不同课的名字（作为主键名），和一个装着平均分数和平均绩点的表
    @PostMapping("/getAllGPA")
    public DataResponse getAllGPA(@Valid @RequestBody DataRequest dataRequest){
        String username = CommonMethod.getUsername();
        Optional<Student> sOp = studentRepository.findByPersonNum(username);  // 查询获得 Student对象
        if (!sOp.isPresent())
            return CommonMethod.getReturnMessageError("学生不存在！");
        Student s = sOp.get();
        Integer studentId=s.getStudentId();
        List<Score> tOp=scoreRepository.findByStudentStudentId(studentId);
        int credit=0;
        for (Score sc:tOp) {
            if(!(sc.getMark().isEmpty())){
                int Cre=Integer.parseInt(sc.getTeacherCourse().getCourse().getCredit());
                credit+=Cre;
            }

        }
        double Gpa=0;
        for (Score sc:tOp
        ) {
            if(!(sc.getMark().isEmpty())){
                int Cre=Integer.parseInt(sc.getTeacherCourse().getCourse().getCredit());
                double gpa=((double)Cre/(double)credit)*(Double.parseDouble(sc.getGpa()));
                Gpa+=gpa;
            }

        }
        Map data = new HashMap();
        DecimalFormat df = new DecimalFormat("#.##"); // 只保留两位小数
        String formattedNum = df.format(Gpa);
        data.put("AllGpa", formattedNum);
        return CommonMethod.getReturnData(data);
    }
    public List getStudentMarkList1(Integer teacherCourseId) {//这个来得到一个课的成绩分布
        String title[] = {"90+", "80-90", "70-80", "60-70", "未合格"};
        Optional<TeacherCourse> op=teacherCourseRepository.findByTeacherCourseId(teacherCourseId);
        TeacherCourse tc=op.get();
        int count[] = new int[5];
        List list = new ArrayList();
        List<Score> sList=scoreRepository.findByTeacherCourseId(teacherCourseId);

        if (sList == null || sList.size() == 0)
            return list;
        Map m;
        Course c;
        for (Score s : sList) {
            c = s.getTeacherCourse().getCourse();
            if (Integer.parseInt(s.getMark()) >= 90)
                count[0]++;
            else if (Integer.parseInt(s.getMark()) >= 80)
                count[1]++;
            else if (Integer.parseInt(s.getMark()) >= 70)
                count[2]++;
            else if (Integer.parseInt(s.getMark()) >= 60)
                count[3]++;
            else
                count[4]++;
        }
        for (int i = 0; i < 5; i++) {
            m = new HashMap();
            m.put("title", title[i]);
            m.put("value", count[i]);
            list.add(m);
        }
        return list;
    }
    public List getStudentMarkList2(List<TeacherCourse> tcList) {//这个方法来得到一门课所有成绩的分布
        String title[] = {"90+", "80-90", "70-80", "60-70", "未合格"};
        List list = new ArrayList();
        List<Score> sList=new ArrayList<>();
        for (TeacherCourse tc:tcList) {
            Integer teacherCourseId=tc.getTeacherCourseId();

            sList.addAll(scoreRepository.findByTeacherCourseId(teacherCourseId));}
        int count[] = new int[5];
        if (sList == null || sList.size() == 0)
            return list;
        Map m;
        Course c;
        for (Score s : sList) {
            c = s.getTeacherCourse().getCourse();
            if(s.getMark().isEmpty())
                continue;
            if (Integer.parseInt(s.getMark()) >= 90)
                count[0]++;
            else if (Integer.parseInt(s.getMark()) >= 80)
                count[1]++;
            else if (Integer.parseInt(s.getMark()) >= 70)
                count[2]++;
            else if (Integer.parseInt(s.getMark()) >= 60)
                count[3]++;
            else
                count[4]++;
        }

        for (int i = 0; i < 5; i++) {
            m = new HashMap();
            m.put("title", title[i]);
            m.put("value", count[i]);
            list.add(m);
        }
        return list;
    }











    public Map getMapFromCourseChoose1(Score s) {
        Map m = new HashMap();
        if(s == null)
            return m;
        Course course=s.getTeacherCourse().getCourse();
        m.put("teacherCourseId",s.getTeacherCourse().getTeacherCourseId());
        if(course==null)return m;
        if(s.getTeacherCourse().getTime().substring(2,3).equals("一")) {
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(3,7));
        }
        else if(s.getTeacherCourse().getTime().length()>=11&&s.getTeacherCourse().getTime().substring(11,12).equals("一")){
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(12,16));
        }
        else if(s.getTeacherCourse().getTime().length()>=20&&s.getTeacherCourse().getTime().substring(20,21).equals("一")){
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(21,25));
        }
        else{
            m.put("courseName","");
            m.put("time","");
        }
        return m;
    }
    public List getCourseChoosesMapList1(Integer studentId) {
        List dataList = new ArrayList();
        List<Score> sList = scoreRepository.findByStudentStudentId(studentId);  //数据库查询操作
        if(sList == null || sList.size() == 0)
            return dataList;
        Map map[]=new Map[sList.size()];
        Map m[]=new Map[5];
        for(int i = 0; i < sList.size();i++) {
            map[i]=getMapFromCourseChoose1(sList.get(i));
        }
        for(int j=0;j<5;j++) {
            int flag=0;
            for (int i = 0; i < sList.size(); i++) {
                if (map[i].get("time").equals("0102")&&j==0) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0304")&&j==1) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0506")&&j==2) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0708")&&j==3) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0910")&&j==4) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
            }
            if(flag==0){
                m[j]=new HashMap<>();
                m[j].put("courseName","");
            }
            dataList.add(m[j]);
        }
        return dataList;
    }
    @PostMapping("/getStudentCourseChoosesList1")
    @PreAuthorize("hasRole('ROLE_STUDENT')")
    public DataResponse getStudentCourseChoosesList1(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId == null)
            studentId = 0;
        List dataList = getCourseChoosesMapList1(studentId);
        return CommonMethod.getReturnData(dataList);  //按照测试框架规范会送Map的list
    }

    public Map getMapFromCourseChoose2(Score s) {
        Map m = new HashMap();
        if(s == null)
            return m;
        Course course=s.getTeacherCourse().getCourse();
        m.put("teacherCourseId",s.getTeacherCourse().getTeacherCourseId());
        if(course==null)return m;
        if(s.getTeacherCourse().getTime().substring(2,3).equals("二")) {
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(3,7));
        }
        else if(s.getTeacherCourse().getTime().length()>=11&&s.getTeacherCourse().getTime().substring(11,12).equals("二")){
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(12,16));
        }
        else if(s.getTeacherCourse().getTime().length()>=20&&s.getTeacherCourse().getTime().substring(20,21).equals("二")){
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(21,25));
        }
        else{
            m.put("courseName","");
            m.put("time","");
        }
        return m;
    }
    public List getCourseChoosesMapList2(Integer studentId) {
        List dataList = new ArrayList();
        List<Score> sList = scoreRepository.findByStudentStudentId(studentId);  //数据库查询操作
        if(sList == null || sList.size() == 0)
            return dataList;
        Map map[]=new Map[sList.size()];
        Map m[]=new Map[5];
        for(int i = 0; i < sList.size();i++) {
            map[i]=getMapFromCourseChoose2(sList.get(i));
        }
        for(int j=0;j<5;j++) {
            int flag=0;
            for (int i = 0; i < sList.size(); i++) {
                if (map[i].get("time").equals("0102")&&j==0) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0304")&&j==1) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0506")&&j==2) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0708")&&j==3) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0910")&&j==4) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
            }
            if(flag==0){
                m[j]=new HashMap<>();
                m[j].put("courseName","");
            }
            dataList.add(m[j]);
        }
        return dataList;
    }
    @PostMapping("/getStudentCourseChoosesList2")
    @PreAuthorize("hasRole('ROLE_STUDENT')")
    public DataResponse getStudentCourseChoosesList2(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId == null)
            studentId = 0;
        List dataList = getCourseChoosesMapList2(studentId);
        return CommonMethod.getReturnData(dataList);  //按照测试框架规范会送Map的list
    }
    @PostMapping("/getStudentCourseChoosesList3")
    @PreAuthorize("hasRole('ROLE_STUDENT')")
    public DataResponse getStudentCourseChoosesList3(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId == null)
            studentId = 0;
        List dataList = getCourseChoosesMapList3(studentId);
        return CommonMethod.getReturnData(dataList);  //按照测试框架规范会送Map的list
    }
    public Map getMapFromCourseChoose3(Score s) {
        Map m = new HashMap();
        if(s == null)
            return m;
        Course course=s.getTeacherCourse().getCourse();
        m.put("teacherCourseId",s.getTeacherCourse().getTeacherCourseId());
        if(course==null)return m;
        if(s.getTeacherCourse().getTime().substring(2,3).equals("三")) {
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(3,7));
        }
        else if(s.getTeacherCourse().getTime().length()>=11&&s.getTeacherCourse().getTime().substring(11,12).equals("三")){
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(12,16));
        }
        else if(s.getTeacherCourse().getTime().length()>=20&&s.getTeacherCourse().getTime().substring(20,21).equals("三")){
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(21,25));
        }
        else{
            m.put("courseName","");
            m.put("time","");
        }
        return m;
    }
    public List getCourseChoosesMapList3(Integer studentId) {
        List dataList = new ArrayList();
        List<Score> sList = scoreRepository.findByStudentStudentId(studentId);  //数据库查询操作
        if(sList == null || sList.size() == 0)
            return dataList;
        Map map[]=new Map[sList.size()];
        Map m[]=new Map[5];
        for(int i = 0; i < sList.size();i++) {
            map[i]=getMapFromCourseChoose3(sList.get(i));
        }
        for(int j=0;j<5;j++) {
            int flag=0;
            for (int i = 0; i < sList.size(); i++) {
                if (map[i].get("time").equals("0102")&&j==0) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0304")&&j==1) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0506")&&j==2) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0708")&&j==3) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0910")&&j==4) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
            }
            if(flag==0){
                m[j]=new HashMap<>();
                m[j].put("courseName","");
            }
            dataList.add(m[j]);
        }
        return dataList;
    }
    @PostMapping("/getStudentCourseChoosesList4")
    @PreAuthorize("hasRole('ROLE_STUDENT')")
    public DataResponse getStudentCourseChoosesList4(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId == null)
            studentId = 0;
        List dataList = getCourseChoosesMapList4(studentId);
        return CommonMethod.getReturnData(dataList);  //按照测试框架规范会送Map的list
    }
    public Map getMapFromCourseChoose4(Score s) {
        Map m = new HashMap();
        if(s == null)
            return m;
        Course course=s.getTeacherCourse().getCourse();
        m.put("teacherCourseId",s.getTeacherCourse().getTeacherCourseId());
        if(course==null)return m;
        if(s.getTeacherCourse().getTime().substring(2,3).equals("四")) {
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(3,7));
        }
        else if(s.getTeacherCourse().getTime().length()>=11&&s.getTeacherCourse().getTime().substring(11,12).equals("四")){
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(12,16));
        }
        else if(s.getTeacherCourse().getTime().length()>=20&&s.getTeacherCourse().getTime().substring(20,21).equals("四")){
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(21,25));
        }
        else{
            m.put("courseName","");
            m.put("time","");
        }
        return m;
    }
    public List getCourseChoosesMapList4(Integer studentId) {
        List dataList = new ArrayList();
        List<Score> sList = scoreRepository.findByStudentStudentId(studentId);  //数据库查询操作
        if(sList == null || sList.size() == 0)
            return dataList;
        Map map[]=new Map[sList.size()];
        Map m[]=new Map[5];
        for(int i = 0; i < sList.size();i++) {
            map[i]=getMapFromCourseChoose4(sList.get(i));
        }
        for(int j=0;j<5;j++) {
            int flag=0;
            for (int i = 0; i < sList.size(); i++) {
                if (map[i].get("time").equals("0102")&&j==0) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0304")&&j==1) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0506")&&j==2) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0708")&&j==3) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0910")&&j==4) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
            }
            if(flag==0){
                m[j]=new HashMap<>();
                m[j].put("courseName","");
            }
            dataList.add(m[j]);
        }
        return dataList;
    }
    @PostMapping("/getStudentCourseChoosesList5")
    @PreAuthorize("hasRole('ROLE_STUDENT')")
    public DataResponse getStudentCourseChoosesList5(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId == null)
            studentId = 0;
        List dataList = getCourseChoosesMapList5(studentId);
        return CommonMethod.getReturnData(dataList);  //按照测试框架规范会送Map的list
    }
    public Map getMapFromCourseChoose5(Score s) {
        Map m = new HashMap();
        if(s == null)
            return m;
        Course course=s.getTeacherCourse().getCourse();
        m.put("teacherCourseId",s.getTeacherCourse().getTeacherCourseId());
        if(course==null)return m;
        if(s.getTeacherCourse().getTime().substring(2,3).equals("五")) {
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(3,7));
        }
        else if(s.getTeacherCourse().getTime().length()>=11&&s.getTeacherCourse().getTime().substring(11,12).equals("五")){
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(12,16));
        }
        else if(s.getTeacherCourse().getTime().length()>=20&&s.getTeacherCourse().getTime().substring(20,21).equals("五")){
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(21,25));
        }
        else{
            m.put("courseName","");
            m.put("time","");
        }
        return m;
    }
    public List getCourseChoosesMapList5(Integer studentId) {
        List dataList = new ArrayList();
        List<Score> sList = scoreRepository.findByStudentStudentId(studentId);  //数据库查询操作
        if(sList == null || sList.size() == 0)
            return dataList;
        Map map[]=new Map[sList.size()];
        Map m[]=new Map[5];
        for(int i = 0; i < sList.size();i++) {
            map[i]=getMapFromCourseChoose5(sList.get(i));
        }
        for(int j=0;j<5;j++) {
            int flag=0;
            for (int i = 0; i < sList.size(); i++) {
                if (map[i].get("time").equals("0102")&&j==0) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0304")&&j==1) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0506")&&j==2) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0708")&&j==3) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0910")&&j==4) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
            }
            if(flag==0){
                m[j]=new HashMap<>();
                m[j].put("courseName","");
            }
            dataList.add(m[j]);
        }
        return dataList;
    }
    @PostMapping("/getStudentCourseChoosesList6")
    @PreAuthorize("hasRole('ROLE_STUDENT')")
    public DataResponse getStudentCourseChoosesList6(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId == null)
            studentId = 0;
        List dataList = getCourseChoosesMapList6(studentId);
        return CommonMethod.getReturnData(dataList);  //按照测试框架规范会送Map的list
    }
    public Map getMapFromCourseChoose6(Score s) {
        Map m = new HashMap();
        if(s == null)
            return m;
        Course course=s.getTeacherCourse().getCourse();
        m.put("teacherCourseId",s.getTeacherCourse().getTeacherCourseId());
        if(course==null)return m;
        if(s.getTeacherCourse().getTime().substring(2,3).equals("六")) {
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(3,7));
        }
        else if(s.getTeacherCourse().getTime().length()>=11&&s.getTeacherCourse().getTime().substring(11,12).equals("六")){
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(12,16));
        }
        else if(s.getTeacherCourse().getTime().length()>=20&&s.getTeacherCourse().getTime().substring(20,21).equals("六")){
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(21,25));
        }
        else{
            m.put("courseName","");
            m.put("time","");
        }
        return m;
    }
    public List getCourseChoosesMapList6(Integer studentId) {
        List dataList = new ArrayList();
        List<Score> sList = scoreRepository.findByStudentStudentId(studentId);  //数据库查询操作
        if(sList == null || sList.size() == 0)
            return dataList;
        Map map[]=new Map[sList.size()];
        Map m[]=new Map[5];
        for(int i = 0; i < sList.size();i++) {
            map[i]=getMapFromCourseChoose6(sList.get(i));
        }
        for(int j=0;j<5;j++) {
            int flag=0;
            for (int i = 0; i < sList.size(); i++) {
                if (map[i].get("time").equals("0102")&&j==0) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0304")&&j==1) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0506")&&j==2) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0708")&&j==3) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0910")&&j==4) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
            }
            if(flag==0){
                m[j]=new HashMap<>();
                m[j].put("courseName","");
            }
            dataList.add(m[j]);
        }
        return dataList;
    }
    @PostMapping("/getStudentCourseChoosesList7")
    @PreAuthorize("hasRole('ROLE_STUDENT')")
    public DataResponse getStudentCourseChoosesList7(@Valid @RequestBody DataRequest dataRequest) {
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId == null)
            studentId = 0;
        List dataList = getCourseChoosesMapList7(studentId);
        return CommonMethod.getReturnData(dataList);  //按照测试框架规范会送Map的list
    }
    public Map getMapFromCourseChoose7(Score s) {
        Map m = new HashMap();
        if(s == null)
            return m;
        Course course=s.getTeacherCourse().getCourse();
        m.put("teacherCourseId",s.getTeacherCourse().getTeacherCourseId());
        if(course==null)return m;
        if(s.getTeacherCourse().getTime().substring(2,3).equals("天")) {
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(3,7));
        }
        else if(s.getTeacherCourse().getTime().length()>=11&&s.getTeacherCourse().getTime().substring(11,12).equals("天")){
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(12,16));
        }
        else if(s.getTeacherCourse().getTime().length()>=20&&s.getTeacherCourse().getTime().substring(20,21).equals("天")){
            m.put("courseName", course.getCourseName());
            m.put("time", s.getTeacherCourse().getTime().substring(21,25));
        }
        else{
            m.put("courseName","");
            m.put("time","");
        }
        return m;
    }
    public List getCourseChoosesMapList7(Integer studentId) {
        List dataList = new ArrayList();
        List<Score> sList = scoreRepository.findByStudentStudentId(studentId);  //数据库查询操作
        if(sList == null || sList.size() == 0)
            return dataList;
        Map map[]=new Map[sList.size()];
        Map m[]=new Map[5];
        for(int i = 0; i < sList.size();i++) {
            map[i]=getMapFromCourseChoose7(sList.get(i));
        }
        for(int j=0;j<5;j++) {
            int flag=0;
            for (int i = 0; i < sList.size(); i++) {
                if (map[i].get("time").equals("0102")&&j==0) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0304")&&j==1) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0506")&&j==2) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0708")&&j==3) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
                else if (map[i].get("time").equals("0910")&&j==4) {
                    flag=1;
                    m[j]=map[i];
                    break;
                }
            }
            if(flag==0){
                m[j]=new HashMap<>();
                m[j].put("courseName","");
            }
            dataList.add(m[j]);
        }
        return dataList;
    }
    @PostMapping("/getTeacherCourseInfo")
    public DataResponse getTeacherCourseInfo(@Valid @RequestBody DataRequest dataRequest) {
        Integer teacherCourseId = dataRequest.getInteger("teacherCourseId");
        TeacherCourse s= null;
        Optional<TeacherCourse> op;
        if(teacherCourseId != null) {
            op= teacherCourseRepository.findByTeacherCourseId(teacherCourseId); //根据学生主键从数据库查询学生的信息
            if(op.isPresent()) {
                s = op.get();
            }
        }
        return CommonMethod.getReturnData(getMapFromTeacherCourse(s)); //这里回传包含学生信息的Map对象
    }
    public Map getMapFromTeacherCourse(TeacherCourse s) {
        Map m = new HashMap();
        if(s == null)
            return m;
        m.put("teacherCourseId",s.getTeacherCourseId());
        if(s==null)return m;
        m.put("courseName",s.getCourse().getCourseName());
        m.put("courseNumber",s.getNumber());
        m.put("courseNum",s.getCourse().getCourseNum());
        m.put("totalHours",s.getCourse().getTotalHours());
        m.put("place",s.getPlace());
        m.put("credit",s.getCourse().getCredit());

        Teacher t=s.getTeacher();
        if(t==null)return m;
        m.put("teacherName", t.getPerson().getName());
        m.put("teacherNum",t.getPerson().getNum());

        return m;
    }
}
