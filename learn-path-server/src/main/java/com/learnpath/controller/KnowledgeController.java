package com.learnpath.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learnpath.common.RequireRole;
import com.learnpath.common.PageResult;
import com.learnpath.common.Result;
import com.learnpath.entity.CourseKnowledge;
import com.learnpath.entity.Knowledge;
import com.learnpath.entity.KnowledgeRelation;
import com.learnpath.service.KnowledgeRelationService;
import com.learnpath.service.KnowledgeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/knowledge")
public class KnowledgeController {

    @Resource
    private KnowledgeService knowledgeService;

    @Resource
    private KnowledgeRelationService knowledgeRelationService;

    @Resource
    private com.learnpath.dao.CourseKnowledgeDao courseKnowledgeDao;

    @GetMapping("/front/list")
    public Result<List<Knowledge>> frontList(@RequestParam(required = false) String category) {
        LambdaQueryWrapper<Knowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Knowledge::getStatus, 1);  // 只返回已审核通过的
        wrapper.eq(category != null && !category.isEmpty(), Knowledge::getCategory, category);
        wrapper.orderByAsc(Knowledge::getSort);
        return Result.success(knowledgeService.list(wrapper));
    }

    @GetMapping("/front/graph")
    public Result<Map<String, Object>> frontGraph(@RequestParam(required = false) Long courseId) {
        Set<Long> courseKnowledgeIds = null;
        if (courseId != null && courseId > 0) {
            courseKnowledgeIds = courseKnowledgeDao.selectList(
                            new LambdaQueryWrapper<CourseKnowledge>()
                                    .eq(CourseKnowledge::getCourseId, courseId))
                    .stream().map(CourseKnowledge::getKnowledgeId).collect(Collectors.toSet());
        }
        LambdaQueryWrapper<Knowledge> wrapper = new LambdaQueryWrapper<Knowledge>()
                .eq(Knowledge::getStatus, 1)
                .orderByAsc(Knowledge::getSort);
        if (courseKnowledgeIds != null && !courseKnowledgeIds.isEmpty()) {
            wrapper.in(Knowledge::getId, courseKnowledgeIds);
        }
        List<Knowledge> knowledgeList = knowledgeService.list(wrapper);
        Set<Long> ids = knowledgeList.stream().map(Knowledge::getId).collect(Collectors.toSet());
        List<KnowledgeRelation> relationList = knowledgeRelationService.list().stream()
                .filter(r -> ids.contains(r.getFromId()) && ids.contains(r.getToId()))
                .collect(Collectors.toList());
        Map<String, Object> result = new HashMap<>();
        result.put("nodes", knowledgeList);
        result.put("links", relationList);
        return Result.success(result);
    }

    @GetMapping("/page")
    public Result<PageResult<Knowledge>> page(@RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int limit,
                                               @RequestParam(required = false) String name,
                                               @RequestParam(required = false) String category,
                                               @RequestParam(required = false) Integer status) {
        Page<Knowledge> pageParam = new Page<>(page, limit);
        LambdaQueryWrapper<Knowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), Knowledge::getName, name);
        wrapper.eq(category != null && !category.isEmpty(), Knowledge::getCategory, category);
        wrapper.eq(status != null, Knowledge::getStatus, status);
        wrapper.orderByAsc(Knowledge::getSort);
        knowledgeService.page(pageParam, wrapper);
        return Result.success(PageResult.of(pageParam));
    }

    @PostMapping("/save")
    @RequireRole({2, 3})
    public Result<Void> save(@RequestBody Knowledge knowledge) {
        if (knowledge.getId() == null && knowledge.getStatus() == null) {
            knowledge.setStatus(0);  // 新增默认待审核
        }
        knowledgeService.save(knowledge);
        return Result.success();
    }

    @PostMapping("/audit")
    @RequireRole({2, 3})
    public Result<Void> audit(@RequestParam Long id, @RequestParam Integer status) {
        Knowledge knowledge = new Knowledge();
        knowledge.setId(id);
        knowledge.setStatus(status);
        knowledgeService.updateById(knowledge);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @RequireRole({2, 3})
    public Result<Void> delete(@PathVariable Long id) {
        knowledgeService.removeById(id);
        knowledgeRelationService.remove(new LambdaQueryWrapper<KnowledgeRelation>()
                .eq(KnowledgeRelation::getFromId, id)
                .or()
                .eq(KnowledgeRelation::getToId, id));
        return Result.success();
    }

    @PostMapping("/relation/save")
    public Result<Void> saveRelation(@RequestBody KnowledgeRelation relation) {
        knowledgeRelationService.save(relation);
        return Result.success();
    }

    @DeleteMapping("/relation/delete/{id}")
    public Result<Void> deleteRelation(@PathVariable Long id) {
        knowledgeRelationService.removeById(id);
        return Result.success();
    }

    @GetMapping("/relation/list")
    public Result<List<KnowledgeRelation>> relationList(@RequestParam(required = false) Long knowledgeId) {
        LambdaQueryWrapper<KnowledgeRelation> wrapper = new LambdaQueryWrapper<>();
        if (knowledgeId != null) {
            wrapper.eq(KnowledgeRelation::getFromId, knowledgeId)
                    .or()
                    .eq(KnowledgeRelation::getToId, knowledgeId);
        }
        return Result.success(knowledgeRelationService.list(wrapper));
    }
}
