package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.ErrorCode;
import com.pms.common.PageResult;
import com.pms.dto.UserDTO;
import com.pms.entity.User;
import com.pms.exception.BusinessException;
import com.pms.mapper.UserMapper;
import com.pms.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 用户服务实现
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Override
    public PageResult<User> queryPage(String username, String nickname, Integer status, Integer pageNum, Integer pageSize) {
        log.info("查询用户列表: username={}, nickname={}, status={}", username, nickname, status);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(username)) {
            wrapper.like(User::getUsername, username);
        }
        if (StringUtils.hasText(nickname)) {
            wrapper.like(User::getNickname, nickname);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> page = new Page<>(pageNum != null ? pageNum : 1, pageSize != null ? pageSize : 10);
        Page<User> result = this.page(page, wrapper);

        // 隐藏密码
        result.getRecords().forEach(user -> user.setPassword(null));

        return PageResult.of(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User createUser(UserDTO dto) {
        log.info("创建用户: username={}", dto.getUsername());

        // 检查用户名是否存在
        if (findByUsername(dto.getUsername()) != null) {
            throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXIST);
        }

        User user = new User();
        BeanUtils.copyProperties(dto, user);

        // 生成编码
        user.setCode("USR" + System.currentTimeMillis());

        // 默认状态启用
        if (user.getStatus() == null) {
            user.setStatus(1);
        }

        // 默认密码
        if (!StringUtils.hasText(user.getPassword())) {
            user.setPassword("123456");
        }

        this.save(user);
        user.setPassword(null);
        
        log.info("用户创建成功: id={}", user.getId());
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User updateUser(Long id, UserDTO dto) {
        log.info("更新用户: id={}", id);

        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_EXIST);
        }

        // 检查用户名是否重复
        if (StringUtils.hasText(dto.getUsername()) && !dto.getUsername().equals(user.getUsername())) {
            User existUser = findByUsername(dto.getUsername());
            if (existUser != null) {
                throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXIST);
            }
        }

        BeanUtils.copyProperties(dto, user, "id", "code", "password");

        // 如果传入了密码则更新
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(dto.getPassword());
        }

        this.updateById(user);
        user.setPassword(null);

        log.info("用户更新成功: id={}", id);
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        log.info("删除用户: id={}", id);

        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_EXIST);
        }

        // 不允许删除admin用户
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("不允许删除管理员用户");
        }

        // 删除用户角色关联
        baseMapper.deleteUserRoles(id);

        this.removeById(id);
        log.info("用户删除成功: id={}", id);
    }

    @Override
    public User findByUsername(String username) {
        return baseMapper.findByUsername(username);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        log.info("分配角色: userId={}, roleIds={}", userId, roleIds);

        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_EXIST);
        }

        // 删除原有角色
        baseMapper.deleteUserRoles(userId);

        // 添加新角色
        if (roleIds != null && !roleIds.isEmpty()) {
            baseMapper.insertUserRoles(userId, roleIds);
        }

        log.info("角色分配成功: userId={}", userId);
    }

    @Override
    public List<Long> getUserRoleIds(Long userId) {
        return baseMapper.findRoleIdsByUserId(userId);
    }
}
