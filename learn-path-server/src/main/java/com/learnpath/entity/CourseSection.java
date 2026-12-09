package com.learnpath.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程章节
 */
@Data
@TableName("course_section")
public class CourseSection {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long courseId;
    private String title;
    private String content;
    private String resourceUrl;
    private Integer sort;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
