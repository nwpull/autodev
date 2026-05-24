package com.autoops.service;

import com.autoops.dto.RoleDTO;
import com.autoops.vo.RoleVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 角色服务接口
 */
public interface RoleService {

    /**
     * 添加角色
     *
     * @param roleDTO 角色信息
     * @return 角色VO
     */
    RoleVO addRole(RoleDTO roleDTO);

    /**
     * 更新角色
     *
     * @param roleDTO 角色信息
     * @return 角色VO
     */
    RoleVO updateRole(RoleDTO roleDTO);

    /**
     * 删除角色
     *
     * @param id 角色ID
     */
    void deleteRole(Long id);

    /**
     * 根据ID获取角色详情
     *
     * @param id 角色ID
     * @return 角色VO
     */
    RoleVO getRoleById(Long id);

    /**
     * 获取所有角色列表
     *
     * @return 角色列表
     */
    List<RoleVO> listRoles();

    /**
     * 分页查询角色列表
     *
     * @param keyword  关键词（角色名称/角色标识）
     * @param status   状态
     * @param page     页码
     * @param size     每页大小
     * @return 分页结果
     */
    IPage<RoleVO> pageRoles(String keyword, Integer status, Integer page, Integer size);

    /**
     * 检查角色标识是否已存在
     *
     * @param roleKey 角色标识
     * @return true-已存在 false-不存在
     */
    boolean isRoleKeyExists(String roleKey);

    /**
     * 检查角色标识是否已存在（排除指定角色）
     *
     * @param roleKey   角色标识
     * @param excludeId 排除的角色ID
     * @return true-已存在 false-不存在
     */
    boolean isRoleKeyExists(String roleKey, Long excludeId);
}
