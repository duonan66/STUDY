package com.learnpath.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learnpath.common.PageResult;
import com.learnpath.common.Result;
import com.learnpath.entity.Notice;
import com.learnpath.service.NoticeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Resource
    private NoticeService noticeService;

    @GetMapping("/front/list")
    public Result<List<Notice>> frontList() {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getStatus, 1);
        wrapper.orderByDesc(Notice::getCreateTime);
        return Result.success(noticeService.list(wrapper));
    }

    @GetMapping("/page")
    public Result<PageResult<Notice>> page(@RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int limit,
                                            @RequestParam(required = false) String title) {
        Page<Notice> pageParam = new Page<>(page, limit);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(title != null && !title.isEmpty(), Notice::getTitle, title);
        wrapper.orderByDesc(Notice::getCreateTime);
        noticeService.page(pageParam, wrapper);
        return Result.success(PageResult.of(pageParam));
    }

    @PostMapping("/save")
    public Result<Void> save(@RequestBody Notice notice) {
        noticeService.save(notice);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.removeById(id);
        return Result.success();
    }
}
