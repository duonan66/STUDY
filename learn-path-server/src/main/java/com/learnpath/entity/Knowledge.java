package com.learnpath.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("knowledge")
public class Knowledge {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String description;
    private Integer difficulty;
    private String category;
    private Integer sort;
    /**
     * 审核状态：0待审核 1已通过 2已拒绝
     */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
