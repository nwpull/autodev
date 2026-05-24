package com.autoops.service.impl;

import com.autoops.common.exception.BusinessException;
import com.autoops.common.result.ResultCode;
import com.autoops.dto.TaskDTO;
import com.autoops.entity.Task;
import com.autoops.mapper.TaskMapper;
import com.autoops.service.TaskService;
import com.autoops.vo.TaskVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 定时任务服务实现类
 */
@Service
@RequiredArgsConstructor
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    private final TaskMapper taskMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskVO addTask(TaskDTO taskDTO) {
        // 校验任务名称是否已存在
        Task existingTask = taskMapper.selectByTaskName(taskDTO.getTaskName());
        if (existingTask != null) {
            throw new BusinessException("任务名称已存在");
        }

        // 创建任务实体
        Task task = new Task();
        BeanUtils.copyProperties(taskDTO, task);

        // 设置默认状态为启用
        if (task.getStatus() == null) {
            task.setStatus(1);
        }

        // 保存到数据库
        taskMapper.insert(task);

        return convertToVO(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskVO updateTask(Long id, TaskDTO taskDTO) {
        // 查询任务是否存在
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        // 校验任务名称是否与其他任务冲突
        if (!task.getTaskName().equals(taskDTO.getTaskName())) {
            Long count = taskMapper.countByTaskNameExcludeId(taskDTO.getTaskName(), id);
            if (count > 0) {
                throw new BusinessException("任务名称已存在");
            }
        }

        // 更新属性
        BeanUtils.copyProperties(taskDTO, task);
        task.setId(id);

        // 更新数据库
        taskMapper.updateById(task);

        return convertToVO(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(Long id) {
        // 查询任务是否存在
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        // 删除任务
        taskMapper.deleteById(id);
    }

    @Override
    public TaskVO getTaskById(Long id) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return convertToVO(task);
    }

    @Override
    public List<TaskVO> listTasks() {
        List<Task> tasks = taskMapper.selectList(null);
        return tasks.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public IPage<TaskVO> pageTasks(Integer page, Integer size, String keyword, Integer status, String taskType) {
        // 构建分页对象
        Page<Task> pageParam = new Page<>(page, size);

        // 构建查询条件
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索（名称）
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Task::getTaskName, keyword);
        }

        // 状态筛选
        if (status != null) {
            wrapper.eq(Task::getStatus, status);
        }

        // 任务类型筛选
        if (StringUtils.hasText(taskType)) {
            wrapper.eq(Task::getTaskType, taskType);
        }

        // 按创建时间倒序
        wrapper.orderByDesc(Task::getCreateTime);

        // 执行分页查询
        IPage<Task> taskPage = taskMapper.selectPage(pageParam, wrapper);

        // 转换为VO分页结果
        List<TaskVO> voList = taskPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        Page<TaskVO> voPage = new Page<>();
        voPage.setCurrent(taskPage.getCurrent());
        voPage.setSize(taskPage.getSize());
        voPage.setTotal(taskPage.getTotal());
        voPage.setPages(taskPage.getPages());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public List<TaskVO> listByStatus(Integer status) {
        List<Task> tasks = taskMapper.selectByStatus(status);
        return tasks.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TaskVO> listByTaskType(String taskType) {
        List<Task> tasks = taskMapper.selectByTaskType(taskType);
        return tasks.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id, Integer status) {
        // 查询任务是否存在
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        // 校验状态值
        if (status != 0 && status != 1) {
            throw new BusinessException("状态值无效");
        }

        // 更新状态
        task.setStatus(status);
        taskMapper.updateById(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExecuteTime(Long id, LocalDateTime lastExecuteTime, LocalDateTime nextExecuteTime) {
        // 查询任务是否存在
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        // 更新执行时间
        task.setLastExecuteTime(lastExecuteTime);
        task.setNextExecuteTime(nextExecuteTime);
        taskMapper.updateById(task);
    }

    /**
     * 将Task实体转换为TaskVO
     *
     * @param task 任务实体
     * @return 任务VO
     */
    private TaskVO convertToVO(Task task) {
        if (task == null) {
            return null;
        }
        TaskVO vo = new TaskVO();
        BeanUtils.copyProperties(task, vo);
        return vo;
    }
}
