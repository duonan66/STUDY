package com.learnpath.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("knowledge_mastery")
public class KnowledgeMastery {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long knowledgeId;
    /** 所属课程，掌握度按课程维度统计 */
    private Long courseId;
    private Integer correctCount;
    private Integer totalCount;
    private Integer mastery;
    private LocalDateTime lastStudyTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
