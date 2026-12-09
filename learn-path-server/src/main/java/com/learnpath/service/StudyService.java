package com.learnpath.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learnpath.common.BusinessException;
import com.learnpath.dao.AnswerRecordDao;
import com.learnpath.dao.CourseKnowledgeDao;
import com.learnpath.dao.KnowledgeMasteryDao;
import com.learnpath.dao.LearningEventDao;
import com.learnpath.dao.RecommendationRecordDao;
import com.learnpath.dao.StudyRecordDao;
import com.learnpath.dto.RecommendationVO;
import com.learnpath.entity.AnswerRecord;
import com.learnpath.entity.CourseKnowledge;
import com.learnpath.entity.Knowledge;
import com.learnpath.entity.KnowledgeMastery;
import com.learnpath.entity.KnowledgeRelation;
import com.learnpath.entity.LearningEvent;
import com.learnpath.entity.Question;
import com.learnpath.entity.RecommendationRecord;
import com.learnpath.entity.StudyRecord;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 学习相关业务：学习记录、答题判分、掌握度、学习路径推荐、薄弱点诊断。
 * 多课程改造后，掌握度与推荐均按“课程 + 知识点”维度统计。
 */
@Service
public class StudyService extends ServiceImpl<StudyRecordDao, StudyRecord> {

    /** 近期表现取最近多少条答题记录 */
    private static final int RECENT_LIMIT = 5;

    @Resource
    private AnswerRecordDao answerRecordDao;

    @Resource
    private KnowledgeMasteryDao knowledgeMasteryDao;

    @Resource
    private CourseKnowledgeDao courseKnowledgeDao;

    @Resource
    private RecommendationRecordDao recommendationRecordDao;

    @Resource
    private LearningEventDao learningEventDao;

    @Resource
    private KnowledgeService knowledgeService;

    @Resource
    private KnowledgeRelationService knowledgeRelationService;

    @Resource
    private QuestionService questionService;

    public void saveRecord(StudyRecord record) {
        if (record.getUserId() == null) {
            throw new BusinessException("请先登录");
        }
        if (record.getId() == null) {
            baseMapper.insert(record);
        } else {
            baseMapper.updateById(record);
        }
        recordEvent(record.getUserId(), record.getCourseId(), record.getKnowledgeId(),
                "study_record", null, record.getStudyTime() == null ? 0 : record.getStudyTime());
    }

    /**
     * 提交单题作答：服务端判分，返回判分结果与最新掌握度，不返回标准答案。
     */
    public Map<String, Object> submitAnswer(Long userId, Long courseId, Long questionId,
                                            String userAnswer, Integer durationSeconds) {
        if (userId == null) {
            throw new BusinessException("请先登录");
        }
        Question question = questionService.getById(questionId);
        if (question == null) {
            throw new BusinessException("试题不存在");
        }
        Long effectiveCourseId = courseId != null ? courseId : question.getCourseId();
        String answer = question.getAnswer() == null ? "" : question.getAnswer().trim();
        String submitted = userAnswer == null ? "" : userAnswer.trim();
        boolean correct = !answer.isEmpty() && answer.equalsIgnoreCase(submitted);

        AnswerRecord record = new AnswerRecord();
        record.setUserId(userId);
        record.setQuestionId(questionId);
        record.setKnowledgeId(question.getKnowledgeId());
        record.setCourseId(effectiveCourseId == null ? 0L : effectiveCourseId);
        record.setUserAnswer(submitted);
        record.setIsCorrect(correct ? 1 : 0);
        record.setDurationSeconds(durationSeconds == null ? 0 : Math.max(0, durationSeconds));
        record.setScore(correct ? 10 : 0);
        record.setQuestionVersion(question.getVersion() == null ? 1 : question.getVersion());
        answerRecordDao.insert(record);

        updateMastery(userId, record.getCourseId(), question.getKnowledgeId());
        recordEvent(userId, record.getCourseId(), question.getKnowledgeId(), "quiz_submit", null,
                record.getDurationSeconds());

        Map<String, Object> result = new HashMap<>();
        result.put("correct", correct);
        result.put("score", record.getScore());
        result.put("questionId", questionId);
        result.put("knowledgeId", question.getKnowledgeId());
        result.put("mastery", currentMastery(userId, record.getCourseId(), question.getKnowledgeId()));
        return result;
    }

    /**
     * 重新计算课程维度掌握度：正确率 70% + 近期正确率 30%
     */
    private void updateMastery(Long userId, Long courseId, Long knowledgeId) {
        if (knowledgeId == null) {
            return;
        }
        Long effectiveCourseId = courseId == null ? 0L : courseId;
        List<AnswerRecord> records = answerRecordDao.selectList(
                new LambdaQueryWrapper<AnswerRecord>()
                        .eq(AnswerRecord::getUserId, userId)
                        .eq(AnswerRecord::getCourseId, effectiveCourseId)
                        .eq(AnswerRecord::getKnowledgeId, knowledgeId)
                        .orderByDesc(AnswerRecord::getCreateTime));
        long totalCount = records.size();
        long correctCount = records.stream().filter(r -> r.getIsCorrect() != null && r.getIsCorrect() == 1).count();
        int rate = totalCount > 0 ? (int) (correctCount * 100 / totalCount) : 0;
        int recentTotal = (int) Math.min(RECENT_LIMIT, totalCount);
        int recentCorrect = (int) records.stream().limit(RECENT_LIMIT)
                .filter(r -> r.getIsCorrect() != null && r.getIsCorrect() == 1).count();
        int recentRate = recentTotal > 0 ? (int) (recentCorrect * 100 / recentTotal) : 0;
        int masteryValue = totalCount > 0 ? (int) Math.round(rate * 0.7 + recentRate * 0.3) : 0;

        KnowledgeMastery mastery = knowledgeMasteryDao.selectOne(
                new LambdaQueryWrapper<KnowledgeMastery>()
                        .eq(KnowledgeMastery::getUserId, userId)
                        .eq(KnowledgeMastery::getCourseId, effectiveCourseId)
                        .eq(KnowledgeMastery::getKnowledgeId, knowledgeId));
        if (mastery == null) {
            mastery = new KnowledgeMastery();
            mastery.setUserId(userId);
            mastery.setCourseId(effectiveCourseId);
            mastery.setKnowledgeId(knowledgeId);
            mastery.setCorrectCount((int) correctCount);
            mastery.setTotalCount((int) totalCount);
            mastery.setMastery(masteryValue);
            mastery.setLastStudyTime(LocalDateTime.now());
            knowledgeMasteryDao.insert(mastery);
        } else {
            mastery.setCorrectCount((int) correctCount);
            mastery.setTotalCount((int) totalCount);
            mastery.setMastery(masteryValue);
            mastery.setLastStudyTime(LocalDateTime.now());
            knowledgeMasteryDao.updateById(mastery);
        }
    }

    private int currentMastery(Long userId, Long courseId, Long knowledgeId) {
        KnowledgeMastery mastery = knowledgeMasteryDao.selectOne(
                new LambdaQueryWrapper<KnowledgeMastery>()
                        .eq(KnowledgeMastery::getUserId, userId)
                        .eq(KnowledgeMastery::getCourseId, courseId == null ? 0L : courseId)
                        .eq(KnowledgeMastery::getKnowledgeId, knowledgeId));
        return mastery == null ? 0 : mastery.getMastery();
    }

    private void recordEvent(Long userId, Long courseId, Long knowledgeId, String type, Long resourceId, int duration) {
        try {
            LearningEvent event = new LearningEvent();
            event.setUserId(userId);
            event.setCourseId(courseId == null ? 0L : courseId);
            event.setKnowledgeId(knowledgeId);
            event.setEventType(type);
            event.setResourceId(resourceId);
            event.setDurationSeconds(duration);
            learningEventDao.insert(event);
        } catch (Exception ignored) {
            // 行为采集失败不影响主流程
        }
    }

    public List<KnowledgeMastery> getUserMastery(Long userId, Long courseId) {
        LambdaQueryWrapper<KnowledgeMastery> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeMastery::getUserId, userId);
        wrapper.eq(courseId != null, KnowledgeMastery::getCourseId, courseId);
        return knowledgeMasteryDao.selectList(wrapper);
    }

    public List<StudyRecord> getUserRecords(Long userId, Long courseId) {
        LambdaQueryWrapper<StudyRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyRecord::getUserId, userId);
        wrapper.eq(courseId != null, StudyRecord::getCourseId, courseId);
        wrapper.orderByDesc(StudyRecord::getUpdateTime);
        return list(wrapper);
    }

    public List<AnswerRecord> getUserAnswerRecords(Long userId) {
        return answerRecordDao.selectList(
                new LambdaQueryWrapper<AnswerRecord>()
                        .eq(AnswerRecord::getUserId, userId)
                        .orderByDesc(AnswerRecord::getCreateTime));
    }

    /**
     * 个性化学习路径：限定课程知识点集合，拓扑排序 + 难度排序，并生成可解释推荐理由。
     */
    public List<RecommendationVO> recommendPath(Long userId, Long courseId) {
        if (courseId == null || courseId <= 0) {
            throw new BusinessException("请先选择课程");
        }
        List<CourseKnowledge> courseKnowledgeList = courseKnowledgeDao.selectList(
                new LambdaQueryWrapper<CourseKnowledge>()
                        .eq(CourseKnowledge::getCourseId, courseId)
                        .orderByAsc(CourseKnowledge::getSort));
        if (courseKnowledgeList.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> knowledgeIds = courseKnowledgeList.stream()
                .map(CourseKnowledge::getKnowledgeId).collect(Collectors.toSet());
        List<Knowledge> allKnowledge = knowledgeService.listByIds(knowledgeIds).stream()
                .filter(k -> k.getStatus() != null && k.getStatus() == 1)
                .sorted(Comparator.comparingInt(k -> k.getSort() == null ? 0 : k.getSort()))
                .collect(Collectors.toList());
        Map<Long, Knowledge> knowledgeMap = allKnowledge.stream()
                .collect(Collectors.toMap(Knowledge::getId, k -> k));

        Map<Long, KnowledgeMastery> masteryMap = getUserMastery(userId, courseId).stream()
                .collect(Collectors.toMap(KnowledgeMastery::getKnowledgeId, m -> m, (a, b) -> a));
        Set<Long> masteredIds = masteryMap.values().stream()
                .filter(m -> m.getMastery() != null && m.getMastery() >= 80)
                .map(KnowledgeMastery::getKnowledgeId).collect(Collectors.toSet());

        List<KnowledgeRelation> relations = knowledgeRelationService.list(
                        new LambdaQueryWrapper<KnowledgeRelation>()
                                .eq(KnowledgeRelation::getRelationType, 1)).stream()
                .filter(r -> knowledgeIds.contains(r.getFromId()) && knowledgeIds.contains(r.getToId()))
                .collect(Collectors.toList());

        List<Knowledge> ordered = new ArrayList<>();
        Queue<Long> queue = new LinkedList<>();
        Map<Long, Integer> inDegree = new HashMap<>();
        Map<Long, List<KnowledgeRelation>> adjacency = new HashMap<>();
        for (Long id : knowledgeIds) {
            inDegree.put(id, 0);
            adjacency.put(id, new ArrayList<>());
        }
        for (KnowledgeRelation r : relations) {
            adjacency.get(r.getFromId()).add(r);
            inDegree.merge(r.getToId(), 1, Integer::sum);
        }
        for (Long id : knowledgeIds) {
            if (inDegree.getOrDefault(id, 0) == 0) {
                queue.offer(id);
            }
        }
        Set<Long> visited = new HashSet<>();
        while (!queue.isEmpty()) {
            Long current = queue.poll();
            if (!visited.add(current)) {
                continue;
            }
            Knowledge k = knowledgeMap.get(current);
            if (k != null && !masteredIds.contains(current)) {
                ordered.add(k);
            }
            for (KnowledgeRelation r : adjacency.getOrDefault(current, Collections.emptyList())) {
                inDegree.merge(r.getToId(), -1, Integer::sum);
                if (inDegree.getOrDefault(r.getToId(), 0) <= 0) {
                    queue.offer(r.getToId());
                }
            }
        }
        for (Knowledge k : allKnowledge) {
            if (!visited.contains(k.getId()) && !masteredIds.contains(k.getId())) {
                ordered.add(k);
            }
        }
        ordered.sort(Comparator.comparingInt(k -> k.getDifficulty() == null ? 1 : k.getDifficulty()));

        // 重新计算并写入推荐记录
        recommendationRecordDao.delete(new LambdaQueryWrapper<RecommendationRecord>()
                .eq(RecommendationRecord::getUserId, userId)
                .eq(RecommendationRecord::getCourseId, courseId)
                .eq(RecommendationRecord::getIgnored, 0));
        List<RecommendationVO> result = new ArrayList<>();
        for (Knowledge k : ordered) {
            KnowledgeMastery mastery = masteryMap.get(k.getId());
            String reason = buildReason(k, mastery, relations, masteredIds, knowledgeMap);
            RecommendationRecord record = new RecommendationRecord();
            record.setUserId(userId);
            record.setCourseId(courseId);
            record.setKnowledgeId(k.getId());
            record.setRecommendType(2);
            record.setReason(reason);
            record.setIgnored(0);
            recommendationRecordDao.insert(record);

            RecommendationVO vo = new RecommendationVO();
            vo.setId(record.getId());
            vo.setCourseId(courseId);
            vo.setKnowledgeId(k.getId());
            vo.setKnowledgeName(k.getName());
            vo.setRecommendType(2);
            vo.setReason(reason);
            vo.setIgnored(0);
            vo.setCreateTime(record.getCreateTime());
            result.add(vo);
        }
        return result;
    }

    private String buildReason(Knowledge knowledge, KnowledgeMastery mastery,
                               List<KnowledgeRelation> relations, Set<Long> masteredIds,
                               Map<Long, Knowledge> knowledgeMap) {
        StringBuilder reason = new StringBuilder();
        String name = knowledge.getName();
        if (mastery == null || mastery.getTotalCount() == null || mastery.getTotalCount() == 0) {
            reason.append("知识点【").append(name).append("】暂无练习记录，建议先学习课程资料并完成练习");
        } else if (mastery.getMastery() != null && mastery.getMastery() < 60) {
            reason.append("知识点【").append(name).append("】掌握度 ").append(mastery.getMastery())
                    .append("%，建议优先复习");
        } else {
            reason.append("知识点【").append(name).append("】掌握度 ").append(mastery.getMastery())
                    .append("%，建议完成练习巩固");
        }
        for (KnowledgeRelation relation : relations) {
            if (relation.getToId().equals(knowledge.getId()) && !masteredIds.contains(relation.getFromId())) {
                Knowledge pre = knowledgeMap.get(relation.getFromId());
                if (pre != null) {
                    reason.append("；前置知识点【").append(pre.getName()).append("】尚未掌握");
                }
            }
        }
        return reason.toString();
    }

    /**
     * 薄弱点诊断：限定课程范围
     */
    public Map<String, Object> diagnosis(Long userId, Long courseId) {
        if (courseId == null || courseId <= 0) {
            throw new BusinessException("请先选择课程");
        }
        Set<Long> courseKnowledgeIds = courseKnowledgeDao.selectList(
                        new LambdaQueryWrapper<CourseKnowledge>().eq(CourseKnowledge::getCourseId, courseId))
                .stream().map(CourseKnowledge::getKnowledgeId).collect(Collectors.toSet());
        List<KnowledgeMastery> masteryList = getUserMastery(userId, courseId).stream()
                .filter(m -> courseKnowledgeIds.contains(m.getKnowledgeId()))
                .collect(Collectors.toList());
        List<StudyRecord> studyRecords = getUserRecords(userId, courseId);

        Set<Long> studyingKnowledgeIds = studyRecords.stream()
                .filter(r -> r.getKnowledgeId() != null && r.getProgress() != null && r.getProgress() > 0)
                .map(StudyRecord::getKnowledgeId).collect(Collectors.toSet());
        Map<Long, Integer> masteryMap = masteryList.stream()
                .collect(Collectors.toMap(KnowledgeMastery::getKnowledgeId, KnowledgeMastery::getMastery, (a, b) -> a));

        List<KnowledgeMastery> weakPoints = masteryList.stream()
                .filter(m -> m.getMastery() != null && m.getMastery() < 60)
                .sorted(Comparator.comparingInt(KnowledgeMastery::getMastery))
                .collect(Collectors.toList());
        long masteredCount = masteryList.stream().filter(m -> m.getMastery() != null && m.getMastery() >= 80).count();
        long learningByMastery = masteryList.stream()
                .filter(m -> m.getMastery() != null && m.getMastery() >= 60 && m.getMastery() < 80).count();
        long learningByStudy = studyingKnowledgeIds.stream()
                .filter(id -> !masteryMap.containsKey(id) && courseKnowledgeIds.contains(id)).count();
        long learningCount = learningByMastery + learningByStudy;

        List<KnowledgeRelation> allRelations = knowledgeRelationService.list(
                new LambdaQueryWrapper<KnowledgeRelation>().eq(KnowledgeRelation::getRelationType, 1));
        List<Map<String, Object>> weakDetails = new ArrayList<>();
        for (KnowledgeMastery wp : weakPoints) {
            Knowledge k = knowledgeService.getById(wp.getKnowledgeId());
            if (k == null) {
                continue;
            }
            Map<String, Object> detail = new HashMap<>();
            detail.put("knowledge", k);
            detail.put("mastery", wp.getMastery());
            detail.put("correctCount", wp.getCorrectCount());
            detail.put("totalCount", wp.getTotalCount());
            List<Map<String, Object>> preKnowledgeList = new ArrayList<>();
            for (KnowledgeRelation r : allRelations) {
                if (r.getToId().equals(wp.getKnowledgeId())) {
                    Knowledge preK = knowledgeService.getById(r.getFromId());
                    if (preK != null) {
                        Map<String, Object> preDetail = new HashMap<>();
                        preDetail.put("knowledge", preK);
                        preDetail.put("mastery", masteryMap.getOrDefault(preK.getId(), 0));
                        preDetail.put("isWeak", masteryMap.getOrDefault(preK.getId(), 0) < 60);
                        preKnowledgeList.add(preDetail);
                    }
                }
            }
            detail.put("preKnowledge", preKnowledgeList);
            weakDetails.add(detail);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("courseId", courseId);
        result.put("weakPoints", weakDetails);
        result.put("totalKnowledge", courseKnowledgeIds.size());
        result.put("masteredCount", masteredCount);
        result.put("learningCount", learningCount);
        result.put("weakCount", weakPoints.size());
        long notStarted = courseKnowledgeIds.size() - masteryMap.size();
        result.put("notStartedCount", Math.max(0, notStarted));
        return result;
    }
}
