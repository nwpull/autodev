package com.autoops.mapper;

import com.autoops.entity.Server;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 服务器Mapper接口
 */
@Mapper
public interface ServerMapper extends BaseMapper<Server> {

    /**
     * 根据状态查询服务器列表
     *
     * @param status 状态：1启用 0禁用
     * @return 服务器列表
     */
    @Select("SELECT * FROM sys_server WHERE status = #{status}")
    List<Server> selectByStatus(@Param("status") Integer status);

    /**
     * 根据IP地址查询服务器
     *
     * @param ip IP地址
     * @return 服务器信息
     */
    @Select("SELECT * FROM sys_server WHERE ip = #{ip}")
    Server selectByIp(@Param("ip") String ip);

    /**
     * 根据IP地址和端口查询服务器
     *
     * @param ip   IP地址
     * @param port 端口
     * @return 服务器信息
     */
    @Select("SELECT * FROM sys_server WHERE ip = #{ip} AND port = #{port}")
    Server selectByIpAndPort(@Param("ip") String ip, @Param("port") Integer port);

    /**
     * 根据协议类型查询服务器列表
     *
     * @param protocol 协议类型：ssh/rdp/telnet
     * @return 服务器列表
     */
    @Select("SELECT * FROM sys_server WHERE protocol = #{protocol}")
    List<Server> selectByProtocol(@Param("protocol") String protocol);

    /**
     * 根据操作系统类型查询服务器列表
     *
     * @param os 操作系统：Linux/Windows/macOS
     * @return 服务器列表
     */
    @Select("SELECT * FROM sys_server WHERE os = #{os}")
    List<Server> selectByOs(@Param("os") String os);

    /**
     * 检查IP地址是否已存在（排除指定ID）
     *
     * @param ip     IP地址
     * @param excludeId 排除的服务器ID
     * @return 存在的数量
     */
    @Select("SELECT COUNT(*) FROM sys_server WHERE ip = #{ip} AND id != #{excludeId}")
    Long countByIpExcludeId(@Param("ip") String ip, @Param("excludeId") Long excludeId);
}
