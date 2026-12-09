package com.learnpath.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learnpath.common.BusinessException;
import com.learnpath.dao.CourseDao;
import com.learnpath.entity.Course;
import com.learnpath.util.ValidateUtil;
import org.springframework.stereotype.Service;

@Service
public class CourseService extends ServiceImpl<CourseDao, Course> {

    @Override
    public boolean save(Course course) {
        if (!ValidateUtil.isNotEmpty(course.getTitle())) {
            throw new BusinessException("课程标题不能为空");
        }
        if (course.getId() == null) {
            return super.save(course);
        } else {
            return updateById(course);
        }
    }
}
