package com.learnpath.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.learnpath.common.RequireRole;
import com.learnpath.common.Result;
import com.learnpath.dao.AnswerRecordDao;
import com.learnpath.dao.KnowledgeMasteryDao;
import com.learnpath.dao.LearningEventDao;
import com.learnpath.dao.QuestionDao;
import com.learnpath.dao.StudyRecordDao;
import com.learnpath.dao.UserDao;
import com.learnpath.entity.AnswerRecord;
import com.learnpath.entity.KnowledgeMastery;
import com.learnpath.entity.LearningEvent;
import com.learnpath.entity.Question;
import com.learnpath.entity.StudyRecord;
import com.learnpath.entity.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 教师分析看板：以课程为班级统计完成率、掌握度分布、题目难度与近 7 天学习进展。
 */
@RestController
@RequestMapping("/teacher")
@RequireRole({2, 3})
public class TeacherController {

    @Resource
    private UserDao userDao;

    @Resource
    private StudyRecordDao studyRecordDao;

    @Resource
    private AnswerRecordDao answerRecordDao;

    @Resource
    private KnowledgeMasteryDao knowledgeMasteryDao;

    @Resource
    private QuestionDao questionDao;

    @Resource
    private LearningEventDao learningEventDao;

    @GetMapping("/classes/{id}/analytics")
    public Result<Map<String, Object>> analytics(@PathVariable Long id) {
        List<StudyRecord> studyRecords = studyRecordDao.selectList(
                new LambdaQueryWrapper<StudyRecord>().eq(StudyRecord::getCourseId, id));
        List<AnswerRecord> answerRecords = answerRecordDao.selectList(
                new LambdaQueryWrapper<AnswerRecord>().eq(AnswerRecord::getCourseId, id));
        List<KnowledgeMastery> masteries = knowledgeMasteryDao.selectList(
                new LambdaQueryWrapper<KnowledgeMastery>().eq(KnowledgeMastery::getCourseId, id));
        List<Question> questions = questionDao.selectList(
                new LambdaQueryWrapper<Question>().eq(Question::getCourseId, id));

        // 参与学生数：有学习记录或答题记录的学生
        Set<Long> studentIds = new java.util.HashSet<>();
        studyRecords.forEach(r -> studentIds.add(r.getUserId()));
        answerRecords.forEach(r -> studentIds.add(r.getUserId()));
        long studentCount = studentIds.size();
        long totalStudents = userDao.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, 1));

        // 平均完成率（学习进度）
        double avgProgress = studyRecords.isEmpty() ? 0.0
                : studyRecords.stream().filter(r -> r.getProgress() != null)
                .mapToInt(StudyRecord::getProgress).average().orElse(0.0);

        // 掌握度分布
        int low = 0, mid = 0, high = 0;
        for (KnowledgeMastery m : masteries) {
            int value = m.getMastery() == null ? 0 : m.getMastery();
            if (value < 60) {
                low++;
            } else if (value < 80) {
                mid++;
            } else {
                high++;
            }
        }
        Map<String, Object> distribution = new LinkedHashMap<>();
        distribution.put("low", low);
        distribution.put("mid", mid);
        distribution.put("high", high);

        // 题目难度正确率
        Map<Long, List<AnswerRecord>> byQuestion = answerRecords.stream()
                .collect(Collectors.groupingBy(AnswerRecord::getQuestionId));
        Map<String, Object> difficulty = new LinkedHashMap<>();
        for (int level = 1; level <= 3; level++) {
            List<Question> levelQuestions = new ArrayList<>();
            for (Question q : questions) {
                if (q.getDifficulty() != null && q.getDifficulty() == level) {
                    levelQuestions.add(q);
                }
            }
            long total = 0, correct = 0;
            for (Question q : levelQuestions) {
                List<AnswerRecord> records = byQuestion.getOrDefault(q.getId(), new ArrayList<>());
                total += records.size();
                correct += records.stream().filter(r -> r.getIsCorrect() != null && r.getIsCorrect() == 1).count();
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("questionCount", levelQuestions.size());
            item.put("answerCount", total);
            item.put("correctRate", total > 0 ? Math.round(correct * 100.0 / total) : 0);
            difficulty.put(String.valueOf(level), item);
        }

        // 近 7 天学习行为
        LocalDate today = LocalDate.now();
        Map<String, Long> trend = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            trend.put(day.format(DateTimeFormatter.ofPattern("MM-dd")), 0L);
        }
        List<LearningEvent> events = learningEventDao.selectList(
                new LambdaQueryWrapper<LearningEvent>()
                        .eq(LearningEvent::getCourseId, id)
                        .ge(LearningEvent::getCreateTime, LocalDateTime.now().minusDays(7)));
        for (LearningEvent event : events) {
            if (event.getCreateTime() == null) {
                continue;
            }
            String key = event.getCreateTime().toLocalDate()
                    .format(DateTimeFormatter.ofPattern("MM-dd"));
            trend.merge(key, 1L, Long::sum);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("courseId", id);
        result.put("studentCount", studentCount);
        result.put("totalStudents", totalStudents);
        result.put("participationRate", totalStudents > 0 ? Math.round(studentCount * 100.0 / totalStudents) : 0);
        result.put("avgProgress", Math.round(avgProgress));
        result.put("answerCount", answerRecords.size());
        result.put("masteryDistribution", distribution);
        result.put("difficultyStats", difficulty);
        result.put("studyTrend", trend);
        return Result.success(result);
    }
}
