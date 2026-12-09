package com.learnpath.controller;

import com.learnpath.common.BusinessException;
import com.learnpath.common.PageResult;
import com.learnpath.common.Result;
import com.learnpath.dto.AiChatRequest;
import com.learnpath.dto.AiReviewRequest;
import com.learnpath.entity.AiMessage;
import com.learnpath.entity.User;
import com.learnpath.service.AiTutorService;
import com.learnpath.service.UserService;
import com.learnpath.util.UserContext;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * AI 学习助手接口
 */
@RestController
public class AiTutorController {

    @Resource
    private AiTutorService aiTutorService;

    @Resource
    private UserService userService;

    /**
     * AI 服务状态与默认推荐问题
     */
    @GetMapping("/ai/tutor/status")
    public Result<Map<String, Object>> status() {
        return Result.success(aiTutorService.status(currentUserId()));
    }

    /**
     * 我的会话列表
     */
    @GetMapping("/ai/tutor/sessions")
    public Result<List<Map<String, Object>>> sessions(@RequestParam(required = false) Long courseId) {
        return Result.success(aiTutorService.sessions(currentUserId(), courseId));
    }

    /**
     * 会话消息
     */
    @GetMapping("/ai/tutor/sessions/{id}/messages")
    public Result<List<AiMessage>> messages(@PathVariable Long id) {
        return Result.success(aiTutorService.messages(currentUserId(), id));
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/ai/tutor/sessions/{id}")
    public Result<Void> deleteSession(@PathVariable Long id) {
        aiTutorService.deleteSession(currentUserId(), id);
        return Result.success();
    }

    /**
     * 向学习助手提问
     */
    @PostMapping("/ai/tutor/chat")
    public Result<Map<String, Object>> chat(@RequestBody AiChatRequest request) {
        return Result.success(aiTutorService.chat(currentUserId(), request.getSessionId(),
                request.getCourseId(), request.getKnowledgeId(), request.getContent()));
    }

    /**
     * 教师审核分页
     */
    @GetMapping("/ai/tutor/review/page")
    public Result<PageResult<Map<String, Object>>> reviewPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        requireTeacher();
        return Result.success(aiTutorService.reviewPage(page, limit, status, keyword));
    }

    /**
     * 教师审核：1 通过 2 驳回
     */
    @PostMapping("/ai/tutor/review")
    public Result<Void> review(@RequestBody AiReviewRequest request) {
        requireTeacher();
        aiTutorService.review(request.getId(), request.getStatus());
        return Result.success();
    }

    private Long currentUserId() {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return userId;
    }

    private void requireTeacher() {
        User user = userService.getById(currentUserId());
        if (user == null || user.getRole() == null || user.getRole() < 2) {
            throw new BusinessException(403, "仅教师或管理员可操作");
        }
    }
}
