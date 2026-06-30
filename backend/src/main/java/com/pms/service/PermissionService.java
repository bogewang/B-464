package com.pms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.entity.Permission;

import java.util.List;

/**
 * 权限服务接口
 */
public interface PermissionService extends IService<Permission> {

    /**
     * 查询所有权限
     */
    List<Permission> listAll();

    /**
     * 查询菜单权限树
     */
    List<Permission> getMenuTree();

    /**
     * 根据角色ID列表查询权限
     */
    List<Permission> getPermissionsByRoleIds(List<Long> roleIds);

    /**
     * 创建权限
     */
    Permission createPermission(Permission permission);

    /**
     * 更新权限
     */
    Permission updatePermission(Long id, Permission permission);

    /**
     * 删除权限
     */
    void deletePermission(Long id);
}
