package com.learnpath.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learnpath.common.PageResult;
import com.learnpath.common.Result;
import com.learnpath.entity.User;
import com.learnpath.service.UserService;
import com.learnpath.util.UserContext;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        Map<String, Object> result = userService.login(params.get("username"), params.get("password"));
        return Result.success(result);
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user) {
        userService.register(user);
        return Result.success();
    }

    @GetMapping("/info")
    public Result<User> info() {
        User user = userService.getById(UserContext.getCurrentUserId());
        return Result.success(user);
    }

    @PostMapping("/save")
    public Result<Void> save(@RequestBody User user) {
        Long currentUserId = UserContext.getCurrentUserId();
        if (user.getId() == null) {
            user.setId(currentUserId);
        }
        userService.save(user);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<PageResult<User>> page(@RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "10") int limit,
                                         @RequestParam(required = false) String username,
                                         @RequestParam(required = false) Integer role,
                                         @RequestParam(required = false) Integer status) {
        Page<User> pageParam = new Page<>(page, limit);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(username != null && !username.isEmpty(), User::getUsername, username);
        wrapper.eq(role != null, User::getRole, role);
        wrapper.eq(status != null, User::getStatus, status);
        wrapper.orderByDesc(User::getCreateTime);
        userService.page(pageParam, wrapper);
        return Result.success(PageResult.of(pageParam));
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success();
    }

    @PostMapping("/resetPassword")
    public Result<Void> resetPassword(@RequestBody Map<String, String> params) {
        userService.resetPassword(params.get("username"), params.get("phone"), params.get("newPassword"));
        return Result.success();
    }
}
