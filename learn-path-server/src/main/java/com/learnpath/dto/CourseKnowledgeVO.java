package com.learnpath.dto;

import lombok.Data;

/**
 * 课程知识点视图
 */
@Data
public class CourseKnowledgeVO {

    private Long knowledgeId;
    private String name;
    private String description;
    private Integer difficulty;
    private String category;
    private Long sectionId;
    private String sectionTitle;
    private Integer sort;
}
