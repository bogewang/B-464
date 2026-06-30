package com.pms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pms.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询
     */
    User findByUsername(@Param("username") String username);

    /**
     * 查询用户角色ID列表
     */
    List<Long> findRoleIdsByUserId(@Param("userId") Long userId);

    /**
     * 删除用户角色关联
     */
    int deleteUserRoles(@Param("userId") Long userId);

    /**
     * 插入用户角色关联
     */
    int insertUserRoles(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);
}
