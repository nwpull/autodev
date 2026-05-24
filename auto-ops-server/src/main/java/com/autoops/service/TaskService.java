package com.autoops.service;

import com.autoops.dto.TaskDTO;
import com.autoops.entity.Task;
import com.autoops.vo.TaskVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 定时任务服务接口
 */
public interface TaskService extends IService<Task> {

    /**
     * 添加定时任务
     *
     * @param taskDTO 任务DTO
     * @return 添加后的任务VO
     */
    TaskVO addTask(TaskDTO taskDTO);

    /**
     * 更新定时任务
     *
     * @param id      任务ID
     * @param taskDTO 任务DTO
     * @return 更新后的任务VO
     */
    TaskVO updateTask(Long id, TaskDTO taskDTO);

    /**
     * 删除定时任务
     *
     * @param id 任务ID
     */
    void deleteTask(Long id);

    /**
     * 根据ID获取任务详情
     *
     * @param id 任务ID
     * @return 任务VO
     */
    TaskVO getTaskById(Long id);

    /**
     * 获取所有任务列表
     *
     * @return 任务VO列表
     */
    List<TaskVO> listTasks();

    /**
     * 分页查询任务列表
     *
     * @param page     页码
     * @param size     每页大小
     * @param keyword  搜索关键词（名称）
     * @param status   状态
     * @param taskType 任务类型
     * @return 分页结果
     */
    IPage<TaskVO> pageTasks(Integer page, Integer size, String keyword, Integer status, String taskType);

    /**
     * 根据状态查询任务列表
     *
     * @param status 状态：1启用 0禁用
     * @return 任务VO列表
     */
    List<TaskVO> listByStatus(Integer status);

    /**
     * 根据任务类型查询任务列表
     *
     * @param taskType 任务类型
     * @return 任务VO列表
     */
    List<TaskVO> listByTaskType(String taskType);

    /**
     * 切换任务状态
     *
     * @param id     任务ID
     * @param status 目标状态
     */
    void toggleStatus(Long id, Integer status);

    /**
     * 更新任务执行时间
     *
     * @param id              任务ID
     * @param lastExecuteTime 上次执行时间
     * @param nextExecuteTime 下次执行时间
     */
    void updateExecuteTime(Long id, java.time.LocalDateTime lastExecuteTime, java.time.LocalDateTime nextExecuteTime);
}
