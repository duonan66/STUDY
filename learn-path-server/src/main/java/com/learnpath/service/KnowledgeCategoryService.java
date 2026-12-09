package com.learnpath.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learnpath.dao.KnowledgeCategoryDao;
import com.learnpath.entity.KnowledgeCategory;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeCategoryService extends ServiceImpl<KnowledgeCategoryDao, KnowledgeCategory> {

    @Override
    public boolean save(KnowledgeCategory category) {
        if (category.getId() == null) {
            return super.save(category);
        } else {
            return updateById(category);
        }
    }
}
