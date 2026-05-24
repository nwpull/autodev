package com.autoops.service.impl;

import com.autoops.common.exception.BusinessException;
import com.autoops.common.result.ResultCode;
import com.autoops.dto.ScriptDTO;
import com.autoops.entity.Script;
import com.autoops.mapper.ScriptMapper;
import com.autoops.service.ScriptService;
import com.autoops.vo.ScriptVO;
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
 * 脚本服务实现类
 */
@Service
@RequiredArgsConstructor
public class ScriptServiceImpl extends ServiceImpl<ScriptMapper, Script> implements ScriptService {

    private final ScriptMapper scriptMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScriptVO addScript(ScriptDTO scriptDTO) {
        // 校验脚本名称是否已存在
        Script existingScript = scriptMapper.selectByScriptName(scriptDTO.getScriptName());
        if (existingScript != null) {
            throw new BusinessException("脚本名称已存在");
        }

        // 创建脚本实体
        Script script = new Script();
        BeanUtils.copyProperties(scriptDTO, script);

        // 设置默认状态为启用
        if (script.getStatus() == null) {
            script.setStatus(1);
        }

        // 保存到数据库
        scriptMapper.insert(script);

        return convertToVO(script);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScriptVO updateScript(Long id, ScriptDTO scriptDTO) {
        // 查询脚本是否存在
        Script script = scriptMapper.selectById(id);
        if (script == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        // 校验脚本名称是否与其他脚本冲突
        if (!script.getScriptName().equals(scriptDTO.getScriptName())) {
            Long count = scriptMapper.countByScriptNameExcludeId(scriptDTO.getScriptName(), id);
            if (count > 0) {
                throw new BusinessException("脚本名称已存在");
            }
        }

        // 更新属性
        BeanUtils.copyProperties(scriptDTO, script);
        script.setId(id);

        // 更新数据库
        scriptMapper.updateById(script);

        return convertToVO(script);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteScript(Long id) {
        // 查询脚本是否存在
        Script script = scriptMapper.selectById(id);
        if (script == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        // 删除脚本
        scriptMapper.deleteById(id);
    }

    @Override
    public ScriptVO getScriptById(Long id) {
        Script script = scriptMapper.selectById(id);
        if (script == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return convertToVO(script);
    }

    @Override
    public List<ScriptVO> listScripts() {
        List<Script> scripts = scriptMapper.selectList(null);
        return scripts.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public IPage<ScriptVO> pageScripts(Integer page, Integer size, String keyword, Integer status, String scriptType) {
        // 构建分页对象
        Page<Script> pageParam = new Page<>(page, size);

        // 构建查询条件
        LambdaQueryWrapper<Script> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索（名称）
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Script::getScriptName, keyword);
        }

        // 状态筛选
        if (status != null) {
            wrapper.eq(Script::getStatus, status);
        }

        // 脚本类型筛选
        if (StringUtils.hasText(scriptType)) {
            wrapper.eq(Script::getScriptType, scriptType);
        }

        // 按创建时间倒序
        wrapper.orderByDesc(Script::getCreateTime);

        // 执行分页查询
        IPage<Script> scriptPage = scriptMapper.selectPage(pageParam, wrapper);

        // 转换为VO分页结果
        List<ScriptVO> voList = scriptPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        Page<ScriptVO> voPage = new Page<>();
        voPage.setCurrent(scriptPage.getCurrent());
        voPage.setSize(scriptPage.getSize());
        voPage.setTotal(scriptPage.getTotal());
        voPage.setPages(scriptPage.getPages());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public List<ScriptVO> listByStatus(Integer status) {
        List<Script> scripts = scriptMapper.selectByStatus(status);
        return scripts.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ScriptVO> listByScriptType(String scriptType) {
        List<Script> scripts = scriptMapper.selectByScriptType(scriptType);
        return scripts.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id, Integer status) {
        // 查询脚本是否存在
        Script script = scriptMapper.selectById(id);
        if (script == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        // 校验状态值
        if (status != 0 && status != 1) {
            throw new BusinessException("状态值无效");
        }

        // 更新状态
        script.setStatus(status);
        scriptMapper.updateById(script);
    }

    @Override
    public ScriptVO getByScriptName(String scriptName) {
        Script script = scriptMapper.selectByScriptName(scriptName);
        if (script == null) {
            return null;
        }
        return convertToVO(script);
    }

    /**
     * 将Script实体转换为ScriptVO
     *
     * @param script 脚本实体
     * @return 脚本VO
     */
    private ScriptVO convertToVO(Script script) {
        if (script == null) {
            return null;
        }
        ScriptVO vo = new ScriptVO();
        BeanUtils.copyProperties(script, vo);
        return vo;
    }
}
