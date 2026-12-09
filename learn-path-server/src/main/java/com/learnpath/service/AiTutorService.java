package com.learnpath.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learnpath.common.BusinessException;
import com.learnpath.common.PageResult;
import com.learnpath.dao.AiMessageDao;
import com.learnpath.dao.AiSessionDao;
import com.learnpath.dao.KnowledgeMasteryDao;
import com.learnpath.entity.AiMessage;
import com.learnpath.entity.AiSession;
import com.learnpath.entity.Course;
import com.learnpath.entity.Knowledge;
import com.learnpath.entity.KnowledgeMastery;
import com.learnpath.entity.Question;
import com.learnpath.entity.User;
import com.learnpath.util.AiPromptBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 学习助手：会话管理、课程资料问答、教师审核
 */
@Slf4j
@Service
public class AiTutorService extends ServiceImpl<AiSessionDao, AiSession> {

    /** 发送给模型的历史消息条数 */
    private static final int HISTORY_LIMIT = 6;

    /** 会话列表最多返回的条数 */
    private static final int SESSION_LIMIT = 50;

    /** 每次带入的练习题数量 */
    private static final int QUESTION_LIMIT = 5;

    @Resource
    private AiMessageDao aiMessageDao;

    @Resource
    private KnowledgeService knowledgeService;

    @Resource
    private CourseService courseService;

    @Resource
    private QuestionService questionService;

    @Resource
    private KnowledgeMasteryDao knowledgeMasteryDao;

    @Resource
    private UserService userService;

    @Resource
    private AiClient aiClient;

    /**
     * AI 服务状态（前端据此展示“AI 未连接”提示）
     */
    public Map<String, Object> status(Long userId) {
        Map<String, Object> result = new HashMap<>();
        result.put("available", aiClient.available());
        result.put("model", aiClient.available() ? aiClient.model() : "local");
        result.put("disclaimer", AiPromptBuilder.DISCLAIMER);
        result.put("prompts", AiPromptBuilder.defaultPrompts());
        return result;
    }

    /**
     * 当前用户的会话列表
     */
    public List<Map<String, Object>> sessions(Long userId, Long courseId) {
        LambdaQueryWrapper<AiSession> wrapper = new LambdaQueryWrapper<AiSession>()
                .eq(AiSession::getUserId, userId)
                .eq(courseId != null && courseId > 0, AiSession::getCourseId, courseId)
                .orderByDesc(AiSession::getUpdateTime)
                .last("LIMIT " + SESSION_LIMIT);
        List<AiSession> sessions = list(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        for (AiSession session : sessions) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", session.getId());
            item.put("title", session.getTitle());
            item.put("courseId", session.getCourseId());
            item.put("knowledgeId", session.getKnowledgeId());
            item.put("updateTime", session.getUpdateTime());
            long count = aiMessageDao.selectCount(new LambdaQueryWrapper<AiMessage>()
                    .eq(AiMessage::getSessionId, session.getId()));
            item.put("messageCount", count);
            List<AiMessage> last = aiMessageDao.selectList(new LambdaQueryWrapper<AiMessage>()
                    .eq(AiMessage::getSessionId, session.getId())
                    .orderByDesc(AiMessage::getId)
                    .last("LIMIT 1"));
            if (!last.isEmpty()) {
                item.put("lastContent", StrUtil.maxLength(StrUtil.nullToEmpty(last.get(0).getContent()), 60));
            }
            result.add(item);
        }
        return result;
    }

    /**
     * 会话消息（校验归属）
     */
    public List<AiMessage> messages(Long userId, Long sessionId) {
        AiSession session = getOwnSession(userId, sessionId);
        List<AiMessage> messages = aiMessageDao.selectList(new LambdaQueryWrapper<AiMessage>()
                .eq(AiMessage::getSessionId, session.getId())
                .orderByAsc(AiMessage::getId));
        return messages;
    }

    /**
     * 删除会话及其消息
     */
    public void deleteSession(Long userId, Long sessionId) {
        AiSession session = getOwnSession(userId, sessionId);
        aiMessageDao.delete(new LambdaQueryWrapper<AiMessage>().eq(AiMessage::getSessionId, session.getId()));
        removeById(session.getId());
    }

    /**
     * 核心：基于课程资料回答学生问题
     */
    public Map<String, Object> chat(Long userId, Long sessionId, Long courseId, Long knowledgeId, String content) {
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        content = StrUtil.trim(content);
        if (StrUtil.isBlank(content)) {
            throw new BusinessException("请输入问题内容");
        }
        if (content.length() > 500) {
            throw new BusinessException("问题有点长，请控制在 500 字以内");
        }
        User user = userService.getById(userId);
        if (user == null || user.getRole() == null || user.getRole() < 1) {
            throw new BusinessException(403, "当前账号无权使用学习助手");
        }

        AiSession session;
        if (sessionId != null) {
            session = getOwnSession(userId, sessionId);
            if (courseId != null) {
                session.setCourseId(courseId);
            }
        } else {
            session = new AiSession();
            session.setUserId(userId);
            session.setCourseId(courseId);
            session.setKnowledgeId(knowledgeId);
            session.setTitle(StrUtil.maxLength(content, 20));
            save(session);
        }
        Long finalSessionId = session.getId();

        // 1. 保存学生提问
        AiMessage userMessage = new AiMessage();
        userMessage.setSessionId(finalSessionId);
        userMessage.setUserId(userId);
        userMessage.setRole("user");
        userMessage.setContent(content);
        aiMessageDao.insert(userMessage);

        // 2. 组装课程资料上下文
        Knowledge knowledge = resolveKnowledge(knowledgeId, content);
        if (knowledge != null && session.getKnowledgeId() == null) {
            session.setKnowledgeId(knowledge.getId());
        }
        List<Course> courses;
        if (courseId != null) {
            Course course = courseService.getById(courseId);
            courses = course == null ? Collections.emptyList() : Collections.singletonList(course);
        } else if (knowledge != null) {
            courses = courseService.list(new LambdaQueryWrapper<Course>()
                    .eq(Course::getKnowledgeId, knowledge.getId())
                    .eq(Course::getStatus, 1)
                    .orderByDesc(Course::getUpdateTime)
                    .last("LIMIT 3"));
        } else {
            courses = Collections.emptyList();
        }
        List<Question> questions = knowledge == null ? Collections.emptyList()
                : questionService.list(new LambdaQueryWrapper<Question>()
                .eq(courseId != null, Question::getCourseId, courseId)
                .eq(Question::getKnowledgeId, knowledge.getId())
                .last("LIMIT " + QUESTION_LIMIT));
        Integer mastery = null;
        if (knowledge != null) {
            KnowledgeMastery masteryRecord = knowledgeMasteryDao.selectOne(new LambdaQueryWrapper<KnowledgeMastery>()
                    .eq(KnowledgeMastery::getUserId, userId)
                    .eq(courseId != null, KnowledgeMastery::getCourseId, courseId)
                    .eq(KnowledgeMastery::getKnowledgeId, knowledge.getId()));
            if (masteryRecord != null) {
                mastery = masteryRecord.getMastery();
            }
        }

        // 3. 组织模型输入
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(message("system", AiPromptBuilder.systemPrompt()));
        String context = AiPromptBuilder.buildContext(knowledge, courses, questions, mastery);
        if (StrUtil.isNotBlank(context)) {
            messages.add(message("system", "以下是本课程的资料，请优先依据资料回答学生问题：\n" + context));
        }
        List<AiMessage> history = aiMessageDao.selectList(new LambdaQueryWrapper<AiMessage>()
                .eq(AiMessage::getSessionId, finalSessionId)
                .orderByDesc(AiMessage::getId)
                .last("LIMIT " + HISTORY_LIMIT));
        Collections.reverse(history);
        for (AiMessage item : history) {
            messages.add(message(item.getRole(), item.getContent()));
        }

        // 4. 调用模型，失败时退回本地资料回答（保证演示可用）
        String answer;
        String mode;
        String model;
        try {
            answer = aiClient.chat(messages);
            mode = "llm";
            model = aiClient.model();
        } catch (BusinessException e) {
            log.warn("AI 服务调用失败，改用本地资料回答：{}", e.getMessage());
            answer = AiPromptBuilder.localAnswer(knowledge, courses, mastery);
            mode = "local";
            model = "local";
        }

        // 5. 记录回答与引用资料
        List<Map<String, Object>> sources = buildSources(knowledge, courses, questions);
        AiMessage assistantMessage = new AiMessage();
        assistantMessage.setSessionId(finalSessionId);
        assistantMessage.setUserId(userId);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(answer);
        assistantMessage.setSources(JSONUtil.toJsonStr(sources));
        assistantMessage.setModel(model);
        assistantMessage.setMode(mode);
        assistantMessage.setReviewStatus(0);
        aiMessageDao.insert(assistantMessage);

        session.setUpdateTime(LocalDateTime.now());
        updateById(session);

        Map<String, Object> result = new HashMap<>();
        result.put("sessionId", finalSessionId);
        result.put("messageId", assistantMessage.getId());
        result.put("title", session.getTitle());
        result.put("content", answer);
        result.put("sources", sources);
        result.put("mode", mode);
        result.put("model", model);
        result.put("disclaimer", AiPromptBuilder.DISCLAIMER);
        return result;
    }

    /**
     * 教师审核分页：查看 AI 回答、对应用户与问题
     */
    public PageResult<Map<String, Object>> reviewPage(Integer page, Integer limit, Integer status, String keyword) {
        Page<AiMessage> pageInfo = aiMessageDao.selectPage(new Page<>(page, limit),
                new LambdaQueryWrapper<AiMessage>()
                        .eq(AiMessage::getRole, "assistant")
                        .eq(status != null, AiMessage::getReviewStatus, status)
                        .like(StrUtil.isNotBlank(keyword), AiMessage::getContent, keyword)
                        .orderByDesc(AiMessage::getId));
        List<Map<String, Object>> records = new ArrayList<>();
        for (AiMessage message : pageInfo.getRecords()) {
            Map<String, Object> row = new HashMap<>();
            row.put("id", message.getId());
            row.put("sessionId", message.getSessionId());
            row.put("content", message.getContent());
            row.put("sources", message.getSources());
            row.put("mode", message.getMode());
            row.put("model", message.getModel());
            row.put("reviewStatus", message.getReviewStatus());
            row.put("createTime", message.getCreateTime());
            AiSession session = getById(message.getSessionId());
            row.put("sessionTitle", session == null ? "" : session.getTitle());
            User user = userService.getById(message.getUserId());
            row.put("username", user == null ? "" : (StrUtil.isNotBlank(user.getRealName()) ? user.getRealName() : user.getUsername()));
            AiMessage question = aiMessageDao.selectOne(new LambdaQueryWrapper<AiMessage>()
                    .eq(AiMessage::getSessionId, message.getSessionId())
                    .eq(AiMessage::getRole, "user")
                    .lt(AiMessage::getId, message.getId())
                    .orderByDesc(AiMessage::getId)
                    .last("LIMIT 1"));
            row.put("question", question == null ? "" : question.getContent());
            records.add(row);
        }
        return new PageResult<>(records, pageInfo.getTotal(), pageInfo.getCurrent(), pageInfo.getSize());
    }

    /**
     * 教师审核：通过 / 驳回
     */
    public void review(Long messageId, Integer status) {
        if (status == null || (status != 1 && status != 2)) {
            throw new BusinessException("审核状态不正确");
        }
        AiMessage message = aiMessageDao.selectById(messageId);
        if (message == null || !"assistant".equals(message.getRole())) {
            throw new BusinessException("待审核的 AI 回答不存在");
        }
        message.setReviewStatus(status);
        aiMessageDao.updateById(message);
    }

    private AiSession getOwnSession(Long userId, Long sessionId) {
        AiSession session = getById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权访问该会话");
        }
        return session;
    }

    /**
     * 根据知识点ID或问题文本匹配知识点
     */
    private Knowledge resolveKnowledge(Long knowledgeId, String content) {
        if (knowledgeId != null) {
            Knowledge knowledge = knowledgeService.getById(knowledgeId);
            if (knowledge != null) {
                return knowledge;
            }
        }
        List<Knowledge> all = knowledgeService.list(new LambdaQueryWrapper<Knowledge>()
                .eq(Knowledge::getStatus, 1));
        for (Knowledge knowledge : all) {
            if (StrUtil.isNotBlank(knowledge.getName()) && content.contains(knowledge.getName())) {
                return knowledge;
            }
        }
        return null;
    }

    private List<Map<String, Object>> buildSources(Knowledge knowledge, List<Course> courses, List<Question> questions) {
        List<Map<String, Object>> sources = new ArrayList<>();
        if (knowledge != null) {
            sources.add(source("knowledge", knowledge.getId(), knowledge.getName()));
        }
        for (Course course : courses) {
            sources.add(source("course", course.getId(), course.getTitle()));
        }
        for (Question question : questions) {
            sources.add(source("question", question.getId(), question.getTitle()));
        }
        return sources;
    }

    private Map<String, Object> source(String type, Long id, String title) {
        Map<String, Object> item = new HashMap<>();
        item.put("type", type);
        item.put("id", id);
        item.put("title", title);
        return item;
    }

    private Map<String, String> message(String role, String content) {
        Map<String, String> item = new HashMap<>();
        item.put("role", role);
        item.put("content", content == null ? "" : content);
        return item;
    }
}
