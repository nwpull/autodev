package com.autoops.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 脚本实体类
 * 对应 sys_script 表
 */
@Data
@TableName("sys_script")
public class Script {

    /**
     * 脚本ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 脚本名称
     */
    private String scriptName;

    /**
     * 脚本类型：shell/bash/python/powershell/sql
     */
    private String scriptType;

    /**
     * 脚本内容
     */
    private String content;

    /**
     * 脚本描述
     */
    private String description;

    /**
     * 状态：1启用 0禁用
     */
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
