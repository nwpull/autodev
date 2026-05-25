package com.autoops.service;

import com.autoops.dto.OperationLogQueryDTO;
import com.autoops.vo.OperationLogVO;
import com.autoops.vo.ServerStatusVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 监控服务接口
 */
public interface MonitorService {

    /**
     * 获取指定服务器状态
     *
     * @param serverId 服务器ID
     * @return 服务器状态VO
     */
    ServerStatusVO getServerStatus(Long serverId);

    /**
     * 获取所有服务器状态
     *
     * @return 服务器状态VO列表
     */
    List<ServerStatusVO> getAllServerStatus();

    /**
     * 分页查询操作日志
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    IPage<OperationLogVO> pageOperationLogs(OperationLogQueryDTO queryDTO);

    /**
     * 获取操作日志详情
     *
     * @param id 日志ID
     * @return 操作日志VO
     */
    OperationLogVO getOperationLogById(Long id);
}
