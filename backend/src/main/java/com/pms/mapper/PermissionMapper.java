package com.pms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.entity.Permission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 权限Mapper
 */
@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {

    /**
     * 根据角色ID列表查询权限列表
     */
    List<Permission> findPermissionsByRoleIds(@Param("roleIds") List<Long> roleIds);

    /**
     * 查询所有菜单权限（树形结构）
     */
    List<Permission> findMenuPermissions();
}
