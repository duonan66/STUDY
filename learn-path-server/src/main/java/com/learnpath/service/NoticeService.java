package com.learnpath.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learnpath.common.BusinessException;
import com.learnpath.dao.NoticeDao;
import com.learnpath.entity.Notice;
import com.learnpath.util.ValidateUtil;
import org.springframework.stereotype.Service;

@Service
public class NoticeService extends ServiceImpl<NoticeDao, Notice> {

    @Override
    public boolean save(Notice notice) {
        if (!ValidateUtil.isNotEmpty(notice.getTitle())) {
            throw new BusinessException("公告标题不能为空");
        }
        if (notice.getId() == null) {
            return super.save(notice);
        } else {
            return updateById(notice);
        }
    }
}
