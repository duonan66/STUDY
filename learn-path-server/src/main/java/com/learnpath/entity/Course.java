package com.learnpath.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("course")
public class Course {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String cover;
    private String description;
    /** 课程分类 */
    private String category;
    /** 难度等级：1 入门 2 进阶 3 高级 */
    private Integer level;
    /** 标签，逗号分隔 */
    private String tag;
    private String content;
    private String resourceUrl;
    private Long knowledgeId;
    private Long teacherId;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
