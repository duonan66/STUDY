package com.learnpath.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学习行为事件
 */
@Data
@TableName("learning_event")
public class LearningEvent {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long courseId;
    private Long knowledgeId;
    private String eventType;
    private Long resourceId;
    private Integer durationSeconds;
    private LocalDateTime createTime;
}
