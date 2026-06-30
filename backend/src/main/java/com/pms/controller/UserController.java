package com.pms.controller;

import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.dto.UserDTO;
import com.pms.entity.User;
import com.pms.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    /**
     * 分页查询用户列表
     */
    @GetMapping
    public Result<PageResult<User>> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("查询用户列表: username={}, nickname={}, status={}", username, nickname, status);
        PageResult<User> result = userService.queryPage(username, nickname, status, pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        log.info("获取用户详情: id={}", id);
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    /**
     * 创建用户
     */
    @PostMapping
    public Result<User> create(@Valid @RequestBody UserDTO dto) {
        log.info("创建用户: username={}", dto.getUsername());
        User user = userService.createUser(dto);
        return Result.success("用户创建成功", user);
    }

    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    public Result<User> update(@PathVariable Long id, @Valid @RequestBody UserDTO dto) {
        log.info("更新用户: id={}", id);
        User user = userService.updateUser(id, dto);
        return Result.success("用户更新成功", user);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("删除用户: id={}", id);
        userService.deleteUser(id);
        return Result.success("用户删除成功", null);
    }

    /**
     * 分配角色
     */
    @PutMapping("/{id}/roles")
    public Result<Void> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        log.info("分配角色: userId={}, roleIds={}", id, roleIds);
        userService.assignRoles(id, roleIds);
        return Result.success("角色分配成功", null);
    }

    /**
     * 获取用户角色ID列表
     */
    @GetMapping("/{id}/roles")
    public Result<List<Long>> getUserRoles(@PathVariable Long id) {
        log.info("获取用户角色: userId={}", id);
        List<Long> roleIds = userService.getUserRoleIds(id);
        return Result.success(roleIds);
    }
}
