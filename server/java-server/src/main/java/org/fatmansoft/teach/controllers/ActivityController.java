package org.fatmansoft.teach.controllers;

import org.fatmansoft.teach.models.Activity;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.repository.ActivityRepository;
import org.fatmansoft.teach.util.CommonMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/activity")//路由
public class ActivityController {
    @Autowired
    private ActivityRepository activityRepository;  //消费数据操作自动注入

    // public synchronized Integer getNewFeeId() {
    //   Integer id = feeRepository.getMaxId();  // 查询最大的id
    // if (id == null)
    //   id = 1;
    //else
    //  id = id + 1;
    //return id;
    //  }
    @PostMapping("/getActivityList")
    public DataResponse getScoreList(@Valid @RequestBody DataRequest dataRequest) {

        List<Activity> sList = activityRepository.findAll();  //数据库查询操作
        List dataList = new ArrayList();
        Map m;
        for (Activity s : sList) {
            m = new HashMap();
            m.put("activityId", s.getActivityId()+"");
            m.put("activityNum", s.getNum()+"");
            m.put("date",""+s.getDate());
            m.put("type",""+s.getType());
            m.put("activityCoordinator",""+s.getActivityCoordinator());
            m.put("activityName",""+s.getActivityName());
            m.put("place",""+s.getPlace());
            m.put("availableSlots",""+s.getAvailableSlots());
            m.put("participantLimit",""+s.getParticipantLimit());

            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }
    @PostMapping("/activitySave")
    public DataResponse activitySave(@Valid @RequestBody DataRequest dataRequest) {

        String activityNum = dataRequest.getString("activityNum");
        String place = dataRequest.getString("place");
        String date=dataRequest.getString("date");
        String type=dataRequest.getString("activity type");
        String activityName = dataRequest.getString("activityName");
        String activityCoordinator=dataRequest.getString("activityCoordinator");
        Integer participantLimit=dataRequest.getInteger("participantLimit");
//        Integer availableSlots=dataRequest.getInteger("availableSlots");

        Integer activityId = dataRequest.getInteger("activityId");
        Optional<Activity> op;
        Activity s = null;
        if(activityId != null) {
            op= activityRepository.findById(activityId);
            if(op.isPresent())
                s = op.get();
        }
        if(s == null) {
            s = new Activity();
            s.setAvailableSlots(participantLimit);
        }
        else{
            if(participantLimit<(s.getParticipantLimit()-s.getAvailableSlots())){
                return null;
            }
            s.setAvailableSlots(participantLimit-s.getParticipantLimit()+s.getAvailableSlots());
        }
        s.setDate(date);
        s.setNum(activityNum);
        s.setPlace(place);
        s.setActivityName(activityName);
        s.setType(type);
        s.setActivityCoordinator(activityCoordinator);
        s.setParticipantLimit(participantLimit);
        activityRepository.save(s);
        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/activityDelete")
    public DataResponse activityDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer activityId = dataRequest.getInteger("activityId");
        Optional<Activity> op;
        Activity s = null;
        if(activityId != null) {
            op= activityRepository.findById(activityId);
            if(op.isPresent()) {
                s = op.get();
                activityRepository.delete(s);
            }
        }
        return CommonMethod.getReturnMessageOK();
    }

    @PostMapping("/getActivityInfo")
    public DataResponse getActivityInfo(@Valid @RequestBody DataRequest dataRequest) {
        Integer activityId = dataRequest.getInteger("activityId");
        Activity a = null;
        Optional<Activity> op;
        if (activityId != null) {
            op = activityRepository.findById(activityId); //根据学生主键从数据库查询学生的信息
            if (op.isPresent()) {
                a = op.get();
            }
        }
        return CommonMethod.getReturnData(getMapFromActivity(a)); //这里回传包含学生信息的Map对象
    }

    public Map getMapFromActivity(Activity a) {
        Map m = new HashMap();
        if (a == null)
            return m;
        m.put("activityId", a.getActivityId());
        m.put("activityNum", a.getActivityId());
        m.put("activityName", a.getActivityName());
        m.put("date", a.getDate());
        m.put("type", a.getType());//活动类型的值转换成数据类型名
        m.put("availableSlots", a.getAvailableSlots());
        m.put("place", a.getPlace());
        m.put("participantLimit", a.getParticipantLimit());
//        m.put("state",a.getState());
        return m;
    }
    @PostMapping("/getActivityIntroduceData")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public DataResponse getActivityIntroduceData(@Valid @RequestBody DataRequest dataRequest) {
//        String username = CommonMethod.getUsername();
//        Optional<Student> sOp = studentRepository.findByPersonNum(username);  // 查询获得 Student对象
//        if (!sOp.isPresent())
//            return CommonMethod.getReturnMessageError("学生不存在！");
//        Student s = sOp.get();
//        Map info = studentService.getMapFromStudent(s);  // 查询学生信息Map对象
//        List<Score> sList = scoreRepository.findByStudentStudentId(s.getStudentId()); //获得学生成绩对象集合
        List<Activity> aList= activityRepository.findAll();
        Map data = new HashMap();
        List newList=getActivityTypeList(aList);
        data.put("typeList", newList);

        return CommonMethod.getReturnData(data);//将前端所需数据保留Map对象里，返还前端
    }
    public List getActivityTypeList(List<Activity> aList) {
        String title[] = {"学术活动", "文艺活动", "体育活动", "社团活动", "就业指导活动","其他活动"};
        int count[] = new int[6];
        List list = new ArrayList();
        if (aList == null || aList.size() == 0)
            return list;
        Map m;
        for (Activity a : aList) {
            if (a.getType().equals("学术活动"))
                count[0]++;
            else if (a.getType() .equals("文艺活动"))
                count[1]++;
            else if (a.getType().equals("体育活动"))
                count[2]++;
            else if (a.getType().equals("社团活动"))
                count[3]++;
            else if (a.getType().equals("就业指导活动"))
                count[4]++;
            else if(a.getType().equals("其他活动"))
                count[5]++;
        }
        for (int i = 0; i < 6; i++) {
            m = new HashMap();
            m.put("name", title[i]);
            m.put("title", title[i]);
            m.put("value", count[i]);
            list.add(m);
        }
        return list;
    }
}

