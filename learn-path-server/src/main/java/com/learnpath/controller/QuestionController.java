package com.learnpath.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learnpath.common.BusinessException;
import com.learnpath.common.PageResult;
import com.learnpath.common.RequireRole;
import com.learnpath.common.Result;
import com.learnpath.dto.QuestionVO;
import com.learnpath.entity.Question;
import com.learnpath.service.QuestionService;
import com.learnpath.util.UserContext;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 试题接口：学生端统一返回 QuestionVO（不含答案与解析），判分在后端完成。
 */
@RestController
@RequestMapping("/question")
public class QuestionController {

    @Resource
    private QuestionService questionService;

    @GetMapping("/front/list")
    public Result frontList(@RequestParam(required = false) Long knowledgeId,
                            @RequestParam(required = false) Long courseId,
                            @RequestParam(required = false) Integer difficulty,
                            @RequestParam(required = false) Integer limit) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(knowledgeId != null, Question::getKnowledgeId, knowledgeId);
        wrapper.eq(courseId != null, Question::getCourseId, courseId);
        wrapper.eq(difficulty != null, Question::getDifficulty, difficulty);
        wrapper.orderByAsc(Question::getId);
        if (limit != null && limit > 0) {
            wrapper.last("limit " + limit);
        }
        List<QuestionVO> list = questionService.list(wrapper).stream()
                .map(QuestionVO::of).collect(Collectors.toList());
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer limit,
                       @RequestParam(required = false) Long courseId,
                       @RequestParam(required = false) String title) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(courseId != null, Question::getCourseId, courseId);
        wrapper.like(title != null && !title.isEmpty(), Question::getTitle, title);
        wrapper.orderByDesc(Question::getCreateTime);
        Page<Question> result = questionService.page(new Page<>(page, limit), wrapper);
        return Result.success(PageResult.of(result));
    }

    @PostMapping("/save")
    @RequireRole({2, 3})
    public Result save(@RequestBody Question question) {
        if (question.getId() == null && question.getCourseId() == null) {
            throw new BusinessException("请选择所属课程");
        }
        if (question.getTeacherId() == null) {
            question.setTeacherId(UserContext.getCurrentUserId());
        }
        return Result.success(questionService.saveOrUpdate(question));
    }

    @DeleteMapping("/delete/{id}")
    @RequireRole({2, 3})
    public Result delete(@PathVariable Long id) {
        return Result.success(questionService.removeById(id));
    }
}
