package com.learnpath.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learnpath.dao.QuizDao;
import com.learnpath.entity.Quiz;
import org.springframework.stereotype.Service;

@Service
public class QuizService extends ServiceImpl<QuizDao, Quiz> {
}
