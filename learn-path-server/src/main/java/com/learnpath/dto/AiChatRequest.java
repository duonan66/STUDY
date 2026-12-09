package com.learnpath.dto;

import lombok.Data;

/**
 * AI 学习助手提问请求
 */
@Data
public class AiChatRequest {

    /** 会话ID，为空时新建会话 */
    private Long sessionId;

    /** 课程ID，用于限定引用资料范围 */
    private Long courseId;

    /** 知识点ID，可为空 */
    private Long knowledgeId;

    /** 学生问题 */
    private String content;
}
