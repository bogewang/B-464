package com.pms.controller;

import com.pms.common.Result;
import com.pms.entity.Permission;
import com.pms.entity.Role;
import com.pms.entity.User;
import com.pms.service.PermissionService;
import com.pms.service.RoleService;
import com.pms.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证控制器
 * 暂时不实现完整的JWT认证，仅提供基础的登录验证
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private PermissionService permissionService;

    @Data
    public static class LoginRequest {
        @NotBlank(message = "用户名不能为空")
        private String username;
        @NotBlank(message = "密码不能为空")
        private String password;
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        log.info("用户登录: username={}", request.getUsername());

        User user = userService.findByUsername(request.getUsername());
        if (user == null) {
            return Result.error("用户名或密码错误");
        }

        // 简单密码验证（实际项目应使用BCrypt加密）
        if (!request.getPassword().equals(user.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            return Result.error("用户已被禁用");
        }

        // 返回用户信息和权限
        Map<String, Object> result = new HashMap<>();
        user.setPassword(null);
        result.put("user", user);

        // 获取用户角色
        List<Long> roleIds = userService.getUserRoleIds(user.getId());
        List<Role> roles = roleService.listByIds(roleIds);
        result.put("roles", roles);

        // 获取用户权限
        List<Permission> permissions = permissionService.getPermissionsByRoleIds(roleIds);
        result.put("permissions", permissions);

        // 生成简单token（实际项目应使用JWT）
        String token = "token_" + user.getId() + "_" + System.currentTimeMillis();
        result.put("token", token);

        log.info("用户登录成功: userId={}", user.getId());
        return Result.success("登录成功", result);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> getUserInfo(@RequestParam(required = false) String username,
                                                   @RequestHeader(value = "Authorization", required = false) String authHeader) {
        log.info("获取用户信息: username={}", username);

        if (username == null || username.isEmpty()) {
            return Result.error("用户名不能为空");
        }

        User user = userService.findByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        Map<String, Object> result = new HashMap<>();
        user.setPassword(null);
        result.put("user", user);

        List<Long> roleIds = userService.getUserRoleIds(user.getId());
        List<Role> roles = roleService.listByIds(roleIds);
        result.put("roles", roles);

        List<Permission> permissions = permissionService.getPermissionsByRoleIds(roleIds);
        result.put("permissions", permissions);

        return Result.success(result);
    }
}
