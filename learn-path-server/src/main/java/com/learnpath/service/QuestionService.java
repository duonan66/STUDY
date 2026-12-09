package com.learnpath.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learnpath.common.BusinessException;
import com.learnpath.dao.QuestionDao;
import com.learnpath.entity.Question;
import com.learnpath.util.ValidateUtil;
import org.springframework.stereotype.Service;

@Service
public class QuestionService extends ServiceImpl<QuestionDao, Question> {

    @Override
    public boolean save(Question question) {
        if (!ValidateUtil.isNotEmpty(question.getTitle())) {
            throw new BusinessException("题目内容不能为空");
        }
        if (!ValidateUtil.isNotEmpty(question.getAnswer())) {
            throw new BusinessException("正确答案不能为空");
        }
        if (question.getId() == null) {
            return super.save(question);
        } else {
            return updateById(question);
        }
    }
}
