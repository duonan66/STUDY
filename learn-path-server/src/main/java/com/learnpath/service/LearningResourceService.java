package com.learnpath.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learnpath.dao.LearningResourceDao;
import com.learnpath.entity.LearningResource;
import org.springframework.stereotype.Service;

@Service
public class LearningResourceService extends ServiceImpl<LearningResourceDao, LearningResource> {
}
