package com.autoops.mapper;

import com.autoops.entity.Script;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 脚本Mapper接口
 */
@Mapper
public interface ScriptMapper extends BaseMapper<Script> {

    /**
     * 根据脚本名称查询脚本
     *
     * @param scriptName 脚本名称
     * @return 脚本实体
     */
    @Select("SELECT * FROM sys_script WHERE script_name = #{scriptName}")
    Script selectByScriptName(@Param("scriptName") String scriptName);

    /**
     * 根据状态查询脚本列表
     *
     * @param status 状态
     * @return 脚本列表
     */
    @Select("SELECT * FROM sys_script WHERE status = #{status}")
    List<Script> selectByStatus(@Param("status") Integer status);

    /**
     * 根据脚本类型查询脚本列表
     *
     * @param scriptType 脚本类型
     * @return 脚本列表
     */
    @Select("SELECT * FROM sys_script WHERE script_type = #{scriptType}")
    List<Script> selectByScriptType(@Param("scriptType") String scriptType);

    /**
     * 统计脚本名称数量（排除指定ID）
     *
     * @param scriptName 脚本名称
     * @param id         排除的脚本ID
     * @return 数量
     */
    @Select("SELECT COUNT(*) FROM sys_script WHERE script_name = #{scriptName} AND id != #{id}")
    Long countByScriptNameExcludeId(@Param("scriptName") String scriptName, @Param("id") Long id);
}
