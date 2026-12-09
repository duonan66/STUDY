package com.learnpath.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 个性化推荐记录
 */
@Data
@TableName("recommendation_record")
public class RecommendationRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long courseId;
    private Long knowledgeId;
    private Long resourceId;
    /**
     * 1 资源 2 练习
     */
    private Integer recommendType;
    private String reason;
    private Integer ignored;
    private LocalDateTime createTime;
}
