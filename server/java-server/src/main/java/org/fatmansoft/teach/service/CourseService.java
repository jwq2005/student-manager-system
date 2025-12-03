package org.fatmansoft.teach.service;
import org.fatmansoft.teach.models.Course;
import org.fatmansoft.teach.util.ComDataUtil;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
@Service
public class CourseService {
    public Map getMapFromCourse(Course c) {
        Map m = new HashMap();
        Course pc;
        if(c == null)
            return m;
        m.put("courseId",c.getCourseId());
        m.put("courseNum",c.getCourseNum());
        m.put("courseName",c.getCourseName());//


        m.put("openingUnit", c.getOpeningUnit());
        m.put("totalHours", c.getTotalHours());
        m.put("credit",c.getCredit());
        m.put("courseProperty",c.getCourseProperty());
        m.put("courseNature",c.getCourseNature());
        m.put("material",c.getMaterial());
        m.put("courseWare",c.getCourseWare());
        m.put("reference",c.getReference());

        pc =c.getPreCourse();
        if(pc != null) {
            m.put("preCourseName",pc.getCourseName());
            m.put("preCourseId",pc.getCourseId());
            m.put("preCourseNum",pc.getCourseNum());
        }
        return m;
    }
}
