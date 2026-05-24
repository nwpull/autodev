package com.autoops.mapper;

import com.autoops.entity.Task;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 定时任务Mapper接口
 */
@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    /**
     * 根据任务名称查询任务
     *
     * @param taskName 任务名称
     * @return 任务实体
     */
    @Select("SELECT * FROM sys_task WHERE task_name = #{taskName}")
    Task selectByTaskName(@Param("taskName") String taskName);

    /**
     * 根据状态查询任务列表
     *
     * @param status 状态
     * @return 任务列表
     */
    @Select("SELECT * FROM sys_task WHERE status = #{status}")
    List<Task> selectByStatus(@Param("status") Integer status);

    /**
     * 根据任务类型查询任务列表
     *
     * @param taskType 任务类型
     * @return 任务列表
     */
    @Select("SELECT * FROM sys_task WHERE task_type = #{taskType}")
    List<Task> selectByTaskType(@Param("taskType") String taskType);

    /**
     * 统计任务名称数量（排除指定ID）
     *
     * @param taskName 任务名称
     * @param id       排除的任务ID
     * @return 数量
     */
    @Select("SELECT COUNT(*) FROM sys_task WHERE task_name = #{taskName} AND id != #{id}")
    Long countByTaskNameExcludeId(@Param("taskName") String taskName, @Param("id") Long id);
}
