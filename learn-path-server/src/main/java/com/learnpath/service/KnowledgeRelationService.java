package com.learnpath.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learnpath.common.BusinessException;
import com.learnpath.dao.KnowledgeRelationDao;
import com.learnpath.entity.KnowledgeRelation;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeRelationService extends ServiceImpl<KnowledgeRelationDao, KnowledgeRelation> {

    @Override
    public boolean save(KnowledgeRelation relation) {
        if (relation.getFromId() == null || relation.getToId() == null) {
            throw new BusinessException("前置知识点和后续知识点不能为空");
        }
        if (relation.getFromId().equals(relation.getToId())) {
            throw new BusinessException("不能关联自身");
        }
        if (relation.getId() == null) {
            long count = count(new LambdaQueryWrapper<KnowledgeRelation>()
                    .eq(KnowledgeRelation::getFromId, relation.getFromId())
                    .eq(KnowledgeRelation::getToId, relation.getToId()));
            if (count > 0) {
                throw new BusinessException("该关联关系已存在");
            }
            return super.save(relation);
        } else {
            return updateById(relation);
        }
    }
}
