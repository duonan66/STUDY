package com.learnpath.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 推荐结果视图，需带可解释理由
 */
@Data
public class RecommendationVO {

    private Long id;
    private Long courseId;
    private Long knowledgeId;
    private String knowledgeName;
    private Long resourceId;
    private String resourceTitle;
    private Integer recommendType;
    private String reason;
    private Integer ignored;
    private LocalDateTime createTime;
}
