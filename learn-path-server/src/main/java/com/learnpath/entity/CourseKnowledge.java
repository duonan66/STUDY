package com.learnpath.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程与知识点的关联（多对多）
 */
@Data
@TableName("course_knowledge")
public class CourseKnowledge {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long courseId;
    private Long knowledgeId;
    private Long sectionId;
    private Integer sort;
    private LocalDateTime createTime;
}
