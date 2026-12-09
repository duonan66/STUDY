package com.learnpath.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learnpath.common.BusinessException;
import com.learnpath.dao.KnowledgeDao;
import com.learnpath.entity.Knowledge;
import com.learnpath.util.ValidateUtil;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeService extends ServiceImpl<KnowledgeDao, Knowledge> {

    @Override
    public boolean save(Knowledge knowledge) {
        if (!ValidateUtil.isNotEmpty(knowledge.getName())) {
            throw new BusinessException("知识点名称不能为空");
        }
        if (knowledge.getId() == null) {
            long count = count(new LambdaQueryWrapper<Knowledge>().eq(Knowledge::getName, knowledge.getName()));
            if (count > 0) {
                throw new BusinessException("知识点名称已存在");
            }
            return super.save(knowledge);
        } else {
            long count = count(new LambdaQueryWrapper<Knowledge>()
                    .eq(Knowledge::getName, knowledge.getName())
                    .ne(Knowledge::getId, knowledge.getId()));
            if (count > 0) {
                throw new BusinessException("知识点名称已存在");
            }
            return updateById(knowledge);
        }
    }
}
