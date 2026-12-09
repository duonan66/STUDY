package com.learnpath.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("answer_record")
public class AnswerRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long questionId;
    private Long knowledgeId;
    private Long courseId;
    private String userAnswer;
    private Integer isCorrect;
    private Integer durationSeconds;
    private Integer score;
    private Integer questionVersion;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
