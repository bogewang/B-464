package com.pms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.dto.RoleDTO;
import com.pms.entity.Role;

import java.util.List;

/**
 * 角色服务接口
 */
public interface RoleService extends IService<Role> {

    /**
     * 查询所有角色
     */
    List<Role> listAll();

    /**
     * 创建角色
     */
    Role createRole(RoleDTO dto);

    /**
     * 更新角色
     */
    Role updateRole(Long id, RoleDTO dto);

    /**
     * 删除角色
     */
    void deleteRole(Long id);

    /**
     * 分配权限
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);

    /**
     * 获取角色权限ID列表
     */
    List<Long> getRolePermissionIds(Long roleId);

    /**
     * 根据用户ID获取角色列表
     */
    List<Role> getRolesByUserId(Long userId);
}
