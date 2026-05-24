package com.autoops.service.impl;

import com.autoops.common.exception.BusinessException;
import com.autoops.common.result.ResultCode;
import com.autoops.dto.RoleDTO;
import com.autoops.entity.SysRole;
import com.autoops.entity.SysUserRole;
import com.autoops.mapper.SysRoleMapper;
import com.autoops.mapper.SysUserRoleMapper;
import com.autoops.service.RoleService;
import com.autoops.vo.RoleVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements RoleService {

    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoleVO addRole(RoleDTO roleDTO) {
        // 检查角色标识是否已存在
        if (isRoleKeyExists(roleDTO.getRoleKey())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "角色标识已存在");
        }

        // 创建角色实体
        SysRole role = new SysRole();
        BeanUtils.copyProperties(roleDTO, role);

        // 保存角色
        roleMapper.insert(role);

        log.info("添加角色成功: {}", role.getRoleName());
        return convertToVO(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoleVO updateRole(RoleDTO roleDTO) {
        if (roleDTO.getId() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "角色ID不能为空");
        }

        // 检查角色是否存在
        SysRole existingRole = roleMapper.selectById(roleDTO.getId());
        if (existingRole == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "角色不存在");
        }

        // 检查角色标识是否已被其他角色使用
        if (StringUtils.hasText(roleDTO.getRoleKey()) &&
                !roleDTO.getRoleKey().equals(existingRole.getRoleKey())) {
            if (isRoleKeyExists(roleDTO.getRoleKey(), roleDTO.getId())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "角色标识已存在");
            }
        }

        // 更新角色实体
        SysRole role = new SysRole();
        BeanUtils.copyProperties(roleDTO, role);

        // 更新角色
        roleMapper.updateById(role);

        log.info("更新角色成功: {}", roleDTO.getId());
        return getRoleById(roleDTO.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        // 检查角色是否存在
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "角色不存在");
        }

        // 检查是否有用户使用该角色
        LambdaQueryWrapper<SysUserRole> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(SysUserRole::getRoleId, id);
        Long userCount = userRoleMapper.selectCount(wrapper);
        if (userCount > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该角色已被用户使用，无法删除");
        }

        // 删除角色
        roleMapper.deleteById(id);

        log.info("删除角色成功: {}", id);
    }

    @Override
    public RoleVO getRoleById(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "角色不存在");
        }

        return convertToVO(role);
    }

    @Override
    public List<RoleVO> listRoles() {
        LambdaQueryWrapper<SysRole> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(SysRole::getStatus, 1); // 只查询启用的角色
        wrapper.orderByAsc(SysRole::getRoleKey);

        List<SysRole> roles = roleMapper.selectList(wrapper);
        return roles.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public IPage<RoleVO> pageRoles(String keyword, Integer status, Integer page, Integer size) {
        // 构建查询条件
        LambdaQueryWrapper<SysRole> wrapper = Wrappers.lambdaQuery();

        // 关键词搜索（角色名称/角色标识）
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysRole::getRoleName, keyword)
                    .or()
                    .like(SysRole::getRoleKey, keyword));
        }

        // 状态筛选
        if (status != null) {
            wrapper.eq(SysRole::getStatus, status);
        }

        // 按创建时间倒序
        wrapper.orderByDesc(SysRole::getCreateTime);

        // 执行分页查询
        Page<SysRole> rolePage = new Page<>(page, size);
        IPage<SysRole> resultPage = roleMapper.selectPage(rolePage, wrapper);

        // 转换为VO
        List<RoleVO> records = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        Page<RoleVO> voPage = new Page<>();
        voPage.setCurrent(resultPage.getCurrent());
        voPage.setSize(resultPage.getSize());
        voPage.setTotal(resultPage.getTotal());
        voPage.setPages(resultPage.getPages());
        voPage.setRecords(records);

        return voPage;
    }

    @Override
    public boolean isRoleKeyExists(String roleKey) {
        LambdaQueryWrapper<SysRole> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(SysRole::getRoleKey, roleKey);
        return roleMapper.selectCount(wrapper) > 0;
    }

    @Override
    public boolean isRoleKeyExists(String roleKey, Long excludeId) {
        LambdaQueryWrapper<SysRole> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(SysRole::getRoleKey, roleKey)
                .ne(SysRole::getId, excludeId);
        return roleMapper.selectCount(wrapper) > 0;
    }

    /**
     * 转换为VO
     *
     * @param role 角色实体
     * @return 角色VO
     */
    private RoleVO convertToVO(SysRole role) {
        RoleVO vo = new RoleVO();
        BeanUtils.copyProperties(role, vo);
        return vo;
    }
}
