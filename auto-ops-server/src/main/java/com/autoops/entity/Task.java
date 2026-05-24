package com.autoops.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 定时任务实体类
 * 对应 sys_task 表
 */
@Data
@TableName("sys_task")
public class Task {

    /**
     * 任务ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 任务类型：shell/python/sql/http
     */
    private String taskType;

    /**
     * Cron表达式
     */
    private String cronExpression;

    /**
     * 执行命令或脚本内容
     */
    private String command;

    /**
     * 任务参数，JSON格式
     */
    private String params;

    /**
     * 状态：1启用 0禁用
     */
    private Integer status;

    /**
     * 任务描述
     */
    private String description;

    /**
     * 上次执行时间
     */
    private LocalDateTime lastExecuteTime;

    /**
     * 下次执行时间
     */
    private LocalDateTime nextExecuteTime;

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
