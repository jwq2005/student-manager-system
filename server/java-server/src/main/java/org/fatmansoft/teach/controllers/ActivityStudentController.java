package org.fatmansoft.teach.controllers;

import org.fatmansoft.teach.models.Activity;
import org.fatmansoft.teach.models.ActivityStudent;
import org.fatmansoft.teach.models.Student;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.payload.response.OptionItem;
import org.fatmansoft.teach.payload.response.OptionItemList;
import org.fatmansoft.teach.repository.ActivityRepository;
import org.fatmansoft.teach.repository.ActivityStudentRepository;
import org.fatmansoft.teach.repository.StudentRepository;
import org.fatmansoft.teach.util.CommonMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/activityStudent")
public class ActivityStudentController {
    @Autowired
private ActivityRepository activityRepository;
    @Autowired
    private ActivityStudentRepository activityStudentRepository;
    @Autowired
    private StudentRepository studentRepository;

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

    @PostMapping("/getActivityItemOptionList")
    public OptionItemList getActivityItemOptionList(@Valid @RequestBody DataRequest dataRequest) {
        List<Activity> sList = activityRepository.findAll();  //数据库查询操作
        OptionItem item;
        List<OptionItem> itemList = new ArrayList();
        for (Activity c : sList) {
            itemList.add(new OptionItem(c.getActivityId(),c.getActivityId()+"", c.getNum()+"-"+c.getActivityName()));
        }
        return new OptionItemList(0, itemList);
    }

    @PostMapping("/getActivityStudentList")
    public DataResponse getActivityStudentList(@Valid @RequestBody DataRequest dataRequest) {
        Integer studentId = dataRequest.getInteger("studentId");
        if(studentId == null)
            studentId = 0;
        Integer activityId = dataRequest.getInteger("ActivityId");
        if(activityId == null)
            activityId = 0;
        List<ActivityStudent> sList = activityStudentRepository.findByStudentActivity(studentId, activityId);  //数据库查询操作
        List dataList = new ArrayList();
        Map m;
        for (ActivityStudent s : sList) {
            m = new HashMap();
            m.put("activityStudentId", s.getActivityStudentId()+"");
            m.put("studentId",s.getStudent().getStudentId()+"");
            m.put("activityId",s.getActivity().getActivityId()+"");
            m.put("studentNum",s.getStudent().getPerson().getNum());
            m.put("studentName",s.getStudent().getPerson().getName());
            m.put("className",s.getStudent().getClassName());
            m.put("activityNum",s.getActivity().getNum());
            m.put("activityName",s.getActivity().getActivityName());
            m.put("place",s.getActivity().getPlace());
            m.put("date",s.getActivity().getDate());
            m.put("type",s.getActivity().getType());
            m.put("participantLimit",s.getActivity().getParticipantLimitString());
            m.put("availableSlots",s.getActivity().getAvailableSlotsString());

            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }
    @PostMapping("/activityStudentSave")
    public DataResponse activityStudentSave(@Valid @RequestBody DataRequest dataRequest) {
        Integer studentId = dataRequest.getInteger("studentId");
        Integer activityId = dataRequest.getInteger("activityId");
        Integer activityStudentId = dataRequest.getInteger("activityStudentId");
        Optional<ActivityStudent> op;
        ActivityStudent s = null;
        if (activityStudentId != null) {
            op = activityStudentRepository.findById(activityStudentId);
            if (op.isPresent())
                s = op.get();
        }

        if (s == null) {
            Optional<Activity> sOp = activityRepository.findById(activityId);
            Activity activity = sOp.get();
            if (activity.getAvailableSlots() > activity.getParticipantLimit()||activity.getAvailableSlots()==0) {
                return null;
            }
                s = new ActivityStudent();
                s.setStudent(studentRepository.findById(studentId).get());
                s.setActivity(activityRepository.findById(activityId).get());
            Integer n=activity.getAvailableSlots();
            activity.setAvailableSlots(n+1);
        }
        activityStudentRepository.save(s);
        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/activityStudentSave1")
    public DataResponse activityStudentSave1(@Valid @RequestBody DataRequest dataRequest) {

        Integer activityId = dataRequest.getInteger("activityId");
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        //获取学生id
        Optional<ActivityStudent> op;
        ActivityStudent s = null;
        if (s == null) {
            Optional<Activity> aOp = activityRepository.findById(activityId);
            Activity activity = aOp.get();
            if (activity.getAvailableSlots() > activity.getParticipantLimit()||activity.getAvailableSlots()==0) {
                return null;
            }
            List<ActivityStudent> scoresOp = activityStudentRepository.findByStudentActivity(studentId,activityId);  // 查询获得 Student对象
            if(!scoresOp.isEmpty()){
                return CommonMethod.getReturnMessageError("已报名过此活动！");
            }
            s = new ActivityStudent();
            s.setActivityStudentId(getNewActivityStudentId());
            s.setStudent(studentRepository.findById(studentId).get());
            s.setActivity(activityRepository.findById(activityId).get());
            Integer n=activity.getAvailableSlots();
            activity.setAvailableSlots(n-1);
        }
        activityStudentRepository.save(s);
        return CommonMethod.getReturnMessageOK();
    }


    @PostMapping("/activityStudentDelete")
    public DataResponse activityStudentDelete(@Valid @RequestBody DataRequest dataRequest) {
        Integer activityStudentId = dataRequest.getInteger("activityStudentId");
        Optional<ActivityStudent> op;
        ActivityStudent s = null;
        if(activityStudentId != null) {
            op= activityStudentRepository.findById(activityStudentId);
            Activity a=op.get().getActivity();
            Integer n=a.getAvailableSlots();
            a.setAvailableSlots(n-1);
            if(op.isPresent()) {
                s = op.get();
                activityStudentRepository.delete(s);
            }
        }

        return CommonMethod.getReturnMessageOK();
    }
    @PostMapping("/getSelfActivityStudentList")
    public DataResponse getSelfActivityStudentList(@Valid @RequestBody DataRequest dataRequest){
        Integer activityId=dataRequest.getInteger("activityId");
        if(activityId==null)
            activityId=0;
        Integer userId = CommonMethod.getUserId();
        Optional<Student> sOp = studentRepository.findByUserId(userId);
        Student student = sOp.get();
        Integer studentId=student.getStudentId();
        if(studentId==null)
            studentId=0;
        List<ActivityStudent> sList =activityStudentRepository.findByStudentActivity(studentId, activityId);
        List dataList=new ArrayList();
        Map m;
        for(ActivityStudent s: sList){
            m = new HashMap();
            m.put("activityStudentId",s.getActivityStudentId()+"");
            m.put("studentId",s.getStudent().getStudentId()+"");
            m.put("activityName",s.getActivity().getActivityName()+"");
            m.put("activityId",s.getActivity().getActivityId()+"");
            m.put("activityNum",s.getActivity().getNum());
            m.put("place",s.getActivity().getPlace());
            m.put("date",s.getActivity().getDate());
            m.put("type",s.getActivity().getType());
            m.put("activityCoordinator",s.getActivity().getActivityCoordinator());
            m.put("participantLimit",s.getActivity().getParticipantLimitString());
            m.put("availableSlots",s.getActivity().getAvailableSlotsString());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }
    public synchronized Integer getNewActivityStudentId() {
        Integer id = activityStudentRepository.getMaxId();  // 查询最大的id
        if (id == null)
            id = 1;
        else
            id = id + 1;
        return id;
    }
}
