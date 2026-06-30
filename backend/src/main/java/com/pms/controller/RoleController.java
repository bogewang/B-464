package com.pms.controller;

import com.pms.common.Result;
import com.pms.dto.RoleDTO;
import com.pms.entity.Role;
import com.pms.service.RoleService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private static final Logger log = LoggerFactory.getLogger(RoleController.class);

    @Autowired
    private RoleService roleService;

    /**
     * 获取所有角色
     */
    @GetMapping
    public Result<List<Role>> list() {
        log.info("获取角色列表");
        List<Role> roles = roleService.listAll();
        return Result.success(roles);
    }

    /**
     * 获取所有角色（用于下拉选择）
     */
    @GetMapping("/all")
    public Result<List<Role>> listAll() {
        log.info("获取所有角色（下拉选择）");
        List<Role> roles = roleService.list();
        return Result.success(roles);
    }

    /**
     * 获取角色详情
     */
    @GetMapping("/{id}")
    public Result<Role> getById(@PathVariable Long id) {
        log.info("获取角色详情: id={}", id);
        Role role = roleService.getById(id);
        return Result.success(role);
    }

    /**
     * 创建角色
     */
    @PostMapping
    public Result<Role> create(@Valid @RequestBody RoleDTO dto) {
        log.info("创建角色: code={}, name={}", dto.getCode(), dto.getName());
        Role role = roleService.createRole(dto);
        return Result.success("角色创建成功", role);
    }

    /**
     * 更新角色
     */
    @PutMapping("/{id}")
    public Result<Role> update(@PathVariable Long id, @Valid @RequestBody RoleDTO dto) {
        log.info("更新角色: id={}", id);
        Role role = roleService.updateRole(id, dto);
        return Result.success("角色更新成功", role);
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("删除角色: id={}", id);
        roleService.deleteRole(id);
        return Result.success("角色删除成功", null);
    }

    /**
     * 分配权限
     */
    @PutMapping("/{id}/permissions")
    public Result<Void> assignPermissions(@PathVariable Long id, @RequestBody List<Long> permissionIds) {
        log.info("分配权限: roleId={}, permissionIds={}", id, permissionIds);
        roleService.assignPermissions(id, permissionIds);
        return Result.success("权限分配成功", null);
    }

    /**
     * 获取角色权限ID列表
     */
    @GetMapping("/{id}/permissions")
    public Result<List<Long>> getRolePermissions(@PathVariable Long id) {
        log.info("获取角色权限: roleId={}", id);
        List<Long> permissionIds = roleService.getRolePermissionIds(id);
        return Result.success(permissionIds);
    }
}
