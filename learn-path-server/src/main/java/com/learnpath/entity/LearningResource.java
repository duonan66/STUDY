package com.learnpath.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程学习资源
 */
@Data
@TableName("learning_resource")
public class LearningResource {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long courseId;
    private Long sectionId;
    private String title;
    /**
     * 1 视频 2 文档 3 图片
     */
    private Integer type;
    private String url;
    private Integer sort;
    private LocalDateTime createTime;
}
