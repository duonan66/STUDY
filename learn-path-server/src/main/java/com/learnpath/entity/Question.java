package com.learnpath.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("question")
public class Question {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private Integer type;
    private String options;
    private String answer;
    private String analysis;
    private Integer difficulty;
    private Long knowledgeId;
    /** 所属课程，0 表示全局 */
    private Long courseId;
    /** 试题版本 */
    private Integer version;
    /** 建议答题时长（秒） */
    private Integer timeLimit;
    private Long teacherId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
