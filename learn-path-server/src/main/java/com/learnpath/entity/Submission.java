package com.learnpath.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 测验提交记录
 */
@Data
@TableName("submission")
public class Submission {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long quizId;
    private Long courseId;
    private String answers;
    private Integer score;
    private Integer totalScore;
    private Integer status;
    private LocalDateTime submitTime;
    private LocalDateTime gradeTime;
    private Integer durationSeconds;
}
