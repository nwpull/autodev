package com.autoops.service.impl;

import com.autoops.common.exception.BusinessException;
import com.autoops.common.result.ResultCode;
import com.autoops.dto.OperationLogQueryDTO;
import com.autoops.entity.Server;
import com.autoops.entity.SysOperationLog;
import com.autoops.mapper.ServerMapper;
import com.autoops.mapper.SysOperationLogMapper;
import com.autoops.service.MonitorService;
import com.autoops.vo.OperationLogVO;
import com.autoops.vo.ServerStatusVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * 监控服务实现类
 */
@Service
@RequiredArgsConstructor
public class MonitorServiceImpl implements MonitorService {

    private final ServerMapper serverMapper;
    private final SysOperationLogMapper sysOperationLogMapper;

    private final Random random = new Random();

    @Override
    public ServerStatusVO getServerStatus(Long serverId) {
        // 查询服务器信息
        Server server = serverMapper.selectById(serverId);
        if (server == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "服务器不存在");
        }

        // 模拟获取服务器状态（实际项目中可通过SSH或Agent获取真实数据）
        return generateServerStatus(server);
    }

    @Override
    public List<ServerStatusVO> getAllServerStatus() {
        // 查询所有启用的服务器
        List<Server> servers = serverMapper.selectList(
                new LambdaQueryWrapper<Server>().eq(Server::getStatus, 1)
        );

        // 模拟获取每个服务器的状态
        List<ServerStatusVO> statusList = new ArrayList<>();
        for (Server server : servers) {
            statusList.add(generateServerStatus(server));
        }

        return statusList;
    }

    @Override
    public IPage<OperationLogVO> pageOperationLogs(OperationLogQueryDTO queryDTO) {
        // 构建分页对象
        Page<SysOperationLog> pageParam = new Page<>(queryDTO.getPage(), queryDTO.getSize());

        // 构建查询条件
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索（操作用户名或操作内容）
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(SysOperationLog::getUsername, queryDTO.getKeyword())
                    .or()
                    .like(SysOperationLog::getOperation, queryDTO.getKeyword()));
        }

        // 操作模块筛选
        if (StringUtils.hasText(queryDTO.getModule())) {
            wrapper.like(SysOperationLog::getModule, queryDTO.getModule());
        }

        // 操作用户名筛选
        if (StringUtils.hasText(queryDTO.getOperator())) {
            wrapper.like(SysOperationLog::getUsername, queryDTO.getOperator());
        }

        // 操作状态筛选
        if (queryDTO.getStatus() != null) {
            wrapper.eq(SysOperationLog::getStatus, queryDTO.getStatus());
        }

        // 时间范围筛选
        if (queryDTO.getStartTime() != null) {
            wrapper.ge(SysOperationLog::getCreateTime, queryDTO.getStartTime());
        }
        if (queryDTO.getEndTime() != null) {
            wrapper.le(SysOperationLog::getCreateTime, queryDTO.getEndTime());
        }

        // 按创建时间倒序
        wrapper.orderByDesc(SysOperationLog::getCreateTime);

        // 执行分页查询
        IPage<SysOperationLog> logPage = sysOperationLogMapper.selectPage(pageParam, wrapper);

        // 转换为VO分页结果
        List<OperationLogVO> voList = logPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        Page<OperationLogVO> voPage = new Page<>();
        voPage.setCurrent(logPage.getCurrent());
        voPage.setSize(logPage.getSize());
        voPage.setTotal(logPage.getTotal());
        voPage.setPages(logPage.getPages());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public OperationLogVO getOperationLogById(Long id) {
        SysOperationLog log = sysOperationLogMapper.selectById(id);
        if (log == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "日志不存在");
        }
        return convertToVO(log);
    }

    /**
     * 模拟生成服务器状态数据
     * 实际项目中可通过SSH或Agent获取真实数据
     *
     * @param server 服务器实体
     * @return 服务器状态VO
     */
    private ServerStatusVO generateServerStatus(Server server) {
        ServerStatusVO statusVO = new ServerStatusVO();
        statusVO.setServerId(server.getId());
        statusVO.setServerName(server.getName());
        statusVO.setIp(server.getIp());

        // 模拟服务器在线状态（90%概率在线）
        int isOnline = random.nextInt(100) < 90 ? 1 : 0;
        statusVO.setStatus(isOnline);

        if (isOnline == 1) {
            // 模拟CPU使用率（10%-90%）
            statusVO.setCpuUsage(10 + random.nextDouble() * 80);
            // 模拟内存使用率（20%-95%）
            statusVO.setMemoryUsage(20 + random.nextDouble() * 75);
            // 模拟磁盘使用率（30%-80%）
            statusVO.setDiskUsage(30 + random.nextDouble() * 50);
        } else {
            // 离线时使用率为0
            statusVO.setCpuUsage(0.0);
            statusVO.setMemoryUsage(0.0);
            statusVO.setDiskUsage(0.0);
        }

        statusVO.setLastCheckTime(LocalDateTime.now());

        return statusVO;
    }

    /**
     * 将SysOperationLog实体转换为OperationLogVO
     *
     * @param log 操作日志实体
     * @return 操作日志VO
     */
    private OperationLogVO convertToVO(SysOperationLog log) {
        if (log == null) {
            return null;
        }
        OperationLogVO vo = new OperationLogVO();
        BeanUtils.copyProperties(log, vo);
        vo.setOperator(log.getUsername());
        vo.setParams(log.getRequestParams());
        vo.setDuration(log.getExecuteTime());
        return vo;
    }
}
