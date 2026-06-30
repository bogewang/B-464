package com.pms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.common.PageResult;
import com.pms.dto.UserDTO;
import com.pms.entity.User;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 分页查询用户
     */
    PageResult<User> queryPage(String username, String nickname, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 创建用户
     */
    User createUser(UserDTO dto);

    /**
     * 更新用户
     */
    User updateUser(Long id, UserDTO dto);

    /**
     * 删除用户
     */
    void deleteUser(Long id);

    /**
     * 根据用户名查询用户
     */
    User findByUsername(String username);

    /**
     * 分配角色
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 获取用户角色ID列表
     */
    List<Long> getUserRoleIds(Long userId);
}
