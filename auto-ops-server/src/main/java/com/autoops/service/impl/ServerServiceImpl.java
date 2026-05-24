package com.autoops.service.impl;

import com.autoops.common.exception.BusinessException;
import com.autoops.common.result.ResultCode;
import com.autoops.dto.ServerDTO;
import com.autoops.entity.Server;
import com.autoops.mapper.ServerMapper;
import com.autoops.service.ServerService;
import com.autoops.vo.ServerVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 服务器服务实现类
 */
@Service
@RequiredArgsConstructor
public class ServerServiceImpl extends ServiceImpl<ServerMapper, Server> implements ServerService {

    private final ServerMapper serverMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ServerVO addServer(ServerDTO serverDTO) {
        // 校验IP是否已存在
        Server existingServer = serverMapper.selectByIp(serverDTO.getIp());
        if (existingServer != null) {
            throw new BusinessException("服务器IP已存在");
        }

        // 创建服务器实体
        Server server = new Server();
        BeanUtils.copyProperties(serverDTO, server);

        // 设置默认状态为启用
        if (server.getStatus() == null) {
            server.setStatus(1);
        }

        // 保存到数据库
        serverMapper.insert(server);

        return convertToVO(server);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ServerVO updateServer(Long id, ServerDTO serverDTO) {
        // 查询服务器是否存在
        Server server = serverMapper.selectById(id);
        if (server == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        // 校验IP是否与其他服务器冲突
        if (!server.getIp().equals(serverDTO.getIp())) {
            Long count = serverMapper.countByIpExcludeId(serverDTO.getIp(), id);
            if (count > 0) {
                throw new BusinessException("服务器IP已存在");
            }
        }

        // 更新属性
        BeanUtils.copyProperties(serverDTO, server);
        server.setId(id);

        // 更新数据库
        serverMapper.updateById(server);

        return convertToVO(server);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteServer(Long id) {
        // 查询服务器是否存在
        Server server = serverMapper.selectById(id);
        if (server == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        // 删除服务器
        serverMapper.deleteById(id);
    }

    @Override
    public ServerVO getServerById(Long id) {
        Server server = serverMapper.selectById(id);
        if (server == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return convertToVO(server);
    }

    @Override
    public List<ServerVO> listServers() {
        List<Server> servers = serverMapper.selectList(null);
        return servers.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public IPage<ServerVO> pageServers(Integer page, Integer size, String keyword, Integer status, String protocol) {
        // 构建分页对象
        Page<Server> pageParam = new Page<>(page, size);

        // 构建查询条件
        LambdaQueryWrapper<Server> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索（名称或IP）
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Server::getName, keyword)
                    .or()
                    .like(Server::getIp, keyword));
        }

        // 状态筛选
        if (status != null) {
            wrapper.eq(Server::getStatus, status);
        }

        // 协议类型筛选
        if (StringUtils.hasText(protocol)) {
            wrapper.eq(Server::getProtocol, protocol);
        }

        // 按创建时间倒序
        wrapper.orderByDesc(Server::getCreateTime);

        // 执行分页查询
        IPage<Server> serverPage = serverMapper.selectPage(pageParam, wrapper);

        // 转换为VO分页结果
        List<ServerVO> voList = serverPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        Page<ServerVO> voPage = new Page<>();
        voPage.setCurrent(serverPage.getCurrent());
        voPage.setSize(serverPage.getSize());
        voPage.setTotal(serverPage.getTotal());
        voPage.setPages(serverPage.getPages());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public List<ServerVO> listByStatus(Integer status) {
        List<Server> servers = serverMapper.selectByStatus(status);
        return servers.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public ServerVO getByIp(String ip) {
        Server server = serverMapper.selectByIp(ip);
        if (server == null) {
            return null;
        }
        return convertToVO(server);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id, Integer status) {
        // 查询服务器是否存在
        Server server = serverMapper.selectById(id);
        if (server == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        // 校验状态值
        if (status != 0 && status != 1) {
            throw new BusinessException("状态值无效");
        }

        // 更新状态
        server.setStatus(status);
        serverMapper.updateById(server);
    }

    /**
     * 将Server实体转换为ServerVO
     *
     * @param server 服务器实体
     * @return 服务器VO
     */
    private ServerVO convertToVO(Server server) {
        if (server == null) {
            return null;
        }
        ServerVO vo = new ServerVO();
        BeanUtils.copyProperties(server, vo);
        // 注意：VO中不包含password字段，确保安全
        return vo;
    }
}
