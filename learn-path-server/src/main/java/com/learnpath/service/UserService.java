package com.learnpath.service;

import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learnpath.common.BusinessException;
import com.learnpath.dao.UserDao;
import com.learnpath.entity.User;
import com.learnpath.util.JwtUtil;
import com.learnpath.util.ValidateUtil;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService extends ServiceImpl<UserDao, User> {

    public Map<String, Object> login(String username, String password) {
        if (!ValidateUtil.isNotEmpty(username) || !ValidateUtil.isNotEmpty(password)) {
            throw new BusinessException("用户名和密码不能为空");
        }
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!SecureUtil.md5(password).equals(user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        String token = JwtUtil.createToken(user.getId(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    public void register(User user) {
        if (!ValidateUtil.isNotEmpty(user.getUsername())) {
            throw new BusinessException("用户名不能为空");
        }
        if (!ValidateUtil.isValidUsername(user.getUsername())) {
            throw new BusinessException("用户名需4-20位字母、数字或下划线");
        }
        if (!ValidateUtil.isNotEmpty(user.getPassword())) {
            throw new BusinessException("密码不能为空");
        }
        long count = count(new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        user.setPassword(SecureUtil.md5(user.getPassword()));
        user.setRole(1);
        user.setStatus(1);
        baseMapper.insert(user);
    }

    @Override
    public boolean save(User user) {
        if (user.getId() == null) {
            if (!ValidateUtil.isNotEmpty(user.getUsername())) {
                throw new BusinessException("用户名不能为空");
            }
            long count = count(new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername()));
            if (count > 0) {
                throw new BusinessException("用户名已存在");
            }
            if (ValidateUtil.isNotEmpty(user.getPassword())) {
                user.setPassword(SecureUtil.md5(user.getPassword()));
            }
            return super.save(user);
        } else {
            if (user.getPhone() != null && !user.getPhone().isEmpty() && !ValidateUtil.isValidPhone(user.getPhone())) {
                throw new BusinessException("手机号格式不正确");
            }
            if (user.getEmail() != null && !user.getEmail().isEmpty() && !ValidateUtil.isValidEmail(user.getEmail())) {
                throw new BusinessException("邮箱格式不正确");
            }
            if (ValidateUtil.isNotEmpty(user.getPassword())) {
                user.setPassword(SecureUtil.md5(user.getPassword()));
            } else {
                user.setPassword(null);
            }
            return updateById(user);
        }
    }

    public void resetPassword(String username, String phone, String newPassword) {
        if (!ValidateUtil.isNotEmpty(username)) {
            throw new BusinessException("用户名不能为空");
        }
        if (!ValidateUtil.isNotEmpty(phone)) {
            throw new BusinessException("手机号不能为空");
        }
        if (!ValidateUtil.isNotEmpty(newPassword)) {
            throw new BusinessException("新密码不能为空");
        }
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getPhone() == null || !user.getPhone().equals(phone)) {
            throw new BusinessException("手机号与注册信息不匹配");
        }
        user.setPassword(SecureUtil.md5(newPassword));
        updateById(user);
    }
}
