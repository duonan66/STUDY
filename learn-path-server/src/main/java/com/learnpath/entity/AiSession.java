package com.learnpath.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 学习助手会话
 */
@Data
@TableName("ai_session")
public class AiSession {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 学生ID */
    private Long userId;

    /** 关联知识点ID（可为空） */
    private Long knowledgeId;

    /** 关联课程ID（0 表示不限课程） */
    private Long courseId;

    /** 会话标题 */
    private String title;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
