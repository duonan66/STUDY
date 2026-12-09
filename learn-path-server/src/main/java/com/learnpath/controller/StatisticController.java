package com.learnpath.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.learnpath.common.RequireRole;
import com.learnpath.common.Result;
import com.learnpath.entity.*;
import com.learnpath.dao.AnswerRecordDao;
import com.learnpath.dao.StudyRecordDao;
import com.learnpath.service.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/statistic")
@RequireRole({2, 3})
public class StatisticController {

    @Resource
    private UserService userService;

    @Resource
    private KnowledgeService knowledgeService;

    @Resource
    private CourseService courseService;

    @Resource
    private QuestionService questionService;

    @Resource
    private StudyService studyService;

    @Resource
    private StudyRecordDao studyRecordDao;

    @Resource
    private AnswerRecordDao answerRecordDao;

    @Resource
    private KnowledgeCategoryService knowledgeCategoryService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", userService.count(new LambdaQueryWrapper<User>().eq(User::getRole, 1)));
        data.put("teacherCount", userService.count(new LambdaQueryWrapper<User>().eq(User::getRole, 2)));
        data.put("knowledgeCount", knowledgeService.count());
        data.put("courseCount", courseService.count());
        data.put("questionCount", questionService.count());
        return Result.success(data);
    }

    @GetMapping("/knowledge")
    public Result<List<Map<String, Object>>> knowledgeStatistic() {
        List<Knowledge> knowledgeList = knowledgeService.list();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Knowledge k : knowledgeList) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", k.getId());
            item.put("name", k.getName());
            item.put("questionCount", questionService.count(
                    new LambdaQueryWrapper<Question>().eq(Question::getKnowledgeId, k.getId())));
            item.put("courseCount", courseService.count(
                    new LambdaQueryWrapper<Course>().eq(Course::getKnowledgeId, k.getId())));
            result.add(item);
        }
        return Result.success(result);
    }

    @GetMapping("/student")
    public Result<List<Map<String, Object>>> studentStatistic() {
        List<User> students = userService.list(
                new LambdaQueryWrapper<User>().eq(User::getRole, 1));
        List<Map<String, Object>> result = new ArrayList<>();
        for (User student : students) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", student.getId());
            item.put("username", student.getUsername());
            item.put("realName", student.getRealName());
            List<KnowledgeMastery> masteryList = studyService.getUserMastery(student.getId(), null);
            int avgMastery = 0;
            if (!masteryList.isEmpty()) {
                avgMastery = (int) masteryList.stream()
                        .mapToInt(KnowledgeMastery::getMastery)
                        .average()
                        .orElse(0);
            }
            item.put("avgMastery", avgMastery);
            item.put("knowledgeCount", masteryList.size());
            result.add(item);
        }
        return Result.success(result);
    }

    /**
     * 知识点分类分布
     */
    @GetMapping("/chart/category")
    public Result<List<Map<String, Object>>> categoryChart() {
        List<KnowledgeCategory> categories = knowledgeCategoryService.list();
        List<Knowledge> knowledgeList = knowledgeService.list();
        List<Map<String, Object>> result = new ArrayList<>();
        for (KnowledgeCategory category : categories) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", category.getName());
            long count = knowledgeList.stream()
                    .filter(k -> category.getName().equals(k.getCategory()))
                    .count();
            item.put("value", count);
            result.add(item);
        }
        return Result.success(result);
    }

    /**
     * 知识点难度分布
     */
    @GetMapping("/chart/difficulty")
    public Result<List<Map<String, Object>>> difficultyChart() {
        List<Knowledge> knowledgeList = knowledgeService.list();
        String[] levels = {"简单", "较易", "中等", "较难", "困难"};
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            int difficulty = i;
            Map<String, Object> item = new HashMap<>();
            item.put("name", levels[i - 1]);
            item.put("value", knowledgeList.stream().filter(k -> k.getDifficulty() == difficulty).count());
            result.add(item);
        }
        return Result.success(result);
    }

    /**
     * 试题类型分布
     */
    @GetMapping("/chart/question-type")
    public Result<List<Map<String, Object>>> questionTypeChart() {
        List<Question> questions = questionService.list();
        String[] types = {"单选题", "多选题", "判断题"};
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            int type = i;
            Map<String, Object> item = new HashMap<>();
            item.put("name", types[i - 1]);
            item.put("value", questions.stream().filter(q -> q.getType() == type).count());
            result.add(item);
        }
        return Result.success(result);
    }

    /**
     * 近7天学习记录趋势
     */
    @GetMapping("/chart/study-trend")
    public Result<Map<String, Object>> studyTrendChart() {
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        List<String> dates = new ArrayList<>();
        List<Long> studyCounts = new ArrayList<>();
        List<Long> answerCounts = new ArrayList<>();
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            dates.add(date.format(formatter));
            LocalDateTime startTime = date.atStartOfDay();
            LocalDateTime endTime = date.plusDays(1).atStartOfDay();
            
            long studyCount = studyRecordDao.selectCount(
                    new LambdaQueryWrapper<StudyRecord>()
                            .ge(StudyRecord::getCreateTime, startTime)
                            .lt(StudyRecord::getCreateTime, endTime));
            studyCounts.add(studyCount);
            
            long answerCount = answerRecordDao.selectCount(
                    new LambdaQueryWrapper<AnswerRecord>()
                            .ge(AnswerRecord::getCreateTime, startTime)
                            .lt(AnswerRecord::getCreateTime, endTime));
            answerCounts.add(answerCount);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("studyCounts", studyCounts);
        result.put("answerCounts", answerCounts);
        return Result.success(result);
    }
}
