package com.pms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色Mapper
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    /**
     * 查询角色权限ID列表
     */
    List<Long> findPermissionIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 删除角色权限关联
     */
    int deleteRolePermissions(@Param("roleId") Long roleId);

    /**
     * 插入角色权限关联
     */
    int insertRolePermissions(@Param("roleId") Long roleId, @Param("permissionIds") List<Long> permissionIds);

    /**
     * 根据用户ID查询角色列表
     */
    List<Role> findRolesByUserId(@Param("userId") Long userId);
}
