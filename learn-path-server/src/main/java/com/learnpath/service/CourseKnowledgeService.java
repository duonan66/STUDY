package com.learnpath.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learnpath.dao.CourseKnowledgeDao;
import com.learnpath.entity.CourseKnowledge;
import org.springframework.stereotype.Service;

@Service
public class CourseKnowledgeService extends ServiceImpl<CourseKnowledgeDao, CourseKnowledge> {
}
