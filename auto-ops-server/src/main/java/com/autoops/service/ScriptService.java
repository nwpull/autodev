package com.autoops.service;

import com.autoops.dto.ScriptDTO;
import com.autoops.entity.Script;
import com.autoops.vo.ScriptVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 脚本服务接口
 */
public interface ScriptService extends IService<Script> {

    /**
     * 添加脚本
     *
     * @param scriptDTO 脚本DTO
     * @return 添加后的脚本VO
     */
    ScriptVO addScript(ScriptDTO scriptDTO);

    /**
     * 更新脚本
     *
     * @param id        脚本ID
     * @param scriptDTO 脚本DTO
     * @return 更新后的脚本VO
     */
    ScriptVO updateScript(Long id, ScriptDTO scriptDTO);

    /**
     * 删除脚本
     *
     * @param id 脚本ID
     */
    void deleteScript(Long id);

    /**
     * 根据ID获取脚本详情
     *
     * @param id 脚本ID
     * @return 脚本VO
     */
    ScriptVO getScriptById(Long id);

    /**
     * 获取所有脚本列表
     *
     * @return 脚本VO列表
     */
    List<ScriptVO> listScripts();

    /**
     * 分页查询脚本列表
     *
     * @param page       页码
     * @param size       每页大小
     * @param keyword    搜索关键词（名称）
     * @param status     状态
     * @param scriptType 脚本类型
     * @return 分页结果
     */
    IPage<ScriptVO> pageScripts(Integer page, Integer size, String keyword, Integer status, String scriptType);

    /**
     * 根据状态查询脚本列表
     *
     * @param status 状态：1启用 0禁用
     * @return 脚本VO列表
     */
    List<ScriptVO> listByStatus(Integer status);

    /**
     * 根据脚本类型查询脚本列表
     *
     * @param scriptType 脚本类型
     * @return 脚本VO列表
     */
    List<ScriptVO> listByScriptType(String scriptType);

    /**
     * 切换脚本状态
     *
     * @param id     脚本ID
     * @param status 目标状态
     */
    void toggleStatus(Long id, Integer status);

    /**
     * 根据脚本名称查询脚本
     *
     * @param scriptName 脚本名称
     * @return 脚本VO
     */
    ScriptVO getByScriptName(String scriptName);
}
