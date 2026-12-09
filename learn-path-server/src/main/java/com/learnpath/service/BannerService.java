package com.learnpath.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learnpath.common.BusinessException;
import com.learnpath.dao.BannerDao;
import com.learnpath.entity.Banner;
import com.learnpath.util.ValidateUtil;
import org.springframework.stereotype.Service;

@Service
public class BannerService extends ServiceImpl<BannerDao, Banner> {

    @Override
    public boolean save(Banner banner) {
        if (banner.getId() == null) {
            return super.save(banner);
        } else {
            return updateById(banner);
        }
    }
}
