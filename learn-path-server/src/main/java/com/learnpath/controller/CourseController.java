package com.learnpath.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.learnpath.common.BusinessException;
import com.learnpath.common.PageResult;
import com.learnpath.common.RequireRole;
import com.learnpath.common.Result;
import com.learnpath.dto.CourseKnowledgeVO;
import com.learnpath.entity.Course;
import com.learnpath.entity.CourseKnowledge;
import com.learnpath.entity.CourseSection;
import com.learnpath.entity.Knowledge;
import com.learnpath.entity.LearningResource;
import com.learnpath.service.CourseKnowledgeService;
import com.learnpath.service.CourseSectionService;
import com.learnpath.service.CourseService;
import com.learnpath.service.KnowledgeService;
import com.learnpath.service.LearningResourceService;
import com.learnpath.util.UserContext;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程接口：列表（分类/难度/标签/关键词筛选）、详情、章节、知识点、资源。
 */
@RestController
@RequestMapping("/course")
public class CourseController {

    @Resource
    private CourseService courseService;

    @Resource
    private CourseKnowledgeService courseKnowledgeService;

    @Resource
    private CourseSectionService courseSectionService;

    @Resource
    private LearningResourceService learningResourceService;

    @Resource
    private KnowledgeService knowledgeService;

    @GetMapping("/front/list")
    public Result frontList(@RequestParam(required = false) Long knowledgeId,
                            @RequestParam(required = false) String title,
                            @RequestParam(required = false) String category,
                            @RequestParam(required = false) Integer level,
                            @RequestParam(required = false) String tag) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getStatus, 1);
        wrapper.eq(knowledgeId != null, Course::getKnowledgeId, knowledgeId);
        wrapper.like(title != null && !title.isEmpty(), Course::getTitle, title);
        wrapper.eq(category != null && !category.isEmpty(), Course::getCategory, category);
        wrapper.eq(level != null, Course::getLevel, level);
        wrapper.like(tag != null && !tag.isEmpty(), Course::getTag, tag);
        wrapper.orderByAsc(Course::getId);
        return Result.success(courseService.list(wrapper));
    }

    @GetMapping("/front/page")
    public Result frontPage(@RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "12") Integer limit,
                            @RequestParam(required = false) String category,
                            @RequestParam(required = false) Integer level,
                            @RequestParam(required = false) String tag,
                            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getStatus, 1);
        wrapper.eq(category != null && !category.isEmpty(), Course::getCategory, category);
        wrapper.eq(level != null, Course::getLevel, level);
        wrapper.like(tag != null && !tag.isEmpty(), Course::getTag, tag);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Course::getTitle, keyword).or()
                    .like(Course::getDescription, keyword).or()
                    .like(Course::getTag, keyword));
        }
        wrapper.orderByAsc(Course::getId);
        Page<Course> result = courseService.page(new Page<>(page, limit), wrapper);
        return Result.success(PageResult.of(result));
    }

    @GetMapping("/info/{id}")
    public Result info(@PathVariable Long id) {
        return Result.success(courseService.getById(id));
    }

    /**
     * 课程知识点列表（含所属章节）
     */
    @GetMapping("/{id}/knowledge-points")
    public Result knowledgePoints(@PathVariable Long id) {
        List<CourseKnowledge> links = courseKnowledgeService.list(
                new LambdaQueryWrapper<CourseKnowledge>().eq(CourseKnowledge::getCourseId, id)
                        .orderByAsc(CourseKnowledge::getSort));
        List<CourseKnowledgeVO> result = new ArrayList<>();
        for (CourseKnowledge link : links) {
            Knowledge knowledge = knowledgeService.getById(link.getKnowledgeId());
            if (knowledge == null) {
                continue;
            }
            CourseKnowledgeVO vo = new CourseKnowledgeVO();
            vo.setKnowledgeId(knowledge.getId());
            vo.setName(knowledge.getName());
            vo.setDescription(knowledge.getDescription());
            vo.setDifficulty(knowledge.getDifficulty());
            vo.setCategory(knowledge.getCategory());
            vo.setSectionId(link.getSectionId());
            vo.setSort(link.getSort());
            if (link.getSectionId() != null) {
                CourseSection section = courseSectionService.getById(link.getSectionId());
                if (section != null) {
                    vo.setSectionTitle(section.getTitle());
                }
            }
            result.add(vo);
        }
        return Result.success(result);
    }

    @GetMapping("/{id}/sections")
    public Result sections(@PathVariable Long id) {
        List<CourseSection> sections = courseSectionService.list(
                new LambdaQueryWrapper<CourseSection>().eq(CourseSection::getCourseId, id)
                        .orderByAsc(CourseSection::getSort));
        return Result.success(sections);
    }

    @GetMapping("/{id}/resources")
    public Result resources(@PathVariable Long id,
                            @RequestParam(required = false) Long sectionId) {
        List<LearningResource> resources = learningResourceService.list(
                new LambdaQueryWrapper<LearningResource>()
                        .eq(LearningResource::getCourseId, id)
                        .eq(sectionId != null, LearningResource::getSectionId, sectionId)
                        .orderByAsc(LearningResource::getSort));
        return Result.success(resources);
    }

    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer limit,
                       @RequestParam(required = false) String title) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(title != null && !title.isEmpty(), Course::getTitle, title);
        wrapper.orderByDesc(Course::getCreateTime);
        Page<Course> result = courseService.page(new Page<>(page, limit), wrapper);
        return Result.success(PageResult.of(result));
    }

    @PostMapping("/save")
    @RequireRole({2, 3})
    public Result save(@RequestBody Course course) {
        if (course.getTitle() == null || course.getTitle().trim().isEmpty()) {
            throw new BusinessException("课程名称不能为空");
        }
        if (course.getId() == null && course.getTeacherId() == null) {
            course.setTeacherId(UserContext.getCurrentUserId());
        }
        return Result.success(courseService.saveOrUpdate(course));
    }

    @DeleteMapping("/delete/{id}")
    @RequireRole({2, 3})
    public Result delete(@PathVariable Long id) {
        return Result.success(courseService.removeById(id));
    }
}
