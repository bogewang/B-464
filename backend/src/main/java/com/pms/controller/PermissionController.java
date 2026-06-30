package com.pms.controller;

import com.pms.common.Result;
import com.pms.entity.Permission;
import com.pms.service.PermissionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限管理控制器
 */
@RestController
@RequestMapping("/api/permissions")
public class PermissionController {

    private static final Logger log = LoggerFactory.getLogger(PermissionController.class);

    @Autowired
    private PermissionService permissionService;

    /**
     * 获取所有权限
     */
    @GetMapping
    public Result<List<Permission>> list() {
        log.info("获取权限列表");
        List<Permission> permissions = permissionService.listAll();
        return Result.success(permissions);
    }

    /**
     * 获取菜单权限树
     */
    @GetMapping("/menu-tree")
    public Result<List<Permission>> getMenuTree() {
        log.info("获取菜单权限树");
        List<Permission> menuTree = permissionService.getMenuTree();
        return Result.success(menuTree);
    }

    /**
     * 获取权限树（用于权限管理页面）
     */
    @GetMapping("/tree")
    public Result<List<Permission>> getTree() {
        log.info("获取权限树");
        List<Permission> tree = permissionService.getMenuTree();
        return Result.success(tree);
    }

    /**
     * 获取权限详情
     */
    @GetMapping("/{id}")
    public Result<Permission> getById(@PathVariable Long id) {
        log.info("获取权限详情: id={}", id);
        Permission permission = permissionService.getById(id);
        return Result.success(permission);
    }

    /**
     * 创建权限
     */
    @PostMapping
    public Result<Permission> create(@RequestBody Permission permission) {
        log.info("创建权限: code={}, name={}", permission.getCode(), permission.getName());
        Permission created = permissionService.createPermission(permission);
        return Result.success("权限创建成功", created);
    }

    /**
     * 更新权限
     */
    @PutMapping("/{id}")
    public Result<Permission> update(@PathVariable Long id, @RequestBody Permission permission) {
        log.info("更新权限: id={}", id);
        Permission updated = permissionService.updatePermission(id, permission);
        return Result.success("权限更新成功", updated);
    }

    /**
     * 删除权限
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("删除权限: id={}", id);
        permissionService.deletePermission(id);
        return Result.success("权限删除成功", null);
    }
}
