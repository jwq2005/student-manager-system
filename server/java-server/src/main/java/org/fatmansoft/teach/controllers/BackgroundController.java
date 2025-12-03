package org.fatmansoft.teach.controllers;

import org.fatmansoft.teach.models.Person;
import org.fatmansoft.teach.models.Teacher;
import org.fatmansoft.teach.models.User;
import org.fatmansoft.teach.payload.request.DataRequest;
import org.fatmansoft.teach.payload.response.DataResponse;
import org.fatmansoft.teach.repository.*;
import org.fatmansoft.teach.util.CommonMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/background")
public class BackgroundController {
    @Autowired
    private PersonRepository personRepository;  //人员数据操作自动注入
    @Autowired
    private StudentRepository studentRepository;  //学生数据操作自动注入
    @Autowired
    private UserRepository userRepository;  //学生数据操作自动注入
    @Autowired
    private UserTypeRepository userTypeRepository; //用户类型数据操作自动注入
    @Autowired
    private TeacherRepository teacherRepository;
    @PostMapping("/get")
    public DataResponse get(@Valid @RequestBody DataRequest dataRequest) {
        String name;
        String type;

        Integer userId = CommonMethod.getUserId();
        Optional<User> user = userRepository.findByUserId(userId);
        type = user.get().getUserType().getName().name();
        Integer personId = user.get().getPerson().getPersonId();
        Optional<Person> person = personRepository.findByPersonId(personId);
        Person person1 = person.get();
        name = person1.getName();
        Map m = new HashMap();
        m.put("name",name);
        m.put("type",type);


        return CommonMethod.getReturnData(m);  //按照测试框架规范会送Map的list
    }
}
