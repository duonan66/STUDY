package com.learnpath.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learnpath.common.PageResult;
import com.learnpath.common.Result;
import com.learnpath.entity.KnowledgeCategory;
import com.learnpath.service.KnowledgeCategoryService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/knowledge-category")
public class KnowledgeCategoryController {

    @Resource
    private KnowledgeCategoryService knowledgeCategoryService;

    @GetMapping("/list")
    public Result<List<KnowledgeCategory>> list() {
        LambdaQueryWrapper<KnowledgeCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(KnowledgeCategory::getSort);
        return Result.success(knowledgeCategoryService.list(wrapper));
    }

    @GetMapping("/page")
    public Result<PageResult<KnowledgeCategory>> page(@RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "10") int limit,
                                                       @RequestParam(required = false) String name) {
        Page<KnowledgeCategory> pageParam = new Page<>(page, limit);
        LambdaQueryWrapper<KnowledgeCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), KnowledgeCategory::getName, name);
        wrapper.orderByAsc(KnowledgeCategory::getSort);
        knowledgeCategoryService.page(pageParam, wrapper);
        return Result.success(PageResult.of(pageParam));
    }

    @PostMapping("/save")
    public Result<Void> save(@RequestBody KnowledgeCategory category) {
        knowledgeCategoryService.save(category);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        knowledgeCategoryService.removeById(id);
        return Result.success();
    }
}
