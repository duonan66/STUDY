package com.learnpath.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 学习助手消息
 */
@Data
@TableName("ai_message")
public class AiMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 会话ID */
    private Long sessionId;

    /** 所属学生ID */
    private Long userId;

    /** 角色：user / assistant */
    private String role;

    /** 消息内容 */
    private String content;

    /** 引用资料（JSON数组） */
    private String sources;

    /** 生成模型 */
    private String model;

    /** 生成方式：llm/local */
    private String mode;

    /** 审核状态：0待审核 1通过 2驳回 */
    private Integer reviewStatus;

    private LocalDateTime createTime;
}
