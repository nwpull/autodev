package com.autoops.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 角色DTO
 */
@Data
public class RoleDTO {

    /**
     * 角色ID（更新时必填）
     */
    private Long id;

    /**
     * 角色名称
     */
    @NotBlank(message = "角色名称不能为空", groups = CreateGroup.class)
    @Size(max = 50, message = "角色名称长度不能超过50个字符")
    private String roleName;

    /**
     * 角色标识
     */
    @NotBlank(message = "角色标识不能为空", groups = CreateGroup.class)
    @Size(max = 50, message = "角色标识长度不能超过50个字符")
    @Pattern(regexp = "^[A-Z][A-Z0-9_]*$", message = "角色标识必须以大写字母开头，只能包含大写字母、数字和下划线")
    private String roleKey;

    /**
     * 角色描述
     */
    @Size(max = 200, message = "角色描述长度不能超过200个字符")
    private String description;

    /**
     * 状态：1启用 0禁用
     */
    @NotNull(message = "状态不能为空", groups = CreateGroup.class)
    private Integer status;

    /**
     * 创建校验组
     */
    public interface CreateGroup {
    }

    /**
     * 更新校验组
     */
    public interface UpdateGroup {
    }
}
