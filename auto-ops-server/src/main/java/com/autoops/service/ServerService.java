package com.autoops.service;

import com.autoops.dto.ServerDTO;
import com.autoops.entity.Server;
import com.autoops.vo.ServerVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 服务器服务接口
 */
public interface ServerService extends IService<Server> {

    /**
     * 添加服务器
     *
     * @param serverDTO 服务器DTO
     * @return 添加后的服务器VO
     */
    ServerVO addServer(ServerDTO serverDTO);

    /**
     * 更新服务器
     *
     * @param id        服务器ID
     * @param serverDTO 服务器DTO
     * @return 更新后的服务器VO
     */
    ServerVO updateServer(Long id, ServerDTO serverDTO);

    /**
     * 删除服务器
     *
     * @param id 服务器ID
     */
    void deleteServer(Long id);

    /**
     * 根据ID获取服务器详情
     *
     * @param id 服务器ID
     * @return 服务器VO
     */
    ServerVO getServerById(Long id);

    /**
     * 获取所有服务器列表
     *
     * @return 服务器VO列表
     */
    List<ServerVO> listServers();

    /**
     * 分页查询服务器列表
     *
     * @param page     页码
     * @param size     每页大小
     * @param keyword  搜索关键词（名称或IP）
     * @param status   状态
     * @param protocol 协议类型
     * @return 分页结果
     */
    IPage<ServerVO> pageServers(Integer page, Integer size, String keyword, Integer status, String protocol);

    /**
     * 根据状态查询服务器列表
     *
     * @param status 状态：1启用 0禁用
     * @return 服务器VO列表
     */
    List<ServerVO> listByStatus(Integer status);

    /**
     * 根据IP查询服务器
     *
     * @param ip IP地址
     * @return 服务器VO
     */
    ServerVO getByIp(String ip);

    /**
     * 切换服务器状态
     *
     * @param id     服务器ID
     * @param status 目标状态
     */
    void toggleStatus(Long id, Integer status);
}
